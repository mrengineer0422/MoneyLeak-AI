package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.domain.model.Category
import com.example.moneyleakai.domain.repository.CategoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    operator fun invoke(): Flow<List<Category>> {
        return categoryRepository.observeCategories()
    }
}
