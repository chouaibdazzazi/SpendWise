package com.spendwise.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.spendwise.app.models.TransactionType

@Entity(
    tableName = "categories",
    indices = [Index(value = ["userId", "name", "type"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val name: String,
    val iconKey: String,
    val colorKey: String,
    val type: TransactionType
)
