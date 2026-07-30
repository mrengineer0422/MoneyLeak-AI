package com.example.moneyleakai.domain.model

data class InsightsSummary(
    val healthScore: Int,
    val currentMonthTotalPaise: Long,
    val previousMonthTotalPaise: Long,
    val changePercent: Float?,
    val categoryMovers: List<CategoryMover>,
    val budgetRisks: List<BudgetOverview>,
    val tip: String,
    val hasData: Boolean
) {
    companion object {
        val Empty = InsightsSummary(
            healthScore = 0,
            currentMonthTotalPaise = 0,
            previousMonthTotalPaise = 0,
            changePercent = null,
            categoryMovers = emptyList(),
            budgetRisks = emptyList(),
            tip = "",
            hasData = false
        )
    }
}

data class CategoryMover(
    val category: String,
    val currentAmountPaise: Long,
    val deltaPaise: Long
)
