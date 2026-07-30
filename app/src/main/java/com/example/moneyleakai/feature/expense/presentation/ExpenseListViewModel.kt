package com.example.moneyleakai.feature.expense.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyleakai.domain.model.Expense
import com.example.moneyleakai.domain.model.ExpenseFilters
import com.example.moneyleakai.domain.model.ExpenseSourceFilter
import com.example.moneyleakai.domain.usecase.DeleteExpenseUseCase
import com.example.moneyleakai.domain.usecase.GetExpensesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.net.URLDecoder
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExpenseListUiState(
    val expenses: List<Expense> = emptyList(),
    val selectedMonth: String? = null,
    val periodMode: TransactionPeriodMode = TransactionPeriodMode.Monthly,
    val selectedWeek: TransactionWeekFilter = TransactionWeekFilter.AllWeeks,
    val selectedCategory: String? = null,
    val selectedPaymentMode: String? = null,
    val searchQuery: String = "",
    val selectedSource: ExpenseSourceFilter = ExpenseSourceFilter.All,
    val reviewOnly: Boolean = false,
    val availableMonths: List<String> = emptyList(),
    val availableCategories: List<String> = emptyList(),
    val availablePaymentModes: List<String> = emptyList(),
    val allExpenseCount: Int = 0,
    val transactionCount: Int = 0,
    val needReviewCount: Int = 0,
    val dailyAveragePaise: Long = 0,
    val totalAmountPaise: Long = 0,
    val expensePendingDelete: Expense? = null,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null
) {
    val hasActiveFilters: Boolean
        get() = selectedMonth != null ||
            selectedWeek != TransactionWeekFilter.AllWeeks ||
            selectedCategory != null ||
            selectedPaymentMode != null ||
            searchQuery.isNotBlank() ||
            selectedSource != ExpenseSourceFilter.All ||
            reviewOnly
}

enum class TransactionPeriodMode {
    Monthly,
    Weekly
}

enum class TransactionWeekFilter {
    ThisWeek,
    LastWeek,
    AllWeeks
}

private data class ExpenseListFilterState(
    val periodMode: TransactionPeriodMode = TransactionPeriodMode.Monthly,
    val selectedMonth: String? = null,
    val selectedWeek: TransactionWeekFilter = TransactionWeekFilter.AllWeeks,
    val category: String? = null,
    val paymentMode: String? = null,
    val searchQuery: String = "",
    val source: ExpenseSourceFilter = ExpenseSourceFilter.All,
    val reviewOnly: Boolean = false
) {
    fun toExpenseFilters(): ExpenseFilters {
        val weekRange = if (periodMode == TransactionPeriodMode.Weekly) {
            selectedWeek.toDateRange()
        } else {
            null
        }
        return ExpenseFilters(
            month = if (periodMode == TransactionPeriodMode.Monthly) selectedMonth else null,
            startMillis = weekRange?.first,
            endMillis = weekRange?.second,
            category = category,
            paymentMode = paymentMode,
            searchQuery = searchQuery,
            source = source,
            reviewOnly = reviewOnly
        )
    }
}

