package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.domain.model.BudgetOverview
import com.example.moneyleakai.domain.repository.BudgetRepository
import com.example.moneyleakai.domain.repository.CategoryRepository
import com.example.moneyleakai.domain.repository.ExpenseRepository
import java.text.SimpleDateFormat
import java.util.Date
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetBudgetsUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val expenseRepository: ExpenseRepository,
    private val checkBudgetAlertUseCase: CheckBudgetAlertUseCase
) {
    operator fun invoke(month: String): Flow<List<BudgetOverview>> {
        return combine(
            budgetRepository.observeBudgets(month),
            categoryRepository.observeCategories(),
            expenseRepository.observeExpenses()
        ) { budgets, categories, expenses ->
            budgets.mapNotNull { budget ->
                val category = categories.firstOrNull { it.id == budget.categoryId }
                    ?: return@mapNotNull null
                val spentPaise = expenses
                    .filter { expense ->
                        expense.category == category.name && expense.createdAtMillis.toMonthKey() == month
                    }
                    .sumOf { it.amountPaise }
                val percentageUsed = if (budget.monthlyLimitPaise == 0L) {
                    0f
                } else {
                    spentPaise.toFloat() / budget.monthlyLimitPaise.toFloat()
                }

                BudgetOverview(
                    budget = budget,
                    category = category,
                    amountSpentPaise = spentPaise,
                    percentageUsed = percentageUsed,
                    alertStatus = checkBudgetAlertUseCase(
                        amountSpentPaise = spentPaise,
                        monthlyLimitPaise = budget.monthlyLimitPaise,
                        alertThreshold = budget.alertThreshold
                    )
                )
            }
        }
    }
}

private fun Long.toMonthKey(): String {
    return SimpleDateFormat("yyyy-MM", java.util.Locale.US).format(Date(this))
}
