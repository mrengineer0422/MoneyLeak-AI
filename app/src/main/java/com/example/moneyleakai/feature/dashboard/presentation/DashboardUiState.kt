package com.example.moneyleakai.feature.dashboard.presentation

import com.example.moneyleakai.domain.model.DashboardSummary

data class DashboardUiState(
    val isLoading: Boolean = true,
    val summary: DashboardSummary = DashboardSummary.Empty,
    val errorMessage: String? = null
)
