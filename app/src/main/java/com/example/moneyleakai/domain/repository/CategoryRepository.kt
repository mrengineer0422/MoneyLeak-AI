package com.example.moneyleakai.domain.repository

import com.example.moneyleakai.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>

    suspend fun addCategory(name: String, icon: String, color: String): Long

    /** No-ops for default categories - the underlying query only ever deletes custom ones. */
    suspend fun deleteCategory(categoryId: Long)

    /** Wipes every category, including defaults - they're reseeded automatically next time they're observed. */
    suspend fun deleteAllCategories()
}
