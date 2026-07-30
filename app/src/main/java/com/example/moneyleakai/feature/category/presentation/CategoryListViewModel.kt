package com.example.moneyleakai.feature.category.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyleakai.domain.model.Category
import com.example.moneyleakai.domain.usecase.AddCategoryUseCase
import com.example.moneyleakai.domain.usecase.DeleteCategoryUseCase
import com.example.moneyleakai.domain.usecase.GetCategoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

val availableCategoryIcons = listOf(
    "restaurant", "shopping_bag", "directions_car", "local_mall", "subscriptions", "receipt", "other"
)

val availableCategoryColors = listOf(
    "#F97316", "#16A34A", "#2563EB", "#DC2626", "#7C3AED", "#0F766E", "#DB2777", "#CA8A04"
)

data class CategoryListUiState(
    val categories: List<Category> = emptyList(),
    val isAddDialogOpen: Boolean = false,
    val newCategoryName: String = "",
    val selectedIcon: String = availableCategoryIcons.first(),
    val selectedColor: String = availableCategoryColors.first(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val categoryPendingDelete: Category? = null
)

private data class DialogState(
    val isOpen: Boolean = false,
    val name: String = "",
    val icon: String = availableCategoryIcons.first(),
    val color: String = availableCategoryColors.first(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val pendingDelete: Category? = null
)

@HiltViewModel
class CategoryListViewModel @Inject constructor(
    getCategoriesUseCase: GetCategoriesUseCase,
    private val addCategoryUseCase: AddCategoryUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase
) : ViewModel() {
    private val dialogState = MutableStateFlow(DialogState())

    val uiState: StateFlow<CategoryListUiState> = combine(
        getCategoriesUseCase(),
        dialogState
    ) { categories, dialog ->
        CategoryListUiState(
            categories = categories,
            isAddDialogOpen = dialog.isOpen,
            newCategoryName = dialog.name,
            selectedIcon = dialog.icon,
            selectedColor = dialog.color,
            isSaving = dialog.isSaving,
            errorMessage = dialog.errorMessage,
            categoryPendingDelete = dialog.pendingDelete
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CategoryListUiState()
    )

    fun openAddDialog() {
        dialogState.update {
            DialogState(isOpen = true)
        }
    }

    fun dismissAddDialog() {
        dialogState.update { DialogState() }
    }

    fun updateNewCategoryName(name: String) {
        dialogState.update { it.copy(name = name, errorMessage = null) }
    }

    fun selectIcon(icon: String) {
        dialogState.update { it.copy(icon = icon) }
    }

    fun selectColor(color: String) {
        dialogState.update { it.copy(color = color) }
    }

    fun saveNewCategory() {
        val state = dialogState.value
        viewModelScope.launch {
            dialogState.update { it.copy(isSaving = true, errorMessage = null) }
            runCatching {
                addCategoryUseCase(name = state.name, icon = state.icon, color = state.color)
            }.onSuccess {
                dialogState.update { DialogState() }
            }.onFailure { error ->
                dialogState.update {
                    it.copy(isSaving = false, errorMessage = error.message ?: "Unable to add category")
                }
            }
        }
    }

    fun requestDeleteCategory(category: Category) {
        dialogState.update { it.copy(pendingDelete = category, errorMessage = null) }
    }

    fun cancelDeleteCategory() {
        dialogState.update { it.copy(pendingDelete = null) }
    }

    fun confirmDeleteCategory() {
        val category = dialogState.value.pendingDelete ?: return
        viewModelScope.launch {
            runCatching {
                deleteCategoryUseCase(category.id)
            }.onSuccess {
                dialogState.update { it.copy(pendingDelete = null) }
            }.onFailure { error ->
                dialogState.update {
                    it.copy(pendingDelete = null, errorMessage = error.message ?: "Unable to delete category")
                }
            }
        }
    }

    fun clearError() {
        dialogState.update { it.copy(errorMessage = null) }
    }
}
