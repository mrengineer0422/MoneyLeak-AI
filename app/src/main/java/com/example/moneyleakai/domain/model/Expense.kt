package com.example.moneyleakai.domain.model

data class Expense(
    val id: Long,
    val merchant: String,
    val category: String,
    val amountPaise: Long,
    val paymentMode: String,
    val createdAtMillis: Long,
    val sourceHash: String? = null
)
