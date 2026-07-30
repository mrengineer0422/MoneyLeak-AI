package com.example.moneyleakai.domain.repository

import com.example.moneyleakai.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface AppSettingsRepository {
    fun observeSettings(): Flow<AppSettings>

    suspend fun setBudgetAlertsEnabled(enabled: Boolean)

    suspend fun setProfilePhotoUri(uri: String?)

    suspend fun saveProfile(
        name: String,
        email: String,
        authProvider: String,
        city: String,
        monthlyIncomePaise: Long,
        salaryCreditDay: Int,
        currencyCode: String = "INR"
    )

    suspend fun deleteProfile()

    /** Ends the session without touching the saved profile, expenses, or budgets - signing back in restores everything. */
    suspend fun signOut()
}
