package com.spendwise.app.data.repository

import com.spendwise.app.data.local.dao.SavingsDao
import com.spendwise.app.data.local.entity.SavingsContributionEntity
import com.spendwise.app.data.local.entity.SavingsGoalEntity
import com.spendwise.app.data.session.SessionManager
import kotlinx.coroutines.flow.Flow

class SavingsRepository(
    private val savingsDao: SavingsDao,
    private val sessionManager: SessionManager
) {
    fun observeGoals(): Flow<List<SavingsGoalEntity>> =
        savingsDao.observeGoals(sessionManager.currentUserId())

    fun observeContributions(goalId: Long): Flow<List<SavingsContributionEntity>> =
        savingsDao.observeContributions(sessionManager.currentUserId(), goalId)

    suspend fun insertGoal(goal: SavingsGoalEntity): Long =
        savingsDao.insertGoal(goal.copy(userId = sessionManager.currentUserId()))

    suspend fun updateGoal(goal: SavingsGoalEntity): Int =
        savingsDao.updateGoal(goal.copy(userId = sessionManager.currentUserId()))

    suspend fun deleteGoal(goalId: Long): Int =
        savingsDao.deleteGoalLogically(goalId, sessionManager.currentUserId())

    suspend fun addContribution(contribution: SavingsContributionEntity): Long =
        savingsDao.addContribution(
            contribution.copy(userId = sessionManager.currentUserId())
        )
}
