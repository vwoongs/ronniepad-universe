package com.example.ronniepad.data.firebase

import android.content.Context
import com.example.ronniepad.R
import com.example.ronniepad.data.GuestSnapshot
import com.example.ronniepad.data.RonniepadDataSource
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.OrdersChatCatalog
import com.example.ronniepad.model.BoardCellDoc
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.EconomyTransactionDoc
import com.example.ronniepad.model.LoveOrderDoc
import com.example.ronniepad.model.PlayerNoteDoc
import com.example.ronniepad.model.UserStateDoc
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class RonniepadRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : RonniepadDataSource {
    constructor(context: Context) : this(createConfiguredFirestore(context.applicationContext))

    companion object {
        fun createConfiguredFirestore(context: Context): FirebaseFirestore {
            val databaseId = context.getString(R.string.firestore_database_id)
            val firestore = FirebaseFirestore.getInstance(databaseId)
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build()
            try {
                firestore.firestoreSettings = settings
            } catch (_: IllegalStateException) {
                // Settings already applied on existing singleton instance
            }
            return firestore
        }
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google antes de acceder al guardado en la nube.")

    override fun observeUserState(userId: String): Flow<Pair<UserStateDoc?, Boolean>> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    val state = snapshot.toObject(
                        UserStateDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    val hasPendingWrites = snapshot.metadata.hasPendingWrites()
                    state to hasPendingWrites
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    override fun observeBoardCells(userId: String): Flow<List<BoardCellDoc>> = flow {
        val path = "users/$userId/boardCells"
        emitAll(
            db.collection("users").document(userId).collection("boardCells")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BoardCellDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    override fun observeCompanions(userId: String): Flow<List<CompanionProgressDoc>> = flow {
        val path = "users/$userId/companions"
        emitAll(
            db.collection("users").document(userId).collection("companions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CompanionProgressDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    override fun observeOrders(userId: String): Flow<List<LoveOrderDoc>> = flow {
        val path = "users/$userId/orders"
        emitAll(
            db.collection("users").document(userId).collection("orders")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LoveOrderDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    override fun observeNotes(userId: String): Flow<List<PlayerNoteDoc>> = flow {
        val path = "users/$userId/notes"
        emitAll(
            db.collection("users").document(userId).collection("notes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PlayerNoteDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    override fun observeTransactions(userId: String): Flow<List<EconomyTransactionDoc>> = flow {
        val path = "users/$userId/transactions"
        emitAll(
            db.collection("users").document(userId).collection("transactions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        EconomyTransactionDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    private fun logStreamError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    override suspend fun ensureUserInitialized(
        userId: String,
        displayName: String?,
        guestSnapshot: GuestSnapshot?
    ): Result<Boolean> {
        val userRef = db.collection("users").document(userId)
        return try {
            val uid = requireUserId()
            check(uid == userId) { "La sesión activa cambió." }
            val existing = userRef.get().await()
            if (!existing.exists()) {
                val safeName = (displayName?.takeIf { it.isNotBlank() } ?: "Ronnie").take(40)
                val nowMs = System.currentTimeMillis()
                val batch = db.batch()
                val gUser = guestSnapshot?.user
                val userPayload = if (gUser != null) {
                    mapOf(
                        "userId" to uid,
                        "displayName" to (if (gUser.displayName == "Ronnie" && safeName != "Ronnie") safeName else gUser.displayName).take(40).ifEmpty { "Ronnie" },
                        "username" to gUser.username.take(30).ifEmpty { "ronniepad" },
                        "bioStatus" to gUser.bioStatus.take(120),
                        "pronouns" to gUser.pronouns.take(30),
                        "aboutMe" to gUser.aboutMe.take(200),
                        "hobbies" to gUser.hobbies.take(200),
                        "favorites" to gUser.favorites.take(200),
                        "favoriteCharacterId" to gUser.favoriteCharacterId.take(40).ifEmpty { "jasper" },
                        "profileThemeId" to gUser.profileThemeId.take(40).ifEmpty { "coquette_pink" },
                        "activeCompanionId" to gUser.activeCompanionId.take(40).ifEmpty { "jasper" },
                        "equippedOutfitId" to gUser.equippedOutfitId.take(60),
                        "equippedHairId" to gUser.equippedHairId.take(60).ifEmpty { "hair_wavy_brown" },
                        "equippedTopId" to gUser.equippedTopId.take(60).ifEmpty { "top_bunny_hoodie" },
                        "equippedBottomId" to gUser.equippedBottomId.take(60).ifEmpty { "bottom_pleated_skirt" },
                        "equippedShoesId" to gUser.equippedShoesId.take(60).ifEmpty { "shoes_mary_janes" },
                        "equippedAccessoryId" to gUser.equippedAccessoryId.take(60),
                        "bedFurnitureId" to gUser.bedFurnitureId.take(60).ifEmpty { "bed_lavender" },
                        "wallFurnitureId" to gUser.wallFurnitureId.take(60).ifEmpty { "wall_fairy_lights" },
                        "plantFurnitureId" to gUser.plantFurnitureId.take(60).ifEmpty { "plant_tulips" },
                        "rugFurnitureId" to gUser.rugFurnitureId.take(60).ifEmpty { "rug_cloud" },
                        "lampFurnitureId" to gUser.lampFurnitureId.take(60).ifEmpty { "lamp_star" },
                        "coins" to gUser.coins.coerceIn(0L, 100_000_000L),
                        "gems" to gUser.gems.coerceIn(0L, 10_000_000L),
                        "energy" to gUser.energy.coerceIn(0L, 1000L),
                        "maxEnergy" to gUser.maxEnergy.coerceIn(10L, 1000L),
                        "lastEnergyEpochMs" to gUser.lastEnergyEpochMs.coerceAtLeast(0L),
                        "playerLevel" to gUser.playerLevel.coerceIn(1L, 999L),
                        "playerXp" to gUser.playerXp.coerceIn(0L, 1_000_000L),
                        "lastDailyGiftDate" to gUser.lastDailyGiftDate.take(20),
                        "pomodoroSessions" to gUser.pomodoroSessions.coerceIn(0L, 100_000L),
                        "pomodoroEndEpochMs" to gUser.pomodoroEndEpochMs.coerceAtLeast(0L),
                        "pomodoroMode" to (if (gUser.pomodoroMode in listOf("study", "short_break", "long_break")) gUser.pomodoroMode else "study"),
                        "unlockedOutfits" to gUser.unlockedOutfits.take(100),
                        "unlockedFurniture" to gUser.unlockedFurniture.take(100),
                        "unlockedCGs" to gUser.unlockedCGs.take(100),
                        "unlockedTitles" to gUser.unlockedTitles.take(50),
                        "equippedTitle" to gUser.equippedTitle.take(60),
                        "redeemedCodes" to gUser.redeemedCodes.take(100),
                        "soundEnabled" to gUser.soundEnabled,
                        "animationsEnabled" to gUser.animationsEnabled,
                        "showRonnie" to gUser.showRonnie,
                        "showCompanion" to gUser.showCompanion,
                        "companionOutfits" to gUser.companionOutfits.take(30),
                        "unlockedStickers" to gUser.unlockedStickers.take(100),
                        "placedStickers" to gUser.placedStickers.take(40),
                        "preferredCurrencyId" to gUser.preferredCurrencyId.take(40).ifEmpty { "coins" },
                        "volumeLevel" to gUser.volumeLevel.coerceIn(0L, 100L),
                        "largeTextEnabled" to gUser.largeTextEnabled,
                        "highContrastEnabled" to gUser.highContrastEnabled,
                        "themeShadeMode" to (if (gUser.themeShadeMode in listOf("light", "medium", "dark")) gUser.themeShadeMode else "medium"),
                        "themeAccentId" to gUser.themeAccentId.take(30).ifEmpty { "pink" },
                        "ronnieSkinId" to gUser.ronnieSkinId.take(40).ifEmpty { "skin_ronnie_classic" },
                        "profileIconType" to (if (gUser.profileIconType in listOf("skin", "character", "local")) gUser.profileIconType else "skin"),
                        "profileIconValue" to gUser.profileIconValue.take(100),
                        "profileBannerType" to (if (gUser.profileBannerType in listOf("preset", "cg", "local")) gUser.profileBannerType else "preset"),
                        "profileBannerValue" to gUser.profileBannerValue.take(100),
                        "relationshipMode" to gUser.relationshipMode.take(40).ifEmpty { "Enamorada de" },
                        "relationshipCompanionId" to gUser.relationshipCompanionId.take(40).ifEmpty { "jasper" },
                        "relationshipCustomText" to gUser.relationshipCustomText.take(120),
                        "blogSubtitle" to gUser.blogSubtitle.take(80),
                        "aboutTitle" to gUser.aboutTitle.take(40),
                        "hobbiesTitle" to gUser.hobbiesTitle.take(40),
                        "favoritesTitle" to gUser.favoritesTitle.take(40),
                        "customSectionTitle" to gUser.customSectionTitle.take(40),
                        "customSectionBody" to gUser.customSectionBody.take(300),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                } else {
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "username" to "ronniepad",
                        "bioStatus" to "Soñando en rosa... ♡",
                        "pronouns" to "ella/she",
                        "aboutMe" to "A little space for all the things you love.",
                        "hobbies" to "Leer, escuchar música, jugar ♡",
                        "favorites" to "K-pop, pastel, café, gatos ♡",
                        "favoriteCharacterId" to "jasper",
                        "profileThemeId" to "coquette_pink",
                        "activeCompanionId" to "jasper",
                        "equippedOutfitId" to "outfit_bunny",
                        "equippedHairId" to "hair_wavy_brown",
                        "equippedTopId" to "top_bunny_hoodie",
                        "equippedBottomId" to "bottom_pleated_skirt",
                        "equippedShoesId" to "shoes_mary_janes",
                        "equippedAccessoryId" to "acc_pink_clip",
                        "bedFurnitureId" to "bed_lavender",
                        "wallFurnitureId" to "wall_fairy_lights",
                        "plantFurnitureId" to "plant_tulips",
                        "rugFurnitureId" to "rug_cloud",
                        "lampFurnitureId" to "lamp_star",
                        "coins" to 2450L,
                        "gems" to 350L,
                        "energy" to 60L,
                        "maxEnergy" to 100L,
                        "lastEnergyEpochMs" to nowMs,
                        "playerLevel" to 1L,
                        "playerXp" to 0L,
                        "lastDailyGiftDate" to "",
                        "pomodoroSessions" to 0L,
                        "pomodoroEndEpochMs" to 0L,
                        "pomodoroMode" to "study",
                        "unlockedOutfits" to listOf("outfit_bunny", "outfit_coquette"),
                        "unlockedFurniture" to listOf(
                            "bed_lavender", "wall_fairy_lights", "plant_tulips", "rug_cloud", "lamp_star"
                        ),
                        "unlockedCGs" to emptyList<String>(),
                        "unlockedTitles" to emptyList<String>(),
                        "equippedTitle" to "",
                        "redeemedCodes" to emptyList<String>(),
                        "soundEnabled" to true,
                        "animationsEnabled" to true,
                        "showRonnie" to true,
                        "showCompanion" to true,
                        "companionOutfits" to UserStateDoc().companionOutfits,
                        "unlockedStickers" to UserStateDoc().unlockedStickers,
                        "placedStickers" to UserStateDoc().placedStickers,
                        "preferredCurrencyId" to "coins",
                        "volumeLevel" to 80L,
                        "largeTextEnabled" to false,
                        "highContrastEnabled" to false,
                        "themeShadeMode" to "medium",
                        "themeAccentId" to "pink",
                        "ronnieSkinId" to "skin_ronnie_classic",
                        "profileIconType" to "skin",
                        "profileIconValue" to "skin_ronnie_classic",
                        "profileBannerType" to "preset",
                        "profileBannerValue" to "banner_jasper",
                        "relationshipMode" to "Enamorada de",
                        "relationshipCompanionId" to "jasper",
                        "relationshipCustomText" to "",
                        "blogSubtitle" to "Mi pequeño rincón digital",
                        "aboutTitle" to "Sobre mí",
                        "hobbiesTitle" to "Mis pasatiempos",
                        "favoritesTitle" to "Mis favoritos",
                        "customSectionTitle" to "Diario del blog",
                        "customSectionBody" to "Decorando mi espacio y coleccionando recuerdos.",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                }
                batch.set(userRef, userPayload)

                if (guestSnapshot != null && guestSnapshot.companions.isNotEmpty()) {
                    guestSnapshot.companions.forEach { cp ->
                        val compRef = userRef.collection("companions").document(cp.companionId)
                        batch.set(
                            compRef,
                            mapOf(
                                "companionId" to cp.companionId,
                                "affinityPoints" to cp.affinityPoints.coerceIn(0L, 100_000L),
                                "affinityLevel" to cp.affinityLevel.coerceIn(1L, 100L),
                                "completedEpisodes" to cp.completedEpisodes.take(100),
                                "unlockedBranches" to cp.unlockedBranches.take(100),
                                "savedChoices" to cp.savedChoices.take(200),
                                "trueRouteCompleted" to cp.trueRouteCompleted,
                                "specialCoins" to cp.specialCoins.coerceIn(0L, 10_000_000L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    guestSnapshot.boardCells.forEach { cell ->
                        val maxR = if (cell.storageSlot) 99L else 8L
                        val maxC = if (cell.storageSlot) 99L else 6L
                        batch.set(
                            userRef.collection("boardCells").document(cell.id),
                            mapOf(
                                "row" to cell.row.coerceIn(0L, maxR),
                                "col" to cell.col.coerceIn(0L, maxC),
                                "chainId" to cell.chainId.take(50),
                                "tier" to cell.tier.coerceIn(1L, 10L),
                                "storageSlot" to cell.storageSlot,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    guestSnapshot.orders.filter { !it.completed }.take(10).forEach { ord ->
                        val ordId = ord.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifEmpty { "ord_migrated" }
                        batch.set(
                            userRef.collection("orders").document(ordId),
                            mapOf(
                                "requesterId" to ord.requesterId.take(40),
                                "specialOrder" to ord.specialOrder,
                                "requiredItemKeys" to ord.requiredItemKeys.take(6),
                                "rewardType" to (if (ord.rewardType in listOf("coins", "gems", "boy_coin")) ord.rewardType else "coins"),
                                "rewardAmount" to ord.rewardAmount.coerceIn(1L, 10_000L),
                                "affinityReward" to ord.affinityReward.coerceIn(0L, 500L),
                                "completed" to false,
                                "templateId" to ord.templateId.take(60),
                                "cooldownUntilEpochMs" to ord.cooldownUntilEpochMs.coerceAtLeast(0L),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    guestSnapshot.notes.take(40).forEach { note ->
                        val noteId = note.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifEmpty { "note_migrated" }
                        batch.set(
                            userRef.collection("notes").document(noteId),
                            mapOf(
                                "title" to note.title.trim().take(80).ifEmpty { "Nota" },
                                "content" to note.content.trim().take(2000),
                                "pinned" to note.pinned,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                } else {
                    // Seed companion progress documents for all 6 companions
                    CompanionsCatalog.companions.forEach { companion ->
                        val compRef = userRef.collection("companions").document(companion.id)
                        batch.set(
                            compRef,
                            mapOf(
                                "companionId" to companion.id,
                                "affinityPoints" to if (companion.id == "jasper") 40L else 10L,
                                "affinityLevel" to 1L,
                                "completedEpisodes" to emptyList<String>(),
                                "unlockedBranches" to emptyList<String>(),
                                "savedChoices" to emptyList<String>(),
                                "trueRouteCompleted" to false,
                                "specialCoins" to if (companion.id == "jasper") 40L else 20L,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }

                    // El tablero de Merge comienza completamente vacío; se llena con los 3 generadores principales.

                    // Seed starter Orders With Love (2 intereses amorosos + 3 NPCs = 5 pedidos activos)
                    OrdersChatCatalog.starterOrders().forEach { ord ->
                        val docId = ord.id.ifBlank { "starter_${UUID.randomUUID().toString().take(8)}" }
                        batch.set(
                            userRef.collection("orders").document(docId),
                            mapOf(
                                "requesterId" to ord.requesterId,
                                "specialOrder" to ord.specialOrder,
                                "requiredItemKeys" to ord.requiredItemKeys,
                                "rewardType" to ord.rewardType,
                                "rewardAmount" to ord.rewardAmount,
                                "affinityReward" to ord.affinityReward,
                                "completed" to false,
                                "templateId" to ord.templateId,
                                "cooldownUntilEpochMs" to 0L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                batch.commit().await()
                return Result.success(guestSnapshot != null)
            } else {
                val missing = mutableMapOf<String, Any>()
                val defaults = UserStateDoc()
                if (!existing.contains("showRonnie")) {
                    missing["showRonnie"] = defaults.showRonnie
                    missing["showCompanion"] = defaults.showCompanion
                    missing["companionOutfits"] = defaults.companionOutfits
                    missing["unlockedStickers"] = defaults.unlockedStickers
                    missing["placedStickers"] = defaults.placedStickers
                }
                if (!existing.contains("preferredCurrencyId")) {
                    missing["preferredCurrencyId"] = defaults.preferredCurrencyId
                    missing["volumeLevel"] = defaults.volumeLevel
                    missing["largeTextEnabled"] = defaults.largeTextEnabled
                    missing["highContrastEnabled"] = defaults.highContrastEnabled
                    missing["themeShadeMode"] = defaults.themeShadeMode
                    missing["themeAccentId"] = defaults.themeAccentId
                }
                if (!existing.contains("ronnieSkinId")) {
                    missing["ronnieSkinId"] = defaults.ronnieSkinId
                    missing["profileIconType"] = defaults.profileIconType
                    missing["profileIconValue"] = defaults.profileIconValue
                    missing["profileBannerType"] = defaults.profileBannerType
                    missing["profileBannerValue"] = defaults.profileBannerValue
                    missing["relationshipMode"] = defaults.relationshipMode
                    missing["relationshipCompanionId"] = defaults.relationshipCompanionId
                    missing["relationshipCustomText"] = defaults.relationshipCustomText
                    missing["blogSubtitle"] = defaults.blogSubtitle
                    missing["aboutTitle"] = defaults.aboutTitle
                    missing["hobbiesTitle"] = defaults.hobbiesTitle
                    missing["favoritesTitle"] = defaults.favoritesTitle
                    missing["customSectionTitle"] = defaults.customSectionTitle
                    missing["customSectionBody"] = defaults.customSectionBody
                }
                if (missing.isNotEmpty()) {
                    missing["updatedAt"] = FieldValue.serverTimestamp()
                    userRef.update(missing).await()
                }
            }
            Result.success(false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun updateUserFields(userId: String, updates: Map<String, Any>): Result<Unit> {
        val userRef = db.collection("users").document(userId)
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user update" }
            val payload = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            userRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun upsertBoardCell(
        userId: String,
        cellId: String,
        row: Int,
        col: Int,
        chainId: String,
        tier: Int,
        storageSlot: Boolean
    ): Result<Unit> {
        val cellRef = db.collection("users").document(userId).collection("boardCells").document(cellId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(cellId.isNotBlank())
            cellRef.set(
                mapOf(
                    "row" to row.toLong(),
                    "col" to col.toLong(),
                    "chainId" to chainId,
                    "tier" to tier.toLong(),
                    "storageSlot" to storageSlot,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, cellRef.path)
            Result.failure(e)
        }
    }

    override suspend fun deleteBoardCell(userId: String, cellId: String): Result<Unit> {
        val cellRef = db.collection("users").document(userId).collection("boardCells").document(cellId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            cellRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, cellRef.path)
            Result.failure(e)
        }
    }

    override suspend fun commitBoardBatch(
        userId: String,
        writes: List<BoardCellDoc>,
        deletes: List<String>,
        userUpdates: Map<String, Any>
    ): Result<Unit> {
        val userRef = db.collection("users").document(userId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val batch = db.batch()
            writes.forEach { cell ->
                val docRef = userRef.collection("boardCells").document(cell.id)
                batch.set(
                    docRef,
                    mapOf(
                        "row" to cell.row,
                        "col" to cell.col,
                        "chainId" to cell.chainId,
                        "tier" to cell.tier,
                        "storageSlot" to cell.storageSlot,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            deletes.forEach { id ->
                batch.delete(userRef.collection("boardCells").document(id))
            }
            if (userUpdates.isNotEmpty()) {
                val payload = userUpdates.toMutableMap().apply {
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                batch.update(userRef, payload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId/boardCells")
            Result.failure(e)
        }
    }

    override suspend fun saveCompanionProgress(
        userId: String,
        progress: CompanionProgressDoc
    ): Result<Unit> {
        val compRef = db.collection("users").document(userId)
            .collection("companions").document(progress.companionId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            compRef.set(
                mapOf(
                    "companionId" to progress.companionId,
                    "affinityPoints" to progress.affinityPoints,
                    "affinityLevel" to progress.affinityLevel,
                    "completedEpisodes" to progress.completedEpisodes,
                    "unlockedBranches" to progress.unlockedBranches,
                    "savedChoices" to progress.savedChoices,
                    "trueRouteCompleted" to progress.trueRouteCompleted,
                    "specialCoins" to progress.specialCoins,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, compRef.path)
            Result.failure(e)
        }
    }

    override suspend fun completeOrderAndSpawnReplacement(
        userId: String,
        completedOrderId: String,
        consumedCellIds: List<String>,
        userUpdates: Map<String, Any>,
        companionUpdate: CompanionProgressDoc?,
        newOrder: LoveOrderDoc
    ): Result<Unit> {
        val userRef = db.collection("users").document(userId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val batch = db.batch()
            batch.update(
                userRef.collection("orders").document(completedOrderId),
                mapOf("completed" to true, "updatedAt" to FieldValue.serverTimestamp())
            )
            consumedCellIds.forEach { cellId ->
                batch.delete(userRef.collection("boardCells").document(cellId))
            }
            val uPayload = userUpdates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            batch.update(userRef, uPayload)
            if (companionUpdate != null) {
                batch.set(
                    userRef.collection("companions").document(companionUpdate.companionId),
                    mapOf(
                        "companionId" to companionUpdate.companionId,
                        "affinityPoints" to companionUpdate.affinityPoints,
                        "affinityLevel" to companionUpdate.affinityLevel,
                        "completedEpisodes" to companionUpdate.completedEpisodes,
                        "unlockedBranches" to companionUpdate.unlockedBranches,
                        "savedChoices" to companionUpdate.savedChoices,
                        "trueRouteCompleted" to companionUpdate.trueRouteCompleted,
                        "specialCoins" to companionUpdate.specialCoins,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val newOrderId = "ord_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            batch.set(
                userRef.collection("orders").document(newOrderId),
                mapOf(
                    "requesterId" to newOrder.requesterId,
                    "specialOrder" to newOrder.specialOrder,
                    "requiredItemKeys" to newOrder.requiredItemKeys,
                    "rewardType" to newOrder.rewardType,
                    "rewardAmount" to newOrder.rewardAmount,
                    "affinityReward" to newOrder.affinityReward,
                    "completed" to false,
                    "templateId" to newOrder.templateId.take(60),
                    "cooldownUntilEpochMs" to newOrder.cooldownUntilEpochMs.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId/orders/$completedOrderId")
            Result.failure(e)
        }
    }

    override suspend fun replaceRejectedOrder(
        userId: String,
        rejectedOrderId: String,
        replacementOrder: LoveOrderDoc
    ): Result<Unit> {
        val userRef = db.collection("users").document(userId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val batch = db.batch()
            batch.delete(userRef.collection("orders").document(rejectedOrderId))
            val newOrderId = "ord_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            batch.set(
                userRef.collection("orders").document(newOrderId),
                mapOf(
                    "requesterId" to replacementOrder.requesterId,
                    "specialOrder" to replacementOrder.specialOrder,
                    "requiredItemKeys" to replacementOrder.requiredItemKeys,
                    "rewardType" to replacementOrder.rewardType,
                    "rewardAmount" to replacementOrder.rewardAmount,
                    "affinityReward" to replacementOrder.affinityReward,
                    "completed" to false,
                    "templateId" to replacementOrder.templateId.take(60),
                    "cooldownUntilEpochMs" to replacementOrder.cooldownUntilEpochMs.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId/orders/$rejectedOrderId")
            Result.failure(e)
        }
    }

    override suspend fun addMissingOrders(
        userId: String,
        newOrders: List<LoveOrderDoc>
    ): Result<Unit> {
        if (newOrders.isEmpty()) return Result.success(Unit)
        val userRef = db.collection("users").document(userId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val batch = db.batch()
            newOrders.forEach { ord ->
                val newOrderId = "ord_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                batch.set(
                    userRef.collection("orders").document(newOrderId),
                    mapOf(
                        "requesterId" to ord.requesterId,
                        "specialOrder" to ord.specialOrder,
                        "requiredItemKeys" to ord.requiredItemKeys,
                        "rewardType" to ord.rewardType,
                        "rewardAmount" to ord.rewardAmount,
                        "affinityReward" to ord.affinityReward,
                        "completed" to false,
                        "templateId" to ord.templateId.take(60),
                        "cooldownUntilEpochMs" to ord.cooldownUntilEpochMs.coerceAtLeast(0L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$userId/orders")
            Result.failure(e)
        }
    }

    override suspend fun addNote(userId: String, title: String, content: String): Result<String> {
        val trimmedTitle = title.trim().take(80)
        val trimmedContent = content.trim().take(2000)
        require(trimmedTitle.isNotEmpty()) { "El título no puede estar vacío." }
        val noteId = "note_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val noteRef = db.collection("users").document(userId).collection("notes").document(noteId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            noteRef.set(
                mapOf(
                    "title" to trimmedTitle,
                    "content" to trimmedContent,
                    "pinned" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(noteId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, noteRef.path)
            Result.failure(e)
        }
    }

    override suspend fun updateNote(
        userId: String,
        noteId: String,
        title: String,
        content: String,
        pinned: Boolean
    ): Result<Unit> {
        val noteRef = db.collection("users").document(userId).collection("notes").document(noteId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            noteRef.update(
                mapOf(
                    "title" to title.trim().take(80),
                    "content" to content.trim().take(2000),
                    "pinned" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, noteRef.path)
            Result.failure(e)
        }
    }

    override suspend fun deleteNote(userId: String, noteId: String): Result<Unit> {
        val noteRef = db.collection("users").document(userId).collection("notes").document(noteId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            noteRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, noteRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recordEconomyTransaction(
        userId: String,
        txId: String,
        txType: String,
        productId: String,
        gemsGranted: Long,
        coinsGranted: Long,
        energyGranted: Long,
        userUpdates: Map<String, Any>
    ): Result<Unit> {
        val userRef = db.collection("users").document(userId)
        val safeTxId = txId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val txRef = userRef.collection("transactions").document(safeTxId)
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val existingTx = txRef.get().await()
            if (existingTx.exists()) {
                return Result.success(Unit)
            }
            val batch = db.batch()
            batch.set(
                txRef,
                mapOf(
                    "txType" to txType,
                    "productId" to productId.take(80),
                    "gemsGranted" to gemsGranted,
                    "coinsGranted" to coinsGranted,
                    "energyGranted" to energyGranted,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val payload = userUpdates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            batch.update(userRef, payload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, txRef.path)
            Result.failure(e)
        }
    }
}
