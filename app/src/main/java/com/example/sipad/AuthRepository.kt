package com.example.sipad

import com.example.sipad.data.remote.ApiErrorParser
import com.example.sipad.data.remote.ApiService
import com.example.sipad.data.remote.AuthTokenManager
import com.example.sipad.data.remote.UnauthorizedException
import com.example.sipad.data.remote.dto.DevGenerateTokenRequestDto
import com.example.sipad.data.remote.dto.DevUserDto
import com.example.sipad.data.remote.dto.GoogleCallbackRequestDto
import com.example.sipad.data.remote.dto.UserDto

class AuthRepository(
    private val apiService: ApiService
) {

    fun hasSavedToken(): Boolean = !AuthTokenManager.getToken().isNullOrBlank()

    suspend fun googleRedirect(
        redirectUri: String = BuildConfig.GOOGLE_REDIRECT_URI
    ): Result<String> {
        return runCatching {
            val response = apiService.googleRedirect(
                redirectUri = redirectUri,
                platform = "mobile"
            )

            if (!response.isSuccessful) {
                throw ApiErrorParser.toException(response, "Gagal mendapatkan URL Google.")
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            body.url ?: throw Exception("URL Google tidak ditemukan.")
        }
    }

    suspend fun googleCallback(
        code: String,
        redirectUri: String = BuildConfig.GOOGLE_REDIRECT_URI
    ): Result<UserDto> {
        return runCatching {
            val response = apiService.googleCallback(
                GoogleCallbackRequestDto(
                    code = code,
                    redirectUri = redirectUri
                )
            )

            if (!response.isSuccessful) {
                throw ApiErrorParser.toException(response, "Autentikasi Google gagal.")
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            val token = body.token
                ?: throw Exception("Token autentikasi tidak ditemukan.")

            AuthTokenManager.saveToken(token)

            val user = getCurrentUser().getOrElse { body.user ?: throw it }
            ensureStudentRole(user)
            user
        }
    }

    suspend fun getCurrentUser(): Result<UserDto> {
        return runCatching {
            val response = apiService.getCurrentUser()

            if (!response.isSuccessful) {
                val ex = ApiErrorParser.toException(response, "Gagal mengambil profil pengguna.")
                if (ex is UnauthorizedException) {
                    AuthTokenManager.clearToken()
                }
                throw ex
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            val user = body.data
                ?: throw Exception("Data pengguna tidak ditemukan.")

            ensureStudentRole(user)
            user
        }
    }

    suspend fun getDevUsers(): Result<List<DevUserDto>> {
        return runCatching {
            val response = apiService.getDevUsers()
            if (!response.isSuccessful) {
                throw ApiErrorParser.toException(response, "Gagal memuat daftar akun uji.")
            }
            val body = response.body() ?: throw Exception("Response kosong.")
            body.data.orEmpty()
        }
    }

    suspend fun loginWithDevAccount(email: String): Result<UserDto> {
        return runCatching {
            val response = apiService.devGenerateToken(
                DevGenerateTokenRequestDto(email = email, role = "student")
            )
            if (!response.isSuccessful) {
                throw ApiErrorParser.toException(response, "Gagal masuk dengan akun uji.")
            }
            val body = response.body() ?: throw Exception("Response kosong.")
            val token = body.token ?: throw Exception("Token uji tidak ditemukan.")

            AuthTokenManager.saveToken(token)

            val user = getCurrentUser().getOrElse { body.user ?: throw it }
            ensureStudentRole(user)
            user
        }
    }

    suspend fun logout() {
        runCatching { apiService.logout() }
        AuthTokenManager.clearToken()
    }

    private suspend fun ensureStudentRole(user: UserDto) {
        val role = user.userRole.trim().lowercase()
        if (role != "student") {
            runCatching { apiService.logout() }
            AuthTokenManager.clearToken()
            val roleLabel = user.roleLabel ?: user.userRole
            throw Exception(
                "Aplikasi mobile SIPAD hanya untuk akun Mahasiswa. Silakan gunakan portal web untuk peran $roleLabel."
            )
        }
    }
}
