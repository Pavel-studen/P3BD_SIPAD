package com.example.sipad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipad.data.remote.dto.DevUserDto
import com.example.sipad.data.remote.dto.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isBooting: Boolean = false,
    val isLoading: Boolean = false,
    val googleRedirectUrl: String? = null,
    val currentUser: UserDto? = null,
    val errorMessage: String? = null,
    val devUsers: List<DevUserDto> = emptyList(),
    val isDevLoading: Boolean = false
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState(isBooting = repository.hasSavedToken()))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun checkSavedSession() {
        if (!repository.hasSavedToken()) {
            _uiState.value = _uiState.value.copy(isBooting = false, currentUser = null)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBooting = true, errorMessage = null)
            repository.getCurrentUser()
                .onSuccess { user ->
                    _uiState.value = _uiState.value.copy(
                        isBooting = false,
                        currentUser = user,
                        errorMessage = null
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isBooting = false,
                        currentUser = null
                    )
                }
        }
    }

    fun googleRedirect() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                googleRedirectUrl = null,
                errorMessage = null
            )

            repository.googleRedirect()
                .onSuccess { url ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        googleRedirectUrl = url
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal mendapatkan URL Google."
                    )
                }
        }
    }

    fun clearGoogleRedirectUrl() {
        if (_uiState.value.googleRedirectUrl != null) {
            _uiState.value = _uiState.value.copy(googleRedirectUrl = null)
        }
    }

    fun googleCallback(code: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isBooting = false,
                isLoading = true,
                googleRedirectUrl = null,
                errorMessage = null
            )

            repository.googleCallback(code)
                .onSuccess { user ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        currentUser = user,
                        errorMessage = null
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        currentUser = null,
                        errorMessage = error.message ?: "Autentikasi gagal."
                    )
                }
        }
    }

    fun setAuthError(message: String) {
        _uiState.value = _uiState.value.copy(
            isBooting = false,
            isLoading = false,
            errorMessage = message
        )
    }

    fun refreshCurrentUser() {
        viewModelScope.launch {
            repository.getCurrentUser()
                .onSuccess { user ->
                    _uiState.value = _uiState.value.copy(currentUser = user)
                }
                .onFailure { error ->
                    if (error is com.example.sipad.data.remote.UnauthorizedException) {
                        _uiState.value = AuthUiState(errorMessage = error.message)
                    }
                }
        }
    }

    fun loadDevUsers() {
        if (!BuildConfig.DEBUG) return
        viewModelScope.launch {
            repository.getDevUsers()
                .onSuccess { users ->
                    _uiState.value = _uiState.value.copy(devUsers = users)
                }
        }
    }

    fun loginWithDevAccount(email: String) {
        if (!BuildConfig.DEBUG) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDevLoading = true, errorMessage = null)
            repository.loginWithDevAccount(email)
                .onSuccess { user ->
                    _uiState.value = _uiState.value.copy(
                        isDevLoading = false,
                        currentUser = user,
                        errorMessage = null
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isDevLoading = false,
                        errorMessage = error.message ?: "Gagal login akun uji."
                    )
                }
        }
    }

    fun handleUnauthorized(message: String? = null) {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = AuthUiState(
                errorMessage = message ?: "Sesi login berakhir. Silakan login kembali."
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = AuthUiState()
        }
    }
}
