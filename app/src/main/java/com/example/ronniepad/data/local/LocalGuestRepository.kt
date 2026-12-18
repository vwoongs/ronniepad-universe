package com.example.ronniepad.data.local

import android.content.Context
import android.util.Log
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class GuestPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("ronniepad_guest_prefs", Context.MODE_PRIVATE)

    var isGuestMode: Boolean
        get() = prefs.getBoolean(KEY_GUEST_MODE, false)
        set(value) {
            prefs.edit().putBoolean(KEY_GUEST_MODE, value).apply()
        }

    var cloudBannerDismissed: Boolean
        get() = prefs.getBoolean(KEY_CLOUD_BANNER_DISMISSED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_CLOUD_BANNER_DISMISSED, value).apply()
        }

    private companion object {
        const val KEY_GUEST_MODE = "guest_mode_enabled"
        const val KEY_CLOUD_BANNER_DISMISSED = "cloud_banner_dismissed"
    }
}

class LocalGuestRepository(appContext: Context) : RonniepadDataSource {
    private val stateFile = File(appContext.filesDir, FILE_NAME)
    private val mutex = Mutex()

    private data class InternalState(
        val user: UserStateDoc? = null,
        val boardCells: List<BoardCellDoc> = emptyList(),
        val companions: List<CompanionProgressDoc> = emptyList(),
        val orders: List<LoveOrderDoc> = emptyList(),
        val notes: List<PlayerNoteDoc> = emptyList(),
        val transactions: List<EconomyTransactionDoc> = emptyList()
    )

    private val stateFlow = MutableStateFlow(loadInitialState())

    override fun observeUserState(userId: String): Flow<Pair<UserStateDoc?, Boolean>> =
        stateFlow.map { it.user to false }

    override fun observeBoardCells(userId: String): Flow<List<BoardCellDoc>> =
        stateFlow.map { it.boardCells }

    override fun observeCompanions(userId: String): Flow<List<CompanionProgressDoc>> =
        stateFlow.map { it.companions }

    override fun observeOrders(userId: String): Flow<List<LoveOrderDoc>> =
        stateFlow.map { it.orders }

    override fun observeNotes(userId: String): Flow<List<PlayerNoteDoc>> =
        stateFlow.map { it.notes }

    override fun observeTransactions(userId: String): Flow<List<EconomyTransactionDoc>> =
        stateFlow.map { it.transactions }

    fun exportSnapshot(): GuestSnapshot? {
        val current = stateFlow.value
        val user = current.user ?: return null
        return GuestSnapshot(
            user = user,
            boardCells = current.boardCells,
            companions = current.companions,
            orders = current.orders,
            notes = current.notes
        )
    }

    suspend fun clearLocalGuestData() {
        mutex.withLock {
            withContext(Dispatchers.IO) {
                if (stateFile.exists()) stateFile.delete()
            }
            stateFlow.value = InternalState()
        }
    }

    override suspend fun ensureUserInitialized(
        userId: String,
        displayName: String?,
        guestSnapshot: GuestSnapshot?
    ): Result<Boolean> = mutex.withLock {
        try {
            if (stateFlow.value.user != null) {
                return@withLock Result.success(false)
            }
            val nowMs = System.currentTimeMillis()
            val safeName = (displayName?.takeIf { it.isNotBlank() } ?: "Ronnie").take(40)
            val seededUser = UserStateDoc(
                id = GUEST_USER_ID,
                userId = GUEST_USER_ID,
                displayName = safeName,
                energy = 60L,
                lastEnergyEpochMs = nowMs
            )
            val seededCompanions = CompanionsCatalog.companions.map { companion ->
                CompanionProgressDoc(
                    id = companion.id,
                    companionId = companion.id,
                    affinityPoints = if (companion.id == "jasper") 40L else 10L,
                    affinityLevel = 1L,
                    specialCoins = if (companion.id == "jasper") 40L else 20L
                )
            }
            val seededCells = emptyList<BoardCellDoc>()
            val seededOrders = OrdersChatCatalog.starterOrders()
            val next = InternalState(
                user = seededUser,
                boardCells = seededCells,
                companions = seededCompanions,
                orders = seededOrders
            )
            persistLocked(next)
            Result.success(false)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize local guest state", e)
            Result.failure(e)
        }
    }

