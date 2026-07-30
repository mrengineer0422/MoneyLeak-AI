package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.domain.repository.CategoryRepository
import javax.inject.Inject

class AddCategoryUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    suspend operator fun invoke(name: String, icon: String, color: String): Long {
        val trimmedName = name.trim()
        require(trimmedName.isNotBlank()) { "Enter a category name" }
        require(trimmedName.length <= 30) { "Category name is too long" }

        return categoryRepository.addCategory(name = trimmedName, icon = icon, color = color)
    }
}
