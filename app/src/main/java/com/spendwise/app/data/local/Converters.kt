package com.spendwise.app.data.local

import androidx.room.TypeConverter
import com.spendwise.app.models.TransactionType

class Converters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)
}
