package com.example.moneyleakai.feature.expense.presentation

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneyleakai.domain.model.Expense
import com.example.moneyleakai.domain.model.ExpenseSourceFilter
import com.example.moneyleakai.ui.components.EmptyState
import com.example.moneyleakai.ui.components.InlineErrorBanner
import com.example.moneyleakai.ui.components.MoneyLeakCard
import com.example.moneyleakai.ui.components.StatTile
import com.example.moneyleakai.ui.components.categoryColor
import com.example.moneyleakai.ui.components.monthKeyToLabel
import com.example.moneyleakai.ui.components.toDayKey
import com.example.moneyleakai.ui.components.toGroupDateLabel
import com.example.moneyleakai.ui.components.toInrCurrency
import com.example.moneyleakai.ui.components.toShortTime
import com.example.moneyleakai.ui.theme.spacing

@Composable
fun ExpenseListScreen(
    onAddExpenseClick: () -> Unit,
    onEditExpenseClick: (Long) -> Unit,
    viewModel: ExpenseListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val groups = remember(uiState.expenses) { uiState.expenses.groupByDate() }
    val spacing = MaterialTheme.spacing

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = spacing.md, top = spacing.md, end = spacing.md, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            item {
                PeriodSelector(
                    uiState = uiState,
                    onPeriodModeSelected = viewModel::selectPeriodMode,
                    onMonthSelected = viewModel::selectMonth,
                    onWeekSelected = viewModel::selectWeek
                )
            }
            item { TransactionsSummaryCard(uiState = uiState) }
            item {
                TransactionSearch(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::updateSearchQuery
                )
            }
            item {
                DropdownFilterBar(
                    uiState = uiState,
                    onCategorySelected = viewModel::selectCategory,
                    onPaymentSelected = viewModel::selectPaymentMode,
                    onSourceSelected = viewModel::selectSource,
                    onReviewSelected = { viewModel.setReviewOnly(!uiState.reviewOnly) }
                )
            }
            if (uiState.hasActiveFilters) {
                item { ClearFiltersRow(onClearFiltersClick = viewModel::clearFilters) }
            }
            item { InlineErrorBanner(message = uiState.errorMessage, onDismiss = viewModel::clearError) }

            if (uiState.expenses.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        title = if (uiState.allExpenseCount > 0 && uiState.hasActiveFilters) {
                            "No transactions match these filters"
                        } else {
                            "No transactions yet"
                        },
                        message = if (uiState.allExpenseCount > 0 && uiState.hasActiveFilters) {
                            "Clear filters to see all saved transactions."
                        } else {
                            "Add your first transaction to start tracking."
                        },
                        actionLabel = if (uiState.allExpenseCount > 0 && uiState.hasActiveFilters) "Clear filters" else "Add expense",
                        onAction = if (uiState.allExpenseCount > 0 && uiState.hasActiveFilters) viewModel::clearFilters else onAddExpenseClick
                    )
                }
            } else {
                groups.forEach { group ->
                    item(key = "header-${group.dayKey}") {
                        DateGroupHeader(group)
                    }
                    items(group.expenses, key = { it.id }) { expense ->
                        TransactionRow(
                            expense = expense,
                            modifier = Modifier.animateItem(),
                            onEditClick = { onEditExpenseClick(expense.id) },
                            onDeleteClick = { viewModel.requestDeleteExpense(expense) }
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = onAddExpenseClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(spacing.lg)
        ) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = "Add expense")
        }
    }

    uiState.expensePendingDelete?.let { expense ->
        DeleteExpenseDialog(
            expense = expense,
            isDeleting = uiState.isDeleting,
            onDismiss = viewModel::cancelDeleteExpense,
            onConfirm = viewModel::confirmDeleteExpense
        )
    }
}

