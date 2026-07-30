package com.example.moneyleakai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val merchant: String,
    val category: String,
    val amountPaise: Long,
    val paymentMode: String,
    val createdAtMillis: Long,
    val sourceHash: String? = null
)
