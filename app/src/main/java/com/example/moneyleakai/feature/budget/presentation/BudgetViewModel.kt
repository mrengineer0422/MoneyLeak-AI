package com.example.moneyleakai.feature.budget.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyleakai.domain.model.BudgetOverview
import com.example.moneyleakai.domain.usecase.GetBudgetsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class BudgetUiState(
    val month: String = currentMonthKey(),
    val budgets: List<BudgetOverview> = emptyList()
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    getBudgetsUseCase: GetBudgetsUseCase
) : ViewModel() {
    val uiState: StateFlow<BudgetUiState> = getBudgetsUseCase(currentMonthKey())
        .map { BudgetUiState(budgets = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BudgetUiState()
        )
}

fun currentMonthKey(): String {
    return SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
}
