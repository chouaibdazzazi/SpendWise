package com.spendwise.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.spendwise.app.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: BudgetEntity): Long

    @Query(
        "UPDATE budgets SET isDeleted = 1 WHERE id = :id AND userId = :userId " +
            "AND isDeleted = 0"
    )
    suspend fun deleteLogically(id: Long, userId: String): Int

    @Query(
        "SELECT * FROM budgets WHERE userId = :userId AND month = :month " +
            "AND isDeleted = 0 ORDER BY category"
    )
    fun observeForMonth(userId: String, month: String): Flow<List<BudgetEntity>>

    @Query(
        "SELECT category, SUM(amount) AS totalAmount FROM transactions " +
            "WHERE userId = :userId AND isDeleted = 0 AND type = 'EXPENSE' " +
            "AND date >= :startDate AND date < :endDate GROUP BY category"
    )
    fun observeExpensesByCategoryForMonth(
        userId: String,
        startDate: Long,
        endDate: Long
    ): Flow<List<CategoryExpenseTotal>>
}