    override suspend fun updateUserFields(userId: String, updates: Map<String, Any>): Result<Unit> =
        mutex.withLock {
            val current = stateFlow.value
            val user = current.user ?: return@withLock Result.failure(IllegalStateException("Guest no inicializado"))
            val updatedUser = applyUserUpdates(user, updates)
            persistLocked(current.copy(user = updatedUser))
            Result.success(Unit)
        }

    override suspend fun deleteBoardCell(userId: String, cellId: String): Result<Unit> =
        mutex.withLock {
            val current = stateFlow.value
            persistLocked(current.copy(boardCells = current.boardCells.filterNot { it.id == cellId }))
            Result.success(Unit)
        }

    override suspend fun commitBoardBatch(
        userId: String,
        writes: List<BoardCellDoc>,
        deletes: List<String>,
        userUpdates: Map<String, Any>
    ): Result<Unit> = mutex.withLock {
        val current = stateFlow.value
        val byId = current.boardCells.associateBy { it.id }.toMutableMap()
        deletes.forEach { byId.remove(it) }
        writes.forEach { byId[it.id] = it }
        val nextUser = current.user?.let { applyUserUpdates(it, userUpdates) }
        persistLocked(
            current.copy(
                user = nextUser,
                boardCells = byId.values.toList()
            )
        )
        Result.success(Unit)
    }

    override suspend fun saveCompanionProgress(
        userId: String,
        progress: CompanionProgressDoc
    ): Result<Unit> = mutex.withLock {
        val current = stateFlow.value
        val normalized = progress.copy(id = progress.companionId)
        val byId = current.companions.associateBy { it.companionId }.toMutableMap()
        byId[progress.companionId] = normalized
        persistLocked(current.copy(companions = byId.values.toList()))
        Result.success(Unit)
    }

    override suspend fun completeOrderAndSpawnReplacement(
        userId: String,
        completedOrderId: String,
        consumedCellIds: List<String>,
        userUpdates: Map<String, Any>,
        companionUpdate: CompanionProgressDoc?,
        newOrder: LoveOrderDoc
    ): Result<Unit> = mutex.withLock {
        val current = stateFlow.value
        val updatedOrders = current.orders.map { order ->
            if (order.id == completedOrderId) order.copy(completed = true) else order
        } + newOrder.copy(id = "ord_${UUID.randomUUID().toString().replace("-", "").take(12)}")
        val remainingCells = current.boardCells.filterNot { it.id in consumedCellIds }
        val nextUser = current.user?.let { applyUserUpdates(it, userUpdates) }
        val nextCompanions = if (companionUpdate != null) {
            val map = current.companions.associateBy { it.companionId }.toMutableMap()
            map[companionUpdate.companionId] = companionUpdate.copy(id = companionUpdate.companionId)
            map.values.toList()
        } else current.companions

        persistLocked(
            current.copy(
                user = nextUser,
                boardCells = remainingCells,
                companions = nextCompanions,
                orders = updatedOrders
            )
        )
        Result.success(Unit)
    }

    override suspend fun replaceRejectedOrder(
        userId: String,
        rejectedOrderId: String,
        replacementOrder: LoveOrderDoc
    ): Result<Unit> = mutex.withLock {
        val current = stateFlow.value
        val nextOrders = current.orders.filterNot { it.id == rejectedOrderId } +
            replacementOrder.copy(id = "ord_${UUID.randomUUID().toString().replace("-", "").take(12)}")
        persistLocked(current.copy(orders = nextOrders))
        Result.success(Unit)
    }

    override suspend fun addMissingOrders(
        userId: String,
        newOrders: List<LoveOrderDoc>
    ): Result<Unit> = mutex.withLock {
        if (newOrders.isEmpty()) return@withLock Result.success(Unit)
        val current = stateFlow.value
        val added = newOrders.map { ord ->
            ord.copy(id = "ord_${UUID.randomUUID().toString().replace("-", "").take(12)}")
        }
        persistLocked(current.copy(orders = current.orders + added))
        Result.success(Unit)
    }

