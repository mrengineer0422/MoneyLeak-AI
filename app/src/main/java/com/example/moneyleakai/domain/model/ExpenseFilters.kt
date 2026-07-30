package com.example.moneyleakai.domain.model

data class ExpenseFilters(
    val month: String? = null,
    val startMillis: Long? = null,
    val endMillis: Long? = null,
    val category: String? = null,
    val paymentMode: String? = null,
    val searchQuery: String = "",
    val source: ExpenseSourceFilter = ExpenseSourceFilter.All,
    val reviewOnly: Boolean = false
)

enum class ExpenseSourceFilter {
    All,
    Sms,
    Manual
}
