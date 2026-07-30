package com.example.moneyleakai

import android.app.Application
import com.example.moneyleakai.data.notification.BudgetAlertNotifier
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MoneyLeakAiApplication : Application() {
    @Inject
    lateinit var budgetAlertNotifier: BudgetAlertNotifier

    override fun onCreate() {
        super.onCreate()
        budgetAlertNotifier.createNotificationChannel()
    }
}
