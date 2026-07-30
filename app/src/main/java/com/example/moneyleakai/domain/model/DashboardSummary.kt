package com.example.moneyleakai.domain.model

data class DashboardSummary(
    val userName: String,
    val monthlyIncomePaise: Long,
    val totalMonthlyExpensePaise: Long,
    val remainingBalancePaise: Long,
    val topSpendingCategory: String?,
    val topMerchant: String?,
    val moneyLeakagePaise: Long,
    val recentExpenses: List<DashboardExpense>,
    val categorySummary: List<CategorySpendSummary>
) {
    companion object {
        val Empty = DashboardSummary(
            userName = "",
            monthlyIncomePaise = 0,
            totalMonthlyExpensePaise = 0,
            remainingBalancePaise = 0,
            topSpendingCategory = null,
            topMerchant = null,
            moneyLeakagePaise = 0,
            recentExpenses = emptyList(),
            categorySummary = emptyList()
        )
    }
}

data class DashboardExpense(
    val id: Long,
    val merchant: String,
    val category: String,
    val amountPaise: Long,
    val paymentMode: String,
    val createdAtMillis: Long
)

data class CategorySpendSummary(
    val category: String,
    val amountPaise: Long,
    val percentage: Float
)
