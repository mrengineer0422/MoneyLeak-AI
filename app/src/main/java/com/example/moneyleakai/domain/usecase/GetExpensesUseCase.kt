package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.domain.model.Expense
import com.example.moneyleakai.domain.model.ExpenseFilters
import com.example.moneyleakai.domain.model.ExpenseSourceFilter
import com.example.moneyleakai.domain.repository.ExpenseRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetExpensesUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository
) {
    operator fun invoke(filters: ExpenseFilters): Flow<List<Expense>> {
        return expenseRepository.observeExpenses().map { expenses ->
            expenses.filter { expense ->
                val rangeMatches = when {
                    filters.startMillis != null && filters.endMillis != null ->
                        expense.createdAtMillis in filters.startMillis until filters.endMillis
                    filters.month != null -> expense.createdAtMillis.toMonthKey() == filters.month
                    else -> true
                }
                val categoryMatches = filters.category == null ||
                    expense.category == filters.category
                val paymentModeMatches = filters.paymentMode == null ||
                    expense.paymentMode == filters.paymentMode
                val sourceMatches = when (filters.source) {
                    ExpenseSourceFilter.All -> true
                    ExpenseSourceFilter.Sms -> expense.sourceHash != null
                    ExpenseSourceFilter.Manual -> expense.sourceHash == null
                }
                val reviewMatches = !filters.reviewOnly || expense.category == "Uncategorized"
                val normalizedQuery = filters.searchQuery.trim()
                val searchMatches = normalizedQuery.isBlank() ||
                    expense.merchant.contains(normalizedQuery, ignoreCase = true) ||
                    expense.category.contains(normalizedQuery, ignoreCase = true) ||
                    expense.paymentMode.contains(normalizedQuery, ignoreCase = true)

                rangeMatches && categoryMatches && paymentModeMatches &&
                    sourceMatches && reviewMatches && searchMatches
            }
        }
    }
}

fun Long.toExpenseMonthKey(): String {
    return toMonthKey()
}

private fun Long.toMonthKey(): String {
    return SimpleDateFormat("yyyy-MM", Locale.US).format(Date(this))
}
