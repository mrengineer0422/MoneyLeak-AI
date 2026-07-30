package com.example.moneyleakai.di

import com.example.moneyleakai.data.repository.RoomBudgetRepository
import com.example.moneyleakai.data.repository.RoomCategoryRepository
import com.example.moneyleakai.data.repository.RoomExpenseRepository
import com.example.moneyleakai.data.settings.DataStoreAppSettingsRepository
import com.example.moneyleakai.domain.repository.AppSettingsRepository
import com.example.moneyleakai.domain.repository.BudgetRepository
import com.example.moneyleakai.domain.repository.CategoryRepository
import com.example.moneyleakai.domain.repository.ExpenseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindExpenseRepository(
        repository: RoomExpenseRepository
    ): ExpenseRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        repository: RoomCategoryRepository
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindBudgetRepository(
        repository: RoomBudgetRepository
    ): BudgetRepository

    @Binds
    @Singleton
    abstract fun bindAppSettingsRepository(
        repository: DataStoreAppSettingsRepository
    ): AppSettingsRepository
}
