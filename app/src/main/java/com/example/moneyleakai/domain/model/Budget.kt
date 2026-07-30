package com.example.moneyleakai.domain.model

data class Budget(
    val id: Long,
    val categoryId: Long,
    val monthlyLimitPaise: Long,
    val month: String,
    val alertThreshold: Float,
    val createdAtMillis: Long
)

data class BudgetOverview(
    val budget: Budget,
    val category: Category,
    val amountSpentPaise: Long,
    val percentageUsed: Float,
    val alertStatus: BudgetAlertStatus
)

enum class BudgetAlertStatus {
    Safe,
    NearLimit,
    Exceeded
}
