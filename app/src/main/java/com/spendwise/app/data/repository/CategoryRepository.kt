package com.spendwise.app.data.repository

import android.content.Context
import com.spendwise.app.R
import com.spendwise.app.data.local.dao.CategoryDao
import com.spendwise.app.data.local.entity.CategoryEntity
import com.spendwise.app.data.session.SessionManager
import com.spendwise.app.models.TransactionType
import kotlinx.coroutines.flow.Flow

class CategoryRepository(
    context: Context,
    private val categoryDao: CategoryDao,
    private val sessionManager: SessionManager
) {
    private val appContext = context.applicationContext

    fun observeCategories(): Flow<List<CategoryEntity>> =
        categoryDao.observeForUser(sessionManager.currentUserId())

    suspend fun insert(category: CategoryEntity): Long =
        categoryDao.insert(category.copy(userId = sessionManager.currentUserId()))

    suspend fun update(category: CategoryEntity): Int =
        categoryDao.update(category.copy(userId = sessionManager.currentUserId()))

    suspend fun delete(category: CategoryEntity): Int =
        categoryDao.delete(category.copy(userId = sessionManager.currentUserId()))

    suspend fun ensureDefaultCategories() {
        val userId = sessionManager.currentUserId()
        val expenses = TransactionType.EXPENSE
        val income = TransactionType.INCOME

        categoryDao.insertDefaults(
            listOf(
                CategoryEntity(userId = userId, name = appContext.getString(R.string.category_restaurant), iconKey = "ic_restaurant", colorKey = "chart_1", type = expenses),
                CategoryEntity(userId = userId, name = appContext.getString(R.string.category_groceries), iconKey = "ic_cart", colorKey = "chart_2", type = expenses),
                CategoryEntity(userId = userId, name = appContext.getString(R.string.category_transport), iconKey = "ic_transport", colorKey = "chart_3", type = expenses),
                CategoryEntity(userId = userId, name = appContext.getString(R.string.category_food), iconKey = "ic_coffee", colorKey = "chart_4", type = expenses),
                CategoryEntity(userId = userId, name = appContext.getString(R.string.category_housing), iconKey = "ic_home", colorKey = "chart_5", type = expenses),
                CategoryEntity(userId = userId, name = appContext.getString(R.string.category_bills), iconKey = "ic_electricity", colorKey = "chart_6", type = expenses),
                CategoryEntity(userId = userId, name = appContext.getString(R.string.category_salary), iconKey = "ic_salary", colorKey = "success", type = income),
                CategoryEntity(userId = userId, name = appContext.getString(R.string.category_freelance), iconKey = "ic_work", colorKey = "chart_2", type = income),
                CategoryEntity(userId = userId, name = appContext.getString(R.string.category_health), iconKey = "ic_savings", colorKey = "chart_3", type = expenses),
                CategoryEntity(userId = userId, name = appContext.getString(R.string.category_leisure), iconKey = "ic_restaurant", colorKey = "chart_4", type = expenses),
                CategoryEntity(userId = userId, name = appContext.getString(R.string.category_other), iconKey = "ic_transactions", colorKey = "text_secondary", type = expenses)
            )
        )
    }
}