    override suspend fun addNote(userId: String, title: String, content: String): Result<String> =
        mutex.withLock {
            val trimmedTitle = title.trim().take(80)
            val trimmedContent = content.trim().take(2000)
            if (trimmedTitle.isEmpty()) {
                return@withLock Result.failure(IllegalArgumentException("El título no puede estar vacío."))
            }
            val noteId = "note_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val current = stateFlow.value
            val nextNotes = current.notes + PlayerNoteDoc(
                id = noteId,
                title = trimmedTitle,
                content = trimmedContent,
                pinned = false
            )
            persistLocked(current.copy(notes = nextNotes))
            Result.success(noteId)
        }

    override suspend fun updateNote(
        userId: String,
        noteId: String,
        title: String,
        content: String,
        pinned: Boolean
    ): Result<Unit> = mutex.withLock {
        val current = stateFlow.value
        val nextNotes = current.notes.map { n ->
            if (n.id == noteId) {
                n.copy(
                    title = title.trim().take(80),
                    content = content.trim().take(2000),
                    pinned = pinned
                )
            } else n
        }
        persistLocked(current.copy(notes = nextNotes))
        Result.success(Unit)
    }

    override suspend fun deleteNote(userId: String, noteId: String): Result<Unit> = mutex.withLock {
        val current = stateFlow.value
        persistLocked(current.copy(notes = current.notes.filterNot { it.id == noteId }))
        Result.success(Unit)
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
    ): Result<Unit> = mutex.withLock {
        val current = stateFlow.value
        val safeTxId = txId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        if (current.transactions.any { it.id == safeTxId }) {
            return@withLock Result.success(Unit)
        }
        val tx = EconomyTransactionDoc(
            id = safeTxId,
            txType = txType,
            productId = productId.take(80),
            gemsGranted = gemsGranted,
            coinsGranted = coinsGranted,
            energyGranted = energyGranted
        )
        val nextUser = current.user?.let { applyUserUpdates(it, userUpdates) }
        persistLocked(
            current.copy(
                user = nextUser,
                transactions = current.transactions + tx
            )
        )
        Result.success(Unit)
    }

