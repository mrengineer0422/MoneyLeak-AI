package com.example.moneyleakai.data.repository

import com.example.moneyleakai.data.local.BudgetDao
import com.example.moneyleakai.data.local.BudgetEntity
import com.example.moneyleakai.domain.model.Budget
import com.example.moneyleakai.domain.repository.BudgetRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomBudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao
) : BudgetRepository {
    override fun observeBudgets(month: String): Flow<List<Budget>> {
        return budgetDao.observeBudgetsForMonth(month).map { budgets ->
            budgets.map { it.toDomain() }
        }
    }

    override suspend fun addBudget(
        categoryId: Long,
        monthlyLimitPaise: Long,
        month: String,
        alertThreshold: Float
    ) {
        budgetDao.upsertBudget(
            BudgetEntity(
                categoryId = categoryId,
                monthlyLimit = monthlyLimitPaise,
                month = month,
                alertThreshold = alertThreshold,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun deleteAllBudgets() {
        budgetDao.deleteAllBudgets()
    }
}

private fun BudgetEntity.toDomain(): Budget {
    return Budget(
        id = id,
        categoryId = categoryId,
        monthlyLimitPaise = monthlyLimit,
        month = month,
        alertThreshold = alertThreshold,
        createdAtMillis = createdAt
    )
}
