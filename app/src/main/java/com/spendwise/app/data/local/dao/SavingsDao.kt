package com.spendwise.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.spendwise.app.data.local.entity.SavingsContributionEntity
import com.spendwise.app.data.local.entity.SavingsGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: SavingsGoalEntity): Long

    @Update
    suspend fun updateGoal(goal: SavingsGoalEntity): Int

    @Query(
        "UPDATE savings_goals SET isDeleted = 1 WHERE id = :goalId " +
            "AND userId = :userId AND isDeleted = 0"
    )
    suspend fun deleteGoalLogically(goalId: Long, userId: String): Int

    @Query(
        "SELECT * FROM savings_goals WHERE userId = :userId AND isDeleted = 0 " +
            "ORDER BY createdAt DESC, id DESC"
    )
    fun observeGoals(userId: String): Flow<List<SavingsGoalEntity>>

    @Insert
    suspend fun insertContribution(contribution: SavingsContributionEntity): Long

    @Query(
        "UPDATE savings_goals SET currentAmount = currentAmount + :amount, " +
            "isCompleted = CASE WHEN currentAmount + :amount >= targetAmount " +
            "THEN 1 ELSE 0 END WHERE id = :goalId AND userId = :userId " +
            "AND isDeleted = 0"
    )
    suspend fun increaseGoalAmount(
        goalId: Long,
        userId: String,
        amount: Double
    ): Int

    @Transaction
    suspend fun addContribution(contribution: SavingsContributionEntity): Long {
        require(contribution.amount > 0.0) { "Le montant doit être positif." }
        val updatedGoals = increaseGoalAmount(
            goalId = contribution.goalId,
            userId = contribution.userId,
            amount = contribution.amount
        )
        check(updatedGoals == 1) { "L’objectif d’épargne est introuvable pour cet utilisateur." }
        return insertContribution(contribution)
    }

    @Query(
        "SELECT * FROM savings_contributions WHERE userId = :userId " +
            "AND goalId = :goalId ORDER BY date DESC, id DESC"
    )
    fun observeContributions(userId: String, goalId: Long): Flow<List<SavingsContributionEntity>>
}