    @Suppress("UNCHECKED_CAST")
    private fun applyUserUpdates(user: UserStateDoc, updates: Map<String, Any>): UserStateDoc {
        var u = user
        updates.forEach { (k, v) ->
            u = when (k) {
                "displayName" -> u.copy(displayName = v as? String ?: u.displayName)
                "username" -> u.copy(username = v as? String ?: u.username)
                "bioStatus" -> u.copy(bioStatus = v as? String ?: u.bioStatus)
                "pronouns" -> u.copy(pronouns = v as? String ?: u.pronouns)
                "aboutMe" -> u.copy(aboutMe = v as? String ?: u.aboutMe)
                "hobbies" -> u.copy(hobbies = v as? String ?: u.hobbies)
                "favorites" -> u.copy(favorites = v as? String ?: u.favorites)
                "favoriteCharacterId" -> u.copy(favoriteCharacterId = v as? String ?: u.favoriteCharacterId)
                "profileThemeId" -> u.copy(profileThemeId = v as? String ?: u.profileThemeId)
                "activeCompanionId" -> u.copy(activeCompanionId = v as? String ?: u.activeCompanionId)
                "equippedOutfitId" -> u.copy(equippedOutfitId = v as? String ?: u.equippedOutfitId)
                "equippedHairId" -> u.copy(equippedHairId = v as? String ?: u.equippedHairId)
                "equippedTopId" -> u.copy(equippedTopId = v as? String ?: u.equippedTopId)
                "equippedBottomId" -> u.copy(equippedBottomId = v as? String ?: u.equippedBottomId)
                "equippedShoesId" -> u.copy(equippedShoesId = v as? String ?: u.equippedShoesId)
                "equippedAccessoryId" -> u.copy(equippedAccessoryId = v as? String ?: u.equippedAccessoryId)
                "bedFurnitureId" -> u.copy(bedFurnitureId = v as? String ?: u.bedFurnitureId)
                "wallFurnitureId" -> u.copy(wallFurnitureId = v as? String ?: u.wallFurnitureId)
                "plantFurnitureId" -> u.copy(plantFurnitureId = v as? String ?: u.plantFurnitureId)
                "rugFurnitureId" -> u.copy(rugFurnitureId = v as? String ?: u.rugFurnitureId)
                "lampFurnitureId" -> u.copy(lampFurnitureId = v as? String ?: u.lampFurnitureId)
                "coins" -> u.copy(coins = (v as? Number)?.toLong() ?: u.coins)
                "gems" -> u.copy(gems = (v as? Number)?.toLong() ?: u.gems)
                "energy" -> u.copy(energy = (v as? Number)?.toLong() ?: u.energy)
                "maxEnergy" -> u.copy(maxEnergy = (v as? Number)?.toLong() ?: u.maxEnergy)
                "lastEnergyEpochMs" -> u.copy(lastEnergyEpochMs = (v as? Number)?.toLong() ?: u.lastEnergyEpochMs)
                "playerLevel" -> u.copy(playerLevel = (v as? Number)?.toLong() ?: u.playerLevel)
                "playerXp" -> u.copy(playerXp = (v as? Number)?.toLong() ?: u.playerXp)
                "lastDailyGiftDate" -> u.copy(lastDailyGiftDate = v as? String ?: u.lastDailyGiftDate)
                "pomodoroSessions" -> u.copy(pomodoroSessions = (v as? Number)?.toLong() ?: u.pomodoroSessions)
                "pomodoroEndEpochMs" -> u.copy(pomodoroEndEpochMs = (v as? Number)?.toLong() ?: u.pomodoroEndEpochMs)
                "pomodoroMode" -> u.copy(pomodoroMode = v as? String ?: u.pomodoroMode)
                "unlockedOutfits" -> u.copy(unlockedOutfits = (v as? List<String>) ?: u.unlockedOutfits)
                "unlockedFurniture" -> u.copy(unlockedFurniture = (v as? List<String>) ?: u.unlockedFurniture)
                "unlockedCGs" -> u.copy(unlockedCGs = (v as? List<String>) ?: u.unlockedCGs)
                "unlockedTitles" -> u.copy(unlockedTitles = (v as? List<String>) ?: u.unlockedTitles)
                "equippedTitle" -> u.copy(equippedTitle = v as? String ?: u.equippedTitle)
                "redeemedCodes" -> u.copy(redeemedCodes = (v as? List<String>) ?: u.redeemedCodes)
                "soundEnabled" -> u.copy(soundEnabled = v as? Boolean ?: u.soundEnabled)
                "animationsEnabled" -> u.copy(animationsEnabled = v as? Boolean ?: u.animationsEnabled)
                "showRonnie" -> u.copy(showRonnie = v as? Boolean ?: u.showRonnie)
                "showCompanion" -> u.copy(showCompanion = v as? Boolean ?: u.showCompanion)
                "companionOutfits" -> u.copy(companionOutfits = (v as? List<String>) ?: u.companionOutfits)
                "unlockedStickers" -> u.copy(unlockedStickers = (v as? List<String>) ?: u.unlockedStickers)
                "placedStickers" -> u.copy(placedStickers = (v as? List<String>) ?: u.placedStickers)
                "preferredCurrencyId" -> u.copy(preferredCurrencyId = v as? String ?: u.preferredCurrencyId)
                "volumeLevel" -> u.copy(volumeLevel = (v as? Number)?.toLong() ?: u.volumeLevel)
                "largeTextEnabled" -> u.copy(largeTextEnabled = v as? Boolean ?: u.largeTextEnabled)
                "highContrastEnabled" -> u.copy(highContrastEnabled = v as? Boolean ?: u.highContrastEnabled)
                "themeShadeMode" -> u.copy(themeShadeMode = v as? String ?: u.themeShadeMode)
                "themeAccentId" -> u.copy(themeAccentId = v as? String ?: u.themeAccentId)
                "ronnieSkinId" -> u.copy(ronnieSkinId = v as? String ?: u.ronnieSkinId)
                "profileIconType" -> u.copy(profileIconType = v as? String ?: u.profileIconType)
                "profileIconValue" -> u.copy(profileIconValue = v as? String ?: u.profileIconValue)
                "profileBannerType" -> u.copy(profileBannerType = v as? String ?: u.profileBannerType)
                "profileBannerValue" -> u.copy(profileBannerValue = v as? String ?: u.profileBannerValue)
                "relationshipMode" -> u.copy(relationshipMode = v as? String ?: u.relationshipMode)
                "relationshipCompanionId" -> u.copy(relationshipCompanionId = v as? String ?: u.relationshipCompanionId)
                "relationshipCustomText" -> u.copy(relationshipCustomText = v as? String ?: u.relationshipCustomText)
                "blogSubtitle" -> u.copy(blogSubtitle = v as? String ?: u.blogSubtitle)
                "aboutTitle" -> u.copy(aboutTitle = v as? String ?: u.aboutTitle)
                "hobbiesTitle" -> u.copy(hobbiesTitle = v as? String ?: u.hobbiesTitle)
                "favoritesTitle" -> u.copy(favoritesTitle = v as? String ?: u.favoritesTitle)
                "customSectionTitle" -> u.copy(customSectionTitle = v as? String ?: u.customSectionTitle)
                "customSectionBody" -> u.copy(customSectionBody = v as? String ?: u.customSectionBody)
                else -> u
            }
        }
        return u
    }

