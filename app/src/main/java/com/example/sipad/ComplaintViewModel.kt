package com.example.sipad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipad.data.remote.dto.TeammateDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

data class ComplaintUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val teammates: List<TeammateDto> = emptyList(),
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class ComplaintViewModel(
    private val repository: ComplaintRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ComplaintUiState())
    val uiState: StateFlow<ComplaintUiState> = _uiState.asStateFlow()

    fun loadTeammates() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.getTeammates()
                .onSuccess { teammates ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        teammates = teammates
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                            ?: "Gagal mengambil daftar rekan satu tim."
                    )
                }
        }
    }

    fun submitComplaint(
        teamMemberId: Int,
        reason: String,
        description: String,
        evidenceFiles: List<MultipartBody.Part>
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                errorMessage = null,
                successMessage = null
            )

            repository.submitComplaint(
                teamMemberId = teamMemberId,
                reason = reason,
                description = description,
                evidenceFiles = evidenceFiles
            )
                .onSuccess { message ->
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        successMessage = message
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errorMessage = error.message
                            ?: "Gagal mengirim pengaduan."
                    )
                }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            successMessage = null,
            errorMessage = null
        )
    }
}
