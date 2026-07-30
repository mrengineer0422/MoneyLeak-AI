package com.example.moneyleakai.data.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.moneyleakai.domain.model.AppSettings
import com.example.moneyleakai.domain.repository.AppSettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.appSettingsDataStore by preferencesDataStore(name = "app_settings")

@Singleton
class DataStoreAppSettingsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) : AppSettingsRepository {
    override fun observeSettings(): Flow<AppSettings> {
        return context.appSettingsDataStore.data
            .catch { emit(emptyPreferences()) }
            .map { preferences ->
                AppSettings(
                    name = preferences[PROFILE_NAME].orEmpty(),
                    email = preferences[PROFILE_EMAIL].orEmpty(),
                    authProvider = preferences[AUTH_PROVIDER].orEmpty(),
                    profilePhotoUri = preferences[PROFILE_PHOTO_URI].orEmpty(),
                    city = preferences[PROFILE_CITY].orEmpty(),
                    monthlyIncomePaise = preferences[MONTHLY_INCOME_PAISE] ?: 0L,
                    salaryCreditDay = preferences[SALARY_CREDIT_DAY] ?: 1,
                    currencyCode = preferences[CURRENCY_CODE] ?: "INR",
                    budgetAlertsEnabled = preferences[BUDGET_ALERTS_ENABLED] ?: true,
                    // Installs saved before Sign Out existed have no IS_LOGGED_IN key yet;
                    // treat an existing profile as logged in so upgrading doesn't force a re-login.
                    isLoggedIn = preferences[IS_LOGGED_IN]
                        ?: (!preferences[PROFILE_NAME].isNullOrBlank() && !preferences[PROFILE_EMAIL].isNullOrBlank())
                )
            }
    }

    override suspend fun setBudgetAlertsEnabled(enabled: Boolean) {
        updateBoolean(BUDGET_ALERTS_ENABLED, enabled)
    }

    override suspend fun setProfilePhotoUri(uri: String?) {
        context.appSettingsDataStore.edit { preferences ->
            if (uri.isNullOrBlank()) {
                preferences.remove(PROFILE_PHOTO_URI)
            } else {
                preferences[PROFILE_PHOTO_URI] = uri
            }
        }
    }

    override suspend fun saveProfile(
        name: String,
        email: String,
        authProvider: String,
        city: String,
        monthlyIncomePaise: Long,
        salaryCreditDay: Int,
        currencyCode: String
    ) {
        context.appSettingsDataStore.edit { preferences ->
            preferences[PROFILE_NAME] = name
            preferences[PROFILE_EMAIL] = email
            preferences[AUTH_PROVIDER] = authProvider
            preferences[PROFILE_CITY] = city
            preferences[MONTHLY_INCOME_PAISE] = monthlyIncomePaise
            preferences[SALARY_CREDIT_DAY] = salaryCreditDay
            preferences[CURRENCY_CODE] = currencyCode
            preferences[IS_LOGGED_IN] = true
        }
    }

    override suspend fun deleteProfile() {
        context.appSettingsDataStore.edit { preferences ->
            preferences.remove(PROFILE_NAME)
            preferences.remove(PROFILE_EMAIL)
            preferences.remove(AUTH_PROVIDER)
            preferences.remove(PROFILE_PHOTO_URI)
            preferences.remove(PROFILE_CITY)
            preferences.remove(MONTHLY_INCOME_PAISE)
            preferences.remove(SALARY_CREDIT_DAY)
            preferences.remove(CURRENCY_CODE)
            preferences.remove(IS_LOGGED_IN)
        }
    }

    override suspend fun signOut() {
        context.appSettingsDataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = false
        }
    }

    private suspend fun updateBoolean(
        key: Preferences.Key<Boolean>,
        enabled: Boolean
    ) {
        context.appSettingsDataStore.edit { preferences ->
            preferences[key] = enabled
        }
    }

    private companion object {
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_EMAIL = stringPreferencesKey("profile_email")
        val AUTH_PROVIDER = stringPreferencesKey("auth_provider")
        val PROFILE_PHOTO_URI = stringPreferencesKey("profile_photo_uri")
        val PROFILE_CITY = stringPreferencesKey("profile_city")
        val MONTHLY_INCOME_PAISE = longPreferencesKey("monthly_income_paise")
        val SALARY_CREDIT_DAY = intPreferencesKey("salary_credit_day")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val BUDGET_ALERTS_ENABLED = booleanPreferencesKey("budget_alerts_enabled")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }
}