@Composable
private fun TransactionsSummaryCard(uiState: ExpenseListUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(Modifier.padding(MaterialTheme.spacing.md), verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
            Column {
                Text(
                    text = "Total spent",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = uiState.totalAmountPaise.toInrCurrency(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = uiState.periodLabel(),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
                SummaryPill("Transactions", uiState.transactionCount.toString(), Modifier.weight(1f))
                SummaryPill("Need review", uiState.needReviewCount.toString(), Modifier.weight(1f))
                SummaryPill("Daily avg", uiState.dailyAveragePaise.toInrCurrency(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SummaryPill(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.16f))
            .padding(MaterialTheme.spacing.sm)
    ) {
        StatTile(
            label = label,
            value = value,
            valueColor = MaterialTheme.colorScheme.onPrimary,
            labelColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun PeriodSelector(
    uiState: ExpenseListUiState,
    onPeriodModeSelected: (TransactionPeriodMode) -> Unit,
    onMonthSelected: (String?) -> Unit,
    onWeekSelected: (TransactionWeekFilter) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
        item {
            DropdownButton(
                title = "Monthly",
                value = uiState.selectedMonth?.monthKeyToLabel() ?: "All months",
                selected = uiState.periodMode == TransactionPeriodMode.Monthly,
                options = listOf(MenuOption<String?>("All months", null)) +
                    uiState.availableMonths.map { MenuOption(it.monthKeyToLabel(), it) },
                onOpen = { onPeriodModeSelected(TransactionPeriodMode.Monthly) },
                onSelected = onMonthSelected
            )
        }
        item {
            DropdownButton(
                title = "Weekly",
                value = uiState.selectedWeek.label(),
                selected = uiState.periodMode == TransactionPeriodMode.Weekly,
                options = TransactionWeekFilter.entries.map { MenuOption(it.label(), it) },
                onOpen = { onPeriodModeSelected(TransactionPeriodMode.Weekly) },
                onSelected = onWeekSelected
            )
        }
    }
}

@Composable
private fun TransactionSearch(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text("Search by merchant or note") },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun DropdownFilterBar(
    uiState: ExpenseListUiState,
    onCategorySelected: (String?) -> Unit,
    onPaymentSelected: (String?) -> Unit,
    onSourceSelected: (ExpenseSourceFilter) -> Unit,
    onReviewSelected: () -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs)) {
        item {
            DropdownButton(
                title = "Category",
                value = uiState.selectedCategory ?: "All",
                selected = uiState.selectedCategory != null,
                options = listOf(MenuOption<String?>("All categories", null)) +
                    uiState.availableCategories.map { MenuOption(it, it) },
                onSelected = onCategorySelected
            )
        }
        item {
            DropdownButton(
                title = "Payment",
                value = uiState.selectedPaymentMode ?: "All",
                selected = uiState.selectedPaymentMode != null,
                options = listOf(MenuOption<String?>("All payments", null)) +
                    uiState.availablePaymentModes.map { MenuOption(it, it) },
                onSelected = onPaymentSelected
            )
        }
        item {
            DropdownButton(
                title = "Source",
                value = uiState.selectedSource.shortLabel(),
                selected = uiState.selectedSource != ExpenseSourceFilter.All,
                options = ExpenseSourceFilter.entries.map { MenuOption(it.label(), it) },
                onSelected = onSourceSelected
            )
        }
        item {
            FilterChip(
                selected = uiState.reviewOnly,
                onClick = onReviewSelected,
                label = { Text("Need review") }
            )
        }
    }
}

@Composable
private fun <T> DropdownButton(
    title: String,
    value: String,
    selected: Boolean,
    options: List<MenuOption<T>>,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = {
                onOpen()
                expanded = true
            },
            shape = MaterialTheme.shapes.large
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        expanded = false
                        onSelected(option.value)
                    }
                )
            }
        }
    }
}

private data class MenuOption<T>(val label: String, val value: T)

@Composable
private fun ClearFiltersRow(onClearFiltersClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Filters applied", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        TextButton(onClick = onClearFiltersClick) { Text("Clear all") }
    }
}

@Composable
private fun DateGroupHeader(group: ExpenseDateGroup) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = MaterialTheme.spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(group.label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Text(group.totalPaise.toInrCurrency(), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TransactionRow(
    expense: Expense,
    modifier: Modifier = Modifier,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    MoneyLeakCard(
        modifier = modifier.clickable(onClick = onEditClick).animateContentSize()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryMark(expense.category)
            Spacer(Modifier.width(MaterialTheme.spacing.sm))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(expense.merchant, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoChip(expense.category, categoryColor(expense.category))
                    InfoChip(expense.paymentMode, MaterialTheme.colorScheme.tertiary)
                    InfoChip(if (expense.isSmsSource()) "SMS" else "Manual", MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (expense.category == "Uncategorized") {
                    AssistChip(onClick = onEditClick, label = { Text("Review") })
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(expense.amountPaise.toInrCurrency(), fontWeight = FontWeight.Bold)
                Text(
                    expense.createdAtMillis.toShortTime(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(imageVector = Icons.Filled.MoreVert, contentDescription = "Transaction actions")
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            onClick = { menuExpanded = false; onEditClick() }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            onClick = { menuExpanded = false; onDeleteClick() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryMark(category: String) {
    val color = categoryColor(category)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = category.take(1).ifBlank { "?" }, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun InfoChip(label: String, color: Color) {
    Text(
        text = label,
        color = color,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun DeleteExpenseDialog(
    expense: Expense,
    isDeleting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        title = { Text("Delete expense?") },
        text = {
            Text("This will remove ${expense.merchant} ${expense.amountPaise.toInrCurrency()} from your expense history.")
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isDeleting) {
                Text(text = if (isDeleting) "Deleting" else "Delete", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) { Text("Cancel") }
        }
    )
}

private data class ExpenseDateGroup(
    val dayKey: String,
    val label: String,
    val totalPaise: Long,
    val expenses: List<Expense>
)

private fun List<Expense>.groupByDate(): List<ExpenseDateGroup> {
    return groupBy { it.createdAtMillis.toDayKey() }
        .map { (dayKey, expenses) ->
            ExpenseDateGroup(
                dayKey = dayKey,
                label = expenses.first().createdAtMillis.toGroupDateLabel(),
                totalPaise = expenses.sumOf { it.amountPaise },
                expenses = expenses
            )
        }
}

private fun Expense.isSmsSource(): Boolean = sourceHash != null

private fun ExpenseSourceFilter.label(): String = when (this) {
    ExpenseSourceFilter.All -> "All sources"
    ExpenseSourceFilter.Sms -> "SMS"
    ExpenseSourceFilter.Manual -> "Manual"
}

private fun ExpenseSourceFilter.shortLabel(): String = when (this) {
    ExpenseSourceFilter.All -> "All"
    ExpenseSourceFilter.Sms -> "SMS"
    ExpenseSourceFilter.Manual -> "Manual"
}

private fun TransactionWeekFilter.label(): String = when (this) {
    TransactionWeekFilter.ThisWeek -> "This week"
    TransactionWeekFilter.LastWeek -> "Last week"
    TransactionWeekFilter.AllWeeks -> "All weeks"
}

private fun ExpenseListUiState.periodLabel(): String = when (periodMode) {
    TransactionPeriodMode.Monthly -> selectedMonth?.monthKeyToLabel() ?: "All months"
    TransactionPeriodMode.Weekly -> selectedWeek.label()
}
