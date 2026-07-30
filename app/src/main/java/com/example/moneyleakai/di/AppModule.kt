package com.example.moneyleakai.di

import android.content.Context
import androidx.room.Room
import com.example.moneyleakai.data.local.BudgetDao
import com.example.moneyleakai.data.local.CategoryDao
import com.example.moneyleakai.data.local.ExpenseDao
import com.example.moneyleakai.data.local.MIGRATION_1_2
import com.example.moneyleakai.data.local.MIGRATION_2_3
import com.example.moneyleakai.data.local.MoneyLeakDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideMoneyLeakDatabase(
        @ApplicationContext context: Context
    ): MoneyLeakDatabase {
        return Room.databaseBuilder(
            context,
            MoneyLeakDatabase::class.java,
            "moneyleak.db"
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
    }

    @Provides
    fun provideExpenseDao(database: MoneyLeakDatabase): ExpenseDao {
        return database.expenseDao()
    }

    @Provides
    fun provideCategoryDao(database: MoneyLeakDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    fun provideBudgetDao(database: MoneyLeakDatabase): BudgetDao {
        return database.budgetDao()
    }
}
