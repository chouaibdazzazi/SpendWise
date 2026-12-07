package com.spendwise.app.data.repository

import com.spendwise.app.data.local.dao.BudgetDao
import com.spendwise.app.data.local.dao.CategoryExpenseTotal
import com.spendwise.app.data.local.entity.BudgetEntity
import com.spendwise.app.data.session.SessionManager
import kotlinx.coroutines.flow.Flow

class BudgetRepository(
    private val budgetDao: BudgetDao,
    private val sessionManager: SessionManager
) {
    fun observeForMonth(month: String): Flow<List<BudgetEntity>> =
        budgetDao.observeForMonth(sessionManager.currentUserId(), month)

    fun observeExpensesByCategoryForMonth(
        startDate: Long,
        endDate: Long
    ): Flow<List<CategoryExpenseTotal>> =
        budgetDao.observeExpensesByCategoryForMonth(
            sessionManager.currentUserId(),
            startDate,
            endDate
        )

    suspend fun upsert(budget: BudgetEntity): Long =
        budgetDao.upsert(budget.copy(userId = sessionManager.currentUserId()))

    suspend fun delete(id: Long): Int =
        budgetDao.deleteLogically(id, sessionManager.currentUserId())
}
