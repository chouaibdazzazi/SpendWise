package com.spendwise.app.models

import com.spendwise.app.data.local.entity.TransactionEntity

typealias Transaction = TransactionEntity

enum class TransactionType {
    INCOME,
    EXPENSE
}
