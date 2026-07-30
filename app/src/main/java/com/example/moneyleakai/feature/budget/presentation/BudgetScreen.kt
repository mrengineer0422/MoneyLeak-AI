package com.example.moneyleakai.feature.budget.presentation

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneyleakai.domain.model.BudgetAlertStatus
import com.example.moneyleakai.domain.model.BudgetOverview
import com.example.moneyleakai.ui.components.EmptyState
import com.example.moneyleakai.ui.components.MoneyLeakCard
import com.example.moneyleakai.ui.components.toComposeColorOrDefault
import com.example.moneyleakai.ui.components.toInrCurrency
import com.example.moneyleakai.ui.theme.extendedColors
import com.example.moneyleakai.ui.theme.spacing

@Composable
fun BudgetScreen(
    onAddBudgetClick: () -> Unit,
    onCategoryListClick: () -> Unit,
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = MaterialTheme.spacing

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        if (uiState.budgets.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Outlined.Savings,
                    title = "No budgets yet",
                    message = "Set category budgets to track limits and get alerts when you're close to going over.",
                    actionLabel = "Create budget",
                    onAction = onAddBudgetClick
                )
            }
        } else {
            item {
                BudgetHeader(
                    month = uiState.month,
                    budgetCount = uiState.budgets.size,
                    onAddBudgetClick = onAddBudgetClick,
                    onCategoryListClick = onCategoryListClick
                )
            }
            items(uiState.budgets, key = { it.budget.id }) { budget ->
                BudgetOverviewRow(budget, modifier = Modifier.animateItem())
            }
        }
    }
}

@Composable
private fun BudgetHeader(
    month: String,
    budgetCount: Int,
    onAddBudgetClick: () -> Unit,
    onCategoryListClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(Modifier.padding(MaterialTheme.spacing.md)) {
            Text("Budget control", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
            Spacer(Modifier.height(MaterialTheme.spacing.xs))
            Text(
                text = "$budgetCount active budget${if (budgetCount == 1) "" else "s"}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Month $month",
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(MaterialTheme.spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
                Button(
                    onClick = onAddBudgetClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) { Text("Add budget") }
                OutlinedButton(
                    onClick = onCategoryListClick,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) { Text("Categories") }
            }
        }
    }
}

@Composable
private fun BudgetOverviewRow(overview: BudgetOverview, modifier: Modifier = Modifier) {
    val extended = MaterialTheme.extendedColors
    val alertColor = when (overview.alertStatus) {
        BudgetAlertStatus.Safe -> extended.success
        BudgetAlertStatus.NearLimit -> extended.warning
        BudgetAlertStatus.Exceeded -> MaterialTheme.colorScheme.error
    }

    MoneyLeakCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(overview.category.color.toComposeColorOrDefault()),
                contentAlignment = Alignment.Center
            ) {
                Text(text = overview.category.name.take(1), color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(MaterialTheme.spacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(overview.category.name, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${overview.amountSpentPaise.toInrCurrency()} spent of ${overview.budget.monthlyLimitPaise.toInrCurrency()}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(text = overview.alertStatus.label(), color = alertColor, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(MaterialTheme.spacing.sm))
        LinearProgressIndicator(
            progress = { overview.percentageUsed.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
            color = alertColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(MaterialTheme.spacing.xs))
        Text(
            text = "${(overview.percentageUsed * 100).toInt()}% used",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun BudgetAlertStatus.label(): String = when (this) {
    BudgetAlertStatus.Safe -> "Safe"
    BudgetAlertStatus.NearLimit -> "Near limit"
    BudgetAlertStatus.Exceeded -> "Exceeded"
}
