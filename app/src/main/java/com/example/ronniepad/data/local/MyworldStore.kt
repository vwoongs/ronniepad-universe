package com.example.ronniepad.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ScriptedReplyRule(
    val id: String = "sr_${UUID.randomUUID().toString().take(8)}",
    val authorId: String,
    val authorType: String = "boy", // "boy" | "npc" | "news"
    val body: String,
    val triggerType: String = "on_any_reply", // "on_option" | "on_any_reply" | "after_delay"
    val triggerOptionIndex: Int = -1, // 0, 1, 2 when triggerType == "on_option"
    val delayMinutes: Long = 0L, // minutes when triggerType == "after_delay"
    val delayFrom: String = "post", // "post" | "reply"
    val triggered: Boolean = false
)

object MyworldScriptedRepliesCodec {
    fun encode(rules: List<ScriptedReplyRule>): String {
        val arr = JSONArray()
        rules.take(12).forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("authorId", r.authorId)
                    put("authorType", r.authorType)
                    put("body", r.body.take(400))
                    put("triggerType", r.triggerType)
                    put("triggerOptionIndex", r.triggerOptionIndex)
                    put("delayMinutes", r.delayMinutes.coerceIn(0L, 10080L))
                    put("delayFrom", if (r.delayFrom == "reply") "reply" else "post")
                    put("triggered", r.triggered)
                }
            )
        }
        return arr.toString()
    }

    fun decode(raw: String?): List<ScriptedReplyRule> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val body = obj.optString("body", "").trim()
                    if (body.isBlank()) continue
                    val triggerType = obj.optString("triggerType", "on_any_reply").let {
                        if (it in setOf("on_option", "on_any_reply", "after_delay")) it else "on_any_reply"
                    }
                    add(
                        ScriptedReplyRule(
                            id = obj.optString("id", "").ifBlank { "sr_${i}_${body.hashCode()}" },
                            authorId = obj.optString("authorId", "ronniepad_news").ifBlank { "ronniepad_news" },
                            authorType = obj.optString("authorType", "boy").let {
                                if (it in setOf("boy", "npc", "news")) it else "boy"
                            },
                            body = body,
                            triggerType = triggerType,
                            triggerOptionIndex = obj.optInt("triggerOptionIndex", -1),
                            delayMinutes = obj.optLong("delayMinutes", 0L).coerceIn(0L, 10080L),
                            delayFrom = if (obj.optString("delayFrom", "post") == "reply") "reply" else "post",
                            triggered = obj.optBoolean("triggered", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

data class MyworldTweet(
    val id: String,
    val authorId: String, // "jasper", "mika", "ronnie", "ronniepad_news", etc.
    val authorType: String, // "boy", "npc", "ronnie", "news"
    val body: String,
    val imageFileNames: List<String> = emptyList(), // 0, 1, 2, or 4 images
    val tag: String = "",
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val likedByRonnie: Boolean = false,
    val likesCount: Int = 12,
    val bookmarkedByRonnie: Boolean = false,
    val isPinned: Boolean = false,
    val replyToTweetId: String? = null,
    val replyOptions: List<String> = emptyList(),
    val replyAffinities: List<Long> = emptyList(), // Affinity gained per option
    val hasReplied: Boolean = false,
    val likedByBoyIds: List<String> = emptyList(), // Boys who automatically liked Ronnie's post
    val isPrivate: Boolean = false,
    val visibleBoyIds: List<String> = emptyList(),
    val scriptedReplies: List<ScriptedReplyRule> = emptyList(),
    val repliedAtEpochMs: Long = 0L
)

object MyworldSeedTweets {
    val seedTweets = listOf(
        MyworldTweet(
            id = "tweet_news_welcome",
            authorId = "ronniepad_news",
            authorType = "news",
            body = "¡Bienvenidos a Myworld! La nueva red social de Cozy Room donde los chicos, los vecinos del barrio y tú comparten su día a día. ¡Explora, da like y guarda tus favoritos! ♡",
            tag = "CozyNews",
            createdAtEpochMs = System.currentTimeMillis() - 86400000L,
            likesCount = 142,
            isPinned = true
        ),
        MyworldTweet(
            id = "tweet_jasper_1",
            authorId = "jasper",
            authorType = "boy",
            body = "Acabo de optimizar el motor gráfico del tablero merge. Si la interfaz va más fluida ahora, no me den las gracias, solo soy un genio del código. 🟣",
            tag = "Gaming",
            createdAtEpochMs = System.currentTimeMillis() - 43200000L,
            likesCount = 88,
            replyOptions = listOf(
                "¡Eres increíble, Jasper! Gracias por cuidarlo ♡",
                "Seguro fue pura suerte de programador tsundere 🤭",
                "Ven a descansar un poco de la pantalla, por favor."
            ),
            replyAffinities = listOf(20L, 10L, 15L),
            scriptedReplies = listOf(
                ScriptedReplyRule(
                    id = "sr_jasper_dante_tsundere",
                    authorId = "dante",
                    authorType = "boy",
                    body = "Por fin alguien le dice sus verdades al genio de los bugs 😂👑",
                    triggerType = "on_option",
                    triggerOptionIndex = 1
                ),
                ScriptedReplyRule(
                    id = "sr_jasper_johannes_break",
                    authorId = "johannes",
                    authorType = "boy",
                    body = "@jasper dejé galletas recién horneadas en la mesa por si quieres descansar un rato ♡",
                    triggerType = "after_delay",
                    delayMinutes = 2L,
                    delayFrom = "post"
                )
            )
        ),
        MyworldTweet(
            id = "tweet_johannes_1",
            authorId = "johannes",
            authorType = "boy",
            body = "Preparé galletas de vainilla con forma de patita de gato. Guardé la mejor para cuando Ronnie visite la habitación. 🎀✨",
            tag = "Mood ♡",
            createdAtEpochMs = System.currentTimeMillis() - 36000000L,
            likesCount = 95,
            replyOptions = listOf(
                "¡Voy corriendo por mi galleta, Johannes! 🍪",
                "Eres demasiado tierno, te adoro ♡",
                "Me encantan los dulces que horneas."
            ),
            replyAffinities = listOf(25L, 20L, 15L),
            scriptedReplies = listOf(
                ScriptedReplyRule(
                    id = "sr_johannes_mika_recipe",
                    authorId = "mika",
                    authorType = "npc",
                    body = "@johannes ¡Esas patitas de gato se ven adorables! Luego me pasas la receta para la repostería 🍰♡",
                    triggerType = "on_any_reply"
                )
            )
        ),
        MyworldTweet(
            id = "tweet_june_1",
            authorId = "june",
            authorType = "boy",
            body = "El jardín del patio trasero floreció antes de tiempo. Té verde tibio y lectura silenciosa... el equilibrio perfecto.",
            tag = "Estudio",
            createdAtEpochMs = System.currentTimeMillis() - 28800000L,
            likesCount = 76,
            replyOptions = listOf(
                "Suena a un plan sumamente pacífico y hermoso 🍵",
                "Guárdame un lugar al lado para leer juntos.",
                "Me pasas la recomendación de lectura de hoy."
            ),
            replyAffinities = listOf(20L, 25L, 15L)
        ),
        MyworldTweet(
            id = "tweet_jiwan_1",
            authorId = "jiwan",
            authorType = "boy",
            body = "Estaba dibujando las estrellas en mi libreta plateada... pero ninguna brillaba tanto como la habitación hoy. 🌙",
            tag = "Diario",
            createdAtEpochMs = System.currentTimeMillis() - 21600000L,
            likesCount = 82,
            replyOptions = listOf(
                "Jiwan, eres tan poeta cuando te lo propones... ♡",
                "Enséñame tu dibujo cuando nos veamos en la noche.",
                "Me dejas sin palabras con tus detalles 🌙"
            ),
            replyAffinities = listOf(25L, 20L, 15L)
        ),
        MyworldTweet(
            id = "tweet_dante_1",
            authorId = "dante",
            authorType = "boy",
            body = "No intenten competir por el primer puesto en la tienda de monedas hoy. Ese lugar ya tiene dueña indiscutible. 👑",
            tag = "Coquette",
            createdAtEpochMs = System.currentTimeMillis() - 14400000L,
            likesCount = 104,
            replyOptions = listOf(
                "¿Tan seguro estás de que nadie te ganará, Dante? 😏",
                "Tu orgullo es incorregible, pero se te perdona.",
                "Gracias por el cumplido, majestad 👑"
            ),
            replyAffinities = listOf(20L, 15L, 25L)
        ),
        MyworldTweet(
            id = "tweet_jt_1",
            authorId = "jt",
            authorType = "boy",
            body = "Nuevo capítulo de la novela en camino. Y sí, el personaje principal está inspirado en cierta persona desordenada que toma mucho café. ✒️",
            tag = "Música",
            createdAtEpochMs = System.currentTimeMillis() - 7200000L,
            likesCount = 91,
            replyOptions = listOf(
                "¡Oye! Yo no soy tan desordenada... o bueno, un poco sí ☕",
                "Muero por leer el capítulo entero hoy mismo ♡",
                "Escribe mi nombre en la dedicatoria principal ✒️"
            ),
            replyAffinities = listOf(20L, 25L, 15L)
        ),
        MyworldTweet(
            id = "tweet_mika_npc",
            authorId = "mika",
            authorType = "npc",
            body = "¡Hola vecinos de Cozy Room! Hoy tenemos tarta de fresa doble en la repostería con 20% de descuento para quienes muestren su pase de afinidad. ¡Las esperamos! 🍰",
            tag = "CozyNews",
            createdAtEpochMs = System.currentTimeMillis() - 3600000L,
            likesCount = 64
        )
    )
}

class MyworldStore(
    context: Context,
    userId: String
) {
    private val prefs = context.getSharedPreferences("ronniepad_myworld_${userId.ifBlank { "guest" }}", Context.MODE_PRIVATE)
    private val tweetsKey = "myworld_tweets_json"
    private val customAvatarsKey = "boy_custom_avatars_json"
    private val customBannersKey = "boy_custom_banners_json"
    private val hiddenGalleryKey = "hidden_gallery_images_set"
    private val boyRelationshipStatusesKey = "boy_relationship_statuses_json"
    private val ackNotificationsKey = "ack_notifications_set"

    private val _tweets = MutableStateFlow(readTweets())
    val tweets: StateFlow<List<MyworldTweet>> = _tweets.asStateFlow()

    private val _customAvatars = MutableStateFlow(readCustomAvatars())
    val customAvatars: StateFlow<Map<String, String>> = _customAvatars.asStateFlow()

    private val _customBanners = MutableStateFlow(readCustomBanners())
    val customBanners: StateFlow<Map<String, String>> = _customBanners.asStateFlow()

    private val _hiddenGalleryImages = MutableStateFlow(readHiddenGalleryImages())
    val hiddenGalleryImages: StateFlow<Set<String>> = _hiddenGalleryImages.asStateFlow()

    private val _boyRelationshipStatuses = MutableStateFlow(readBoyRelationshipStatuses())
    val boyRelationshipStatuses: StateFlow<Map<String, String>> = _boyRelationshipStatuses.asStateFlow()

    private val _acknowledgedNotifications = MutableStateFlow(readAcknowledgedNotifications())
    val acknowledgedNotifications: StateFlow<Set<String>> = _acknowledgedNotifications.asStateFlow()

    fun reloadFromDisk() {
        _tweets.value = readTweets()
        _customAvatars.value = readCustomAvatars()
        _customBanners.value = readCustomBanners()
        _hiddenGalleryImages.value = readHiddenGalleryImages()
        _boyRelationshipStatuses.value = readBoyRelationshipStatuses()
        _acknowledgedNotifications.value = readAcknowledgedNotifications()
    }

    private fun readTweets(): List<MyworldTweet> {
        val raw = prefs.getString(tweetsKey, null)
        if (raw.isNullOrBlank()) {
            return MyworldSeedTweets.seedTweets
        }
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").ifBlank { continue }
                    val imagesArr = obj.optJSONArray("imageFileNames") ?: JSONArray()
                    val images = buildList {
                        for (j in 0 until imagesArr.length()) {
                            val img = imagesArr.optString(j, "")
                            if (img.isNotBlank()) add(img)
                        }
                    }
                    val likesArr = obj.optJSONArray("likedByBoyIds") ?: JSONArray()
                    val likedBoys = buildList {
                        for (j in 0 until likesArr.length()) {
                            val b = likesArr.optString(j, "")
                            if (b.isNotBlank()) add(b)
                        }
                    }
                    val visibleArr = obj.optJSONArray("visibleBoyIds") ?: JSONArray()
                    val visibleBoys = buildList {
                        for (j in 0 until visibleArr.length()) {
                            val b = visibleArr.optString(j, "")
                            if (b.isNotBlank()) add(b)
                        }
                    }
                    val affinitiesArr = obj.optJSONArray("replyAffinities") ?: JSONArray()
                    val affinities = buildList {
                        for (j in 0 until affinitiesArr.length()) {
                            add(affinitiesArr.optLong(j, 15L))
                        }
                    }
                    add(
                        MyworldTweet(
                            id = id,
                            authorId = obj.optString("authorId", "ronnie"),
                            authorType = obj.optString("authorType", "ronnie"),
                            body = obj.optString("body", ""),
                            imageFileNames = images,
                            tag = obj.optString("tag", ""),
                            createdAtEpochMs = obj.optLong("createdAtEpochMs", System.currentTimeMillis()),
                            likedByRonnie = obj.optBoolean("likedByRonnie", false),
                            likesCount = obj.optInt("likesCount", 10),
                            bookmarkedByRonnie = obj.optBoolean("bookmarkedByRonnie", false),
                            isPinned = obj.optBoolean("isPinned", false),
                            replyToTweetId = obj.optString("replyToTweetId", "").ifBlank { null },
                            replyOptions = buildList {
                                val ro = obj.optJSONArray("replyOptions") ?: JSONArray()
                                for (j in 0 until ro.length()) {
                                    val r = ro.optString(j, "")
                                    if (r.isNotBlank()) add(r)
                                }
                            },
                            replyAffinities = affinities,
                            hasReplied = obj.optBoolean("hasReplied", false),
                            likedByBoyIds = likedBoys,
                            isPrivate = obj.optBoolean("isPrivate", false),
                            visibleBoyIds = visibleBoys,
                            scriptedReplies = MyworldScriptedRepliesCodec.decode(obj.optString("scriptedRepliesJson", "")),
                            repliedAtEpochMs = obj.optLong("repliedAtEpochMs", 0L)
                        )
                    )
                }
            }.sortedWith(
                compareByDescending<MyworldTweet> { it.isPinned }
                    .thenByDescending { it.createdAtEpochMs }
            )
        } catch (_: Exception) {
            MyworldSeedTweets.seedTweets
        }
    }

    private fun readCustomAvatars(): Map<String, String> {
        val raw = prefs.getString(customAvatarsKey, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val compId = keys.next()
                val valStr = obj.optString(compId, "")
                if (valStr.isNotBlank()) result[compId] = valStr
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun readCustomBanners(): Map<String, String> {
        val raw = prefs.getString(customBannersKey, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val compId = keys.next()
                val valStr = obj.optString(compId, "")
                if (valStr.isNotBlank()) result[compId] = valStr
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun readHiddenGalleryImages(): Set<String> {
        val raw = prefs.getString(hiddenGalleryKey, null) ?: return emptySet()
        return try {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val img = arr.optString(i, "")
                    if (img.isNotBlank()) add(img)
                }
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    private fun readBoyRelationshipStatuses(): Map<String, String> {
        val raw = prefs.getString(boyRelationshipStatusesKey, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val compId = keys.next()
                val valStr = obj.optString(compId, "").trim()
                if (valStr.isNotBlank()) result[compId] = valStr
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun setBoyRelationshipStatus(companionId: String, statusText: String) {
        if (companionId.isBlank()) return
        val next = _boyRelationshipStatuses.value.toMutableMap()
        val clean = statusText.trim().take(120)
        if (clean.isBlank()) {
            next.remove(companionId)
        } else {
            next[companionId] = clean
        }
        _boyRelationshipStatuses.value = next
        val obj = JSONObject()
        next.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString(boyRelationshipStatusesKey, obj.toString()).apply()
    }

    fun setBoyCustomAvatar(companionId: String, avatarValue: String) {
        val next = _customAvatars.value.toMutableMap()
        if (avatarValue.isBlank()) {
            next.remove(companionId)
        } else {
            next[companionId] = avatarValue
        }
        _customAvatars.value = next
        val obj = JSONObject()
        next.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString(customAvatarsKey, obj.toString()).apply()
    }

    fun setBoyCustomBanner(companionId: String, bannerValue: String) {
        if (companionId.isBlank()) return
        val next = _customBanners.value.toMutableMap()
        if (bannerValue.isBlank()) {
            next.remove(companionId)
        } else {
            next[companionId] = bannerValue
        }
        _customBanners.value = next
        val obj = JSONObject()
        next.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString(customBannersKey, obj.toString()).apply()
    }

    fun toggleGalleryImageHidden(imageFileName: String) {
        val current = _hiddenGalleryImages.value.toMutableSet()
        if (current.contains(imageFileName)) {
            current.remove(imageFileName)
        } else {
            current.add(imageFileName)
        }
        persistHiddenGallery(current)
    }

    fun setAllGalleryImagesHidden(allIds: List<String>, hideAll: Boolean) {
        val current = _hiddenGalleryImages.value.toMutableSet()
        if (hideAll) {
            current.addAll(allIds)
        } else {
            current.removeAll(allIds.toSet())
        }
        persistHiddenGallery(current)
    }

    private fun readAcknowledgedNotifications(): Set<String> {
        val raw = prefs.getString(ackNotificationsKey, null) ?: return emptySet()
        return try {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val key = arr.optString(i, "")
                    if (key.isNotBlank()) add(key)
                }
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun toggleNotificationAcknowledged(notificationKey: String): Boolean {
        if (notificationKey.isBlank()) return false
        val next = _acknowledgedNotifications.value.toMutableSet()
        val nowChecked = if (next.contains(notificationKey)) {
            next.remove(notificationKey)
            false
        } else {
            next.add(notificationKey)
            true
        }
        _acknowledgedNotifications.value = next
        val arr = JSONArray()
        next.take(250).forEach { arr.put(it) }
        prefs.edit().putString(ackNotificationsKey, arr.toString()).apply()
        return nowChecked
    }

    private fun persistHiddenGallery(next: Set<String>) {
        _hiddenGalleryImages.value = next
        val arr = JSONArray()
        next.forEach { arr.put(it) }
        prefs.edit().putString(hiddenGalleryKey, arr.toString()).apply()
    }

    fun publishRonniePost(
        body: String,
        tag: String,
        images: List<String>,
        eligibleBoyIds: List<String>,
        playerLevel: Long = 1L,
        isPrivate: Boolean = false,
        visibleBoyIds: List<String> = emptyList()
    ) {
        val cleanBody = body.trim().take(1000)
        val cleanTag = tag.trim().removePrefix("#").take(30)
        if (cleanBody.isBlank() && images.isEmpty()) return

        val filteredEligible = if (visibleBoyIds.isEmpty()) eligibleBoyIds else eligibleBoyIds.filter { visibleBoyIds.contains(it) }
        val autoLikes = if (isPrivate) emptyList() else filteredEligible.distinct()

        val ronniePostsCount = _tweets.value.count { it.authorId == "ronnie" && it.replyToTweetId == null }
        val baseMin = 3 + ((playerLevel.toInt() - 1) * 2).coerceAtLeast(0)
        val postBonusMax = (ronniePostsCount / 2).coerceIn(0, 15)
        val randomInitial = if (isPrivate) 0 else (baseMin..(baseMin + 3 + postBonusMax)).random()
        val finalLikes = if (isPrivate) 0 else (randomInitial + autoLikes.size)

        val created = MyworldTweet(
            id = "tweet_ronnie_${UUID.randomUUID().toString().take(10)}",
            authorId = "ronnie",
            authorType = "ronnie",
            body = cleanBody,
            imageFileNames = images.take(4),
            tag = cleanTag,
            createdAtEpochMs = System.currentTimeMillis(),
            likedByRonnie = !isPrivate,
            likesCount = finalLikes,
            likedByBoyIds = autoLikes,
            isPrivate = isPrivate,
            visibleBoyIds = visibleBoyIds
        )
        persist(listOf(created) + _tweets.value)
    }

    fun updateRonniePost(
        tweetId: String,
        body: String,
        tag: String,
        images: List<String>
    ) {
        val cleanBody = body.trim().take(1000)
        val cleanTag = tag.trim().removePrefix("#").take(30)
        if (cleanBody.isBlank() && images.isEmpty()) return
        val next = _tweets.value.map { t ->
            if (t.id == tweetId && t.authorId == "ronnie" && t.replyToTweetId == null) {
                t.copy(
                    body = cleanBody,
                    tag = cleanTag,
                    imageFileNames = images.take(4)
                )
            } else t
        }
        persist(next)
    }

    fun adminPublishPost(
        authorId: String,
        authorType: String,
        body: String,
        tag: String,
        images: List<String>,
        replyOptions: List<String> = emptyList(),
        replyAffinities: List<Long> = emptyList(),
        scriptedReplies: List<ScriptedReplyRule> = emptyList()
    ): MyworldTweet? {
        val cleanBody = body.trim().take(1000)
        val cleanTag = tag.trim().removePrefix("#").take(30)
        if (cleanBody.isBlank() && images.isEmpty()) return null

        val created = MyworldTweet(
            id = "tweet_admin_${UUID.randomUUID().toString().take(10)}",
            authorId = authorId,
            authorType = authorType,
            body = cleanBody,
            imageFileNames = images.take(4),
            tag = cleanTag,
            createdAtEpochMs = System.currentTimeMillis(),
            likesCount = 25,
            replyOptions = replyOptions,
            replyAffinities = replyAffinities,
            scriptedReplies = scriptedReplies
        )
        persist(listOf(created) + _tweets.value)
        com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.notifyGlobalAdminPostCreated(created)
        return created
    }

    /**
     * Merges official global Admin posts into the local feed while preserving
     * each player's personal likes, bookmarks, pin state, replies, and triggered scripted rules.
     */
    fun mergeGlobalAdminPosts(globalPosts: List<MyworldTweet>) {
        if (globalPosts.isEmpty()) return
        val existingById = _tweets.value.associateBy { it.id }
        val toAdd = mutableListOf<MyworldTweet>()
        val updatedMap = existingById.toMutableMap()
        globalPosts.forEach { gp ->
            val local = existingById[gp.id]
            if (local == null) {
                toAdd += gp
            } else {
                val triggeredRuleIds = local.scriptedReplies.filter { it.triggered }.map { it.id }.toSet()
                val mergedRules = if (gp.scriptedReplies.isNotEmpty()) {
                    gp.scriptedReplies.map { rule ->
                        if (rule.id in triggeredRuleIds) rule.copy(triggered = true) else rule
                    }
                } else {
                    local.scriptedReplies
                }
                updatedMap[gp.id] = local.copy(
                    authorId = gp.authorId,
                    authorType = gp.authorType,
                    body = gp.body,
                    imageFileNames = gp.imageFileNames,
                    tag = gp.tag,
                    replyOptions = gp.replyOptions,
                    replyAffinities = gp.replyAffinities,
                    scriptedReplies = mergedRules
                )
            }
        }
        val merged = (toAdd + _tweets.value.map { updatedMap[it.id] ?: it })
        if (toAdd.isNotEmpty() || merged != _tweets.value) {
            persist(merged)
        }
    }

    fun replyToBoyTweet(
        tweetId: String,
        replyText: String,
        companionName: String,
        chosenOptionIndex: Int = -1
    ): List<String> {
        val original = _tweets.value.firstOrNull { it.id == tweetId } ?: return emptyList()
        if (original.hasReplied) return emptyList()

        val currentTime = System.currentTimeMillis()
        val ronnieReplyId = "reply_ronnie_${UUID.randomUUID().toString().take(8)}"
        val boyReplyId = "reply_boy_${UUID.randomUUID().toString().take(8)}"

        val ronnieReplyTweet = MyworldTweet(
            id = ronnieReplyId,
            authorId = "ronnie",
            authorType = "ronnie",
            body = "@${original.authorId} $replyText",
            createdAtEpochMs = currentTime - 2000L,
            replyToTweetId = original.id
        )

        val boyFollowUpText = when (original.authorId) {
            "jasper" -> "He leído tu respuesta... No está mal. Supongo que seguiré programando con más ánimo. 🟣"
            "johannes" -> "¡Me hace muy feliz leer eso, Ronnie! Guardo cada palabra tuya en mi corazón ♡"
            "june" -> "Tus palabras siempre logran calmar cualquier ruido a mi alrededor. Gracias. 🍵"
            "jiwan" -> "Me sonrojé un poquito al leerte... Gracias por estar siempre ahí. 🌙"
            "dante" -> "Hmph. Sabía que ibas a responder eso. Tienes buenos gustos, princesa. 👑"
            else -> "¡Gracias por responder! Siempre alejas cualquier aburrimiento. ✒️"
        }

        val boyReplyTweet = MyworldTweet(
            id = boyReplyId,
            authorId = original.authorId,
            authorType = "boy",
            body = "{{@player}} $boyFollowUpText",
            createdAtEpochMs = currentTime - 1000L,
            replyToTweetId = ronnieReplyId,
            likesCount = 18,
            likedByRonnie = true
        )

        val spawnedScripted = mutableListOf<MyworldTweet>()
        val triggeredAuthors = mutableListOf<String>()
        val updatedRules = original.scriptedReplies.mapIndexed { idx, rule ->
            val shouldFire = !rule.triggered && when (rule.triggerType) {
                "on_any_reply" -> true
                "on_option" -> chosenOptionIndex >= 0 && rule.triggerOptionIndex == chosenOptionIndex
                else -> false
            }
            if (shouldFire) {
                spawnedScripted += MyworldTweet(
                    id = "reply_scr_${original.id.take(12)}_${rule.id.take(12)}",
                    authorId = rule.authorId,
                    authorType = rule.authorType,
                    body = rule.body,
                    createdAtEpochMs = currentTime + (idx * 50L),
                    replyToTweetId = original.id,
                    likesCount = (8..24).random()
                )
                triggeredAuthors += rule.authorId
                rule.copy(triggered = true)
            } else {
                rule
            }
        }

        val updatedOriginal = original.copy(
            hasReplied = true,
            repliedAtEpochMs = currentTime,
            scriptedReplies = updatedRules
        )
        val nextList = _tweets.value.map { if (it.id == tweetId) updatedOriginal else it }
        persist(spawnedScripted + listOf(boyReplyTweet, ronnieReplyTweet) + nextList)
        return triggeredAuthors.distinct()
    }

    /**
     * Checks all posts for scripted "after_delay" character/NPC replies whose timer has elapsed,
     * publishing each as an individual tweet linked in the parent post's thread.
     */
    fun evaluateTimeTriggeredReplies(nowEpochMs: Long = System.currentTimeMillis()): Int {
        val currentList = _tweets.value
        val existingIds = currentList.map { it.id }.toSet()
        val spawned = mutableListOf<MyworldTweet>()
        var changed = false

        val updatedList = currentList.map { tweet ->
            if (tweet.scriptedReplies.none { !it.triggered && it.triggerType == "after_delay" }) {
                return@map tweet
            }
            var tweetChanged = false
            val newRules = tweet.scriptedReplies.mapIndexed { idx, rule ->
                if (rule.triggered || rule.triggerType != "after_delay") return@mapIndexed rule
                val baseTime = when (rule.delayFrom) {
                    "reply" -> if (tweet.hasReplied && tweet.repliedAtEpochMs > 0L) tweet.repliedAtEpochMs else return@mapIndexed rule
                    else -> tweet.createdAtEpochMs
                }
                val dueAt = baseTime + (rule.delayMinutes.coerceAtLeast(0L) * 60_000L)
                if (nowEpochMs >= dueAt) {
                    val replyId = "reply_scr_${tweet.id.take(12)}_${rule.id.take(12)}"
                    if (replyId !in existingIds && spawned.none { it.id == replyId }) {
                        spawned += MyworldTweet(
                            id = replyId,
                            authorId = rule.authorId,
                            authorType = rule.authorType,
                            body = rule.body,
                            createdAtEpochMs = (dueAt + (idx * 50L)).coerceAtMost(nowEpochMs),
                            replyToTweetId = tweet.id,
                            likesCount = (10..28).random()
                        )
                    }
                    tweetChanged = true
                    changed = true
                    rule.copy(triggered = true)
                } else {
                    rule
                }
            }
            if (tweetChanged) tweet.copy(scriptedReplies = newRules) else tweet
        }

        if (changed) {
            persist(spawned + updatedList)
        }
        return spawned.size
    }

    fun toggleLike(tweetId: String) {
        val next = _tweets.value.map { t ->
            if (t.id == tweetId) {
                val nowLiked = !t.likedByRonnie
                val count = (t.likesCount + if (nowLiked) 1 else -1).coerceAtLeast(0)
                t.copy(likedByRonnie = nowLiked, likesCount = count)
            } else t
        }
        persist(next)
    }

    fun toggleBookmark(tweetId: String) {
        val next = _tweets.value.map { t ->
            if (t.id == tweetId) t.copy(bookmarkedByRonnie = !t.bookmarkedByRonnie) else t
        }
        persist(next)
    }

    fun deleteTweet(tweetId: String) {
        val next = _tweets.value.filterNot { it.id == tweetId }
        if (next.size != _tweets.value.size) {
            persist(next)
            if (tweetId.startsWith("tweet_admin_")) {
                com.example.ronniepad.data.firebase.RonniepadCloudSyncSignals.notifyGlobalAdminPostDeleted(tweetId)
            }
        }
    }

    fun togglePin(tweetId: String) {
        val next = _tweets.value.map { t ->
            if (t.id == tweetId) t.copy(isPinned = !t.isPinned) else t
        }
        persist(next)
    }

    private fun persist(list: List<MyworldTweet>) {
        val sorted = list.sortedWith(
            compareByDescending<MyworldTweet> { it.isPinned }
                .thenByDescending { it.createdAtEpochMs }
        )
        _tweets.value = sorted
        val arr = JSONArray()
        sorted.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("authorId", t.authorId)
                    put("authorType", t.authorType)
                    put("body", t.body)
                    put("imageFileNames", JSONArray(t.imageFileNames))
                    put("tag", t.tag)
                    put("createdAtEpochMs", t.createdAtEpochMs)
                    put("likedByRonnie", t.likedByRonnie)
                    put("likesCount", t.likesCount)
                    put("bookmarkedByRonnie", t.bookmarkedByRonnie)
                    put("isPinned", t.isPinned)
                    if (t.replyToTweetId != null) put("replyToTweetId", t.replyToTweetId)
                    put("replyOptions", JSONArray(t.replyOptions))
                    put("replyAffinities", JSONArray(t.replyAffinities))
                    put("hasReplied", t.hasReplied)
                    put("likedByBoyIds", JSONArray(t.likedByBoyIds))
                    put("isPrivate", t.isPrivate)
                    put("visibleBoyIds", JSONArray(t.visibleBoyIds))
                    put("scriptedRepliesJson", MyworldScriptedRepliesCodec.encode(t.scriptedReplies))
                    put("repliedAtEpochMs", t.repliedAtEpochMs)
                }
            )
        }
        prefs.edit().putString(tweetsKey, arr.toString()).apply()
    }
}
