package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.domain.repository.ExpenseRepository
import javax.inject.Inject

class DeleteExpenseUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository
) {
    suspend operator fun invoke(expenseId: Long) {
        require(expenseId > 0) { "Invalid expense" }
        expenseRepository.deleteExpense(expenseId)
    }
}
