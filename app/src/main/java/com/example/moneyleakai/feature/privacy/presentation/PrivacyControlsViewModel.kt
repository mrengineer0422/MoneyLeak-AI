package com.example.moneyleakai.feature.privacy.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyleakai.domain.repository.AppSettingsRepository
import com.example.moneyleakai.domain.usecase.DeleteAllUserDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PrivacyControlsUiState(
    val showConfirmDialog: Boolean = false,
    val isDeleting: Boolean = false,
    val deleted: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class PrivacyControlsViewModel @Inject constructor(
    private val appSettingsRepository: AppSettingsRepository,
    private val deleteAllUserDataUseCase: DeleteAllUserDataUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(PrivacyControlsUiState())
    val uiState: StateFlow<PrivacyControlsUiState> = _uiState.asStateFlow()

    fun requestDeleteAllData() {
        _uiState.update { it.copy(showConfirmDialog = true) }
    }

    fun cancelDeleteAllData() {
        _uiState.update { it.copy(showConfirmDialog = false) }
    }

    fun confirmDeleteAllData() {
        viewModelScope.launch {
            _uiState.update { it.copy(showConfirmDialog = false, isDeleting = true, errorMessage = null) }
            runCatching {
                val photoPath = appSettingsRepository.observeSettings().first().profilePhotoUri
                deleteAllUserDataUseCase()
                photoPath.takeIf { it.isNotBlank() }?.let { path -> runCatching { File(path).delete() } }
            }.onSuccess {
                _uiState.update { it.copy(isDeleting = false, deleted = true) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isDeleting = false, errorMessage = error.message ?: "Unable to delete your data")
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
