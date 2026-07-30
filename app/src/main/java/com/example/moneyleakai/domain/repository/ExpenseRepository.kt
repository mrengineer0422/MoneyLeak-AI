package com.example.moneyleakai.domain.repository

import com.example.moneyleakai.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeExpenses(): Flow<List<Expense>>

    suspend fun getExpenseById(expenseId: Long): Expense?

    suspend fun saveExpense(expense: Expense): Long

    suspend fun deleteExpense(expenseId: Long)

    suspend fun deleteAllExpenses()
}
