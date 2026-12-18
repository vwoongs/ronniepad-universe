package com.example.ronniepad.data.firebase

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.ronniepad.data.local.AdminConfig
import com.example.ronniepad.data.local.CommunityConfigState
import com.example.ronniepad.data.local.CommunityLinksStore
import com.example.ronniepad.data.local.CompanionAffinityLimitStore
import com.example.ronniepad.data.local.MyworldTweet
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

enum class CloudSyncState {
    IDLE, SYNCING, SYNCED, OFFLINE_OR_ERROR
}

object RonniepadCloudSyncSignals {
    val syncState = MutableStateFlow(CloudSyncState.IDLE)
    val lastSyncedLabel = MutableStateFlow("")
    val appearanceRevision = MutableStateFlow(0L)
    val cycleRevision = MutableStateFlow(0L)
    val calendarRevision = MutableStateFlow(0L)
    val journalExtrasRevision = MutableStateFlow(0L)
    val profilePostsRevision = MutableStateFlow(0L)
    val myworldRevision = MutableStateFlow(0L)
    val creatorStoriesRevision = MutableStateFlow(0L)
    val communityRevision = MutableStateFlow(0L)
    val globalMyworldPosts = MutableStateFlow<List<MyworldTweet>>(emptyList())

    @Volatile
    var onCreatorStoriesLocalWrite: (() -> Unit)? = null

    @Volatile
    var onCommunityConfigLocalWrite: (() -> Unit)? = null

    @Volatile
    var onGlobalAdminPostCreated: ((MyworldTweet) -> Unit)? = null

    @Volatile
    var onGlobalAdminPostDeleted: ((String) -> Unit)? = null

    fun notifyCreatorStoriesChanged() {
        onCreatorStoriesLocalWrite?.invoke()
    }

    fun notifyCommunityConfigChanged() {
        onCommunityConfigLocalWrite?.invoke()
    }

    fun notifyGlobalAdminPostCreated(tweet: MyworldTweet) {
        onGlobalAdminPostCreated?.invoke(tweet)
    }

    fun notifyGlobalAdminPostDeleted(postId: String) {
        onGlobalAdminPostDeleted?.invoke(postId)
    }
}

/**
 * Coordinates real-time bidirectional synchronization between Ronniepad's auxiliary local stores
 * and Firebase Firestore so Android and the companion Web PWA stay completely aligned.
 * Only active for authenticated Google Sign-In users (never for Guest mode).
 */
