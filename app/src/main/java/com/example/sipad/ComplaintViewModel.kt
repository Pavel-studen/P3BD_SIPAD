package com.example.sipad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipad.data.remote.UnauthorizedException
import com.example.sipad.data.remote.dto.ComplaintDto
import com.example.sipad.data.remote.dto.TeammateDto
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

data class ComplaintUiState(
    val isLoading: Boolean = false,
    val hasLoaded: Boolean = false,
    val isSubmitting: Boolean = false,
    val teammates: List<TeammateDto> = emptyList(),
    val teammatesError: String? = null,
    val complaints: List<ComplaintDto> = emptyList(),
    val successMessage: String? = null,
    val errorMessage: String? = null,
    val unauthorized: Boolean = false
)

class ComplaintViewModel(
    private val repository: ComplaintRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ComplaintUiState())
    val uiState: StateFlow<ComplaintUiState> = _uiState.asStateFlow()

    fun loadComplaintContext(force: Boolean = false) {
        val current = _uiState.value
        if (current.isLoading || (current.hasLoaded && !force)) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                teammatesError = null,
                errorMessage = null,
                unauthorized = false
            )

            val matesDeferred = async { repository.getTeammates() }
            val historyDeferred = async { repository.getComplaints() }

            val matesResult = matesDeferred.await()
            val historyResult = historyDeferred.await()

            val unauthorized = matesResult.exceptionOrNull() is UnauthorizedException ||
                historyResult.exceptionOrNull() is UnauthorizedException

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                hasLoaded = true,
                teammates = matesResult.getOrDefault(emptyList()),
                teammatesError = matesResult.exceptionOrNull()?.message,
                complaints = historyResult.getOrDefault(_uiState.value.complaints),
                unauthorized = unauthorized
            )
        }
    }

    fun submitComplaint(
        reportedId: Int,
        reason: String,
        details: String,
        evidenceFile: MultipartBody.Part
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                errorMessage = null,
                successMessage = null,
                unauthorized = false
            )

            repository.submitComplaint(
                reportedId = reportedId,
                reason = reason,
                details = details,
                evidenceFile = evidenceFile
            )
                .onSuccess { message ->
                    val refreshedHistory = repository.getComplaints()
                        .getOrDefault(_uiState.value.complaints)

                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        complaints = refreshedHistory,
                        successMessage = message
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errorMessage = error.message ?: "Gagal mengirim pengaduan.",
                        unauthorized = error is UnauthorizedException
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

    fun reset() {
        _uiState.value = ComplaintUiState()
    }
}
