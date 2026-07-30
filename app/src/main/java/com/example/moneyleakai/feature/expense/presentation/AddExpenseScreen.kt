package com.example.moneyleakai.feature.expense.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneyleakai.ui.components.InlineErrorBanner
import com.example.moneyleakai.ui.components.MoneyLeakCard
import com.example.moneyleakai.ui.components.toDisplayDate
import com.example.moneyleakai.ui.theme.spacing
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddExpenseScreen(
    onExpenseSaved: () -> Unit,
    viewModel: AddExpenseViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }
    val spacing = MaterialTheme.spacing

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) onExpenseSaved()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding(),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        item { ExpenseSummaryCard(uiState = uiState) }

        item {
            AmountInputCard(amount = uiState.amount, onAmountChange = viewModel::updateAmount)
        }

        item {
            SelectionCard(title = "Category") {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    uiState.categories.forEach { category ->
                        FilterChip(
                            selected = uiState.selectedCategory == category.name,
                            onClick = { viewModel.selectCategory(category.name) },
                            label = { Text(category.name) }
                        )
                    }
                }
            }
        }

        item {
            MerchantInputCard(
                selectedCategory = uiState.selectedCategory,
                merchant = uiState.merchant,
                onMerchantSelected = viewModel::updateMerchant
            )
        }

        item {
            SelectionCard(title = "Payment mode") {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    paymentModes.forEach { mode ->
                        FilterChip(
                            selected = uiState.paymentMode == mode,
                            onClick = { viewModel.selectPaymentMode(mode) },
                            label = { Text(mode) }
                        )
                    }
                }
            }
        }

        item {
            DateSelectionCard(
                selectedDateMillis = uiState.selectedDateMillis,
                onPickDateClick = { showDatePicker = true }
            )
        }

        item {
            InlineErrorBanner(message = uiState.errorMessage)
            Spacer(Modifier.height(spacing.sm))
            SaveButton(
                text = if (uiState.isEditMode) "Save changes" else "Save expense",
                isSaving = uiState.isSaving,
                onClick = viewModel::saveExpense
            )
        }
    }

    if (showDatePicker) {
        ExpenseDatePickerDialog(
            selectedDateMillis = uiState.selectedDateMillis,
            onDismiss = { showDatePicker = false },
            onDateSelected = { dateMillis ->
                viewModel.selectDate(dateMillis)
                showDatePicker = false
            }
        )
    }
}

@Composable
private fun ExpenseSummaryCard(uiState: AddExpenseUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
        ) {
            Text(
                text = uiState.amount.toAmountPreview(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = uiState.merchant.ifBlank { "Merchant will appear here" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun AmountInputCard(amount: String, onAmountChange: (String) -> Unit) {
    SelectionCard(title = "Amount") {
        OutlinedTextField(
            value = amount,
            onValueChange = onAmountChange,
            label = { Text("Amount") },
            placeholder = { Text("Example: 250") },
            prefix = { Text("INR") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MerchantInputCard(
    selectedCategory: String,
    merchant: String,
    onMerchantSelected: (String) -> Unit
) {
    SelectionCard(title = "Merchant or note") {
        val suggestions = merchantSuggestions[selectedCategory].orEmpty()
        if (suggestions.isNotEmpty()) {
            Text(
                text = "Suggestions for $selectedCategory",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
            ) {
                suggestions.forEach { suggestion ->
                    FilterChip(
                        selected = merchant.equals(suggestion, ignoreCase = true),
                        onClick = { onMerchantSelected(suggestion) },
                        label = { Text(suggestion) }
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }

        OutlinedTextField(
            value = merchant,
            onValueChange = onMerchantSelected,
            label = { Text("Custom merchant or note") },
            placeholder = { Text("Example: Local kirana, office lunch") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SelectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    MoneyLeakCard {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(MaterialTheme.spacing.sm))
        content()
    }
}

@Composable
private fun DateSelectionCard(selectedDateMillis: Long, onPickDateClick: () -> Unit) {
    SelectionCard(title = "Date") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selectedDateMillis.toDisplayDate(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Transaction date",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(onClick = onPickDateClick) { Text("Change") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseDatePickerDialog(
    selectedDateMillis: Long,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onDateSelected(datePickerState.selectedDateMillis ?: selectedDateMillis) }) {
                Text("Select")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

/** A single primary action - the top bar's back arrow already covers "cancel", so a separate Cancel button was redundant clutter. */
@Composable
private fun SaveButton(text: String, isSaving: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !isSaving,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        if (isSaving) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(Modifier.width(MaterialTheme.spacing.sm))
            Text("Saving")
        } else {
            Text(text)
        }
    }
}

private fun String.toAmountPreview(): String {
    val amount = toLongOrNull() ?: 0L
    return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN")).format(amount)
}

private val paymentModes = listOf("UPI", "Cash", "Card", "Auto debit", "Wallet")

private val merchantSuggestions = mapOf(
    "Food" to listOf("Swiggy", "Zomato", "Restaurant", "Cafe"),
    "Travel" to listOf("Uber", "Ola", "Metro", "Fuel"),
    "Shopping" to listOf("Amazon", "Flipkart", "Myntra", "Ajio", "Nykaa", "Meesho", "Tata Cliq", "Snapdeal"),
    "Grocery" to listOf("Zepto", "Blinkit", "DMart"),
    "Groceries" to listOf("Zepto", "Blinkit", "DMart"),
    "Subscription" to listOf("Netflix", "Spotify", "Prime", "Hotstar"),
    "Bills" to listOf("Mobile Recharge", "Electricity", "Rent", "Broadband")
)