class RonniepadCloudSyncManager(
    context: Context,
    private val userId: String,
    private val userEmail: String?,
    private val db: FirebaseFirestore = RonniepadRepository.createConfiguredFirestore(context.applicationContext),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val listeners = mutableListOf<ListenerRegistration>()
    private val prefRegistrations = mutableListOf<Pair<SharedPreferences, SharedPreferences.OnSharedPreferenceChangeListener>>()
    private val debounceJobs = mutableMapOf<String, Job>()
    private val applyingRemote = AtomicBoolean(false)
    private val started = AtomicBoolean(false)
    private val isCreatorAdmin: Boolean = AdminConfig.isAdminEmail(userEmail)

    private val appearancePrefs = appContext.getSharedPreferences("ronniepad_appearance_prefs", Context.MODE_PRIVATE)
    private val cyclePrefs = appContext.getSharedPreferences("ronniepad_cycle_tracker", Context.MODE_PRIVATE)
    private val calendarPrefs = appContext.getSharedPreferences("ronniepad_calendar_reminders", Context.MODE_PRIVATE)
    private val affinityPrefs = appContext.getSharedPreferences(CompanionAffinityLimitStore.PREFS_NAME, Context.MODE_PRIVATE)
    private val journalExtrasPrefs = appContext.getSharedPreferences("ronniepad_journal_extras", Context.MODE_PRIVATE)
    private val profilePostsPrefs = appContext.getSharedPreferences("ronniepad_profile_posts", Context.MODE_PRIVATE)
    private val myworldPrefs = appContext.getSharedPreferences("ronniepad_myworld_${userId.ifBlank { "guest" }}", Context.MODE_PRIVATE)
    private val communityPrefs = appContext.getSharedPreferences(CommunityLinksStore.PREFS_NAME, Context.MODE_PRIVATE)
    private val creatorEpisodesFile = File(appContext.filesDir, "ronniepad_creator_episodes.json")
    private val creatorHiddenFile = File(appContext.filesDir, "ronniepad_creator_hidden.json")

    private val userRef get() = db.collection("users").document(userId)

    private fun isSessionValid(): Boolean =
        userId.isNotBlank() && auth.currentUser?.uid == userId

    fun start() {
        if (!isSessionValid()) return
        if (!started.compareAndSet(false, true)) return

        RonniepadCloudSyncSignals.syncState.value = CloudSyncState.SYNCING
        RonniepadCloudSyncSignals.onCreatorStoriesLocalWrite = {
            if (isCreatorAdmin && !applyingRemote.get()) {
                schedulePush("creatorStories") { pushCreatorStoriesToCloud() }
            }
        }
        RonniepadCloudSyncSignals.onCommunityConfigLocalWrite = {
            if (isCreatorAdmin && !applyingRemote.get()) {
                schedulePush("communityConfig") { pushCommunityConfigToCloud() }
            }
        }
        RonniepadCloudSyncSignals.onGlobalAdminPostCreated = { tweet ->
            if (isCreatorAdmin && !applyingRemote.get()) {
                schedulePush("globalAdminPost_${tweet.id}") { pushGlobalAdminPostToCloud(tweet) }
            }
        }
        RonniepadCloudSyncSignals.onGlobalAdminPostDeleted = { postId ->
            if (isCreatorAdmin && !applyingRemote.get()) {
                schedulePush("globalAdminDel_$postId") { deleteGlobalAdminPostFromCloud(postId) }
            }
        }

        registerPrefWatcher(appearancePrefs, "appearance") { pushAppearanceToCloud() }
        registerPrefWatcher(cyclePrefs, "cycleTracker") { pushCycleToCloud() }
        registerPrefWatcher(calendarPrefs, "calendar") { pushCalendarToCloud() }
        registerPrefWatcher(affinityPrefs, "affinityLimits") { pushAffinityLimitsToCloud() }
        registerPrefWatcher(journalExtrasPrefs, "journalExtras") { pushJournalExtrasToCloud() }
        registerPrefWatcher(profilePostsPrefs, "profilePosts") { pushProfilePostsToCloud() }
        registerPrefWatcher(myworldPrefs, "myworld") { pushMyworldToCloud() }

        attachSnapshotListeners()
    }

    fun stop() {
        if (!started.compareAndSet(true, false)) return
        RonniepadCloudSyncSignals.onCreatorStoriesLocalWrite = null
        RonniepadCloudSyncSignals.onCommunityConfigLocalWrite = null
        RonniepadCloudSyncSignals.onGlobalAdminPostCreated = null
        RonniepadCloudSyncSignals.onGlobalAdminPostDeleted = null
        listeners.forEach { runCatching { it.remove() } }
        listeners.clear()
        prefRegistrations.forEach { (prefs, listener) ->
            runCatching { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }
        prefRegistrations.clear()
        debounceJobs.values.forEach { it.cancel() }
        debounceJobs.clear()
        scope.cancel()
        RonniepadCloudSyncSignals.syncState.value = CloudSyncState.IDLE
    }

    private fun registerPrefWatcher(
        prefs: SharedPreferences,
        key: String,
        pushAction: suspend () -> Unit
    ) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            if (!applyingRemote.get() && isSessionValid()) {
                schedulePush(key, pushAction)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        prefRegistrations += prefs to listener
    }

    private fun schedulePush(key: String, action: suspend () -> Unit) {
        debounceJobs[key]?.cancel()
        debounceJobs[key] = scope.launch {
            delay(350L)
            if (!isSessionValid() || applyingRemote.get()) return@launch
            RonniepadCloudSyncSignals.syncState.value = CloudSyncState.SYNCING
            try {
                action()
                markSynced()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Cloud sync push failed for $key", e)
                RonniepadCloudSyncSignals.syncState.value = CloudSyncState.OFFLINE_OR_ERROR
            }
        }
    }

    private fun markSynced() {
        RonniepadCloudSyncSignals.syncState.value = CloudSyncState.SYNCED
        val now = java.time.LocalTime.now()
        val hh = now.hour.toString().padStart(2, '0')
        val mm = now.minute.toString().padStart(2, '0')
        RonniepadCloudSyncSignals.lastSyncedLabel.value = "$hh:$mm"
    }

    private fun attachSnapshotListeners() {
        // 1. Appearance
        listeners += userRef.collection("modules").document("appearance")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.GET, "users/$userId/modules/appearance")
                    return@addSnapshotListener
                }
                if (snap == null || snap.metadata.hasPendingWrites()) return@addSnapshotListener
                if (!snap.exists()) {
                    if (appearancePrefs.all.isNotEmpty()) {
                        schedulePush("appearance") { pushAppearanceToCloud() }
                    }
                    return@addSnapshotListener
                }
                applyRemoteAppearance(snap.data.orEmpty())
            }

        // 2. Cycle & Medical Appointments
        listeners += userRef.collection("modules").document("cycleTracker")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.GET, "users/$userId/modules/cycleTracker")
                    return@addSnapshotListener
                }
                if (snap == null || snap.metadata.hasPendingWrites()) return@addSnapshotListener
                if (!snap.exists()) {
                    if (cyclePrefs.all.isNotEmpty()) {
                        schedulePush("cycleTracker") { pushCycleToCloud() }
                    }
                    return@addSnapshotListener
                }
                applyRemoteCycle(snap.data.orEmpty())
            }

        // 3. Calendar & Reminders
        listeners += userRef.collection("modules").document("calendar")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.GET, "users/$userId/modules/calendar")
                    return@addSnapshotListener
                }
                if (snap == null || snap.metadata.hasPendingWrites()) return@addSnapshotListener
                if (!snap.exists()) {
                    if (calendarPrefs.all.isNotEmpty()) {
                        schedulePush("calendar") { pushCalendarToCloud() }
                    }
                    return@addSnapshotListener
                }
                applyRemoteCalendar(snap.data.orEmpty())
            }

        // 4. Affinity cooldown windows
        listeners += userRef.collection("modules").document("affinityLimits")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.GET, "users/$userId/modules/affinityLimits")
                    return@addSnapshotListener
                }
                if (snap == null || snap.metadata.hasPendingWrites()) return@addSnapshotListener
                if (!snap.exists()) {
                    if (affinityPrefs.all.isNotEmpty()) {
                        schedulePush("affinityLimits") { pushAffinityLimitsToCloud() }
                    }
                    return@addSnapshotListener
                }
                applyRemoteAffinityLimits(snap.data.orEmpty())
            }

        // 5. MyWorld metadata
        listeners += userRef.collection("modules").document("myworldMeta")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.GET, "users/$userId/modules/myworldMeta")
                    return@addSnapshotListener
                }
                if (snap == null || snap.metadata.hasPendingWrites()) return@addSnapshotListener
                if (!snap.exists()) {
                    if (myworldPrefs.contains("boy_custom_avatars_json") ||
                        myworldPrefs.contains("hidden_gallery_images_set") ||
                        myworldPrefs.contains("boy_relationship_statuses_json")
                    ) {
                        schedulePush("myworldMeta") { pushMyworldMetaToCloud() }
                    }
                    return@addSnapshotListener
                }
                applyRemoteMyworldMeta(snap.data.orEmpty())
            }

        // 6. Journal Extras
        listeners += userRef.collection("journalExtras")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "users/$userId/journalExtras")
                    return@addSnapshotListener
                }
                if (snap == null || snap.metadata.hasPendingWrites()) return@addSnapshotListener
                if (snap.isEmpty) {
                    if (!journalExtrasPrefs.getString("journal_extras_json", null).isNullOrBlank()) {
                        schedulePush("journalExtras") { pushJournalExtrasToCloud() }
                    }
                    return@addSnapshotListener
                }
                applyRemoteJournalExtras(snap.documents.map { it.id to it.data.orEmpty() })
            }

        // 7. Profile Posts
        listeners += userRef.collection("profilePosts")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "users/$userId/profilePosts")
                    return@addSnapshotListener
                }
                if (snap == null || snap.metadata.hasPendingWrites()) return@addSnapshotListener
                if (snap.isEmpty) {
                    val key = "posts_${userId.ifBlank { "guest" }}"
                    if (!profilePostsPrefs.getString(key, null).isNullOrBlank()) {
                        schedulePush("profilePosts") { pushProfilePostsToCloud() }
                    }
                    return@addSnapshotListener
                }
                applyRemoteProfilePosts(snap.documents.map { it.id to it.data.orEmpty() })
            }

        // 8. MyWorld Posts
        listeners += userRef.collection("myworldPosts")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "users/$userId/myworldPosts")
                    return@addSnapshotListener
                }
                if (snap == null || snap.metadata.hasPendingWrites()) return@addSnapshotListener
                if (snap.isEmpty) {
                    if (!myworldPrefs.getString("myworld_tweets_json", null).isNullOrBlank()) {
                        schedulePush("myworldPosts") { pushMyworldPostsToCloud() }
                    }
                    return@addSnapshotListener
                }
                applyRemoteMyworldPosts(snap.documents.map { it.id to it.data.orEmpty() })
            }

        // 9. Global Creator Stories (readable by ALL players; writable ONLY by Admin)
        listeners += db.collection("globalStories")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "globalStories")
                    return@addSnapshotListener
                }
                if (snap == null || snap.metadata.hasPendingWrites()) return@addSnapshotListener
                if (snap.isEmpty) {
                    if (isCreatorAdmin && creatorEpisodesFile.exists()) {
                        schedulePush("creatorStories") { pushCreatorStoriesToCloud() }
                    }
                    return@addSnapshotListener
                }
                applyRemoteCreatorStories(snap.documents.map { it.id to it.data.orEmpty() })
            }

        listeners += db.collection("globalContent").document("storiesMeta")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.GET, "globalContent/storiesMeta")
                    return@addSnapshotListener
                }
                if (snap == null || snap.metadata.hasPendingWrites()) return@addSnapshotListener
                if (!snap.exists()) {
                    if (isCreatorAdmin && creatorHiddenFile.exists()) {
                        schedulePush("creatorMeta") { pushCreatorMetaToCloud() }
                    }
                    return@addSnapshotListener
                }
                applyRemoteCreatorMeta(snap.data.orEmpty())
            }

        // 10. Global Official Myworld Posts (readable by ALL players; writable ONLY by Admin)
        listeners += db.collection("globalMyworldPosts")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "globalMyworldPosts")
                    return@addSnapshotListener
                }
                if (snap == null || snap.metadata.hasPendingWrites()) return@addSnapshotListener
                applyRemoteGlobalMyworldPosts(snap.documents.map { it.id to it.data.orEmpty() })
            }

        // 11. Global Community Social Buttons (readable by ALL players; writable ONLY by Admin)
        listeners += db.collection("globalConfig").document("community")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.GET, "globalConfig/community")
                    return@addSnapshotListener
                }
                if (snap == null || snap.metadata.hasPendingWrites()) return@addSnapshotListener
                if (!snap.exists()) {
                    if (isCreatorAdmin && communityPrefs.all.isNotEmpty()) {
                        schedulePush("communityConfig") { pushCommunityConfigToCloud() }
                    }
                    return@addSnapshotListener
                }
                applyRemoteCommunityConfig(snap.data.orEmpty())
            }
    }

    private fun withRemoteGuard(block: () -> Unit) {
        applyingRemote.set(true)
        try {
            block()
            markSynced()
        } finally {
            applyingRemote.set(false)
        }
    }

    // ---- PUSH METHODS ----

    private suspend fun pushAppearanceToCloud() {
        val bgStyle = appearancePrefs.getString("backgroundStyleType", "solid") ?: "solid"
        val bgGrad = appearancePrefs.getString("backgroundGradientType", "vertical") ?: "vertical"
        val btnStyle = appearancePrefs.getString("buttonStyleType", "gradient") ?: "gradient"
        val btnGrad = appearancePrefs.getString("buttonGradientType", "horizontal") ?: "horizontal"
        val fontId = appearancePrefs.getString("fontFamilyId", "sans_serif") ?: "sans_serif"
        val vnTheme = appearancePrefs.getString("vnReaderThemeMode", "theme") ?: "theme"
        val vnAlign = appearancePrefs.getString("vnTextAlign", "justify") ?: "justify"
        val chatTheme = appearancePrefs.getString("ordersChatThemeId", "android") ?: "android"
        val chatBg = appearancePrefs.getString("ordersChatBgType", "doodle") ?: "doodle"

        val payload = mapOf(
            "settingsAdvancedMode" to appearancePrefs.getBoolean("settingsAdvancedMode", false),
            "backgroundStyleType" to (if (bgStyle in setOf("solid", "gradient", "image")) bgStyle else "solid"),
            "backgroundGradientType" to (if (bgGrad in setOf("vertical", "horizontal", "diagonal", "radial")) bgGrad else "vertical"),
            "backgroundGradientStartArgb" to appearancePrefs.getLong("backgroundGradientStartArgb", 0xFFFFF4F9L),
            "backgroundGradientEndArgb" to appearancePrefs.getLong("backgroundGradientEndArgb", 0xFFEAD9FFL),
            "backgroundImageFileName" to (appearancePrefs.getString("backgroundImageFileName", "") ?: "").take(120),
            "buttonStyleType" to (if (btnStyle in setOf("solid", "gradient")) btnStyle else "gradient"),
            "buttonGradientType" to (if (btnGrad in setOf("vertical", "horizontal", "diagonal")) btnGrad else "horizontal"),
            "useCustomButtonColors" to appearancePrefs.getBoolean("useCustomButtonColors", false),
            "customButtonPrimaryArgb" to appearancePrefs.getLong("customButtonPrimaryArgb", 0xFFC06C9BL),
            "customButtonSecondaryArgb" to appearancePrefs.getLong("customButtonSecondaryArgb", 0xFF9B72CFL),
            "patternId" to (appearancePrefs.getString("patternId", "hearts") ?: "hearts").take(30).ifBlank { "hearts" },
            "patternScale" to appearancePrefs.getFloat("patternScale", 1.6f).coerceIn(0.5f, 4.0f).toDouble(),
            "useCustomAccent" to appearancePrefs.getBoolean("useCustomAccent", false),
            "customAccentArgb" to appearancePrefs.getLong("customAccentArgb", 0xFFC06C9BL),
            "useCustomBackground" to appearancePrefs.getBoolean("useCustomBackground", false),
            "customBackgroundArgb" to appearancePrefs.getLong("customBackgroundArgb", 0xFFFFF4F9L),
            "textColorMode" to (appearancePrefs.getString("textColorMode", "auto") ?: "auto").take(30).ifBlank { "auto" },
            "customTextArgb" to appearancePrefs.getLong("customTextArgb", 0xFF4A3147L),
            "fontFamilyId" to (if (fontId in setOf("sans_serif", "serif", "rounded", "monospace")) fontId else "sans_serif"),
            "boldTextEnabled" to appearancePrefs.getBoolean("boldTextEnabled", false),
            "relaxedReadingEnabled" to appearancePrefs.getBoolean("relaxedReadingEnabled", false),
            "hapticFeedbackEnabled" to appearancePrefs.getBoolean("hapticFeedbackEnabled", true),
            "vnReaderThemeMode" to (if (vnTheme in setOf("light", "beige", "theme", "dark")) vnTheme else "theme"),
            "vnTextAlign" to (if (vnAlign in setOf("justify", "right", "left", "center")) vnAlign else "justify"),
            "vnTextSizeSp" to appearancePrefs.getInt("vnTextSizeSp", 16).coerceIn(12, 28).toLong(),
            "roomName" to (appearancePrefs.getString("roomName", "A cozy place") ?: "A cozy place").trim().take(40).ifBlank { "A cozy place" },
            "ordersChatThemeId" to (if (chatTheme in setOf("android", "ios", "retro", "whatsapp", "cozy")) chatTheme else "android"),
            "ordersChatBgType" to (if (chatBg in setOf("default", "doodle", "color", "image")) chatBg else "doodle"),
            "ordersChatBgColorArgb" to appearancePrefs.getLong("ordersChatBgColorArgb", 0L),
            "ordersChatBgDoodle" to appearancePrefs.getBoolean("ordersChatBgDoodle", true),
            "ordersChatBgImageFileName" to (appearancePrefs.getString("ordersChatBgImageFileName", "") ?: "").take(120),
            "boyCustomColorsJson" to (appearancePrefs.getString("boyCustomColorsArgb", "") ?: "").take(4000),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        userRef.collection("modules").document("appearance").set(payload).await()
    }

    private suspend fun pushCycleToCloud() {
        val payload = mapOf(
            "isModuleEnabled" to cyclePrefs.getBoolean("cycle_module_enabled", false),
            "isMedicalModuleEnabled" to cyclePrefs.getBoolean("medical_module_enabled", false),
            "notificationsEnabled" to cyclePrefs.getBoolean("cycle_notifications_enabled", false),
            "homeDialoguesEnabled" to cyclePrefs.getBoolean("cycle_home_dialogues_enabled", false),
            "cycleLengthDays" to cyclePrefs.getInt("cycle_length_days", 28).coerceIn(18, 45).toLong(),
            "periodDurationDays" to cyclePrefs.getInt("cycle_period_days", 5).coerceIn(1, 12).toLong(),
            "cycleStartsJson" to (cyclePrefs.getString("cycle_starts_json", "[]") ?: "[]").take(50000),
            "checkInsJson" to (cyclePrefs.getString("cycle_checkins_json", "[]") ?: "[]").take(100000),
            "remindersJson" to (cyclePrefs.getString("cycle_reminders_json", "[]") ?: "[]").take(50000),
            "medicalAppointmentsJson" to (cyclePrefs.getString("cycle_appointments_json", "[]") ?: "[]").take(60000),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        userRef.collection("modules").document("cycleTracker").set(payload).await()
    }

    private suspend fun pushCalendarToCloud() {
        val payload = mapOf(
            "googleCalendarLinked" to calendarPrefs.getBoolean("google_calendar_linked", false),
            "googleAccountLabel" to (calendarPrefs.getString("google_account_label", "") ?: "").take(120),
            "customEventsJson" to (calendarPrefs.getString("custom_events_json", "[]") ?: "[]").take(80000),
            "remindersJson" to (calendarPrefs.getString("character_reminders_json", "[]") ?: "[]").take(80000),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        userRef.collection("modules").document("calendar").set(payload).await()
    }

    private suspend fun pushAffinityLimitsToCloud() {
        val obj = JSONObject()
        affinityPrefs.all.forEach { (k, v) ->
            if (v is String) obj.put(k, v)
        }
        val payload = mapOf(
            "limitsJson" to obj.toString().take(16000),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        userRef.collection("modules").document("affinityLimits").set(payload).await()
    }

    private suspend fun pushJournalExtrasToCloud() {
        val raw = journalExtrasPrefs.getString("journal_extras_json", null) ?: return
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return
        val col = userRef.collection("journalExtras")
        val existingIds = col.get().await().documents.map { it.id }.toSet()
        val localIds = mutableSetOf<String>()
        val batch = db.batch()
        val keys = root.keys()
        while (keys.hasNext()) {
            val rawId = keys.next()
            val safeId = sanitizeDocId(rawId)
            val obj = root.optJSONObject(rawId) ?: continue
            localIds += safeId
            val stickerArr = obj.optJSONArray("stickers") ?: JSONArray()
            val stickers = (0 until stickerArr.length()).mapNotNull { i ->
                stickerArr.optString(i, "").takeIf { it.isNotBlank() }
            }.take(10)
            val bgType = obj.optString("customBgType", "theme").ifBlank { "theme" }
            batch.set(
                col.document(safeId),
                mapOf(
                    "subtitle" to obj.optString("subtitle", "").take(120),
                    "stickerIds" to stickers,
                    "imageFileName" to obj.optString("imageFileName", "").take(160),
                    "themeId" to obj.optString("themeId", "default").ifBlank { "default" }.take(40),
                    "customBgType" to (if (bgType in setOf("theme", "color", "image")) bgType else "theme"),
                    "customBgColorArgb" to obj.optLong("customBgColorArgb", 0L),
                    "customBgImageFileName" to obj.optString("customBgImageFileName", "").take(160),
                    "customTextColorArgb" to obj.optLong("customTextColorArgb", 0L),
                    "customTitleColorArgb" to obj.optLong("customTitleColorArgb", 0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        (existingIds - localIds).forEach { staleId ->
            batch.delete(col.document(staleId))
        }
        batch.commit().await()
    }

    private suspend fun pushProfilePostsToCloud() {
        val key = "posts_${userId.ifBlank { "guest" }}"
        val raw = profilePostsPrefs.getString(key, null) ?: return
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return
        val col = userRef.collection("profilePosts")
        val existingIds = col.get().await().documents.map { it.id }.toSet()
        val localIds = mutableSetOf<String>()
        val batch = db.batch()
        for (i in 0 until arr.length().coerceAtMost(200)) {
            val obj = arr.optJSONObject(i) ?: continue
            val rawId = obj.optString("id", "").ifBlank { continue }
            val safeId = sanitizeDocId(rawId)
            localIds += safeId
            val imgName = obj.optString("imageFileName", "").take(160)
            batch.set(
                col.document(safeId),
                mapOf(
                    "body" to obj.optString("body", "").take(320),
                    "tag" to obj.optString("tag", "").take(32),
                    "imageFileName" to imgName,
                    "imageFileNames" to if (imgName.isNotBlank()) listOf(imgName) else emptyList(),
                    "createdAtEpochMs" to obj.optLong("createdAtEpochMs", 0L).coerceAtLeast(0L),
                    "liked" to obj.optBoolean("liked", false),
                    "likesCount" to obj.optInt("likesCount", 0).coerceIn(0, 1_000_000).toLong(),
                    "reposted" to obj.optBoolean("reposted", false),
                    "repostsCount" to obj.optInt("repostsCount", 0).coerceIn(0, 1_000_000).toLong(),
                    "bookmarked" to obj.optBoolean("bookmarked", false),
                    "isPinned" to obj.optBoolean("isPinned", false),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        (existingIds - localIds).forEach { staleId ->
            batch.delete(col.document(staleId))
        }
        batch.commit().await()
    }

    private suspend fun pushMyworldToCloud() {
        pushMyworldMetaToCloud()
        pushMyworldPostsToCloud()
    }

    private suspend fun pushMyworldMetaToCloud() {
        userRef.collection("modules").document("myworldMeta").set(
            mapOf(
                "customAvatarsJson" to (myworldPrefs.getString("boy_custom_avatars_json", "{}") ?: "{}").take(12000),
                "hiddenGalleryJson" to (myworldPrefs.getString("hidden_gallery_images_set", "[]") ?: "[]").take(16000),
                "boyStatusesJson" to (myworldPrefs.getString("boy_relationship_statuses_json", "{}") ?: "{}").take(16000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private suspend fun pushMyworldPostsToCloud() {
        val raw = myworldPrefs.getString("myworld_tweets_json", null) ?: return
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return
        val col = userRef.collection("myworldPosts")
        val existingIds = col.get().await().documents.map { it.id }.toSet()
        val localIds = mutableSetOf<String>()
        val batch = db.batch()
        for (i in 0 until arr.length().coerceAtMost(200)) {
            val obj = arr.optJSONObject(i) ?: continue
            val rawId = obj.optString("id", "").ifBlank { continue }
            val safeId = sanitizeDocId(rawId)
            localIds += safeId
            val authorType = obj.optString("authorType", "ronnie")
            batch.set(
                col.document(safeId),
                mapOf(
                    "authorId" to obj.optString("authorId", "ronnie").ifBlank { "ronnie" }.take(60),
                    "authorType" to (if (authorType in setOf("boy", "npc", "ronnie", "news")) authorType else "ronnie"),
                    "body" to obj.optString("body", "").take(600),
                    "imageFileNames" to jsonStringList(obj.optJSONArray("imageFileNames"), 4),
                    "tag" to obj.optString("tag", "").take(40),
                    "createdAtEpochMs" to obj.optLong("createdAtEpochMs", 0L).coerceAtLeast(0L),
                    "likedByRonnie" to obj.optBoolean("likedByRonnie", false),
                    "likesCount" to obj.optInt("likesCount", 0).coerceIn(0, 1_000_000).toLong(),
                    "bookmarkedByRonnie" to obj.optBoolean("bookmarkedByRonnie", false),
                    "isPinned" to obj.optBoolean("isPinned", false),
                    "replyToTweetId" to obj.optString("replyToTweetId", "").take(128),
                    "replyOptions" to jsonStringList(obj.optJSONArray("replyOptions"), 6),
                    "replyAffinities" to jsonLongList(obj.optJSONArray("replyAffinities"), 6),
                    "hasReplied" to obj.optBoolean("hasReplied", false),
                    "likedByBoyIds" to jsonStringList(obj.optJSONArray("likedByBoyIds"), 30),
                    "isPrivate" to obj.optBoolean("isPrivate", false),
                    "visibleBoyIds" to jsonStringList(obj.optJSONArray("visibleBoyIds"), 30),
                    "scriptedRepliesJson" to obj.optString("scriptedRepliesJson", "[]").take(24000),
                    "repliedAtEpochMs" to obj.optLong("repliedAtEpochMs", 0L).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        (existingIds - localIds).forEach { staleId ->
            batch.delete(col.document(staleId))
        }
        batch.commit().await()
    }

    private suspend fun pushCreatorStoriesToCloud() {
        if (!isCreatorAdmin) return
        val globalCol = db.collection("globalStories")
        val existingIds = globalCol.get().await().documents.map { it.id }.toSet()
        val localIds = mutableSetOf<String>()
        val batch = db.batch()
        if (creatorEpisodesFile.exists()) {
            val arr = runCatching { JSONArray(creatorEpisodesFile.readText()) }.getOrNull()
            if (arr != null) {
                for (i in 0 until arr.length().coerceAtMost(100)) {
                    val o = arr.optJSONObject(i) ?: continue
                    val rawId = o.optString("id", "").ifBlank { continue }
                    val safeId = sanitizeDocId(rawId)
                    localIds += safeId
                    val slot = o.optString("branchSlot", "main")
                    val nodesJson = (o.optJSONArray("nodes") ?: JSONArray()).toString().take(180000)
                    val payload = mapOf(
                        "companionId" to o.optString("companionId", "jasper").take(40).ifBlank { "jasper" },
                        "branchSlot" to (if (slot in setOf("main", "branch_a", "branch_b", "finale")) slot else "main"),
                        "title" to o.optString("title", "Capítulo Extra").take(120).ifBlank { "Capítulo Extra" },
                        "subtitle" to o.optString("subtitle", "").take(200),
                        "isBranchB" to o.optBoolean("isBranchB", false),
                        "unlockSpecialCoins" to o.optInt("unlockSpecialCoins", 0).coerceIn(0, 100_000).toLong(),
                        "requiredAffinityLevel" to o.optInt("requiredAffinityLevel", 1).coerceIn(1, 100).toLong(),
                        "isTrueRouteFinale" to o.optBoolean("isTrueRouteFinale", false),
                        "nodesJson" to nodesJson,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    batch.set(globalCol.document(safeId), payload)
                }
            }
        }
        (existingIds - localIds).forEach { staleId ->
            batch.delete(globalCol.document(staleId))
        }
        batch.commit().await()
        pushCreatorMetaToCloud()
    }

    private suspend fun pushCreatorMetaToCloud() {
        if (!isCreatorAdmin) return
        val hiddenIds = if (creatorHiddenFile.exists()) {
            runCatching {
                val arr = JSONArray(creatorHiddenFile.readText())
                (0 until arr.length()).mapNotNull { i -> arr.optString(i).takeIf { it.isNotBlank() } }.take(200)
            }.getOrDefault(emptyList())
        } else emptyList()
        db.collection("globalContent").document("storiesMeta").set(
            mapOf(
                "hiddenEpisodeIds" to hiddenIds,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private suspend fun pushCommunityConfigToCloud() {
        if (!isCreatorAdmin) return
        val defaults = CommunityConfigState()
        val title = (communityPrefs.getString(CommunityLinksStore.KEY_TITLE, defaults.title) ?: defaults.title)
            .trim().take(80).ifBlank { defaults.title }
        val subtitle = (communityPrefs.getString(CommunityLinksStore.KEY_SUBTITLE, defaults.subtitle) ?: defaults.subtitle)
            .trim().take(260)
        val linksJson = (communityPrefs.getString(CommunityLinksStore.KEY_LINKS_JSON, "[]") ?: "[]")
            .take(16000).ifBlank { "[]" }
        db.collection("globalConfig").document("community").set(
            mapOf(
                "title" to title,
                "subtitle" to subtitle,
                "linksJson" to linksJson,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private suspend fun pushGlobalAdminPostToCloud(tweet: MyworldTweet) {
        if (!isCreatorAdmin) return
        val safeId = sanitizeDocId(tweet.id)
        val authorType = if (tweet.authorType in setOf("boy", "npc", "ronnie", "news")) tweet.authorType else "news"
        db.collection("globalMyworldPosts").document(safeId).set(
            mapOf(
                "authorId" to tweet.authorId.take(60).ifBlank { "ronniepad_news" },
                "authorType" to authorType,
                "body" to tweet.body.take(1000),
                "imageFileNames" to tweet.imageFileNames.take(4),
                "tag" to tweet.tag.take(40),
                "createdAtEpochMs" to tweet.createdAtEpochMs.coerceAtLeast(0L),
                "likesCount" to tweet.likesCount.coerceIn(0, 1_000_000).toLong(),
                "isPinned" to tweet.isPinned,
                "replyToTweetId" to (tweet.replyToTweetId ?: "").take(128),
                "replyOptions" to tweet.replyOptions.take(6),
                "replyAffinities" to tweet.replyAffinities.take(6),
                "scriptedRepliesJson" to com.example.ronniepad.data.local.MyworldScriptedRepliesCodec.encode(tweet.scriptedReplies).take(24000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private suspend fun deleteGlobalAdminPostFromCloud(postId: String) {
        if (!isCreatorAdmin) return
        db.collection("globalMyworldPosts").document(sanitizeDocId(postId)).delete().await()
    }

    // ---- APPLY REMOTE SNAPSHOTS TO LOCAL STORES ----

    private fun applyRemoteAppearance(data: Map<String, Any>) = withRemoteGuard {
        val editor = appearancePrefs.edit()
        (data["settingsAdvancedMode"] as? Boolean)?.let { editor.putBoolean("settingsAdvancedMode", it) }
        (data["backgroundStyleType"] as? String)?.let { editor.putString("backgroundStyleType", it) }
        (data["backgroundGradientType"] as? String)?.let { editor.putString("backgroundGradientType", it) }
        (data["backgroundGradientStartArgb"] as? Number)?.let { editor.putLong("backgroundGradientStartArgb", it.toLong()) }
        (data["backgroundGradientEndArgb"] as? Number)?.let { editor.putLong("backgroundGradientEndArgb", it.toLong()) }
        (data["backgroundImageFileName"] as? String)?.let { editor.putString("backgroundImageFileName", it) }
        (data["buttonStyleType"] as? String)?.let { editor.putString("buttonStyleType", it) }
        (data["buttonGradientType"] as? String)?.let { editor.putString("buttonGradientType", it) }
        (data["useCustomButtonColors"] as? Boolean)?.let { editor.putBoolean("useCustomButtonColors", it) }
        (data["customButtonPrimaryArgb"] as? Number)?.let { editor.putLong("customButtonPrimaryArgb", it.toLong()) }
        (data["customButtonSecondaryArgb"] as? Number)?.let { editor.putLong("customButtonSecondaryArgb", it.toLong()) }
        (data["patternId"] as? String)?.let { editor.putString("patternId", it) }
        (data["patternScale"] as? Number)?.let { editor.putFloat("patternScale", it.toFloat().coerceIn(1.0f, 3.0f)) }
        (data["useCustomAccent"] as? Boolean)?.let { editor.putBoolean("useCustomAccent", it) }
        (data["customAccentArgb"] as? Number)?.let { editor.putLong("customAccentArgb", it.toLong()) }
        (data["useCustomBackground"] as? Boolean)?.let { editor.putBoolean("useCustomBackground", it) }
        (data["customBackgroundArgb"] as? Number)?.let { editor.putLong("customBackgroundArgb", it.toLong()) }
        (data["textColorMode"] as? String)?.let { editor.putString("textColorMode", it) }
        (data["customTextArgb"] as? Number)?.let { editor.putLong("customTextArgb", it.toLong()) }
        (data["fontFamilyId"] as? String)?.let { editor.putString("fontFamilyId", it) }
        (data["boldTextEnabled"] as? Boolean)?.let { editor.putBoolean("boldTextEnabled", it) }
        (data["relaxedReadingEnabled"] as? Boolean)?.let { editor.putBoolean("relaxedReadingEnabled", it) }
        (data["hapticFeedbackEnabled"] as? Boolean)?.let { editor.putBoolean("hapticFeedbackEnabled", it) }
        (data["vnReaderThemeMode"] as? String)?.let { editor.putString("vnReaderThemeMode", it) }
        (data["vnTextAlign"] as? String)?.let { editor.putString("vnTextAlign", it) }
        (data["vnTextSizeSp"] as? Number)?.let { editor.putInt("vnTextSizeSp", it.toInt().coerceIn(13, 24)) }
        (data["roomName"] as? String)?.let { editor.putString("roomName", it.trim().take(24).ifBlank { "A cozy place" }) }
        (data["ordersChatThemeId"] as? String)?.let { editor.putString("ordersChatThemeId", it) }
        (data["ordersChatBgType"] as? String)?.let { editor.putString("ordersChatBgType", it) }
        (data["ordersChatBgColorArgb"] as? Number)?.let { editor.putLong("ordersChatBgColorArgb", it.toLong()) }
        (data["ordersChatBgDoodle"] as? Boolean)?.let { editor.putBoolean("ordersChatBgDoodle", it) }
        (data["ordersChatBgImageFileName"] as? String)?.let { editor.putString("ordersChatBgImageFileName", it) }
        (data["boyCustomColorsJson"] as? String)?.let { editor.putString("boyCustomColorsArgb", it) }
        editor.apply()
        RonniepadCloudSyncSignals.appearanceRevision.value += 1L
    }

    private fun applyRemoteCycle(data: Map<String, Any>) = withRemoteGuard {
        val editor = cyclePrefs.edit()
        (data["isModuleEnabled"] as? Boolean)?.let { editor.putBoolean("cycle_module_enabled", it) }
        (data["isMedicalModuleEnabled"] as? Boolean)?.let { editor.putBoolean("medical_module_enabled", it) }
        (data["notificationsEnabled"] as? Boolean)?.let { editor.putBoolean("cycle_notifications_enabled", it) }
        (data["homeDialoguesEnabled"] as? Boolean)?.let { editor.putBoolean("cycle_home_dialogues_enabled", it) }
        (data["cycleLengthDays"] as? Number)?.let { editor.putInt("cycle_length_days", it.toInt().coerceIn(18, 45)) }
        (data["periodDurationDays"] as? Number)?.let { editor.putInt("cycle_period_days", it.toInt().coerceIn(1, 12)) }
        (data["cycleStartsJson"] as? String)?.let { editor.putString("cycle_starts_json", it) }
        (data["checkInsJson"] as? String)?.let { editor.putString("cycle_checkins_json", it) }
        (data["remindersJson"] as? String)?.let { editor.putString("cycle_reminders_json", it) }
        (data["medicalAppointmentsJson"] as? String)?.let { editor.putString("cycle_appointments_json", it) }
        editor.apply()
        RonniepadCloudSyncSignals.cycleRevision.value += 1L
    }

    private fun applyRemoteCalendar(data: Map<String, Any>) = withRemoteGuard {
        val editor = calendarPrefs.edit()
        (data["googleCalendarLinked"] as? Boolean)?.let { editor.putBoolean("google_calendar_linked", it) }
        (data["googleAccountLabel"] as? String)?.let { editor.putString("google_account_label", it) }
        (data["customEventsJson"] as? String)?.let { editor.putString("custom_events_json", it) }
        (data["remindersJson"] as? String)?.let { editor.putString("character_reminders_json", it) }
        editor.apply()
        RonniepadCloudSyncSignals.calendarRevision.value += 1L
    }

    private fun applyRemoteAffinityLimits(data: Map<String, Any>) = withRemoteGuard {
        val raw = data["limitsJson"] as? String ?: return@withRemoteGuard
        val obj = runCatching { JSONObject(raw) }.getOrNull() ?: return@withRemoteGuard
        val editor = affinityPrefs.edit()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            editor.putString(k, obj.optString(k, ""))
        }
        editor.apply()
    }

    private fun applyRemoteMyworldMeta(data: Map<String, Any>) = withRemoteGuard {
        val editor = myworldPrefs.edit()
        (data["customAvatarsJson"] as? String)?.let { editor.putString("boy_custom_avatars_json", it) }
        (data["hiddenGalleryJson"] as? String)?.let { editor.putString("hidden_gallery_images_set", it) }
        (data["boyStatusesJson"] as? String)?.let { editor.putString("boy_relationship_statuses_json", it) }
        editor.apply()
        RonniepadCloudSyncSignals.myworldRevision.value += 1L
    }

    private fun applyRemoteJournalExtras(docs: List<Pair<String, Map<String, Any>>>) = withRemoteGuard {
        val root = JSONObject()
        docs.forEach { (id, d) ->
            val obj = JSONObject().apply {
                put("subtitle", d["subtitle"] as? String ?: "")
                put("stickers", JSONArray((d["stickerIds"] as? List<*>).orEmpty()))
                put("imageFileName", d["imageFileName"] as? String ?: "")
                put("themeId", d["themeId"] as? String ?: "default")
                put("customBgType", d["customBgType"] as? String ?: "theme")
                put("customBgColorArgb", (d["customBgColorArgb"] as? Number)?.toLong() ?: 0L)
                put("customBgImageFileName", d["customBgImageFileName"] as? String ?: "")
                put("customTextColorArgb", (d["customTextColorArgb"] as? Number)?.toLong() ?: 0L)
                put("customTitleColorArgb", (d["customTitleColorArgb"] as? Number)?.toLong() ?: 0L)
            }
            root.put(id, obj)
        }
        journalExtrasPrefs.edit().putString("journal_extras_json", root.toString()).apply()
        RonniepadCloudSyncSignals.journalExtrasRevision.value += 1L
    }

    private fun applyRemoteProfilePosts(docs: List<Pair<String, Map<String, Any>>>) = withRemoteGuard {
        val key = "posts_${userId.ifBlank { "guest" }}"
        val arr = JSONArray()
        docs.forEach { (id, d) ->
            arr.put(
                JSONObject().apply {
                    put("id", id)
                    put("body", d["body"] as? String ?: "")
                    put("tag", d["tag"] as? String ?: "")
                    put("imageFileName", d["imageFileName"] as? String ?: "")
                    put("createdAtEpochMs", (d["createdAtEpochMs"] as? Number)?.toLong() ?: 0L)
                    put("liked", d["liked"] as? Boolean ?: false)
                    put("likesCount", (d["likesCount"] as? Number)?.toInt() ?: 0)
                    put("reposted", d["reposted"] as? Boolean ?: false)
                    put("repostsCount", (d["repostsCount"] as? Number)?.toInt() ?: 0)
                    put("bookmarked", d["bookmarked"] as? Boolean ?: false)
                    put("isPinned", d["isPinned"] as? Boolean ?: false)
                }
            )
        }
        profilePostsPrefs.edit().putString(key, arr.toString()).apply()
        RonniepadCloudSyncSignals.profilePostsRevision.value += 1L
    }

    private fun applyRemoteMyworldPosts(docs: List<Pair<String, Map<String, Any>>>) = withRemoteGuard {
        val arr = JSONArray()
        docs.forEach { (id, d) ->
            arr.put(
                JSONObject().apply {
                    put("id", id)
                    put("authorId", d["authorId"] as? String ?: "ronnie")
                    put("authorType", d["authorType"] as? String ?: "ronnie")
                    put("body", d["body"] as? String ?: "")
                    put("imageFileNames", JSONArray((d["imageFileNames"] as? List<*>).orEmpty()))
                    put("tag", d["tag"] as? String ?: "")
                    put("createdAtEpochMs", (d["createdAtEpochMs"] as? Number)?.toLong() ?: 0L)
                    put("likedByRonnie", d["likedByRonnie"] as? Boolean ?: false)
                    put("likesCount", (d["likesCount"] as? Number)?.toInt() ?: 0)
                    put("bookmarkedByRonnie", d["bookmarkedByRonnie"] as? Boolean ?: false)
                    put("isPinned", d["isPinned"] as? Boolean ?: false)
                    put("replyToTweetId", d["replyToTweetId"] as? String ?: "")
                    put("replyOptions", JSONArray((d["replyOptions"] as? List<*>).orEmpty()))
                    put("replyAffinities", JSONArray((d["replyAffinities"] as? List<*>).orEmpty()))
                    put("hasReplied", d["hasReplied"] as? Boolean ?: false)
                    put("likedByBoyIds", JSONArray((d["likedByBoyIds"] as? List<*>).orEmpty()))
                    put("isPrivate", d["isPrivate"] as? Boolean ?: false)
                    put("visibleBoyIds", JSONArray((d["visibleBoyIds"] as? List<*>).orEmpty()))
                    put("scriptedRepliesJson", d["scriptedRepliesJson"] as? String ?: "[]")
                    put("repliedAtEpochMs", (d["repliedAtEpochMs"] as? Number)?.toLong() ?: 0L)
                }
            )
        }
        myworldPrefs.edit().putString("myworld_tweets_json", arr.toString()).apply()
        RonniepadCloudSyncSignals.myworldRevision.value += 1L
    }

    private fun applyRemoteCreatorStories(docs: List<Pair<String, Map<String, Any>>>) = withRemoteGuard {
        val arr = JSONArray()
        docs.forEach { (id, d) ->
            val nodesRaw = d["nodesJson"] as? String ?: "[]"
            val nodesArr = runCatching { JSONArray(nodesRaw) }.getOrDefault(JSONArray())
            arr.put(
                JSONObject().apply {
                    put("companionId", d["companionId"] as? String ?: "jasper")
                    put("branchSlot", d["branchSlot"] as? String ?: "main")
                    put("id", id)
                    put("title", d["title"] as? String ?: "Capítulo Extra")
                    put("subtitle", d["subtitle"] as? String ?: "")
                    put("isBranchB", d["isBranchB"] as? Boolean ?: false)
                    put("unlockSpecialCoins", (d["unlockSpecialCoins"] as? Number)?.toInt() ?: 0)
                    put("requiredAffinityLevel", (d["requiredAffinityLevel"] as? Number)?.toInt() ?: 1)
                    put("isTrueRouteFinale", d["isTrueRouteFinale"] as? Boolean ?: false)
                    put("nodes", nodesArr)
                }
            )
        }
        runCatching { creatorEpisodesFile.writeText(arr.toString()) }
        RonniepadCloudSyncSignals.creatorStoriesRevision.value += 1L
    }

    private fun applyRemoteCreatorMeta(data: Map<String, Any>) = withRemoteGuard {
        val list = (data["hiddenEpisodeIds"] as? List<*>).orEmpty().mapNotNull { it as? String }
        val arr = JSONArray().apply { list.forEach { put(it) } }
        runCatching { creatorHiddenFile.writeText(arr.toString()) }
        RonniepadCloudSyncSignals.creatorStoriesRevision.value += 1L
    }

    private fun applyRemoteGlobalMyworldPosts(docs: List<Pair<String, Map<String, Any>>>) {
        val parsed = docs.map { (id, d) ->
            MyworldTweet(
                id = id,
                authorId = (d["authorId"] as? String ?: "ronniepad_news").ifBlank { "ronniepad_news" },
                authorType = (d["authorType"] as? String ?: "news").ifBlank { "news" },
                body = d["body"] as? String ?: "",
                imageFileNames = (d["imageFileNames"] as? List<*>).orEmpty().mapNotNull { it as? String },
                tag = d["tag"] as? String ?: "",
                createdAtEpochMs = (d["createdAtEpochMs"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                likesCount = (d["likesCount"] as? Number)?.toInt() ?: 25,
                isPinned = d["isPinned"] as? Boolean ?: false,
                replyToTweetId = (d["replyToTweetId"] as? String)?.ifBlank { null },
                replyOptions = (d["replyOptions"] as? List<*>).orEmpty().mapNotNull { it as? String },
                replyAffinities = (d["replyAffinities"] as? List<*>).orEmpty().mapNotNull { (it as? Number)?.toLong() },
                scriptedReplies = com.example.ronniepad.data.local.MyworldScriptedRepliesCodec.decode(d["scriptedRepliesJson"] as? String)
            )
        }
        RonniepadCloudSyncSignals.globalMyworldPosts.value = parsed
    }

    private fun applyRemoteCommunityConfig(data: Map<String, Any>) = withRemoteGuard {
        val editor = communityPrefs.edit()
        (data["title"] as? String)?.let { editor.putString(CommunityLinksStore.KEY_TITLE, it) }
        (data["subtitle"] as? String)?.let { editor.putString(CommunityLinksStore.KEY_SUBTITLE, it) }
        (data["linksJson"] as? String)?.let { editor.putString(CommunityLinksStore.KEY_LINKS_JSON, it) }
        editor.apply()
        RonniepadCloudSyncSignals.communityRevision.value += 1L
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "doc_item" }

    private fun jsonStringList(arr: JSONArray?, max: Int): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length().coerceAtMost(max)).mapNotNull { i ->
            arr.optString(i, "").takeIf { it.isNotBlank() }
        }
    }

    private fun jsonLongList(arr: JSONArray?, max: Int): List<Long> {
        if (arr == null) return emptyList()
        return (0 until arr.length().coerceAtMost(max)).map { i ->
            arr.optLong(i, 15L)
        }
    }

    companion object {
        private const val TAG = "RonniepadCloudSync"
    }
}
