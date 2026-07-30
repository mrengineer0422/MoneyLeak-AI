package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.domain.repository.CategoryRepository
import javax.inject.Inject

class DeleteCategoryUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    suspend operator fun invoke(categoryId: Long) {
        require(categoryId > 0) { "Invalid category" }
        categoryRepository.deleteCategory(categoryId)
    }
}
