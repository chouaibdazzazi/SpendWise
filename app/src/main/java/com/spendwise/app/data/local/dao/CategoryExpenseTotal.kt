package com.spendwise.app.data.local.dao

import androidx.room.ColumnInfo

data class CategoryExpenseTotal(
    val category: String,
    @ColumnInfo(name = "totalAmount") val totalAmount: Double
)
