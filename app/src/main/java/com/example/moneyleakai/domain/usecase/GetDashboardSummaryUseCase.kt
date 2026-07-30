package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.domain.model.CategorySpendSummary
import com.example.moneyleakai.domain.model.DashboardExpense
import com.example.moneyleakai.domain.model.DashboardSummary
import com.example.moneyleakai.domain.model.Expense
import com.example.moneyleakai.domain.repository.AppSettingsRepository
import com.example.moneyleakai.domain.repository.ExpenseRepository
import java.util.Calendar
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetDashboardSummaryUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val appSettingsRepository: AppSettingsRepository
) {
    operator fun invoke(): Flow<DashboardSummary> {
        return combine(
            expenseRepository.observeExpenses(),
            appSettingsRepository.observeSettings()
        ) { expenses, settings ->
            val monthlyExpenses = expenses.filter { it.isInCurrentMonth() }
            val totalExpensePaise = monthlyExpenses.sumOf { it.amountPaise }
            val monthlyIncomePaise = settings.monthlyIncomePaise
            val categoryTotals = monthlyExpenses.groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amountPaise } }
            val merchantTotals = monthlyExpenses.groupBy { it.merchant }
                .mapValues { entry -> entry.value.sumOf { it.amountPaise } }
            val topCategory = categoryTotals.maxByOrNull { it.value }?.key
            val topMerchant = merchantTotals.maxByOrNull { it.value }?.key
            val leakagePaise = monthlyExpenses
                .filter { it.category in leakageCategories }
                .sumOf { it.amountPaise }

            DashboardSummary(
                userName = settings.name,
                monthlyIncomePaise = monthlyIncomePaise,
                totalMonthlyExpensePaise = totalExpensePaise,
                remainingBalancePaise = monthlyIncomePaise - totalExpensePaise,
                topSpendingCategory = topCategory,
                topMerchant = topMerchant,
                moneyLeakagePaise = leakagePaise,
                recentExpenses = monthlyExpenses
                    .sortedByDescending { it.createdAtMillis }
                    .take(5)
                    .map { it.toDashboardExpense() },
                categorySummary = categoryTotals
                    .toList()
                    .sortedByDescending { it.second }
                    .take(4)
                    .map { (category, amountPaise) ->
                        CategorySpendSummary(
                            category = category,
                            amountPaise = amountPaise,
                            percentage = if (totalExpensePaise == 0L) {
                                0f
                            } else {
                                amountPaise.toFloat() / totalExpensePaise.toFloat()
                            }
                        )
                    }
            )
        }
    }

    private fun Expense.toDashboardExpense(): DashboardExpense {
        return DashboardExpense(
            id = id,
            merchant = merchant,
            category = category,
            amountPaise = amountPaise,
            paymentMode = paymentMode,
            createdAtMillis = createdAtMillis
        )
    }

    private fun Expense.isInCurrentMonth(): Boolean {
        val now = Calendar.getInstance()
        val expenseDate = Calendar.getInstance().apply {
            timeInMillis = createdAtMillis
        }
        return now.get(Calendar.YEAR) == expenseDate.get(Calendar.YEAR) &&
            now.get(Calendar.MONTH) == expenseDate.get(Calendar.MONTH)
    }

    private companion object {
        val leakageCategories = setOf("Food", "Shopping", "Subscription")
    }
}
