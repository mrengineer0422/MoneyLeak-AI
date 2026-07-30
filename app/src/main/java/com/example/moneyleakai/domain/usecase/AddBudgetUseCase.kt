package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.domain.repository.BudgetRepository
import javax.inject.Inject

class AddBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository
) {
    suspend operator fun invoke(
        categoryId: Long,
        monthlyLimitPaise: Long,
        month: String,
        alertThreshold: Float
    ) {
        require(categoryId > 0) { "Select a category" }
        require(monthlyLimitPaise > 0) { "Enter a valid monthly limit" }
        require(alertThreshold in 0.1f..1f) { "Alert threshold must be between 10% and 100%" }

        budgetRepository.addBudget(
            categoryId = categoryId,
            monthlyLimitPaise = monthlyLimitPaise,
            month = month,
            alertThreshold = alertThreshold
        )
    }
}