private data class ExpenseOperationState(
    val expensePendingDelete: Expense? = null,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ExpenseListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getExpensesUseCase: GetExpensesUseCase,
    private val deleteExpenseUseCase: DeleteExpenseUseCase
) : ViewModel() {
    private val filters = MutableStateFlow(ExpenseListFilterState())
    private val operationState = MutableStateFlow(ExpenseOperationState())

    init {
        // Arriving from a Dashboard category tile tap pre-filters the list to that category.
        savedStateHandle.get<String>("category")
            ?.let { runCatching { URLDecoder.decode(it, "UTF-8") }.getOrNull() }
            ?.let(::applyQuickCategory)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ExpenseListUiState> = combine(
        filters.flatMapLatest { getExpensesUseCase(it.toExpenseFilters()) },
        getExpensesUseCase(ExpenseFilters()),
        filters,
        operationState
    ) { filteredExpenses, allExpenses, currentFilterState, currentOperation ->
        ExpenseListUiState(
            expenses = filteredExpenses,
            selectedMonth = currentFilterState.selectedMonth,
            periodMode = currentFilterState.periodMode,
            selectedWeek = currentFilterState.selectedWeek,
            selectedCategory = currentFilterState.category,
            selectedPaymentMode = currentFilterState.paymentMode,
            searchQuery = currentFilterState.searchQuery,
            selectedSource = currentFilterState.source,
            reviewOnly = currentFilterState.reviewOnly,
            availableMonths = allExpenses.map { it.createdAtMillis.toMonthKey() }.distinct().sortedDescending(),
            availableCategories = allExpenses.map { it.category }.distinct().sorted(),
            availablePaymentModes = allExpenses.map { it.paymentMode }.distinct().sorted(),
            allExpenseCount = allExpenses.size,
            transactionCount = filteredExpenses.size,
            needReviewCount = filteredExpenses.count { it.category == "Uncategorized" },
            dailyAveragePaise = filteredExpenses.dailyAveragePaise(),
            totalAmountPaise = filteredExpenses.sumOf { it.amountPaise },
            expensePendingDelete = currentOperation.expensePendingDelete,
            isDeleting = currentOperation.isDeleting,
            errorMessage = currentOperation.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpenseListUiState()
    )

    fun selectMonth(month: String?) {
        filters.update {
            it.copy(
                periodMode = TransactionPeriodMode.Monthly,
                selectedMonth = month,
                selectedWeek = TransactionWeekFilter.AllWeeks
            )
        }
    }

    fun selectWeek(week: TransactionWeekFilter) {
        filters.update {
            it.copy(
                periodMode = TransactionPeriodMode.Weekly,
                selectedWeek = week,
                selectedMonth = null
            )
        }
    }

    fun selectPeriodMode(periodMode: TransactionPeriodMode) {
        filters.update {
            when (periodMode) {
                TransactionPeriodMode.Monthly -> it.copy(periodMode = periodMode, selectedWeek = TransactionWeekFilter.AllWeeks)
                TransactionPeriodMode.Weekly -> it.copy(periodMode = periodMode, selectedMonth = null)
            }
        }
    }

    fun selectCategory(category: String?) {
        filters.update { it.copy(category = category) }
    }

    fun selectPaymentMode(paymentMode: String?) {
        filters.update { it.copy(paymentMode = paymentMode) }
    }

    fun updateSearchQuery(query: String) {
        filters.update { it.copy(searchQuery = query) }
    }

    fun selectSource(source: ExpenseSourceFilter) {
        filters.update { it.copy(source = source) }
    }

    fun setReviewOnly(enabled: Boolean) {
        filters.update { it.copy(reviewOnly = enabled) }
    }

    fun applyQuickCategory(category: String?) {
        filters.update {
            it.copy(
                category = category,
                reviewOnly = false
            )
        }
    }

    fun clearFilters() {
        filters.value = ExpenseListFilterState()
    }

    fun requestDeleteExpense(expense: Expense) {
        operationState.update {
            it.copy(expensePendingDelete = expense, errorMessage = null)
        }
    }

    fun cancelDeleteExpense() {
        operationState.update {
            it.copy(expensePendingDelete = null, isDeleting = false)
        }
    }

    fun confirmDeleteExpense() {
        val expense = operationState.value.expensePendingDelete ?: return
        viewModelScope.launch {
            operationState.update {
                it.copy(isDeleting = true, errorMessage = null)
            }
            runCatching {
                deleteExpenseUseCase(expense.id)
            }.onSuccess {
                operationState.update {
                    it.copy(expensePendingDelete = null, isDeleting = false)
                }
            }.onFailure { error ->
                operationState.update {
                    it.copy(
                        isDeleting = false,
                        errorMessage = error.message ?: "Unable to delete expense"
                    )
                }
            }
        }
    }

    fun clearError() {
        operationState.update { it.copy(errorMessage = null) }
    }
}

fun currentMonthKey(): String {
    return SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
}

private fun Long.toMonthKey(): String {
    return SimpleDateFormat("yyyy-MM", Locale.US).format(Date(this))
}

private fun List<Expense>.dailyAveragePaise(): Long {
    if (isEmpty()) return 0
    val dayCount = map { it.createdAtMillis.toDayKey() }.distinct().size.coerceAtLeast(1)
    return sumOf { it.amountPaise } / dayCount
}

private fun Long.toDayKey(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(this))
}

private fun TransactionWeekFilter.toDateRange(): Pair<Long, Long>? {
    if (this == TransactionWeekFilter.AllWeeks) return null
    val calendar = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    }
    if (this == TransactionWeekFilter.LastWeek) {
        calendar.add(Calendar.WEEK_OF_YEAR, -1)
    }
    val start = calendar.timeInMillis
    calendar.add(Calendar.DAY_OF_YEAR, 7)
    return start to calendar.timeInMillis
}
