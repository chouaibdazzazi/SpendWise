package com.spendwise.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spendwise.app.data.local.dao.CategoryExpenseTotal
import com.spendwise.app.data.local.entity.TransactionEntity
import com.spendwise.app.data.repository.CategoryRepository
import com.spendwise.app.data.repository.TransactionRepository
import com.spendwise.app.models.TransactionType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class DashboardUiState(
    val balance: Double = 0.0,
    val income: Double = 0.0,
    val expenses: Double = 0.0,
    val expensesByCategory: List<CategoryExpenseTotal> = emptyList(),
    val latestTransactions: List<TransactionEntity> = emptyList(),
    val isEmpty: Boolean = true
)

class DashboardViewModel(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {
    private val monthRange = currentMonthRange()

    val uiState = combine(
        transactionRepository.observeLatest(5),
        transactionRepository.observeTotal(
            TransactionType.INCOME,
            monthRange.first,
            monthRange.second
        ),
        transactionRepository.observeTotal(
            TransactionType.EXPENSE,
            monthRange.first,
            monthRange.second
        ),
        transactionRepository.observeExpensesByCategory(
            monthRange.first,
            monthRange.second
        )
    ) { latest, income, expenses, expensesByCategory ->
        DashboardUiState(
            balance = income - expenses,
            income = income,
            expenses = expenses,
            expensesByCategory = expensesByCategory,
            latestTransactions = latest,
            isEmpty = latest.isEmpty()
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        DashboardUiState()
    )

    init {
        viewModelScope.launch {
            categoryRepository.ensureDefaultCategories()
            transactionRepository.seedInitialTransactionsIfEmpty()
        }
    }

    private fun currentMonthRange(): Pair<Long, Long> {
        val start = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val end = (start.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
        }
        return start.timeInMillis to end.timeInMillis
    }
}
