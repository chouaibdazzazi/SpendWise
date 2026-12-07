package com.spendwise.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.spendwise.app.data.repository.CategoryRepository
import com.spendwise.app.data.repository.TransactionRepository

class DashboardViewModelFactory(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            throw IllegalArgumentException("ViewModel non pris en charge : ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return DashboardViewModel(
            transactionRepository,
            categoryRepository
        ) as T
    }
}
