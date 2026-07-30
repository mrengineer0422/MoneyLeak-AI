package com.example.moneyleakai.feature.auth.presentation

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyleakai.data.auth.GoogleAuthService
import com.example.moneyleakai.domain.model.AppSettings
import com.example.moneyleakai.domain.repository.AppSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val settings: AppSettings = AppSettings(),
    val nameInput: String = "",
    val emailInput: String = "",
    val cityInput: String = "",
    val monthlyIncomeInput: String = "",
    val salaryCreditDayInput: String = "1",
    val isSaving: Boolean = false,
    val errorMessage: String? = null
) {
    val isSignedIn: Boolean
        get() = settings.isLoggedIn
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val appSettingsRepository: AppSettingsRepository,
    private val googleAuthService: GoogleAuthService
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            appSettingsRepository.observeSettings().collect { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
        }
    }

    fun updateName(value: String) {
        _uiState.update { it.copy(nameInput = value, errorMessage = null) }
    }

    fun updateEmail(value: String) {
        _uiState.update { it.copy(emailInput = value.trim(), errorMessage = null) }
    }

    fun updateCity(value: String) {
        _uiState.update { it.copy(cityInput = value, errorMessage = null) }
    }

    fun updateMonthlyIncome(value: String) {
        _uiState.update {
            it.copy(monthlyIncomeInput = value.filter { char -> char.isDigit() }, errorMessage = null)
        }
    }

    fun updateSalaryCreditDay(value: String) {
        _uiState.update {
            it.copy(salaryCreditDayInput = value.filter { char -> char.isDigit() }.take(2), errorMessage = null)
        }
    }

    fun signUpWithBasicDetails() {
        val state = _uiState.value
        val incomeRupees = state.monthlyIncomeInput.toLongOrNull()
        val salaryCreditDay = state.salaryCreditDayInput.toIntOrNull()

        when {
            state.nameInput.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Enter your name") }
                return
            }
            !state.emailInput.isValidEmail() -> {
                _uiState.update { it.copy(errorMessage = "Enter a valid email") }
                return
            }
            state.cityInput.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Enter your city") }
                return
            }
            incomeRupees == null || incomeRupees <= 0 -> {
                _uiState.update { it.copy(errorMessage = "Enter a valid monthly income") }
                return
            }
            salaryCreditDay == null || salaryCreditDay !in 1..31 -> {
                _uiState.update { it.copy(errorMessage = "Salary credit day must be between 1 and 31") }
                return
            }
        }

        saveProfile(
            name = state.nameInput.trim(),
            email = state.emailInput.lowercase(),
            authProvider = "Basic",
            city = state.cityInput.trim(),
            monthlyIncomePaise = incomeRupees * 100,
            salaryCreditDay = salaryCreditDay
        )
    }

    fun continueWithGoogle(activity: Activity?) {
        if (activity == null) {
            _uiState.update { it.copy(errorMessage = "Google sign-in needs an active screen.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            runCatching {
                googleAuthService.signIn(activity)
            }.onSuccess { account ->
                // Preserve any previously-saved city/income/salary day so signing back in
                // (e.g. after Sign Out) restores the same profile instead of blanking it.
                val existing = _uiState.value.settings
                saveProfile(
                    name = account.name,
                    email = account.email,
                    authProvider = "Google",
                    city = existing.city,
                    monthlyIncomePaise = existing.monthlyIncomePaise,
                    salaryCreditDay = existing.salaryCreditDay
                )
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Unable to sign in with Google"
                    )
                }
            }
        }
    }

    private fun saveProfile(
        name: String,
        email: String,
        authProvider: String,
        city: String,
        monthlyIncomePaise: Long,
        salaryCreditDay: Int
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            runCatching {
                appSettingsRepository.saveProfile(
                    name = name,
                    email = email,
                    authProvider = authProvider,
                    city = city,
                    monthlyIncomePaise = monthlyIncomePaise,
                    salaryCreditDay = salaryCreditDay,
                    currencyCode = "INR"
                )
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Unable to create profile"
                    )
                }
            }
        }
    }
}

private fun String.isValidEmail(): Boolean {
    return contains("@") && substringAfter("@").contains(".")
}
