package com.example.ronniepad.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ronniepad.data.GuestSnapshot
import com.example.ronniepad.data.RonniepadDataSource
import com.example.ronniepad.data.catalog.CompanionsCatalog
import com.example.ronniepad.data.catalog.CustomizationCatalog
import com.example.ronniepad.data.catalog.MergeCatalog
import com.example.ronniepad.data.catalog.OrdersChatCatalog
import com.example.ronniepad.data.catalog.ShopCatalog
import com.example.ronniepad.data.catalog.StoriesCatalog
import com.example.ronniepad.model.BoardCellDoc
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.EconomyTransactionDoc
import com.example.ronniepad.model.FurnitureSlot
import com.example.ronniepad.model.GarmentSlot
import com.example.ronniepad.model.LoveOrderDoc
import com.example.ronniepad.model.MergeRarity
import com.example.ronniepad.model.PlayerNoteDoc
import com.example.ronniepad.model.StoryEpisodeDef
import com.example.ronniepad.model.UserStateDoc
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.random.Random

sealed interface RonniepadUiState {
    data object Loading : RonniepadUiState
    data class Ready(
        val user: UserStateDoc,
        val hasPendingSync: Boolean,
        val boardCells: List<BoardCellDoc>,
        val companions: Map<String, CompanionProgressDoc>,
        val orders: List<LoveOrderDoc>,
        val notes: List<PlayerNoteDoc>,
        val transactions: List<EconomyTransactionDoc>
    ) : RonniepadUiState
    data class Error(val message: String) : RonniepadUiState
}

enum class BoardSortOrder {
    DESCENDING, ASCENDING
}

data class OrderCompletionCelebration(
    val requesterId: String,
    val requesterName: String,
    val isLoveInterest: Boolean,
    val rewardType: String,
    val rewardAmount: Long,
    val affinityReward: Long,
    val ronnieReply: String
)

data class TrueRouteCelebration(
    val companionId: String,
    val titleAwarded: String
)

