package com.example.moneyleakai.feature.category.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.moneyleakai.domain.model.Category
import com.example.moneyleakai.ui.components.EmptyState
import com.example.moneyleakai.ui.components.InlineErrorBanner
import com.example.moneyleakai.ui.components.MoneyLeakCard
import com.example.moneyleakai.ui.components.categoryIconFor
import com.example.moneyleakai.ui.components.toComposeColorOrDefault
import com.example.moneyleakai.ui.theme.spacing

@Composable
fun CategoryListScreen(
    viewModel: CategoryListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::openAddDialog) {
                Icon(Icons.Filled.Add, contentDescription = "Add category")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(
                start = MaterialTheme.spacing.md,
                end = MaterialTheme.spacing.md,
                top = innerPadding.calculateTopPadding() + MaterialTheme.spacing.md,
                bottom = innerPadding.calculateBottomPadding() + MaterialTheme.spacing.md
            ),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)
        ) {
            if (uiState.categories.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Outlined.Category,
                        title = "No categories yet",
                        message = "Categories will appear here once default categories are seeded or you add your own."
                    )
                }
            } else {
                items(uiState.categories, key = { it.id }) { category ->
                    CategoryRow(
                        category = category,
                        onDeleteClick = { viewModel.requestDeleteCategory(category) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    if (uiState.isAddDialogOpen) {
        AddCategoryDialog(
            name = uiState.newCategoryName,
            selectedIcon = uiState.selectedIcon,
            selectedColor = uiState.selectedColor,
            isSaving = uiState.isSaving,
            errorMessage = uiState.errorMessage,
            onNameChange = viewModel::updateNewCategoryName,
            onIconSelected = viewModel::selectIcon,
            onColorSelected = viewModel::selectColor,
            onDismiss = viewModel::dismissAddDialog,
            onSave = viewModel::saveNewCategory
        )
    }

    uiState.categoryPendingDelete?.let { category ->
        AlertDialog(
            onDismissRequest = viewModel::cancelDeleteCategory,
            title = { Text("Delete \"${category.name}\"?") },
            text = {
                Text(
                    "Expenses already tagged with this category will keep showing \"${category.name}\" " +
                        "but it won't be available to pick for new ones."
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmDeleteCategory) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelDeleteCategory) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CategoryRow(category: Category, onDeleteClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = category.color.toComposeColorOrDefault()
    MoneyLeakCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIconFor(category.icon),
                    contentDescription = null,
                    tint = color
                )
            }
            Spacer(Modifier.width(MaterialTheme.spacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(category.name, fontWeight = FontWeight.SemiBold)
            }
            AssistChip(
                onClick = {},
                enabled = false,
                label = { Text(if (category.isDefault) "Default" else "Custom") }
            )
            if (!category.isDefault) {
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete ${category.name}",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun AddCategoryDialog(
    name: String,
    selectedIcon: String,
    selectedColor: String,
    isSaving: Boolean,
    errorMessage: String?,
    onNameChange: (String) -> Unit,
    onIconSelected: (String) -> Unit,
    onColorSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    val spacing = MaterialTheme.spacing
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                InlineErrorBanner(message = errorMessage)
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Icon", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    items(availableCategoryIcons) { icon ->
                        val isSelected = icon == selectedIcon
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) {
                                        selectedColor.toComposeColorOrDefault().copy(alpha = 0.2f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = if (isSelected) selectedColor.toComposeColorOrDefault() else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onIconSelected(icon) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = categoryIconFor(icon),
                                contentDescription = icon,
                                tint = if (isSelected) selectedColor.toComposeColorOrDefault() else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text("Color", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    items(availableCategoryColors) { colorHex ->
                        val isSelected = colorHex == selectedColor
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(colorHex.toComposeColorOrDefault())
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = CircleShape
                                )
                                .clickable { onColorSelected(colorHex) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = !isSaving) {
                Text(if (isSaving) "Saving..." else "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
