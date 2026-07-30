package com.example.moneyleakai.feature.expense.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyleakai.data.notification.BudgetAlertNotifier
import com.example.moneyleakai.domain.model.BudgetAlertStatus
import com.example.moneyleakai.domain.model.Category
import com.example.moneyleakai.domain.model.Expense
import com.example.moneyleakai.domain.repository.AppSettingsRepository
import com.example.moneyleakai.domain.usecase.AddExpenseUseCase
import com.example.moneyleakai.domain.usecase.GetBudgetsUseCase
import com.example.moneyleakai.domain.usecase.GetCategoriesUseCase
import com.example.moneyleakai.domain.usecase.GetExpenseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddExpenseUiState(
    val expenseId: Long? = null,
    val amount: String = "",
    val merchant: String = "",
    val categories: List<Category> = emptyList(),
    val selectedCategory: String = "",
    val paymentMode: String = "UPI",
    val selectedDateMillis: Long = System.currentTimeMillis(),
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val errorMessage: String? = null,
    val sourceHash: String? = null,
    val originalAmountPaise: Long? = null
) {
    val isEditMode: Boolean = expenseId != null && expenseId > 0
}

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val addExpenseUseCase: AddExpenseUseCase,
    private val getExpenseUseCase: GetExpenseUseCase,
    private val getBudgetsUseCase: GetBudgetsUseCase,
    private val appSettingsRepository: AppSettingsRepository,
    private val budgetAlertNotifier: BudgetAlertNotifier,
    getCategoriesUseCase: GetCategoriesUseCase
) : ViewModel() {
    private val expenseId: Long? = savedStateHandle.get<String>("expenseId")
        ?.toLongOrNull()
        ?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(AddExpenseUiState(expenseId = expenseId))
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getCategoriesUseCase().collect { categories ->
                _uiState.update { state ->
                    state.copy(
                        categories = categories,
                        selectedCategory = state.selectedCategory.ifBlank {
                            categories.firstOrNull()?.name.orEmpty()
                        }
                    )
                }
            }
        }

        expenseId?.let { id ->
            viewModelScope.launch {
                val expense = getExpenseUseCase(id)
                if (expense == null) {
                    _uiState.update {
                        it.copy(errorMessage = "Expense was not found")
                    }
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        amount = (expense.amountPaise / 100).toString(),
                        merchant = expense.merchant,
                        selectedCategory = expense.category,
                        paymentMode = expense.paymentMode,
                        selectedDateMillis = expense.createdAtMillis,
                        sourceHash = expense.sourceHash,
                        originalAmountPaise = expense.amountPaise
                    )
                }
            }
        }
    }

    fun updateAmount(value: String) {
        _uiState.update {
            it.copy(amount = value.filter { char -> char.isDigit() }, errorMessage = null)
        }
    }

    fun updateMerchant(value: String) {
        _uiState.update { it.copy(merchant = value, errorMessage = null) }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category, errorMessage = null) }
    }

    fun selectPaymentMode(paymentMode: String) {
        _uiState.update { it.copy(paymentMode = paymentMode, errorMessage = null) }
    }

    fun selectDate(dateMillis: Long) {
        _uiState.update { it.copy(selectedDateMillis = dateMillis, errorMessage = null) }
    }

    fun saveExpense() {
        val state = _uiState.value
        val amountRupees = state.amount.toLongOrNull()
        if (amountRupees == null || amountRupees <= 0) {
            _uiState.update { it.copy(errorMessage = "Enter a valid amount") }
            return
        }

        // The amount field only accepts whole rupees, but an edited expense's original
        // amount can carry paise (e.g. SMS-parsed amounts). If the rupee value shown is
        // still what was loaded, keep the exact original paise instead of truncating it.
        val amountPaise = state.originalAmountPaise
            ?.takeIf { it / 100 == amountRupees }
            ?: (amountRupees * 100)

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            runCatching {
                addExpenseUseCase(
                    Expense(
                        id = state.expenseId ?: 0,
                        merchant = state.merchant.trim(),
                        category = state.selectedCategory,
                        amountPaise = amountPaise,
                        paymentMode = state.paymentMode,
                        createdAtMillis = state.selectedDateMillis,
                        sourceHash = state.sourceHash
                    )
                )
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, saved = true) }
                checkBudgetAlert(category = state.selectedCategory, dateMillis = state.selectedDateMillis)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Unable to save expense"
                    )
                }
            }
        }
    }

    /** Posts a local notification if this category's budget just crossed Near-Limit/Exceeded. */
    private fun checkBudgetAlert(category: String, dateMillis: Long) {
        viewModelScope.launch {
            runCatching {
                val settings = appSettingsRepository.observeSettings().first()
                if (!settings.budgetAlertsEnabled) return@runCatching
                val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(Date(dateMillis))
                val overview = getBudgetsUseCase(monthKey).first()
                    .firstOrNull { it.category.name == category }
                    ?: return@runCatching
                if (overview.alertStatus != BudgetAlertStatus.Safe) {
                    budgetAlertNotifier.notifyBudgetAlert(category, overview.alertStatus)
                }
            }
        }
    }
}
