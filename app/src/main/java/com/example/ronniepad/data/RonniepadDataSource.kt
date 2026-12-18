package com.example.ronniepad.data

import com.example.ronniepad.model.BoardCellDoc
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.EconomyTransactionDoc
import com.example.ronniepad.model.LoveOrderDoc
import com.example.ronniepad.model.PlayerNoteDoc
import com.example.ronniepad.model.UserStateDoc
import kotlinx.coroutines.flow.Flow

data class GuestSnapshot(
    val user: UserStateDoc,
    val boardCells: List<BoardCellDoc>,
    val companions: List<CompanionProgressDoc>,
    val orders: List<LoveOrderDoc>,
    val notes: List<PlayerNoteDoc>
)

interface RonniepadDataSource {
    fun observeUserState(userId: String): Flow<Pair<UserStateDoc?, Boolean>>
    fun observeBoardCells(userId: String): Flow<List<BoardCellDoc>>
    fun observeCompanions(userId: String): Flow<List<CompanionProgressDoc>>
    fun observeOrders(userId: String): Flow<List<LoveOrderDoc>>
    fun observeNotes(userId: String): Flow<List<PlayerNoteDoc>>
    fun observeTransactions(userId: String): Flow<List<EconomyTransactionDoc>>

    suspend fun ensureUserInitialized(
        userId: String,
        displayName: String?,
        guestSnapshot: GuestSnapshot? = null
    ): Result<Boolean>

    suspend fun updateUserFields(userId: String, updates: Map<String, Any>): Result<Unit>

    suspend fun deleteBoardCell(userId: String, cellId: String): Result<Unit>

    suspend fun commitBoardBatch(
        userId: String,
        writes: List<BoardCellDoc>,
        deletes: List<String>,
        userUpdates: Map<String, Any> = emptyMap()
    ): Result<Unit>

    suspend fun saveCompanionProgress(
        userId: String,
        progress: CompanionProgressDoc
    ): Result<Unit>

    suspend fun completeOrderAndSpawnReplacement(
        userId: String,
        completedOrderId: String,
        consumedCellIds: List<String>,
        userUpdates: Map<String, Any>,
        companionUpdate: CompanionProgressDoc?,
        newOrder: LoveOrderDoc
    ): Result<Unit>

    suspend fun replaceRejectedOrder(
        userId: String,
        rejectedOrderId: String,
        replacementOrder: LoveOrderDoc
    ): Result<Unit>

    suspend fun addMissingOrders(
        userId: String,
        newOrders: List<LoveOrderDoc>
    ): Result<Unit>

    suspend fun addNote(userId: String, title: String, content: String): Result<String>

    suspend fun updateNote(
        userId: String,
        noteId: String,
        title: String,
        content: String,
        pinned: Boolean
    ): Result<Unit>

    suspend fun deleteNote(userId: String, noteId: String): Result<Unit>

    suspend fun recordEconomyTransaction(
        userId: String,
        txId: String,
        txType: String,
        productId: String,
        gemsGranted: Long,
        coinsGranted: Long,
        energyGranted: Long,
        userUpdates: Map<String, Any>
    ): Result<Unit>
}
