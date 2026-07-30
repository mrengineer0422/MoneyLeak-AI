package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.data.auth.GoogleAuthService
import com.example.moneyleakai.domain.repository.AppSettingsRepository
import com.example.moneyleakai.domain.repository.BudgetRepository
import com.example.moneyleakai.domain.repository.CategoryRepository
import com.example.moneyleakai.domain.repository.ExpenseRepository
import javax.inject.Inject

/** A genuine full wipe: every expense, budget, category, and profile field, plus signing out. */
class DeleteAllUserDataUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val appSettingsRepository: AppSettingsRepository,
    private val googleAuthService: GoogleAuthService
) {
    suspend operator fun invoke() {
        googleAuthService.signOut()
        expenseRepository.deleteAllExpenses()
        budgetRepository.deleteAllBudgets()
        categoryRepository.deleteAllCategories()
        appSettingsRepository.deleteProfile()
    }
}
