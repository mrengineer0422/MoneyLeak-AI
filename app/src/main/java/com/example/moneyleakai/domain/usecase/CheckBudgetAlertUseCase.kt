package com.example.moneyleakai.domain.usecase

import com.example.moneyleakai.domain.model.BudgetAlertStatus
import javax.inject.Inject

class CheckBudgetAlertUseCase @Inject constructor() {
    operator fun invoke(
        amountSpentPaise: Long,
        monthlyLimitPaise: Long,
        alertThreshold: Float
    ): BudgetAlertStatus {
        if (monthlyLimitPaise <= 0) return BudgetAlertStatus.Safe

        val percentageUsed = amountSpentPaise.toFloat() / monthlyLimitPaise.toFloat()
        return when {
            percentageUsed >= 1f -> BudgetAlertStatus.Exceeded
            percentageUsed >= alertThreshold -> BudgetAlertStatus.NearLimit
            else -> BudgetAlertStatus.Safe
        }
    }
}
