package com.example.moneyleakai.feature.dashboard.presentation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneyleakai.domain.model.CategorySpendSummary
import com.example.moneyleakai.domain.model.DashboardExpense
import com.example.moneyleakai.domain.model.DashboardSummary
import com.example.moneyleakai.ui.components.EmptyState
import com.example.moneyleakai.ui.components.FullScreenError
import com.example.moneyleakai.ui.components.FullScreenLoading
import com.example.moneyleakai.ui.components.MoneyLeakCard
import com.example.moneyleakai.ui.components.SectionHeader
import com.example.moneyleakai.ui.components.StatTile
import com.example.moneyleakai.ui.components.categoryColor
import com.example.moneyleakai.ui.components.toInrCurrency
import com.example.moneyleakai.ui.components.toShortDate
import com.example.moneyleakai.ui.theme.spacing

@Composable
fun DashboardScreen(
    onCategoryClick: (String) -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Crossfade(targetState = uiState.isLoading to uiState.errorMessage, label = "dashboard-state") { (isLoading, error) ->
        when {
            isLoading -> FullScreenLoading(label = "Loading dashboard")
            error != null -> FullScreenError(message = error)
            else -> DashboardContent(uiState.summary, onCategoryClick = onCategoryClick)
        }
    }
}

@Composable
private fun DashboardContent(summary: DashboardSummary, onCategoryClick: (String) -> Unit) {
    val spacing = MaterialTheme.spacing
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        item { HomeGreeting(summary.userName) }
        item { BalanceHeroCard(summary) }
        item { SectionHeader(title = "Spending overview") }

        if (summary.categorySummary.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    title = "No expenses yet this month",
                    message = "Add a transaction to see where your money is going."
                )
            }
        } else {
            items(summary.categorySummary.chunked(2), key = { it.joinToString { c -> c.category } }) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().animateItem(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    row.forEach { category ->
                        SpendingOverviewTile(
                            category = category,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onCategoryClick(category.category) }
                        )
                    }
                    if (row.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        item { SectionHeader(title = "Recent transactions") }
        if (summary.recentExpenses.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                    title = "Nothing recorded yet",
                    message = "Recent transactions will show up here as soon as you add one."
                )
            }
        } else {
            items(summary.recentExpenses, key = { it.id }) { expense ->
                RecentExpenseRow(expense, modifier = Modifier.animateItem())
            }
        }
    }
}

@Composable
private fun HomeGreeting(userName: String) {
    val displayName = userName.trim().substringBefore(" ").ifBlank { "there" }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = "Good to see you, $displayName",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Here's your financial snapshot",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun BalanceHeroCard(summary: DashboardSummary) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(MaterialTheme.spacing.md)) {
            Text(
                "Available this month",
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(MaterialTheme.spacing.xs))
            Text(
                text = summary.remainingBalancePaise.toInrCurrency(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "After expenses and potential leaks",
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(MaterialTheme.spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
                HeroPill("Income", summary.monthlyIncomePaise.toInrCurrency(), Modifier.weight(1f))
                HeroPill("Spent", summary.totalMonthlyExpensePaise.toInrCurrency(), Modifier.weight(1f))
                HeroPill("Leaks", summary.moneyLeakagePaise.toInrCurrency(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeroPill(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
            .padding(horizontal = MaterialTheme.spacing.sm, vertical = MaterialTheme.spacing.sm)
    ) {
        StatTile(
            label = label,
            value = value,
            valueColor = MaterialTheme.colorScheme.onSurface,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SpendingOverviewTile(category: CategorySpendSummary, modifier: Modifier = Modifier) {
    val color = categoryColor(category.category)
    MoneyLeakCard(modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(category.category.take(1).ifBlank { "?" }, color = color, fontWeight = FontWeight.Bold)
            }
            Text(
                text = category.category,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(category.amountPaise.toInrCurrency(), fontWeight = FontWeight.Bold)
            Text(
                text = "${(category.percentage * 100).toInt()}%",
                color = color,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RecentExpenseRow(expense: DashboardExpense, modifier: Modifier = Modifier) {
    val color = categoryColor(expense.category)
    MoneyLeakCard(modifier = modifier, containerColor = MaterialTheme.colorScheme.surface) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(expense.category.take(1).ifBlank { "?" }, color = color, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(MaterialTheme.spacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(expense.merchant, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${expense.category} - ${expense.paymentMode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(expense.amountPaise.toInrCurrency(), fontWeight = FontWeight.Bold)
                Text(
                    expense.createdAtMillis.toShortDate(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
