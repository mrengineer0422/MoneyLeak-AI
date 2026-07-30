package com.example.moneyleakai.feature.budget.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyleakai.domain.model.Category
import com.example.moneyleakai.domain.usecase.AddBudgetUseCase
import com.example.moneyleakai.domain.usecase.GetCategoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddBudgetUiState(
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val monthlyLimit: String = "",
    val alertThreshold: Float = 0.8f,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AddBudgetViewModel @Inject constructor(
    private val addBudgetUseCase: AddBudgetUseCase,
    getCategoriesUseCase: GetCategoriesUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddBudgetUiState())
    val uiState: StateFlow<AddBudgetUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getCategoriesUseCase().collect { categories ->
                _uiState.update { state ->
                    state.copy(
                        categories = categories,
                        selectedCategoryId = state.selectedCategoryId ?: categories.firstOrNull()?.id
                    )
                }
            }
        }
    }

    fun selectCategory(categoryId: Long) {
        _uiState.update { it.copy(selectedCategoryId = categoryId, errorMessage = null) }
    }

    fun updateMonthlyLimit(value: String) {
        _uiState.update { it.copy(monthlyLimit = value.filter { char -> char.isDigit() }, errorMessage = null) }
    }

    fun updateAlertThreshold(value: Float) {
        _uiState.update { it.copy(alertThreshold = value.coerceIn(0.5f, 1f), errorMessage = null) }
    }

    fun saveBudget() {
        val state = _uiState.value
        val categoryId = state.selectedCategoryId
        val limitRupees = state.monthlyLimit.toLongOrNull()
        if (categoryId == null || limitRupees == null) {
            _uiState.update { it.copy(errorMessage = "Select category and enter monthly limit") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            runCatching {
                addBudgetUseCase(
                    categoryId = categoryId,
                    monthlyLimitPaise = limitRupees * 100,
                    month = currentMonthKey(),
                    alertThreshold = state.alertThreshold
                )
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, saved = true) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Unable to save budget"
                    )
                }
            }
        }
    }
}
