package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.domain.model.BudgetAlertStatus
import com.example.moneyleakai.domain.model.CategoryMover
import com.example.moneyleakai.domain.model.InsightsSummary
import com.example.moneyleakai.domain.repository.AppSettingsRepository
import com.example.moneyleakai.domain.repository.ExpenseRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetInsightsUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val appSettingsRepository: AppSettingsRepository,
    private val getBudgetsUseCase: GetBudgetsUseCase
) {
    operator fun invoke(): Flow<InsightsSummary> {
        val currentMonthKey = currentMonthKey()
        val previousMonthKey = previousMonthKey()

        return combine(
            expenseRepository.observeExpenses(),
            appSettingsRepository.observeSettings(),
            getBudgetsUseCase(currentMonthKey)
        ) { expenses, settings, budgetOverviews ->
            val currentExpenses = expenses.filter { it.createdAtMillis.toMonthKey() == currentMonthKey }
            val previousExpenses = expenses.filter { it.createdAtMillis.toMonthKey() == previousMonthKey }
            val currentTotal = currentExpenses.sumOf { it.amountPaise }
            val previousTotal = previousExpenses.sumOf { it.amountPaise }
            val changePercent = if (previousTotal > 0) {
                (currentTotal - previousTotal).toFloat() / previousTotal.toFloat() * 100f
            } else {
                null
            }

            val currentByCategory = currentExpenses.groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amountPaise } }
            val previousByCategory = previousExpenses.groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amountPaise } }
            val movers = currentByCategory.map { (category, amount) ->
                CategoryMover(
                    category = category,
                    currentAmountPaise = amount,
                    deltaPaise = amount - (previousByCategory[category] ?: 0L)
                )
            }.sortedByDescending { it.deltaPaise }.take(3)

            val budgetRisks = budgetOverviews.filter { it.alertStatus != BudgetAlertStatus.Safe }

            val savingsRate = if (settings.monthlyIncomePaise > 0) {
                ((settings.monthlyIncomePaise - currentTotal).toFloat() / settings.monthlyIncomePaise.toFloat() * 100f)
                    .coerceIn(0f, 100f)
            } else {
                null
            }
            val budgetAdherence = if (budgetOverviews.isNotEmpty()) {
                budgetOverviews.count { it.alertStatus == BudgetAlertStatus.Safe }
                    .toFloat() / budgetOverviews.size * 100f
            } else {
                100f
            }
            val healthScore = (((savingsRate ?: 50f) * 0.6f) + (budgetAdherence * 0.4f))
                .roundToInt()
                .coerceIn(0, 100)

            val topIncreaser = movers.firstOrNull { it.deltaPaise > 0 }
            val tip = when {
                currentExpenses.isEmpty() ->
                    "Add a few expenses this month to start seeing insights."
                topIncreaser != null ->
                    "Your ${topIncreaser.category} spending is up this month - consider setting a tighter budget there."
                budgetRisks.isNotEmpty() ->
                    "${budgetRisks.first().category.name} is close to or over its budget this month."
                else ->
                    "Nice work - no categories increased spending this month."
            }

            InsightsSummary(
                healthScore = healthScore,
                currentMonthTotalPaise = currentTotal,
                previousMonthTotalPaise = previousTotal,
                changePercent = changePercent,
                categoryMovers = movers,
                budgetRisks = budgetRisks,
                tip = tip,
                hasData = currentExpenses.isNotEmpty()
            )
        }
    }

    private fun currentMonthKey(): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

    private fun previousMonthKey(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, -1)
        return SimpleDateFormat("yyyy-MM", Locale.US).format(calendar.time)
    }

    private fun Long.toMonthKey(): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date(this))
}
