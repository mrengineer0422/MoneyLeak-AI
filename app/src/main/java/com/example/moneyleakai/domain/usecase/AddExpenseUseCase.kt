package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.domain.model.Expense
import com.example.moneyleakai.domain.repository.ExpenseRepository
import javax.inject.Inject

class AddExpenseUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository
) {
    suspend operator fun invoke(expense: Expense): Long {
        validate(expense)
        return expenseRepository.saveExpense(expense)
    }

    private fun validate(expense: Expense) {
        require(expense.amountPaise > 0) { "Enter a valid amount" }
        require(expense.merchant.isNotBlank()) { "Enter merchant or note" }
        require(expense.category.isNotBlank()) { "Select a category" }
        require(expense.paymentMode.isNotBlank()) { "Select payment mode" }
    }
}
