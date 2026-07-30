package com.example.moneyleakai.data.repository

import com.example.moneyleakai.data.local.CategoryDao
import com.example.moneyleakai.data.local.CategoryEntity
import com.example.moneyleakai.domain.model.Category
import com.example.moneyleakai.domain.repository.CategoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

class RoomCategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao
) : CategoryRepository {
    override fun observeCategories(): Flow<List<Category>> {
        return categoryDao.observeCategories()
            .onStart { seedDefaultsIfNeeded() }
            .map { categories -> categories.map { it.toDomain() } }
    }

    override suspend fun addCategory(name: String, icon: String, color: String): Long {
        return categoryDao.insertCategory(
            CategoryEntity(name = name, icon = icon, color = color, isDefault = false)
        )
    }

    override suspend fun deleteCategory(categoryId: Long) {
        categoryDao.deleteCustomCategory(categoryId)
    }

    override suspend fun deleteAllCategories() {
        categoryDao.deleteAllCategories()
    }

    private suspend fun seedDefaultsIfNeeded() {
        if (categoryDao.countCategories() > 0) return

        categoryDao.insertCategories(
            listOf(
                CategoryEntity(name = "Food", icon = "restaurant", color = "#F97316", isDefault = true),
                CategoryEntity(name = "Groceries", icon = "shopping_bag", color = "#16A34A", isDefault = true),
                CategoryEntity(name = "Travel", icon = "directions_car", color = "#2563EB", isDefault = true),
                CategoryEntity(name = "Shopping", icon = "local_mall", color = "#DC2626", isDefault = true),
                CategoryEntity(name = "Subscription", icon = "subscriptions", color = "#7C3AED", isDefault = true),
                CategoryEntity(name = "Bills", icon = "receipt", color = "#0F766E", isDefault = true)
            )
        )
    }
}

private fun CategoryEntity.toDomain(): Category {
    return Category(
        id = id,
        name = name,
        icon = icon,
        color = color,
        isDefault = isDefault
    )
}
