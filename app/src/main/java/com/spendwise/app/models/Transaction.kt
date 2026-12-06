package com.spendwise.app.models

import androidx.annotation.DrawableRes

data class Transaction(
    val title: String,
    val category: String,
    val date: String,
    val amount: Double,
    val type: TransactionType,
    @param:DrawableRes val iconRes: Int
)

enum class TransactionType {
    INCOME,
    EXPENSE
}
