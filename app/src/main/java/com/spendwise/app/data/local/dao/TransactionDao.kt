package com.spendwise.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.spendwise.app.data.local.entity.TransactionEntity
import com.spendwise.app.models.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Update
    suspend fun update(transaction: TransactionEntity): Int

    @Query(
        "UPDATE transactions SET isDeleted = 1, updatedAt = :updatedAt " +
            "WHERE id = :id AND userId = :userId AND isDeleted = 0"
    )
    suspend fun deleteLogically(id: Long, userId: String, updatedAt: Long): Int

    @Query(
        "SELECT * FROM transactions WHERE userId = :userId AND isDeleted = 0 " +
            "ORDER BY date DESC, id DESC"
    )
    fun observeAllForUser(userId: String): Flow<List<TransactionEntity>>

    @Query(
        "SELECT * FROM transactions WHERE userId = :userId AND isDeleted = 0 " +
            "ORDER BY date DESC, id DESC LIMIT :limit"
    )
    fun observeLatestForUser(userId: String, limit: Int): Flow<List<TransactionEntity>>

    @Query(
        "SELECT * FROM transactions WHERE userId = :userId AND isDeleted = 0 " +
            "AND date >= :startDate AND date < :endDate ORDER BY date DESC, id DESC"
    )
    fun observeForPeriod(
        userId: String,
        startDate: Long,
        endDate: Long
    ): Flow<List<TransactionEntity>>

    @Query(
        "SELECT * FROM transactions WHERE userId = :userId AND isDeleted = 0 " +
            "AND (description LIKE '%' || :query || '%' " +
            "OR category LIKE '%' || :query || '%' " +
            "OR paymentMethod LIKE '%' || :query || '%') " +
            "ORDER BY date DESC, id DESC"
    )
    fun searchForUser(userId: String, query: String): Flow<List<TransactionEntity>>

    @Query(
        "SELECT COALESCE(SUM(amount), 0.0) FROM transactions " +
            "WHERE userId = :userId AND isDeleted = 0 AND type = :type " +
            "AND date >= :startDate AND date < :endDate"
    )
    fun observeTotalForPeriod(
        userId: String,
        type: TransactionType,
        startDate: Long,
        endDate: Long
    ): Flow<Double>

    @Query(
        "SELECT category, SUM(amount) AS totalAmount FROM transactions " +
            "WHERE userId = :userId AND isDeleted = 0 AND type = 'EXPENSE' " +
            "AND date >= :startDate AND date < :endDate GROUP BY category"
    )
    fun observeExpensesByCategoryForPeriod(
        userId: String,
        startDate: Long,
        endDate: Long
    ): Flow<List<CategoryExpenseTotal>>

    @Query("SELECT COUNT(*) FROM transactions WHERE userId = :userId")
    suspend fun countAllForUser(userId: String): Int

    @Transaction
    suspend fun insertDemoTransactionsIfEmpty(
        userId: String,
        transactions: List<TransactionEntity>
    ) {
        if (countAllForUser(userId) == 0) {
            insertAll(transactions)
        }
    }
}
