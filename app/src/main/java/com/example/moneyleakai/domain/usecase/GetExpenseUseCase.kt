package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.domain.model.Expense
import com.example.moneyleakai.domain.repository.ExpenseRepository
import javax.inject.Inject

class GetExpenseUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository
) {
    suspend operator fun invoke(expenseId: Long): Expense? {
        return expenseRepository.getExpenseById(expenseId)
    }
}
