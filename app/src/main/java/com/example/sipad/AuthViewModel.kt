package com.example.sipad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipad.data.remote.dto.GoogleCallbackRequestDto
import com.example.sipad.data.remote.dto.LoginResponseDto
import com.example.sipad.data.remote.dto.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val googleRedirectUrl: String? = null,
    val loginResponse: LoginResponseDto? = null,
    val currentUser: UserDto? = null,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun googleRedirect(redirectUri: String? = null) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            repository.googleRedirect(redirectUri)
                .onSuccess { url ->
                    _uiState.value = AuthUiState(
                        googleRedirectUrl = url
                    )
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState(
                        errorMessage = error.message
                            ?: "Gagal mendapatkan URL Google."
                    )
                }
        }
    }

    fun googleCallback(request: GoogleCallbackRequestDto) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            repository.googleCallback(request)
                .onSuccess { response ->
                    repository.getCurrentUser()
                        .onSuccess { user ->
                            _uiState.value = AuthUiState(
                                loginResponse = response,
                                currentUser = user
                            )
                        }
                        .onFailure { error ->
                            _uiState.value = AuthUiState(
                                errorMessage = error.message
                                    ?: "Gagal mengambil profil pengguna."
                            )
                        }
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState(
                        errorMessage = error.message
                            ?: "Autentikasi gagal."
                    )
                }
        }
    }

    fun exchangeCode(code: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            repository.exchangeCode(code)
                .onSuccess { response ->
                    repository.getCurrentUser()
                        .onSuccess { user ->
                            _uiState.value = AuthUiState(
                                loginResponse = response,
                                currentUser = user
                            )
                        }
                        .onFailure { error ->
                            _uiState.value = AuthUiState(
                                errorMessage = error.message
                                    ?: "Gagal mengambil profil pengguna."
                            )
                        }
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState(
                        errorMessage = error.message
                            ?: "Autentikasi gagal."
                    )
                }
        }
    }

    fun logout() {
        repository.logout()
        _uiState.value = AuthUiState()
    }
}
