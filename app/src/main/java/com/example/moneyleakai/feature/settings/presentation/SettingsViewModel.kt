package com.example.moneyleakai.feature.settings.presentation

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyleakai.data.auth.GoogleAuthService
import com.example.moneyleakai.domain.model.AppSettings
import com.example.moneyleakai.domain.model.Expense
import com.example.moneyleakai.domain.model.ExpenseFilters
import com.example.moneyleakai.domain.repository.AppSettingsRepository
import com.example.moneyleakai.domain.usecase.GetExpensesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val nameInput: String = "",
    val cityInput: String = "",
    val monthlyIncomeInput: String = "",
    val salaryCreditDayInput: String = "1",
    val isProfileSaving: Boolean = false,
    val isProfileEditing: Boolean = false,
    val isProfileFormDirty: Boolean = false,
    val profileErrorMessage: String? = null,
    val profileSuccessMessage: String? = null,
    val isExporting: Boolean = false,
    val exportMessage: String? = null,
    val exportErrorMessage: String? = null
) {
    val hasAccount: Boolean
        get() = settings.name.isNotBlank() && settings.email.isNotBlank()

    val hasSavedProfile: Boolean
        get() = hasAccount &&
            settings.city.isNotBlank() &&
            settings.monthlyIncomePaise > 0
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val appSettingsRepository: AppSettingsRepository,
    private val googleAuthService: GoogleAuthService,
    private val getExpensesUseCase: GetExpensesUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            appSettingsRepository.observeSettings().collect { settings ->
                _uiState.update { state ->
                    if (state.isProfileFormDirty) {
                        state.copy(settings = settings)
                    } else {
                        state.copy(
                            settings = settings,
                            nameInput = settings.name,
                            cityInput = settings.city,
                            monthlyIncomeInput = settings.monthlyIncomePaise.toRupeeInput(),
                            salaryCreditDayInput = settings.salaryCreditDay.toString()
                        )
                    }
                }
            }
        }
    }

    fun updateName(value: String) {
        _uiState.update {
            it.copy(
                nameInput = value,
                isProfileEditing = true,
                isProfileFormDirty = true,
                profileErrorMessage = null,
                profileSuccessMessage = null
            )
        }
    }

    fun updateCity(value: String) {
        _uiState.update {
            it.copy(
                cityInput = value,
                isProfileEditing = true,
                isProfileFormDirty = true,
                profileErrorMessage = null,
                profileSuccessMessage = null
            )
        }
    }

    fun updateMonthlyIncome(value: String) {
        _uiState.update {
            it.copy(
                monthlyIncomeInput = value.filter { char -> char.isDigit() },
                isProfileEditing = true,
                isProfileFormDirty = true,
                profileErrorMessage = null,
                profileSuccessMessage = null
            )
        }
    }

    fun updateSalaryCreditDay(value: String) {
        _uiState.update {
            it.copy(
                salaryCreditDayInput = value.filter { char -> char.isDigit() }.take(2),
                isProfileEditing = true,
                isProfileFormDirty = true,
                profileErrorMessage = null,
                profileSuccessMessage = null
            )
        }
    }

    fun editProfile() {
        val settings = _uiState.value.settings
        _uiState.update {
            it.copy(
                nameInput = settings.name,
                cityInput = settings.city,
                monthlyIncomeInput = settings.monthlyIncomePaise.toRupeeInput(),
                salaryCreditDayInput = settings.salaryCreditDay.toString(),
                isProfileEditing = true,
                isProfileFormDirty = false,
                profileErrorMessage = null,
                profileSuccessMessage = null
            )
        }
    }

    fun cancelProfileEdit() {
        val settings = _uiState.value.settings
        _uiState.update {
            it.copy(
                nameInput = settings.name,
                cityInput = settings.city,
                monthlyIncomeInput = settings.monthlyIncomePaise.toRupeeInput(),
                salaryCreditDayInput = settings.salaryCreditDay.toString(),
                isProfileEditing = false,
                isProfileFormDirty = false,
                profileErrorMessage = null
            )
        }
    }

    fun clearProfileSuccessMessage() {
        _uiState.update {
            it.copy(profileSuccessMessage = null)
        }
    }

    fun saveProfile() {
        val state = _uiState.value
        val incomeRupees = state.monthlyIncomeInput.toLongOrNull()
        val salaryCreditDay = state.salaryCreditDayInput.toIntOrNull()

        when {
            state.nameInput.isBlank() -> {
                _uiState.update { it.copy(profileErrorMessage = "Enter your name") }
                return
            }
            state.cityInput.isBlank() -> {
                _uiState.update { it.copy(profileErrorMessage = "Enter your city") }
                return
            }
            incomeRupees == null || incomeRupees <= 0 -> {
                _uiState.update { it.copy(profileErrorMessage = "Enter a valid monthly income") }
                return
            }
            salaryCreditDay == null || salaryCreditDay !in 1..31 -> {
                _uiState.update { it.copy(profileErrorMessage = "Salary credit day must be between 1 and 31") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isProfileSaving = true, profileErrorMessage = null, profileSuccessMessage = null)
            }
            runCatching {
                appSettingsRepository.saveProfile(
                    name = state.nameInput.trim(),
                    email = state.settings.email,
                    authProvider = state.settings.authProvider.ifBlank { "Basic" },
                    city = state.cityInput.trim(),
                    monthlyIncomePaise = incomeRupees * 100,
                    salaryCreditDay = salaryCreditDay,
                    currencyCode = "INR"
                )
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isProfileSaving = false,
                        isProfileEditing = false,
                        isProfileFormDirty = false,
                        profileSuccessMessage = "Profile saved successfully"
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isProfileSaving = false,
                        profileErrorMessage = error.message ?: "Unable to save profile"
                    )
                }
            }
        }
    }

    fun updateProfilePhoto(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val destination = File(context.filesDir, "profile_photo_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    destination.outputStream().use { output -> input.copyTo(output) }
                } ?: error("Unable to read the selected photo")
                deletePhotoFile(_uiState.value.settings.profilePhotoUri)
                appSettingsRepository.setProfilePhotoUri(destination.absolutePath)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(profileErrorMessage = error.message ?: "Unable to update photo")
                }
            }
        }
    }

    fun removeProfilePhoto() {
        viewModelScope.launch {
            runCatching {
                deletePhotoFile(_uiState.value.settings.profilePhotoUri)
                appSettingsRepository.setProfilePhotoUri(null)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(profileErrorMessage = error.message ?: "Unable to remove photo")
                }
            }
        }
    }

    private fun deletePhotoFile(path: String) {
        path.takeIf { it.isNotBlank() }?.let { runCatching { File(it).delete() } }
    }

    /** Ends the session only - profile, photo, expenses, and budgets all stay put for next sign-in. */
    fun signOut() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isProfileSaving = true, profileErrorMessage = null, profileSuccessMessage = null)
            }
            runCatching {
                googleAuthService.signOut()
                appSettingsRepository.signOut()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isProfileSaving = false,
                        profileErrorMessage = error.message ?: "Unable to sign out"
                    )
                }
            }
        }
    }

    fun deleteProfile() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isProfileSaving = true, profileErrorMessage = null, profileSuccessMessage = null)
            }
            runCatching {
                googleAuthService.signOut()
                deletePhotoFile(_uiState.value.settings.profilePhotoUri)
                appSettingsRepository.deleteProfile()
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        nameInput = "",
                        cityInput = "",
                        monthlyIncomeInput = "",
                        salaryCreditDayInput = "1",
                        isProfileSaving = false,
                        isProfileEditing = false,
                        isProfileFormDirty = false,
                        profileSuccessMessage = "Profile deleted"
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isProfileSaving = false,
                        profileErrorMessage = error.message ?: "Unable to delete profile"
                    )
                }
            }
        }
    }

    fun setBudgetAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            appSettingsRepository.setBudgetAlertsEnabled(enabled)
        }
    }

    fun clearExportMessage() {
        _uiState.update { it.copy(exportMessage = null) }
    }

    fun exportMonthlyReport() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isExporting = true, exportMessage = null, exportErrorMessage = null)
            }
            runCatching {
                val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
                val expenses = getExpensesUseCase(ExpenseFilters(month = monthKey)).first()
                require(expenses.isNotEmpty()) { "No expenses to export for this month yet" }
                val fileName = "MoneyLeak_Report_$monthKey.csv"
                writeCsvReport(fileName, buildCsvReport(expenses))
            }.onSuccess { location ->
                _uiState.update {
                    it.copy(isExporting = false, exportMessage = "Saved to $location")
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isExporting = false,
                        exportErrorMessage = error.message ?: "Unable to export report"
                    )
                }
            }
        }
    }

    private fun buildCsvReport(expenses: List<Expense>): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val builder = StringBuilder("Date,Merchant,Category,Payment Mode,Amount (INR),Source\n")
        expenses.sortedBy { it.createdAtMillis }.forEach { expense ->
            builder
                .append(dateFormat.format(Date(expense.createdAtMillis))).append(',')
                .append(expense.merchant.csvEscaped()).append(',')
                .append(expense.category.csvEscaped()).append(',')
                .append(expense.paymentMode.csvEscaped()).append(',')
                .append(expense.amountPaise / 100.0).append(',')
                .append(if (expense.sourceHash != null) "SMS" else "Manual")
                .append('\n')
        }
        return builder.toString()
    }

    private fun String.csvEscaped(): String {
        return if (any { it == ',' || it == '"' || it == '\n' }) {
            "\"" + replace("\"", "\"\"") + "\""
        } else {
            this
        }
    }

    /** Saves to the public Downloads folder on API 29+ (no permission needed via MediaStore);
     * falls back to the app's own external files dir on older versions (also permission-free). */
    private fun writeCsvReport(fileName: String, content: String): String {
        if (Build.VERSION.SDK_INT >= 29) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "text/csv")
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("Unable to create export file")
            resolver.openOutputStream(uri)?.use { it.write(content.toByteArray()) }
                ?: error("Unable to write export file")
            return "Downloads/$fileName"
        }

        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: error("Unable to access device storage")
        File(dir, fileName).writeText(content)
        return "Android/data/${context.packageName}/files/Download/$fileName"
    }
}

private fun Long.toRupeeInput(): String {
    return if (this <= 0L) "" else (this / 100).toString()
}