class RonniepadViewModel(
    private val repository: RonniepadDataSource,
    private val currentUserId: String,
    private val initialDisplayName: String?,
    private val guestSnapshotToMigrate: GuestSnapshot? = null,
    private val onGuestMigratedToCloud: () -> Unit = {}
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage = _toastMessage.asStateFlow()

    private val _selectedBoardCellId = MutableStateFlow<String?>(null)
    val selectedBoardCellId = _selectedBoardCellId.asStateFlow()

    private val _multiplier = MutableStateFlow(1)
    val multiplier = _multiplier.asStateFlow()

    private val _priorityChainByGen = MutableStateFlow<Map<String, String>>(emptyMap())
    val priorityChainByGen = _priorityChainByGen.asStateFlow()

    private val _boardSortOrder = MutableStateFlow(BoardSortOrder.DESCENDING)
    val boardSortOrder = _boardSortOrder.asStateFlow()

    private var toppedUpOrdersOnce = false

    private val _orderCelebration = MutableStateFlow<OrderCompletionCelebration?>(null)
    val orderCelebration = _orderCelebration.asStateFlow()

    private val _trueRouteCelebration = MutableStateFlow<TrueRouteCelebration?>(null)
    val trueRouteCelebration = _trueRouteCelebration.asStateFlow()

    private val _nowEpochMs = MutableStateFlow(System.currentTimeMillis())
    val nowEpochMs = _nowEpochMs.asStateFlow()

    private val _simplifiedBoardOverflowAlert = MutableStateFlow<String?>(null)
    val simplifiedBoardOverflowAlert = _simplifiedBoardOverflowAlert.asStateFlow()

    fun dismissSimplifiedBoardAlert() {
        _simplifiedBoardOverflowAlert.value = null
    }

    val uiState: StateFlow<RonniepadUiState> = combine(
        repository.observeUserState(currentUserId),
        repository.observeBoardCells(currentUserId),
        repository.observeCompanions(currentUserId),
        repository.observeOrders(currentUserId),
        repository.observeNotes(currentUserId),
        repository.observeTransactions(currentUserId)
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val userPair = arr[0] as Pair<UserStateDoc?, Boolean>
        @Suppress("UNCHECKED_CAST")
        val cells = arr[1] as List<BoardCellDoc>
        @Suppress("UNCHECKED_CAST")
        val compList = arr[2] as List<CompanionProgressDoc>
        @Suppress("UNCHECKED_CAST")
        val orders = arr[3] as List<LoveOrderDoc>
        @Suppress("UNCHECKED_CAST")
        val notes = arr[4] as List<PlayerNoteDoc>
        @Suppress("UNCHECKED_CAST")
        val transactions = arr[5] as List<EconomyTransactionDoc>

        val userDoc = userPair.first
        if (userDoc == null) {
            RonniepadUiState.Loading
        } else {
            RonniepadUiState.Ready(
                user = userDoc,
                hasPendingSync = userPair.second,
                boardCells = cells,
                companions = compList.associateBy { it.companionId },
                orders = orders.sortedWith(compareBy<LoveOrderDoc> { it.completed }.thenByDescending { it.specialOrder }),
                notes = notes.sortedByDescending { it.pinned },
                transactions = transactions
            )
        }
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(RonniepadUiState.Error(rootError.localizedMessage ?: "Error al sincronizar con la nube."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = RonniepadUiState.Loading
        )

    init {
        viewModelScope.launch {
            val res = repository.ensureUserInitialized(
                userId = currentUserId,
                displayName = initialDisplayName,
                guestSnapshot = guestSnapshotToMigrate
            )
            res.onSuccess { migrated ->
                if (migrated) {
                    onGuestMigratedToCloud()
                    _toastMessage.value = "¡Progreso local guardado en la nube! ☁️♡"
                } else if (guestSnapshotToMigrate != null) {
                    onGuestMigratedToCloud()
                }
            }.onFailure {
                _toastMessage.value = "Error inicializando partida: ${it.localizedMessage}"
            }
        }
        // Tick clock every second for timestamp-based Energy & Pomodoro regeneration
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _nowEpochMs.value = System.currentTimeMillis()
                syncTimestampRegenerationsIfNeeded()
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun dismissOrderCelebration() {
        _orderCelebration.value = null
    }

    fun dismissTrueRouteCelebration() {
        _trueRouteCelebration.value = null
    }

    fun setMultiplier(value: Int) {
        _multiplier.value = value.coerceIn(1, 3)
    }

    fun setPriorityChain(generatorId: String, chainId: String?) {
        val mutable = _priorityChainByGen.value.toMutableMap()
        if (chainId == null) mutable.remove(generatorId) else mutable[generatorId] = chainId
        _priorityChainByGen.value = mutable
    }

    private fun readyState(): RonniepadUiState.Ready? = uiState.value as? RonniepadUiState.Ready

    fun effectiveEnergy(user: UserStateDoc, nowMs: Long): Long {
        val cap = maxOf(user.maxEnergy, maxEnergyForLevel(user.playerLevel))
        if (user.energy >= cap || user.lastEnergyEpochMs <= 0L) return user.energy
        val elapsed = (nowMs - user.lastEnergyEpochMs).coerceAtLeast(0L)
        val regenerated = elapsed / ENERGY_INTERVAL_MS
        return (user.energy + regenerated).coerceAtMost(cap)
    }

    fun secondsToNextEnergy(user: UserStateDoc, nowMs: Long): Long {
        val cap = maxOf(user.maxEnergy, maxEnergyForLevel(user.playerLevel))
        if (effectiveEnergy(user, nowMs) >= cap || user.lastEnergyEpochMs <= 0L) return 0L
        val elapsed = (nowMs - user.lastEnergyEpochMs).coerceAtLeast(0L)
        val remainder = elapsed % ENERGY_INTERVAL_MS
        return ((ENERGY_INTERVAL_MS - remainder) / 1000L).coerceAtLeast(1L)
    }

    private fun syncTimestampRegenerationsIfNeeded() {
        val ready = readyState() ?: return
        val user = ready.user
        val nowMs = _nowEpochMs.value
        val targetCap = maxEnergyForLevel(user.playerLevel)
        val cap = maxOf(user.maxEnergy, targetCap)
        if (user.maxEnergy != targetCap) {
            viewModelScope.launch {
                repository.updateUserFields(currentUserId, mapOf("maxEnergy" to targetCap))
            }
        }
        if (user.energy < cap && user.lastEnergyEpochMs > 0L) {
            val elapsed = (nowMs - user.lastEnergyEpochMs).coerceAtLeast(0L)
            val gained = elapsed / ENERGY_INTERVAL_MS
            if (gained >= 1L) {
                val newEnergy = (user.energy + gained).coerceAtMost(cap)
                val newEpoch = user.lastEnergyEpochMs + (gained * ENERGY_INTERVAL_MS)
                viewModelScope.launch {
                    repository.updateUserFields(
                        currentUserId,
                        mapOf(
                            "energy" to newEnergy,
                            "maxEnergy" to targetCap,
                            "lastEnergyEpochMs" to newEpoch
                        )
                    )
                }
            }
        }
        // Ensure active orders always maintain 2 Love Interests + 3 NPCs = 5 max active orders
        if (!toppedUpOrdersOnce) {
            val active = ready.orders.filter { !it.completed }
            val missingBoys = (MAX_BOY_ORDERS - active.count { it.specialOrder }).coerceAtLeast(0)
            val missingNpcs = (MAX_NPC_ORDERS - active.count { !it.specialOrder }).coerceAtLeast(0)
            if (missingBoys > 0 || missingNpcs > 0) {
                toppedUpOrdersOnce = true
                val toAdd = buildList {
                    repeat(missingBoys) { add(OrdersChatCatalog.generateOrder(isLoveInterest = true)) }
                    repeat(missingNpcs) { add(OrdersChatCatalog.generateOrder(isLoveInterest = false)) }
                }
                viewModelScope.launch {
                    repository.addMissingOrders(currentUserId, toAdd)
                }
            } else if (active.isNotEmpty()) {
                toppedUpOrdersOnce = true
            }
        }
        // Complete Pomodoro automatically if end timestamp reached
        if (user.pomodoroEndEpochMs in 1..nowMs) {
            val wasStudy = user.pomodoroMode == "study"
            val nextSessions = if (wasStudy) user.pomodoroSessions + 1 else user.pomodoroSessions
            val bonusCoins = if (wasStudy) user.coins + 25L else user.coins
            viewModelScope.launch {
                repository.updateUserFields(
                    currentUserId,
                    mapOf(
                        "pomodoroEndEpochMs" to 0L,
                        "pomodoroSessions" to nextSessions,
                        "coins" to bonusCoins
                    )
                )
                if (wasStudy) {
                    _toastMessage.value = "¡Sesión Pomodoro completada! +25 monedas ♡"
                }
            }
        }
    }

    // --- MY ROOM & CUSTOMIZATION ---

    fun selectActiveCompanion(companionId: String) {
        viewModelScope.launch {
            repository.updateUserFields(currentUserId, mapOf("activeCompanionId" to companionId))
        }
    }

    fun equipOutfitBundle(outfitId: String) {
        val outfit = CustomizationCatalog.outfitById(outfitId) ?: return
        val ready = readyState() ?: return
        if (outfitId !in ready.user.unlockedOutfits) {
            _toastMessage.value = "Desbloquea este conjunto en la Tienda o completando su ruta."
            return
        }
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf(
                    "equippedOutfitId" to outfit.id,
                    "equippedHairId" to outfit.hairId,
                    "equippedTopId" to outfit.topId,
                    "equippedBottomId" to outfit.bottomId,
                    "equippedShoesId" to outfit.shoesId,
                    "equippedAccessoryId" to outfit.accessoryId
                )
            )
        }
    }

    fun equipIndividualGarment(slot: GarmentSlot, garmentId: String) {
        val field = when (slot) {
            GarmentSlot.HAIR -> "equippedHairId"
            GarmentSlot.TOP -> "equippedTopId"
            GarmentSlot.BOTTOM -> "equippedBottomId"
            GarmentSlot.SHOES -> "equippedShoesId"
            GarmentSlot.ACCESSORY -> "equippedAccessoryId"
        }
        viewModelScope.launch {
            // Master Prompt §5: changing an individual garment switches outfit state to custom
            repository.updateUserFields(
                currentUserId,
                mapOf(
                    "equippedOutfitId" to "custom",
                    field to garmentId
                )
            )
        }
    }

    fun equipFurniture(slot: FurnitureSlot, furnitureId: String) {
        val ready = readyState() ?: return
        if (furnitureId != "none" && furnitureId !in ready.user.unlockedFurniture) {
            _toastMessage.value = "Desbloquea este mueble primero en la Tienda o Stories."
            return
        }
        val field = when (slot) {
            FurnitureSlot.BED -> "bedFurnitureId"
            FurnitureSlot.WALL -> "wallFurnitureId"
            FurnitureSlot.PLANT -> "plantFurnitureId"
            FurnitureSlot.RUG -> "rugFurnitureId"
            FurnitureSlot.LAMP -> "lampFurnitureId"
        }
        viewModelScope.launch {
            repository.updateUserFields(currentUserId, mapOf(field to furnitureId))
        }
    }

    fun toggleRonnieVisibility() {
        val ready = readyState() ?: return
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf("showRonnie" to !ready.user.showRonnie)
            )
        }
    }

    fun toggleCompanionVisibility() {
        val ready = readyState() ?: return
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf("showCompanion" to !ready.user.showCompanion)
            )
        }
    }

    fun equipCompanionOutfit(companionId: String, outfitId: String) {
        val ready = readyState() ?: return
        val allowed = CustomizationCatalog.outfitsForCompanion(companionId).any { it.id == outfitId }
        if (!allowed) return
        val prefix = "$companionId:"
        val next = ready.user.companionOutfits
            .filterNot { it.startsWith(prefix) }
            .plus("$companionId:$outfitId")
            .take(30)
        viewModelScope.launch {
            repository.updateUserFields(currentUserId, mapOf("companionOutfits" to next))
        }
    }

    fun placeStickerInRoom(stickerId: String) {
        val ready = readyState() ?: return
        if (stickerId !in ready.user.unlockedStickers) {
            _toastMessage.value = "Desbloquea este sticker primero en la Tienda."
            return
        }
        val current = CustomizationCatalog.parsePlacedStickers(ready.user.placedStickers)
        if (current.size >= 35) {
            _toastMessage.value = "Límite de stickers en la habitación alcanzado (35)."
            return
        }
        val pid = "p_${System.currentTimeMillis() % 100000}_${Random.nextInt(10, 99)}"
        val offset = ((current.size % 5) - 2) * 0.08f
        val added = com.example.ronniepad.model.PlacedSticker(
            placementId = pid,
            stickerId = stickerId,
            xRatio = (0.50f + offset).coerceIn(0.12f, 0.88f),
            yRatio = 0.72f
        )
        val encoded = (current + added).map { CustomizationCatalog.encodePlacedSticker(it) }
        viewModelScope.launch {
            repository.updateUserFields(currentUserId, mapOf("placedStickers" to encoded))
            _toastMessage.value = "¡Sticker colocado! Arrástralo libremente por la habitación ♡"
        }
    }

    fun movePlacedSticker(placementId: String, xRatio: Float, yRatio: Float) {
        val ready = readyState() ?: return
        val current = CustomizationCatalog.parsePlacedStickers(ready.user.placedStickers)
        val updated = current.map { p ->
            if (p.placementId == placementId) {
                p.copy(xRatio = xRatio.coerceIn(0.08f, 0.92f), yRatio = yRatio.coerceIn(0.12f, 0.90f))
            } else p
        }
        val encoded = updated.map { CustomizationCatalog.encodePlacedSticker(it) }
        viewModelScope.launch {
            repository.updateUserFields(currentUserId, mapOf("placedStickers" to encoded))
        }
    }

    fun removePlacedSticker(placementId: String) {
        val ready = readyState() ?: return
        val current = CustomizationCatalog.parsePlacedStickers(ready.user.placedStickers)
        val encoded = current.filterNot { it.placementId == placementId }
            .map { CustomizationCatalog.encodePlacedSticker(it) }
        viewModelScope.launch {
            repository.updateUserFields(currentUserId, mapOf("placedStickers" to encoded))
            _toastMessage.value = "Sticker guardado de vuelta en el armario ♡"
        }
    }

    fun interactWithCompanion(companionId: String) {
        val ready = readyState() ?: return
        val prog = ready.companions[companionId] ?: CompanionProgressDoc(companionId = companionId)
        val nextPoints = prog.affinityPoints + 5L
        val nextLevel = computeAffinityLevel(nextPoints)
        viewModelScope.launch {
            repository.saveCompanionProgress(
                currentUserId,
                prog.copy(affinityPoints = nextPoints, affinityLevel = nextLevel)
            )
        }
    }

    fun addCompanionAffinity(companionId: String, amount: Long, notify: Boolean = true) {
        val ready = readyState() ?: return
        val prog = ready.companions[companionId] ?: CompanionProgressDoc(companionId = companionId)
        val nextPoints = prog.affinityPoints + amount.coerceAtLeast(1L)
        val nextLevel = computeAffinityLevel(nextPoints)
        val leveledUp = nextLevel > prog.affinityLevel
        val comp = CompanionsCatalog.byId(companionId)
        viewModelScope.launch {
            repository.saveCompanionProgress(
                currentUserId,
                prog.copy(affinityPoints = nextPoints, affinityLevel = nextLevel)
            )
            if (notify) {
                if (leveledUp) {
                    showToast("¡Subiste a Nivel $nextLevel de Afinidad con ${comp.name}! ♡")
                } else {
                    showToast("+$amount de Afinidad con ${comp.name} ♡")
                }
            }
        }
    }

    fun giftBoardItemToCompanion(cell: BoardCellDoc, companionId: String) {
        val ready = readyState() ?: return
        val comp = CompanionsCatalog.byId(companionId)
        val prog = ready.companions[companionId] ?: CompanionProgressDoc(companionId = companionId)
        val baseAffinity = cell.tier * 8L
        val bonus = if (cell.chainId == comp.favoriteChainId) 10L else 0L
        val gained = baseAffinity + bonus
        val nextPoints = prog.affinityPoints + gained
        val nextLevel = computeAffinityLevel(nextPoints)
        viewModelScope.launch {
            repository.deleteBoardCell(currentUserId, cell.id)
            repository.saveCompanionProgress(
                currentUserId,
                prog.copy(affinityPoints = nextPoints, affinityLevel = nextLevel)
            )
        }
    }

    // --- MERGE 7x9 BOARD & STORAGE ---

    fun generateFrom(generatorId: String, simplified: Boolean = false) {
        val ready = readyState() ?: return
        val mult = _multiplier.value
        val nowMs = System.currentTimeMillis()
        val currentEnergy = effectiveEnergy(ready.user, nowMs)
        if (currentEnergy < mult) {
            _toastMessage.value = "¡Sin energía suficiente! Mira un anuncio opcional o espera la recarga."
            return
        }
        val activeRows = if (simplified) SIMPLIFIED_ROWS else BOARD_ROWS
        val activeCols = if (simplified) SIMPLIFIED_COLS else BOARD_COLS
        val gen = MergeCatalog.generatorById(generatorId)
        val boardCells = ready.boardCells.filter { !it.storageSlot }
        val occupied = boardCells.map { it.row.toInt() to it.col.toInt() }.toSet()
        val freePositions = buildList {
            for (r in 0 until activeRows) {
                for (c in 0 until activeCols) {
                    if ((r to c) !in occupied) add(r to c)
                }
            }
        }
        if (freePositions.isEmpty()) {
            _toastMessage.value = if (simplified) {
                "El tablero simplificado está lleno. ¡Fusiona, guarda en almacén o vuelve al modo completo!"
            } else {
                "El tablero está lleno. ¡Fusiona, guarda en almacén o vende objetos!"
            }
            return
        }
        val countToSpawn = mult.coerceAtMost(freePositions.size)
        val priorityChain = _priorityChainByGen.value[generatorId]
        val spawned = mutableListOf<BoardCellDoc>()
        freePositions.shuffled().take(countToSpawn).forEach { (r, c) ->
            val chainId = if (priorityChain != null && Random.nextFloat() < 0.70f) {
                priorityChain
            } else {
                gen.chainIds.random()
            }
            val tier = rollTierForMultiplier(mult, MergeCatalog.maxTier(chainId))
            spawned.add(
                BoardCellDoc(
                    id = "r${r}_c${c}",
                    row = r.toLong(),
                    col = c.toLong(),
                    chainId = chainId,
                    tier = tier.toLong(),
                    storageSlot = false
                )
            )
        }

        val newEnergy = (currentEnergy - countToSpawn).coerceAtLeast(0L)
        val nextXp = ready.user.playerXp + (countToSpawn * 5L)
        val (newLvl, remXp) = applyXp(ready.user.playerLevel, nextXp)
        val newMaxEnergy = maxEnergyForLevel(newLvl)
        val levelUpBonus = if (newLvl > ready.user.playerLevel) (newLvl - ready.user.playerLevel) * 10L else 0L

        viewModelScope.launch {
            repository.commitBoardBatch(
                userId = currentUserId,
                writes = spawned,
                deletes = emptyList(),
                userUpdates = mapOf(
                    "energy" to (newEnergy + levelUpBonus).coerceAtMost(1000L),
                    "maxEnergy" to newMaxEnergy,
                    "lastEnergyEpochMs" to nowMs,
                    "playerLevel" to newLvl,
                    "playerXp" to remXp
                )
            )
            if (newLvl > ready.user.playerLevel) {
                _toastMessage.value = "¡Subiste a Nivel $newLvl! Energía máxima: $newMaxEnergy (+10%) ⚡♡"
            }
        }
    }

    private fun rollTierForMultiplier(mult: Int, maxTier: Int): Int {
        val roll = Random.nextInt(100)
        val base = when {
            roll < 55 -> 1 // Common 55%
            roll < 82 -> 2 // Uncommon 27%
            roll < 96 -> 3 // Rare 14%
            else -> 4      // Special 4%
        }
        val boosted = if (mult == 3 && base == 1) 2 else base
        return boosted.coerceAtMost(maxTier)
    }

    fun storageSlotIndex(cell: BoardCellDoc): Int =
        cell.id.removePrefix("s_").toIntOrNull()
            ?: (cell.row.toInt() * BOARD_COLS + cell.col.toInt())

    fun onCellTapped(row: Int, col: Int, isStorage: Boolean) {
        val ready = readyState() ?: return
        val capacity = storageCapacityForLevel(ready.user.playerLevel)
        if (isStorage && col !in 0 until capacity) return

        val targetId = if (isStorage) "s_$col" else "r${row}_c${col}"
        val selectedId = _selectedBoardCellId.value
        val cellsById = ready.boardCells.associateBy { it.id }
        val targetCell = cellsById[targetId]

        if (selectedId == null) {
            if (targetCell != null) _selectedBoardCellId.value = targetId
            return
        }
        if (selectedId == targetId) {
            _selectedBoardCellId.value = null
            return
        }
        val sourceCell = cellsById[selectedId]
        if (sourceCell == null) {
            _selectedBoardCellId.value = targetCell?.id
            return
        }

        _selectedBoardCellId.value = null

        // Empty destination: move item between board and storage (or within either)
        if (targetCell == null) {
            val storedRow = if (isStorage) (col / BOARD_COLS).toLong() else row.toLong()
            val storedCol = if (isStorage) (col % BOARD_COLS).toLong() else col.toLong()
            val moved = sourceCell.copy(
                id = targetId,
                row = storedRow,
                col = storedCol,
                storageSlot = isStorage
            )
            viewModelScope.launch {
                repository.commitBoardBatch(
                    userId = currentUserId,
                    writes = listOf(moved),
                    deletes = listOf(sourceCell.id)
                )
            }
            return
        }

        // Same chain & same tier & below maxTier -> MERGE!
        val maxTier = MergeCatalog.maxTier(sourceCell.chainId)
        if (!isStorage &&
            sourceCell.chainId == targetCell.chainId &&
            sourceCell.tier == targetCell.tier &&
            sourceCell.tier < maxTier
        ) {
            val nextTier = sourceCell.tier + 1L
            val merged = targetCell.copy(tier = nextTier)
            val xpGain = nextTier * 10L
            val (newLvl, remXp) = applyXp(ready.user.playerLevel, ready.user.playerXp + xpGain)
            val newMaxEnergy = maxEnergyForLevel(newLvl)
            val tierName = MergeCatalog.tierDef(sourceCell.chainId, nextTier.toInt())?.name ?: "Objeto"
            viewModelScope.launch {
                repository.commitBoardBatch(
                    userId = currentUserId,
                    writes = listOf(merged),
                    deletes = listOf(sourceCell.id),
                    userUpdates = mapOf(
                        "playerLevel" to newLvl,
                        "playerXp" to remXp,
                        "maxEnergy" to newMaxEnergy
                    )
                )
                _toastMessage.value = if (newLvl > ready.user.playerLevel) {
                    val newStorage = storageCapacityForLevel(newLvl)
                    "¡Fusión: $tierName y Nivel $newLvl! Almacén: $newStorage espacios y Energía máx: $newMaxEnergy ⚡♡"
                } else {
                    "¡Fusión! Descubriste: $tierName ✨"
                }
            }
        } else {
            // Switch selection to tapped item
            _selectedBoardCellId.value = targetCell.id
        }
    }

    fun onBoardItemDragged(
        sourceRow: Int,
        sourceCol: Int,
        targetRow: Int,
        targetCol: Int,
        simplified: Boolean = false
    ) {
        val ready = readyState() ?: return
        val activeRows = if (simplified) SIMPLIFIED_ROWS else BOARD_ROWS
        val activeCols = if (simplified) SIMPLIFIED_COLS else BOARD_COLS
        val clampedTargetRow = targetRow.coerceIn(0, activeRows - 1)
        val clampedTargetCol = targetCol.coerceIn(0, activeCols - 1)
        if (clampedTargetRow == sourceRow && clampedTargetCol == sourceCol) return

        val sourceId = "r${sourceRow}_c${sourceCol}"
        val targetId = "r${clampedTargetRow}_c${clampedTargetCol}"
        val cellsById = ready.boardCells.associateBy { it.id }
        val sourceCell = cellsById[sourceId] ?: return
        val targetCell = cellsById[targetId]
        _selectedBoardCellId.value = null

        // 1. Empty destination -> move there directly
        if (targetCell == null) {
            val moved = sourceCell.copy(
                id = targetId,
                row = clampedTargetRow.toLong(),
                col = clampedTargetCol.toLong(),
                storageSlot = false
            )
            viewModelScope.launch {
                repository.commitBoardBatch(
                    userId = currentUserId,
                    writes = listOf(moved),
                    deletes = listOf(sourceCell.id)
                )
            }
            return
        }

        // 2. Same chain & same tier & below maxTier -> MERGE!
        val maxTier = MergeCatalog.maxTier(sourceCell.chainId)
        if (sourceCell.chainId == targetCell.chainId &&
            sourceCell.tier == targetCell.tier &&
            sourceCell.tier < maxTier
        ) {
            val nextTier = sourceCell.tier + 1L
            val merged = targetCell.copy(tier = nextTier)
            val xpGain = nextTier * 10L
            val (newLvl, remXp) = applyXp(ready.user.playerLevel, ready.user.playerXp + xpGain)
            val newMaxEnergy = maxEnergyForLevel(newLvl)
            val tierName = MergeCatalog.tierDef(sourceCell.chainId, nextTier.toInt())?.name ?: "Objeto"
            viewModelScope.launch {
                repository.commitBoardBatch(
                    userId = currentUserId,
                    writes = listOf(merged),
                    deletes = listOf(sourceCell.id),
                    userUpdates = mapOf(
                        "playerLevel" to newLvl,
                        "playerXp" to remXp,
                        "maxEnergy" to newMaxEnergy
                    )
                )
                _toastMessage.value = if (newLvl > ready.user.playerLevel) {
                    val newStorage = storageCapacityForLevel(newLvl)
                    "¡Fusión: $tierName y Nivel $newLvl! Almacén: $newStorage espacios y Energía máx: $newMaxEnergy ⚡♡"
                } else {
                    "¡Fusión! Descubriste: $tierName ✨"
                }
            }
            return
        }

        // 3. Mismatch -> place on nearest free cell to drop position (or snap back to origin if origin is closest/only free)
        val occupied = ready.boardCells
            .filter { !it.storageSlot && it.id != sourceCell.id }
            .map { it.row.toInt() to it.col.toInt() }
            .toSet()

        var bestPos = sourceRow to sourceCol
        var bestDistSq = (sourceRow - clampedTargetRow) * (sourceRow - clampedTargetRow) +
            (sourceCol - clampedTargetCol) * (sourceCol - clampedTargetCol)

        for (r in 0 until activeRows) {
            for (c in 0 until activeCols) {
                if ((r to c) !in occupied) {
                    val distSq = (r - clampedTargetRow) * (r - clampedTargetRow) +
                        (c - clampedTargetCol) * (c - clampedTargetCol)
                    if (distSq < bestDistSq) {
                        bestDistSq = distSq
                        bestPos = r to c
                    }
                }
            }
        }

        if (bestPos != (sourceRow to sourceCol)) {
            val (freeR, freeC) = bestPos
            val moved = sourceCell.copy(
                id = "r${freeR}_c${freeC}",
                row = freeR.toLong(),
                col = freeC.toLong(),
                storageSlot = false
            )
            viewModelScope.launch {
                repository.commitBoardBatch(
                    userId = currentUserId,
                    writes = listOf(moved),
                    deletes = listOf(sourceCell.id)
                )
            }
        }
    }

    fun moveSelectedToFirstFreeStorage() {
        val ready = readyState() ?: return
        val selId = _selectedBoardCellId.value ?: return
        val cell = ready.boardCells.firstOrNull { it.id == selId && !it.storageSlot } ?: return
        val capacity = storageCapacityForLevel(ready.user.playerLevel)
        val usedIndices = ready.boardCells.filter { it.storageSlot }.map { storageSlotIndex(it) }.toSet()
        val freeSlot = (0 until capacity).firstOrNull { it !in usedIndices }
        if (freeSlot == null) {
            _toastMessage.value = "El Almacén está lleno ($capacity/$capacity). ¡Sube de nivel para +3 espacios!"
            return
        }
        _selectedBoardCellId.value = null
        val stored = cell.copy(
            id = "s_$freeSlot",
            row = (freeSlot / BOARD_COLS).toLong(),
            col = (freeSlot % BOARD_COLS).toLong(),
            storageSlot = true
        )
        viewModelScope.launch {
            repository.commitBoardBatch(
                userId = currentUserId,
                writes = listOf(stored),
                deletes = listOf(cell.id)
            )
            _toastMessage.value = "Guardado en Almacén (espacio ${freeSlot + 1}) 🎒"
        }
    }

    fun sellSelectedItem() {
        val ready = readyState() ?: return
        val selId = _selectedBoardCellId.value ?: return
        val cell = ready.boardCells.firstOrNull { it.id == selId } ?: return
        val coinGain = (MergeCatalog.tierDef(cell.chainId, cell.tier.toInt())?.sellCoins ?: 5).toLong()
        _selectedBoardCellId.value = null
        viewModelScope.launch {
            repository.commitBoardBatch(
                userId = currentUserId,
                writes = emptyList(),
                deletes = listOf(cell.id),
                userUpdates = mapOf("coins" to (ready.user.coins + coinGain))
            )
            _toastMessage.value = "+$coinGain monedas al vender objeto."
        }
    }

    fun toggleSimplifiedBoard(
        currentlySimplified: Boolean,
        onApplyMode: (Boolean) -> Unit
    ) {
        if (currentlySimplified) {
            onApplyMode(false)
            _toastMessage.value = "Volviste al tablero completo (7×9) ♡"
            return
        }
        val ready = readyState() ?: return
        val overflowItems = ready.boardCells
            .filter { !it.storageSlot && (it.row >= SIMPLIFIED_ROWS || it.col >= SIMPLIFIED_COLS) }
            .sortedWith(compareBy({ it.row }, { it.col }))

        if (overflowItems.isEmpty()) {
            onApplyMode(true)
            _toastMessage.value = "Tablero simplificado (5×6) activado ✨"
            return
        }

        val capacity = storageCapacityForLevel(ready.user.playerLevel)
        val usedIndices = ready.boardCells
            .filter { it.storageSlot }
            .map { storageSlotIndex(it) }
            .toSet()
        val freeSlots = (0 until capacity).filter { it !in usedIndices }

        if (freeSlots.size < overflowItems.size) {
            val missing = overflowItems.size - freeSlots.size
            _simplifiedBoardOverflowAlert.value =
                "No es posible pasar al modo de tablero simplificado porque tienes ${overflowItems.size} " +
                    "objeto(s) en los espacios que se quitarían y solo ${freeSlots.size} espacio(s) libre(s) en el Almacén.\n\n" +
                    "Por favor limpia, fusiona o vende al menos $missing espacio(s) del tablero primero ♡"
            return
        }

        val writes = overflowItems.mapIndexed { idx, cell ->
            val slot = freeSlots[idx]
            cell.copy(
                id = "s_$slot",
                row = (slot / BOARD_COLS).toLong(),
                col = (slot % BOARD_COLS).toLong(),
                storageSlot = true
            )
        }
        val deletes = overflowItems.map { it.id }
        _selectedBoardCellId.value = null
        viewModelScope.launch {
            repository.commitBoardBatch(
                userId = currentUserId,
                writes = writes,
                deletes = deletes
            )
            onApplyMode(true)
            _toastMessage.value = "Modo simplificado activado · ${overflowItems.size} objeto(s) movidos al Almacén 🎒"
        }
    }

    fun organizeBoard(simplified: Boolean = false) {
        val ready = readyState() ?: return
        val currentOrder = _boardSortOrder.value
        val nextOrder = if (currentOrder == BoardSortOrder.DESCENDING) {
            BoardSortOrder.ASCENDING
        } else {
            BoardSortOrder.DESCENDING
        }
        _boardSortOrder.value = nextOrder

        val activeCols = if (simplified) SIMPLIFIED_COLS else BOARD_COLS
        val activeCapacity = if (simplified) SIMPLIFIED_ROWS * SIMPLIFIED_COLS else BOARD_ROWS * BOARD_COLS
        val chainRank = MergeCatalog.chains.mapIndexed { idx, c -> c.id to idx }.toMap()
        val boardItems = ready.boardCells
            .filter { !it.storageSlot }
            .sortedWith(
                compareBy<BoardCellDoc> { chainRank[it.chainId] ?: 999 }
                    .thenBy { if (currentOrder == BoardSortOrder.DESCENDING) -it.tier else it.tier }
            )
        if (boardItems.isEmpty()) return
        if (simplified && boardItems.size > activeCapacity) {
            _toastMessage.value = "Primero libera espacios para organizar dentro del tablero simplificado."
            return
        }
        val oldIds = boardItems.map { it.id }
        val newCells = boardItems.mapIndexed { idx, item ->
            val r = idx / activeCols
            val c = idx % activeCols
            item.copy(id = "r${r}_c${c}", row = r.toLong(), col = c.toLong(), storageSlot = false)
        }
        _selectedBoardCellId.value = null
        val orderLabel = if (currentOrder == BoardSortOrder.DESCENDING) "Mayor → Menor" else "Menor → Mayor"
        viewModelScope.launch {
            repository.commitBoardBatch(
                userId = currentUserId,
                writes = newCells,
                deletes = oldIds.filter { old -> newCells.none { it.id == old } }
            )
            _toastMessage.value = "Tablero organizado por tipo ($orderLabel) 🪄"
        }
    }

    // --- ORDERS WITH LOVE (MAX 5: 2 CHICOS + 3 NPCS, CHAT TEMPLATES, 15 MIN REJECT COOLDOWN) ---

    fun canFulfillOrder(order: LoveOrderDoc, cells: List<BoardCellDoc>, nowMs: Long = _nowEpochMs.value): Boolean {
        if (order.completed) return false
        if (order.cooldownUntilEpochMs > nowMs) return false
        val available = cells.map { "${it.chainId}:${it.tier}" }.toMutableList()
        return order.requiredItemKeys.all { req -> available.remove(req) }
    }

    fun deliverOrder(order: LoveOrderDoc) {
        val ready = readyState() ?: return
        val nowMs = System.currentTimeMillis()
        if (order.cooldownUntilEpochMs > nowMs) {
            _toastMessage.value = "Este pedido aún está llegando. Espera a que termine la cuenta regresiva ♡"
            return
        }
        val pool = ready.boardCells.toMutableList()
        val consumedIds = mutableListOf<String>()
        for (req in order.requiredItemKeys) {
            val match = pool.firstOrNull { "${it.chainId}:${it.tier}" == req }
            if (match == null) {
                _toastMessage.value = "Aún faltan objetos en el tablero o almacén."
                return
            }
            consumedIds.add(match.id)
            pool.remove(match)
        }

        val userUpdates = mutableMapOf<String, Any>()
        when (order.rewardType) {
            "gems" -> userUpdates["gems"] = ready.user.gems + order.rewardAmount
            "coins" -> userUpdates["coins"] = ready.user.coins + order.rewardAmount
            "boy_coin" -> { /* se suma a specialCoins del chico solicitante */ }
        }
        val (newLvl, remXp) = applyXp(ready.user.playerLevel, ready.user.playerXp + 25L)
        userUpdates["playerLevel"] = newLvl
        userUpdates["playerXp"] = remXp
        userUpdates["maxEnergy"] = maxEnergyForLevel(newLvl)

        val compUpdate = if (order.specialOrder || order.rewardType == "boy_coin" || order.affinityReward > 0L) {
            val prog = ready.companions[order.requesterId] ?: CompanionProgressDoc(companionId = order.requesterId)
            val pts = prog.affinityPoints + order.affinityReward
            val addedBoyCoins = if (order.rewardType == "boy_coin") order.rewardAmount else 0L
            prog.copy(
                affinityPoints = pts,
                affinityLevel = computeAffinityLevel(pts),
                specialCoins = prog.specialCoins + addedBoyCoins
            )
        } else null

        val template = OrdersChatCatalog.resolveTemplate(order)
        val isBoy = order.specialOrder
        val reqName = if (isBoy) {
            CompanionsCatalog.byId(order.requesterId).name
        } else {
            CompanionsCatalog.npcById(order.requesterId)?.name ?: "Tu amigo"
        }
        val nextOrder = OrdersChatCatalog.generateOrder(isLoveInterest = isBoy)

        viewModelScope.launch {
            val res = repository.completeOrderAndSpawnReplacement(
                userId = currentUserId,
                completedOrderId = order.id,
                consumedCellIds = consumedIds,
                userUpdates = userUpdates,
                companionUpdate = compUpdate,
                newOrder = nextOrder
            )
            res.onSuccess {
                _orderCelebration.value = OrderCompletionCelebration(
                    requesterId = order.requesterId,
                    requesterName = reqName,
                    isLoveInterest = isBoy,
                    rewardType = order.rewardType,
                    rewardAmount = order.rewardAmount,
                    affinityReward = order.affinityReward,
                    ronnieReply = template.ronnieReplyMessage
                )
            }
        }
    }

    fun rejectOrder(order: LoveOrderDoc) {
        val nowMs = System.currentTimeMillis()
        if (order.cooldownUntilEpochMs > nowMs) return
        val replacement = OrdersChatCatalog.generateOrder(
            isLoveInterest = order.specialOrder,
            cooldownUntilEpochMs = nowMs + ORDER_REJECT_COOLDOWN_MS
        )
        viewModelScope.launch {
            repository.replaceRejectedOrder(
                userId = currentUserId,
                rejectedOrderId = order.id,
                replacementOrder = replacement
            ).onSuccess {
                _toastMessage.value = "Pedido pospuesto. Nuevo pedido disponible en 15:00 ⏳"
            }
        }
    }

    // --- STORIES & VISUAL NOVEL ---

    fun unlockStoryBranch(companionId: String, episode: StoryEpisodeDef) {
        val ready = readyState() ?: return
        val comp = CompanionsCatalog.byId(companionId)
        val prog = ready.companions[companionId] ?: CompanionProgressDoc(companionId = companionId)
        if (episode.id in prog.unlockedBranches) return
        if (prog.affinityLevel < episode.requiredAffinityLevel) {
            _toastMessage.value = "Necesitas Afinidad Nv.${episode.requiredAffinityLevel} con ${comp.name} para desbloquear este capítulo ♡"
            return
        }
        val cost = episode.unlockSpecialCoins.toLong().coerceAtLeast(0L)
        if (prog.specialCoins < cost) {
            _toastMessage.value = "Necesitas $cost ${comp.currencyEmoji} ${comp.currencyName}. Completa pedidos de ${comp.name} en Merge ♡"
            return
        }
        viewModelScope.launch {
            repository.saveCompanionProgress(
                currentUserId,
                prog.copy(
                    specialCoins = prog.specialCoins - cost,
                    unlockedBranches = (prog.unlockedBranches + episode.id).distinct()
                )
            )
            _toastMessage.value = "¡Rama desbloqueada con ${comp.currencyName}! ♡"
        }
    }

    fun recordStoryChoice(companionId: String, episodeId: String, choiceId: String, affinityDelta: Int) {
        val ready = readyState() ?: return
        val prog = ready.companions[companionId] ?: CompanionProgressDoc(companionId = companionId)
        val entry = "$episodeId:$choiceId"
        val nextPts = prog.affinityPoints + affinityDelta
        val nextChoices = (prog.savedChoices + entry).distinct().takeLast(200)
        viewModelScope.launch {
            repository.saveCompanionProgress(
                currentUserId,
                prog.copy(
                    affinityPoints = nextPts,
                    affinityLevel = computeAffinityLevel(nextPts),
                    savedChoices = nextChoices
                )
            )
        }
    }

    fun completeStoryEpisode(companionId: String, episode: StoryEpisodeDef) {
        val ready = readyState() ?: return
        val prog = ready.companions[companionId] ?: CompanionProgressDoc(companionId = companionId)
        val nextCompleted = (prog.completedEpisodes + episode.id).distinct()
        val isTrue = episode.isTrueRouteFinale || prog.trueRouteCompleted
        viewModelScope.launch {
            repository.saveCompanionProgress(
                currentUserId,
                prog.copy(
                    completedEpisodes = nextCompleted,
                    trueRouteCompleted = isTrue
                )
            )
            if (episode.isTrueRouteFinale) {
                val comp = CompanionsCatalog.byId(companionId)
                val nextCGs = (ready.user.unlockedCGs + "${companionId}_true_cg").distinct()
                val nextTitles = (ready.user.unlockedTitles + comp.trueRouteTitle).distinct()
                val nextOutfits = if (companionId == "jasper") {
                    (ready.user.unlockedOutfits + "outfit_couple_jasper").distinct()
                } else ready.user.unlockedOutfits
                val nextFurniture = if (companionId == "jasper") {
                    (ready.user.unlockedFurniture + "bed_jasper_nebula").distinct()
                } else ready.user.unlockedFurniture
                repository.updateUserFields(
                    currentUserId,
                    mapOf(
                        "unlockedCGs" to nextCGs,
                        "unlockedTitles" to nextTitles,
                        "unlockedOutfits" to nextOutfits,
                        "unlockedFurniture" to nextFurniture
                    )
                )
                _trueRouteCelebration.value = TrueRouteCelebration(companionId, comp.trueRouteTitle)
            }
        }
    }

    // --- PROFILE, BLOG, SKINS, RELATIONSHIP & THEME ---

    fun selectRonnieSkin(skinId: String) {
        val skin = CustomizationCatalog.ronnieSkinById(skinId)
        val ready = readyState() ?: return
        val updates = mutableMapOf<String, Any>("ronnieSkinId" to skin.id)
        if (ready.user.profileIconType == "skin") {
            updates["profileIconValue"] = skin.id
        }
        viewModelScope.launch {
            repository.updateUserFields(currentUserId, updates)
            _toastMessage.value = "Skin equipada: ${skin.name} ♡"
        }
    }

    fun updateProfileMedia(
        iconType: String,
        iconValue: String,
        bannerType: String,
        bannerValue: String
    ) {
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf(
                    "profileIconType" to iconType,
                    "profileIconValue" to iconValue.take(100),
                    "profileBannerType" to bannerType,
                    "profileBannerValue" to bannerValue.take(100)
                )
            )
            _toastMessage.value = "Apariencia del blog actualizada"
        }
    }

    fun updateRelationshipStatus(
        mode: String,
        companionId: String,
        customText: String
    ) {
        val ready = readyState() ?: return
        val s1Done = ready.companions[companionId]?.trueRouteCompleted == true
        val anyS1Done = ready.companions.values.any { it.trueRouteCompleted }
        val safeMode = when {
            mode == "En una relación con" && !s1Done -> "Enamorada de"
            mode == "Personalizada" && !anyS1Done -> "Soltera"
            else -> mode
        }
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf(
                    "relationshipMode" to safeMode.take(40),
                    "relationshipCompanionId" to companionId.take(40),
                    "relationshipCustomText" to customText.trim().take(120)
                )
            )
            _toastMessage.value = "Situación sentimental actualizada"
        }
    }

    private fun sanitizeUsername(raw: String): String {
        val cleaned = raw.trim()
            .removePrefix("@")
            .replace(" ", "_")
            .replace(Regex("[^A-Za-z0-9_.]"), "")
            .take(30)
        return cleaned.ifEmpty { "ronniepad" }
    }

    fun updateUsername(newUsername: String) {
        val safeUsername = sanitizeUsername(newUsername)
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf("username" to safeUsername)
            )
            _toastMessage.value = "Usuario de Myworld actualizado a @$safeUsername ♡"
        }
    }

    fun updateDisplayName(newDisplayName: String) {
        val safeName = newDisplayName.trim().ifEmpty { "Ronnie" }.take(40)
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf("displayName" to safeName)
            )
            _toastMessage.value = "Nombre del personaje actualizado a $safeName ♡"
        }
    }

    fun updateProfile(
        displayName: String,
        username: String,
        blogSubtitle: String,
        bioStatus: String,
        pronouns: String,
        aboutTitle: String,
        aboutMe: String,
        hobbiesTitle: String,
        hobbies: String,
        favoritesTitle: String,
        favorites: String,
        customSectionTitle: String,
        customSectionBody: String,
        favoriteCharacterId: String,
        equippedTitle: String
    ) {
        val safeUsername = sanitizeUsername(username)
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf(
                    "displayName" to displayName.trim().ifEmpty { "Ronnie" }.take(40),
                    "username" to safeUsername,
                    "blogSubtitle" to blogSubtitle.trim().take(80),
                    "bioStatus" to bioStatus.trim().take(120),
                    "pronouns" to pronouns.trim().take(30),
                    "aboutTitle" to aboutTitle.trim().ifEmpty { "Sobre mí" }.take(40),
                    "aboutMe" to aboutMe.trim().take(200),
                    "hobbiesTitle" to hobbiesTitle.trim().ifEmpty { "Mis pasatiempos" }.take(40),
                    "hobbies" to hobbies.trim().take(200),
                    "favoritesTitle" to favoritesTitle.trim().ifEmpty { "Mis favoritos" }.take(40),
                    "favorites" to favorites.trim().take(200),
                    "customSectionTitle" to customSectionTitle.trim().ifEmpty { "Diario del blog" }.take(40),
                    "customSectionBody" to customSectionBody.trim().take(300),
                    "favoriteCharacterId" to favoriteCharacterId,
                    "equippedTitle" to equippedTitle.take(60)
                )
            )
            _toastMessage.value = "Blog y perfil guardados"
        }
    }

    fun selectProfileTheme(themeId: String) {
        val (shade, accent) = com.example.ronniepad.ui.theme.shadeAndAccentForProfileTheme(themeId)
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf(
                    "profileThemeId" to themeId,
                    "themeShadeMode" to shade,
                    "themeAccentId" to accent
                )
            )
        }
    }

    fun selectThemeAccent(accentId: String) {
        viewModelScope.launch {
            repository.updateUserFields(currentUserId, mapOf("themeAccentId" to accentId))
        }
    }

    fun setPreferredCurrency(currencyId: String) {
        viewModelScope.launch {
            repository.updateUserFields(currentUserId, mapOf("preferredCurrencyId" to currencyId))
        }
    }

    // --- MORE: SHOP, REWARDS, ADS, POMODORO, NOTES, SETTINGS ---

    fun buyCoinShopItem(itemId: String) {
        val ready = readyState() ?: return
        val item = (ShopCatalog.coinShopItems + ShopCatalog.specialBoyShopItems)
            .firstOrNull { it.id == itemId } ?: return
        val updates = mutableMapOf<String, Any>()

        when (item.category) {
            "outfit" -> {
                if (item.targetId in ready.user.unlockedOutfits) {
                    _toastMessage.value = "Ya tienes este atuendo."
                    return
                }
                updates["unlockedOutfits"] = (ready.user.unlockedOutfits + item.targetId).distinct()
            }
            "sticker" -> {
                if (item.targetId in ready.user.unlockedStickers) {
                    _toastMessage.value = "Ya tienes este sticker en tu armario."
                    return
                }
                updates["unlockedStickers"] = (ready.user.unlockedStickers + item.targetId).distinct()
            }
            else -> {
                if (item.targetId in ready.user.unlockedFurniture) {
                    _toastMessage.value = "Ya tienes este mueble."
                    return
                }
                updates["unlockedFurniture"] = (ready.user.unlockedFurniture + item.targetId).distinct()
            }
        }

        val compId = item.currencyCompanionId
        if (compId != null) {
            val comp = CompanionsCatalog.byId(compId)
            val prog = ready.companions[compId] ?: CompanionProgressDoc(companionId = compId)
            if (prog.specialCoins < item.priceCoins) {
                _toastMessage.value = "Te faltan ${comp.currencyEmoji} ${comp.currencyName}. ¡Completa pedidos de ${comp.name}!"
                return
            }
            viewModelScope.launch {
                repository.saveCompanionProgress(
                    currentUserId,
                    prog.copy(specialCoins = prog.specialCoins - item.priceCoins)
                )
                repository.updateUserFields(currentUserId, updates)
                _toastMessage.value = "¡Desbloqueaste ${item.name} con ${comp.currencyName}! ♡"
            }
        } else {
            if (ready.user.coins < item.priceCoins) {
                _toastMessage.value = "Te faltan monedas principales para ${item.name}."
                return
            }
            updates["coins"] = (ready.user.coins - item.priceCoins)
            viewModelScope.launch {
                repository.updateUserFields(currentUserId, updates)
                _toastMessage.value = "¡Desbloqueaste ${item.name}! ♡"
            }
        }
    }

    fun creditVerifiedIapPurchase(productId: String, purchaseToken: String) {
        val ready = readyState() ?: return
        val pack = ShopCatalog.iapPacks.firstOrNull { it.productId == productId } ?: return
        val nowMs = System.currentTimeMillis()
        val currentEnergy = effectiveEnergy(ready.user, nowMs)
        viewModelScope.launch {
            repository.recordEconomyTransaction(
                userId = currentUserId,
                txId = "iap_${purchaseToken.take(40)}",
                txType = "iap",
                productId = productId,
                gemsGranted = pack.gemsAmount,
                coinsGranted = pack.coinsAmount,
                energyGranted = pack.energyAmount,
                userUpdates = mapOf(
                    "gems" to (ready.user.gems + pack.gemsAmount),
                    "coins" to (ready.user.coins + pack.coinsAmount),
                    "energy" to (currentEnergy + pack.energyAmount).coerceAtMost(500L),
                    "lastEnergyEpochMs" to nowMs
                )
            )
            _toastMessage.value = "¡Compra acreditada: ${pack.title}! ♡"
        }
    }

    fun grantRewardedAdEnergy() {
        val ready = readyState() ?: return
        val nowMs = System.currentTimeMillis()
        val currentEnergy = effectiveEnergy(ready.user, nowMs)
        val granted = 30L
        val nextEnergy = (currentEnergy + granted).coerceAtMost(500L)
        viewModelScope.launch {
            repository.recordEconomyTransaction(
                userId = currentUserId,
                txId = "ad_$nowMs",
                txType = "rewarded_ad",
                productId = "admob_energy_30",
                gemsGranted = 0L,
                coinsGranted = 0L,
                energyGranted = granted,
                userUpdates = mapOf(
                    "energy" to nextEnergy,
                    "lastEnergyEpochMs" to nowMs
                )
            )
            _toastMessage.value = "¡+30 Energía añadida! ⚡"
        }
    }

    fun claimDailyGift() {
        val ready = readyState() ?: return
        val today = LocalDate.now().toString()
        if (ready.user.lastDailyGiftDate == today) {
            _toastMessage.value = "Ya reclamaste tu regalo diario de hoy ♡"
            return
        }
        val nowMs = System.currentTimeMillis()
        val currentEnergy = effectiveEnergy(ready.user, nowMs)
        viewModelScope.launch {
            repository.recordEconomyTransaction(
                userId = currentUserId,
                txId = "daily_$today",
                txType = "daily_gift",
                productId = "daily_gift_$today",
                gemsGranted = 25L,
                coinsGranted = 150L,
                energyGranted = 20L,
                userUpdates = mapOf(
                    "lastDailyGiftDate" to today,
                    "gems" to (ready.user.gems + 25L),
                    "coins" to (ready.user.coins + 150L),
                    "energy" to (currentEnergy + 20L).coerceAtMost(500L),
                    "lastEnergyEpochMs" to nowMs
                )
            )
            _toastMessage.value = "¡Regalo diario recibido: +150 🪙, +25 💎 y +20 ⚡!"
        }
    }

    fun redeemPromoCode(rawCode: String) {
        val ready = readyState() ?: return
        val code = rawCode.trim().uppercase()
        if (code.isEmpty()) return
        if (code in ready.user.redeemedCodes) {
            _toastMessage.value = "Este código ya fue canjeado en tu cuenta."
            return
        }
        val rewards = ShopCatalog.promoCodes[code]
        if (rewards == null) {
            _toastMessage.value = "Código inválido. Prueba con RONNIEPAD o COZYGIFT ♡"
            return
        }
        val (coins, gems, energy) = rewards
        val nowMs = System.currentTimeMillis()
        val currentEnergy = effectiveEnergy(ready.user, nowMs)
        viewModelScope.launch {
            repository.recordEconomyTransaction(
                userId = currentUserId,
                txId = "code_$code",
                txType = "redeem_code",
                productId = code,
                gemsGranted = gems,
                coinsGranted = coins,
                energyGranted = energy,
                userUpdates = mapOf(
                    "redeemedCodes" to (ready.user.redeemedCodes + code),
                    "coins" to (ready.user.coins + coins),
                    "gems" to (ready.user.gems + gems),
                    "energy" to (currentEnergy + energy).coerceAtMost(500L),
                    "lastEnergyEpochMs" to nowMs
                )
            )
            _toastMessage.value = "¡Código $code canjeado! +$coins 🪙 +$gems 💎 +$energy ⚡"
        }
    }

    fun startOrStopPomodoro(mode: String) {
        val ready = readyState() ?: return
        val nowMs = System.currentTimeMillis()
        if (ready.user.pomodoroEndEpochMs > nowMs) {
            viewModelScope.launch {
                repository.updateUserFields(currentUserId, mapOf("pomodoroEndEpochMs" to 0L))
            }
        } else {
            val minutes = when (mode) {
                "short_break" -> 5L
                "long_break" -> 15L
                else -> 25L
            }
            viewModelScope.launch {
                repository.updateUserFields(
                    currentUserId,
                    mapOf(
                        "pomodoroMode" to mode,
                        "pomodoroEndEpochMs" to (nowMs + minutes * 60_000L)
                    )
                )
            }
        }
    }

    fun setPomodoroMode(mode: String) {
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf("pomodoroMode" to mode, "pomodoroEndEpochMs" to 0L)
            )
        }
    }

    fun addNote(title: String, content: String, onCreated: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.addNote(currentUserId, title, content)
                .onSuccess { noteId -> onCreated(noteId) }
                .onFailure { _toastMessage.value = it.localizedMessage }
        }
    }

    fun togglePinNote(note: PlayerNoteDoc) {
        viewModelScope.launch {
            repository.updateNote(currentUserId, note.id, note.title, note.content, !note.pinned)
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(currentUserId, noteId)
        }
    }

    fun updateSettings(
        soundEnabled: Boolean,
        animationsEnabled: Boolean,
        volumeLevel: Long,
        largeTextEnabled: Boolean,
        highContrastEnabled: Boolean,
        themeShadeMode: String,
        themeAccentId: String
    ) {
        viewModelScope.launch {
            repository.updateUserFields(
                currentUserId,
                mapOf(
                    "soundEnabled" to soundEnabled,
                    "animationsEnabled" to animationsEnabled,
                    "volumeLevel" to volumeLevel.coerceIn(0L, 100L),
                    "largeTextEnabled" to largeTextEnabled,
                    "highContrastEnabled" to highContrastEnabled,
                    "themeShadeMode" to themeShadeMode,
                    "themeAccentId" to themeAccentId
                )
            )
        }
    }

    private fun computeAffinityLevel(points: Long): Long =
        ((points / 50L) + 1L).coerceIn(1L, 100L)

    fun maxEnergyForLevel(level: Long): Long {
        val clamped = level.coerceIn(1L, MAX_PLAYER_LEVEL)
        return 100L + (clamped - 1L) * 10L
    }

    private fun applyXp(currentLevel: Long, totalXp: Long): Pair<Long, Long> {
        var lvl = currentLevel.coerceIn(1L, MAX_PLAYER_LEVEL)
        var xp = totalXp
        while (lvl < MAX_PLAYER_LEVEL && xp >= lvl * 100L) {
            xp -= lvl * 100L
            lvl += 1L
        }
        return lvl to xp.coerceAtMost(1_000_000L)
    }

    fun storageCapacityForLevel(level: Long): Int {
        val clamped = level.coerceIn(1L, MAX_PLAYER_LEVEL)
        return BASE_STORAGE_SLOTS + ((clamped - 1L).toInt() * STORAGE_SLOTS_PER_LEVEL)
    }

    companion object {
        const val BOARD_ROWS = 9
        const val BOARD_COLS = 7
        const val SIMPLIFIED_ROWS = 6
        const val SIMPLIFIED_COLS = 5
        const val BASE_STORAGE_SLOTS = 10
        const val STORAGE_SLOTS_PER_LEVEL = 3
        const val ENERGY_INTERVAL_MS = 120_000L // 2 minutos por punto de energía
        const val ORDER_REJECT_COOLDOWN_MS = 15L * 60_000L // 15 minutos al rechazar un pedido
        const val MAX_PLAYER_LEVEL = 20L // Máximo actual (ampliable fácilmente en el futuro)
        const val MAX_BOY_ORDERS = 2
        const val MAX_NPC_ORDERS = 3
    }
}