    private suspend fun persistLocked(next: InternalState) {
        stateFlow.value = next
        withContext(Dispatchers.IO) {
            try {
                val root = serializeState(next)
                val tmp = File(stateFile.parentFile, "$FILE_NAME.tmp")
                tmp.writeText(root.toString())
                if (!tmp.renameTo(stateFile)) {
                    stateFile.writeText(root.toString())
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed writing guest JSON", e)
            }
        }
    }

    private fun loadInitialState(): InternalState {
        if (!stateFile.exists()) return InternalState()
        return try {
            deserializeState(JSONObject(stateFile.readText()))
        } catch (e: Exception) {
            Log.w(TAG, "Failed reading guest JSON, starting clean", e)
            InternalState()
        }
    }

    private fun serializeState(s: InternalState): JSONObject = JSONObject().apply {
        s.user?.let { u ->
            put("user", JSONObject().apply {
                put("userId", u.userId)
                put("displayName", u.displayName)
                put("username", u.username)
                put("bioStatus", u.bioStatus)
                put("pronouns", u.pronouns)
                put("aboutMe", u.aboutMe)
                put("hobbies", u.hobbies)
                put("favorites", u.favorites)
                put("favoriteCharacterId", u.favoriteCharacterId)
                put("profileThemeId", u.profileThemeId)
                put("activeCompanionId", u.activeCompanionId)
                put("equippedOutfitId", u.equippedOutfitId)
                put("equippedHairId", u.equippedHairId)
                put("equippedTopId", u.equippedTopId)
                put("equippedBottomId", u.equippedBottomId)
                put("equippedShoesId", u.equippedShoesId)
                put("equippedAccessoryId", u.equippedAccessoryId)
                put("bedFurnitureId", u.bedFurnitureId)
                put("wallFurnitureId", u.wallFurnitureId)
                put("plantFurnitureId", u.plantFurnitureId)
                put("rugFurnitureId", u.rugFurnitureId)
                put("lampFurnitureId", u.lampFurnitureId)
                put("coins", u.coins)
                put("gems", u.gems)
                put("energy", u.energy)
                put("maxEnergy", u.maxEnergy)
                put("lastEnergyEpochMs", u.lastEnergyEpochMs)
                put("playerLevel", u.playerLevel)
                put("playerXp", u.playerXp)
                put("lastDailyGiftDate", u.lastDailyGiftDate)
                put("pomodoroSessions", u.pomodoroSessions)
                put("pomodoroEndEpochMs", u.pomodoroEndEpochMs)
                put("pomodoroMode", u.pomodoroMode)
                put("unlockedOutfits", JSONArray(u.unlockedOutfits))
                put("unlockedFurniture", JSONArray(u.unlockedFurniture))
                put("unlockedCGs", JSONArray(u.unlockedCGs))
                put("unlockedTitles", JSONArray(u.unlockedTitles))
                put("equippedTitle", u.equippedTitle)
                put("redeemedCodes", JSONArray(u.redeemedCodes))
                put("soundEnabled", u.soundEnabled)
                put("animationsEnabled", u.animationsEnabled)
                put("showRonnie", u.showRonnie)
                put("showCompanion", u.showCompanion)
                put("companionOutfits", JSONArray(u.companionOutfits))
                put("unlockedStickers", JSONArray(u.unlockedStickers))
                put("placedStickers", JSONArray(u.placedStickers))
                put("preferredCurrencyId", u.preferredCurrencyId)
                put("volumeLevel", u.volumeLevel)
                put("largeTextEnabled", u.largeTextEnabled)
                put("highContrastEnabled", u.highContrastEnabled)
                put("themeShadeMode", u.themeShadeMode)
                put("themeAccentId", u.themeAccentId)
                put("ronnieSkinId", u.ronnieSkinId)
                put("profileIconType", u.profileIconType)
                put("profileIconValue", u.profileIconValue)
                put("profileBannerType", u.profileBannerType)
                put("profileBannerValue", u.profileBannerValue)
                put("relationshipMode", u.relationshipMode)
                put("relationshipCompanionId", u.relationshipCompanionId)
                put("relationshipCustomText", u.relationshipCustomText)
                put("blogSubtitle", u.blogSubtitle)
                put("aboutTitle", u.aboutTitle)
                put("hobbiesTitle", u.hobbiesTitle)
                put("favoritesTitle", u.favoritesTitle)
                put("customSectionTitle", u.customSectionTitle)
                put("customSectionBody", u.customSectionBody)
            })
        }
        put("boardCells", JSONArray().apply {
            s.boardCells.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("row", c.row)
                    put("col", c.col)
                    put("chainId", c.chainId)
                    put("tier", c.tier)
                    put("storageSlot", c.storageSlot)
                })
            }
        })
        put("companions", JSONArray().apply {
            s.companions.forEach { cp ->
                put(JSONObject().apply {
                    put("companionId", cp.companionId)
                    put("affinityPoints", cp.affinityPoints)
                    put("affinityLevel", cp.affinityLevel)
                    put("completedEpisodes", JSONArray(cp.completedEpisodes))
                    put("unlockedBranches", JSONArray(cp.unlockedBranches))
                    put("savedChoices", JSONArray(cp.savedChoices))
                    put("trueRouteCompleted", cp.trueRouteCompleted)
                    put("specialCoins", cp.specialCoins)
                })
            }
        })
        put("orders", JSONArray().apply {
            s.orders.forEach { o ->
                put(JSONObject().apply {
                    put("id", o.id)
                    put("requesterId", o.requesterId)
                    put("specialOrder", o.specialOrder)
                    put("requiredItemKeys", JSONArray(o.requiredItemKeys))
                    put("rewardType", o.rewardType)
                    put("rewardAmount", o.rewardAmount)
                    put("affinityReward", o.affinityReward)
                    put("completed", o.completed)
                    put("templateId", o.templateId)
                    put("cooldownUntilEpochMs", o.cooldownUntilEpochMs)
                })
            }
        })
        put("notes", JSONArray().apply {
            s.notes.forEach { n ->
                put(JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("content", n.content)
                    put("pinned", n.pinned)
                })
            }
        })
        put("transactions", JSONArray().apply {
            s.transactions.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("txType", t.txType)
                    put("productId", t.productId)
                    put("gemsGranted", t.gemsGranted)
                    put("coinsGranted", t.coinsGranted)
                    put("energyGranted", t.energyGranted)
                })
            }
        })
    }

    private fun deserializeState(root: JSONObject): InternalState {
        val uObj = root.optJSONObject("user")
        val user = uObj?.let {
            val def = UserStateDoc()
            UserStateDoc(
                id = GUEST_USER_ID,
                userId = it.optString("userId", GUEST_USER_ID),
                displayName = it.optString("displayName", def.displayName),
                username = it.optString("username", def.username),
                bioStatus = it.optString("bioStatus", def.bioStatus),
                pronouns = it.optString("pronouns", def.pronouns),
                aboutMe = it.optString("aboutMe", def.aboutMe),
                hobbies = it.optString("hobbies", def.hobbies),
                favorites = it.optString("favorites", def.favorites),
                favoriteCharacterId = it.optString("favoriteCharacterId", def.favoriteCharacterId),
                profileThemeId = it.optString("profileThemeId", def.profileThemeId),
                activeCompanionId = it.optString("activeCompanionId", def.activeCompanionId),
                equippedOutfitId = it.optString("equippedOutfitId", def.equippedOutfitId),
                equippedHairId = it.optString("equippedHairId", def.equippedHairId),
                equippedTopId = it.optString("equippedTopId", def.equippedTopId),
                equippedBottomId = it.optString("equippedBottomId", def.equippedBottomId),
                equippedShoesId = it.optString("equippedShoesId", def.equippedShoesId),
                equippedAccessoryId = it.optString("equippedAccessoryId", def.equippedAccessoryId),
                bedFurnitureId = it.optString("bedFurnitureId", def.bedFurnitureId),
                wallFurnitureId = it.optString("wallFurnitureId", def.wallFurnitureId),
                plantFurnitureId = it.optString("plantFurnitureId", def.plantFurnitureId),
                rugFurnitureId = it.optString("rugFurnitureId", def.rugFurnitureId),
                lampFurnitureId = it.optString("lampFurnitureId", def.lampFurnitureId),
                coins = it.optLong("coins", def.coins),
                gems = it.optLong("gems", def.gems),
                energy = it.optLong("energy", def.energy),
                maxEnergy = it.optLong("maxEnergy", def.maxEnergy),
                lastEnergyEpochMs = it.optLong("lastEnergyEpochMs", def.lastEnergyEpochMs),
                playerLevel = it.optLong("playerLevel", def.playerLevel),
                playerXp = it.optLong("playerXp", def.playerXp),
                lastDailyGiftDate = it.optString("lastDailyGiftDate", def.lastDailyGiftDate),
                pomodoroSessions = it.optLong("pomodoroSessions", def.pomodoroSessions),
                pomodoroEndEpochMs = it.optLong("pomodoroEndEpochMs", def.pomodoroEndEpochMs),
                pomodoroMode = it.optString("pomodoroMode", def.pomodoroMode),
                unlockedOutfits = it.optStringList("unlockedOutfits", def.unlockedOutfits),
                unlockedFurniture = it.optStringList("unlockedFurniture", def.unlockedFurniture),
                unlockedCGs = it.optStringList("unlockedCGs", def.unlockedCGs),
                unlockedTitles = it.optStringList("unlockedTitles", def.unlockedTitles),
                equippedTitle = it.optString("equippedTitle", def.equippedTitle),
                redeemedCodes = it.optStringList("redeemedCodes", def.redeemedCodes),
                soundEnabled = it.optBoolean("soundEnabled", def.soundEnabled),
                animationsEnabled = it.optBoolean("animationsEnabled", def.animationsEnabled),
                showRonnie = it.optBoolean("showRonnie", def.showRonnie),
                showCompanion = it.optBoolean("showCompanion", def.showCompanion),
                companionOutfits = it.optStringList("companionOutfits", def.companionOutfits),
                unlockedStickers = it.optStringList("unlockedStickers", def.unlockedStickers),
                placedStickers = it.optStringList("placedStickers", def.placedStickers),
                preferredCurrencyId = it.optString("preferredCurrencyId", def.preferredCurrencyId),
                volumeLevel = it.optLong("volumeLevel", def.volumeLevel),
                largeTextEnabled = it.optBoolean("largeTextEnabled", def.largeTextEnabled),
                highContrastEnabled = it.optBoolean("highContrastEnabled", def.highContrastEnabled),
                themeShadeMode = it.optString("themeShadeMode", def.themeShadeMode),
                themeAccentId = it.optString("themeAccentId", def.themeAccentId),
                ronnieSkinId = it.optString("ronnieSkinId", def.ronnieSkinId),
                profileIconType = it.optString("profileIconType", def.profileIconType),
                profileIconValue = it.optString("profileIconValue", def.profileIconValue),
                profileBannerType = it.optString("profileBannerType", def.profileBannerType),
                profileBannerValue = it.optString("profileBannerValue", def.profileBannerValue),
                relationshipMode = it.optString("relationshipMode", def.relationshipMode),
                relationshipCompanionId = it.optString("relationshipCompanionId", def.relationshipCompanionId),
                relationshipCustomText = it.optString("relationshipCustomText", def.relationshipCustomText),
                blogSubtitle = it.optString("blogSubtitle", def.blogSubtitle),
                aboutTitle = it.optString("aboutTitle", def.aboutTitle),
                hobbiesTitle = it.optString("hobbiesTitle", def.hobbiesTitle),
                favoritesTitle = it.optString("favoritesTitle", def.favoritesTitle),
                customSectionTitle = it.optString("customSectionTitle", def.customSectionTitle),
                customSectionBody = it.optString("customSectionBody", def.customSectionBody)
            )
        }

        val cellsArr = root.optJSONArray("boardCells") ?: JSONArray()
        val cells = (0 until cellsArr.length()).map { i ->
            val o = cellsArr.getJSONObject(i)
            BoardCellDoc(
                id = o.optString("id"),
                row = o.optLong("row"),
                col = o.optLong("col"),
                chainId = o.optString("chainId"),
                tier = o.optLong("tier", 1L),
                storageSlot = o.optBoolean("storageSlot", false)
            )
        }

        val compArr = root.optJSONArray("companions") ?: JSONArray()
        val companions = (0 until compArr.length()).map { i ->
            val o = compArr.getJSONObject(i)
            val cid = o.optString("companionId")
            CompanionProgressDoc(
                id = cid,
                companionId = cid,
                affinityPoints = o.optLong("affinityPoints"),
                affinityLevel = o.optLong("affinityLevel", 1L),
                completedEpisodes = o.optStringList("completedEpisodes", emptyList()),
                unlockedBranches = o.optStringList("unlockedBranches", emptyList()),
                savedChoices = o.optStringList("savedChoices", emptyList()),
                trueRouteCompleted = o.optBoolean("trueRouteCompleted", false),
                specialCoins = o.optLong("specialCoins", if (cid == "jasper") 40L else 20L)
            )
        }

        val ordArr = root.optJSONArray("orders") ?: JSONArray()
        val orders = (0 until ordArr.length()).map { i ->
            val o = ordArr.getJSONObject(i)
            LoveOrderDoc(
                id = o.optString("id"),
                requesterId = o.optString("requesterId"),
                specialOrder = o.optBoolean("specialOrder", false),
                requiredItemKeys = o.optStringList("requiredItemKeys", emptyList()),
                rewardType = o.optString("rewardType", "coins"),
                rewardAmount = o.optLong("rewardAmount", 50L),
                affinityReward = o.optLong("affinityReward", 0L),
                completed = o.optBoolean("completed", false),
                templateId = o.optString("templateId", ""),
                cooldownUntilEpochMs = o.optLong("cooldownUntilEpochMs", 0L)
            )
        }

        val noteArr = root.optJSONArray("notes") ?: JSONArray()
        val notes = (0 until noteArr.length()).map { i ->
            val o = noteArr.getJSONObject(i)
            PlayerNoteDoc(
                id = o.optString("id"),
                title = o.optString("title"),
                content = o.optString("content"),
                pinned = o.optBoolean("pinned", false)
            )
        }

        val txArr = root.optJSONArray("transactions") ?: JSONArray()
        val txs = (0 until txArr.length()).map { i ->
            val o = txArr.getJSONObject(i)
            EconomyTransactionDoc(
                id = o.optString("id"),
                txType = o.optString("txType"),
                productId = o.optString("productId"),
                gemsGranted = o.optLong("gemsGranted"),
                coinsGranted = o.optLong("coinsGranted"),
                energyGranted = o.optLong("energyGranted")
            )
        }

        return InternalState(user, cells, companions, orders, notes, txs)
    }

    private fun JSONObject.optStringList(key: String, fallback: List<String>): List<String> {
        val arr = optJSONArray(key) ?: return fallback
        return (0 until arr.length()).map { arr.optString(it) }
    }

    companion object {
        const val GUEST_USER_ID = "guest_local"
        private const val FILE_NAME = "ronniepad_guest_state.json"
        private const val TAG = "LocalGuestRepo"
    }
}
