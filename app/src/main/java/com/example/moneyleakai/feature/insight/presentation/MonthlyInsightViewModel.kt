package com.example.moneyleakai.feature.insight.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyleakai.domain.model.InsightsSummary
import com.example.moneyleakai.domain.usecase.GetInsightsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MonthlyInsightUiState(
    val summary: InsightsSummary = InsightsSummary.Empty,
    val isLoading: Boolean = true
)

@HiltViewModel
class MonthlyInsightViewModel @Inject constructor(
    getInsightsUseCase: GetInsightsUseCase
) : ViewModel() {
    val uiState: StateFlow<MonthlyInsightUiState> = getInsightsUseCase()
        .map { summary -> MonthlyInsightUiState(summary = summary, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MonthlyInsightUiState()
        )
}
