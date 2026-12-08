package com.example.sipad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipad.data.remote.UnauthorizedException
import com.example.sipad.data.remote.dto.MyTeamDataDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TeamUiState(
    val isLoading: Boolean = false,
    val hasLoaded: Boolean = false,
    val myTeamData: MyTeamDataDto? = null,
    val errorMessage: String? = null,
    val unauthorized: Boolean = false
)

class TeamViewModel(
    private val repository: TeamRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeamUiState())
    val uiState: StateFlow<TeamUiState> = _uiState.asStateFlow()

    fun loadMyTeam(force: Boolean = false) {
        val current = _uiState.value
        if (current.isLoading || (current.hasLoaded && !force)) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                unauthorized = false
            )

            repository.getMyTeam()
                .onSuccess { data ->
                    _uiState.value = TeamUiState(
                        isLoading = false,
                        hasLoaded = true,
                        myTeamData = data,
                        errorMessage = null
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                            ?: "Terjadi kesalahan saat mengambil data kelompok.",
                        unauthorized = error is UnauthorizedException
                    )
                }
        }
    }

    fun reset() {
        _uiState.value = TeamUiState()
    }
}
