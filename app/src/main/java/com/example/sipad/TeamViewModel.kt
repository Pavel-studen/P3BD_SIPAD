package com.example.sipad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipad.data.remote.dto.TeamDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TeamUiState(
    val isLoading: Boolean = false,
    val team: TeamDto? = null,
    val errorMessage: String? = null
)

class TeamViewModel(
    private val repository: TeamRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeamUiState())
    val uiState: StateFlow<TeamUiState> = _uiState.asStateFlow()

    fun loadMyTeam() {
        viewModelScope.launch {
            _uiState.value = TeamUiState(isLoading = true)

            repository.getMyTeam()
                .onSuccess { team ->
                    _uiState.value = TeamUiState(
                        isLoading = false,
                        team = team
                    )
                }
                .onFailure { error ->
                    _uiState.value = TeamUiState(
                        isLoading = false,
                        errorMessage = error.message
                            ?: "Terjadi kesalahan saat mengambil data kelompok."
                    )
                }
        }
    }
}
