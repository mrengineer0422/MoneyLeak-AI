package com.example.moneyleakai.feature.insight.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneyleakai.domain.model.BudgetAlertStatus
import com.example.moneyleakai.domain.model.BudgetOverview
import com.example.moneyleakai.domain.model.CategoryMover
import com.example.moneyleakai.domain.model.InsightsSummary
import com.example.moneyleakai.ui.components.EmptyState
import com.example.moneyleakai.ui.components.FullScreenLoading
import com.example.moneyleakai.ui.components.MoneyLeakCard
import com.example.moneyleakai.ui.components.categoryColor
import com.example.moneyleakai.ui.components.toInrCurrency
import com.example.moneyleakai.ui.theme.spacing

@Composable
fun MonthlyInsightScreen(
    viewModel: MonthlyInsightViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading) {
        FullScreenLoading(label = "Crunching your numbers")
        return
    }

    val summary = uiState.summary
    val spacing = MaterialTheme.spacing

    if (!summary.hasData) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(spacing.md)
        ) {
            item {
                EmptyState(
                    icon = Icons.Outlined.AutoGraph,
                    title = "No insights yet this month",
                    message = "Add a few expenses and your money health score, spending trends, " +
                        "and budget risks will show up here."
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        item { HealthScoreCard(summary) }
        item { MonthComparisonCard(summary) }
        if (summary.categoryMovers.isNotEmpty()) {
            item { SectionLabel("Category movers") }
            items(summary.categoryMovers, key = { it.category }) { mover -> CategoryMoverRow(mover) }
        }
        if (summary.budgetRisks.isNotEmpty()) {
            item { SectionLabel("Budget risks") }
            items(summary.budgetRisks, key = { it.budget.id }) { risk -> BudgetRiskRow(risk) }
        }
        item { TipCard(summary.tip) }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun HealthScoreCard(summary: InsightsSummary) {
    val scoreColor = when {
        summary.healthScore >= 70 -> MaterialTheme.colorScheme.primary
        summary.healthScore >= 40 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.error
    }
    MoneyLeakCard {
        Text("Money health score", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(MaterialTheme.spacing.xs))
        Text(
            text = "${summary.healthScore}/100",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = scoreColor
        )
        Text(
            text = "Based on this month's savings rate and how many budgets are on track.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun MonthComparisonCard(summary: InsightsSummary) {
    MoneyLeakCard {
        Text("This month vs last month", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(MaterialTheme.spacing.xs))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(summary.currentMonthTotalPaise.toInrCurrency(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(MaterialTheme.spacing.sm))
            summary.changePercent?.let { change ->
                val isUp = change > 0
                val color = if (isUp) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                Icon(
                    imageVector = if (isUp) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${kotlin.math.abs(change).toInt()}%",
                    color = color,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        Text(
            text = "Last month: ${summary.previousMonthTotalPaise.toInrCurrency()}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun CategoryMoverRow(mover: CategoryMover) {
    val color = categoryColor(mover.category)
    MoneyLeakCard {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(mover.category.take(1).ifBlank { "?" }, color = color, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(MaterialTheme.spacing.sm))
            Text(mover.category, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Text(mover.currentAmountPaise.toInrCurrency(), fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(MaterialTheme.spacing.xs))
            val deltaColor = if (mover.deltaPaise > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            Text(
                text = "${if (mover.deltaPaise > 0) "+" else ""}${(mover.deltaPaise / 100.0).toInt()}",
                color = deltaColor,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun BudgetRiskRow(risk: BudgetOverview) {
    val statusColor = when (risk.alertStatus) {
        BudgetAlertStatus.Exceeded -> MaterialTheme.colorScheme.error
        BudgetAlertStatus.NearLimit -> MaterialTheme.colorScheme.tertiary
        BudgetAlertStatus.Safe -> MaterialTheme.colorScheme.primary
    }
    MoneyLeakCard {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(risk.category.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Text(
                text = if (risk.alertStatus == BudgetAlertStatus.Exceeded) "Exceeded" else "Near limit",
                color = statusColor,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun TipCard(tip: String) {
    MoneyLeakCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
        Text("Tip", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(MaterialTheme.spacing.xs))
        Text(tip, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}
