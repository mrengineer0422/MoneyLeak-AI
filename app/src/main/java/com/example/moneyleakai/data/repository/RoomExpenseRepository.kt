package com.example.moneyleakai.data.repository

import com.example.moneyleakai.data.local.ExpenseDao
import com.example.moneyleakai.data.local.ExpenseEntity
import com.example.moneyleakai.domain.model.Expense
import com.example.moneyleakai.domain.repository.ExpenseRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao
) : ExpenseRepository {
    override fun observeExpenses(): Flow<List<Expense>> {
        return expenseDao.observeExpenses().map { expenses ->
            expenses.map { it.toDomain() }
        }
    }

    override suspend fun getExpenseById(expenseId: Long): Expense? {
        return expenseDao.getExpenseById(expenseId)?.toDomain()
    }

    override suspend fun saveExpense(expense: Expense): Long {
        return expenseDao.upsertExpense(expense.toEntity())
    }

    override suspend fun deleteExpense(expenseId: Long) {
        val deletedRows = expenseDao.deleteExpenseById(expenseId)
        check(deletedRows > 0) { "Expense was not found" }
    }

    override suspend fun deleteAllExpenses() {
        expenseDao.deleteAllExpenses()
    }
}

private fun ExpenseEntity.toDomain(): Expense {
    return Expense(
        id = id,
        merchant = merchant,
        category = category,
        amountPaise = amountPaise,
        paymentMode = paymentMode,
        createdAtMillis = createdAtMillis,
        sourceHash = sourceHash
    )
}

private fun Expense.toEntity(): ExpenseEntity {
    return ExpenseEntity(
        id = id,
        merchant = merchant,
        category = category,
        amountPaise = amountPaise,
        paymentMode = paymentMode,
        createdAtMillis = createdAtMillis,
        sourceHash = sourceHash
    )
}
