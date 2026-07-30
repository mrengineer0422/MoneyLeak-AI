package com.example.moneyleakai.domain.repository

import com.example.moneyleakai.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun observeBudgets(month: String): Flow<List<Budget>>

    suspend fun addBudget(
        categoryId: Long,
        monthlyLimitPaise: Long,
        month: String,
        alertThreshold: Float
    )

    suspend fun deleteAllBudgets()
}
