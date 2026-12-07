package com.spendwise.app

import android.app.Application
import com.spendwise.app.data.local.AppDatabase
import com.spendwise.app.data.repository.BudgetRepository
import com.spendwise.app.data.repository.CategoryRepository
import com.spendwise.app.data.repository.SavingsRepository
import com.spendwise.app.data.repository.TransactionRepository
import com.spendwise.app.data.session.SessionManager
import com.spendwise.app.ui.dashboard.DashboardViewModelFactory

class SpendWiseApp : Application() {
    lateinit var transactionRepository: TransactionRepository
        private set
    lateinit var budgetRepository: BudgetRepository
        private set
    lateinit var savingsRepository: SavingsRepository
        private set
    lateinit var categoryRepository: CategoryRepository
        private set
    lateinit var dashboardViewModelFactory: DashboardViewModelFactory
        private set

    override fun onCreate() {
        super.onCreate()

        val sessionManager = SessionManager()
        val database = AppDatabase.getInstance(this)
        transactionRepository = TransactionRepository(
            database.transactionDao(),
            sessionManager
        )
        budgetRepository = BudgetRepository(database.budgetDao(), sessionManager)
        savingsRepository = SavingsRepository(database.savingsDao(), sessionManager)
        categoryRepository = CategoryRepository(
            this,
            database.categoryDao(),
            sessionManager
        )
        dashboardViewModelFactory = DashboardViewModelFactory(
            transactionRepository,
            categoryRepository
        )
    }
}
