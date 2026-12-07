package com.example.sipad

import com.example.sipad.data.remote.AuthTokenManager
import com.example.sipad.data.remote.ApiService
import com.example.sipad.data.remote.dto.ExchangeCodeRequestDto
import com.example.sipad.data.remote.dto.GoogleCallbackRequestDto
import com.example.sipad.data.remote.dto.LoginResponseDto
import com.example.sipad.data.remote.dto.UserDto

class AuthRepository(
    private val apiService: ApiService
) {

    suspend fun googleRedirect(
        redirectUri: String? = null
    ): Result<String> {
        return runCatching {
            val response = apiService.googleRedirect(redirectUri)

            if (!response.isSuccessful) {
                throw Exception("Gagal mendapatkan URL Google.")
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
        request: GoogleCallbackRequestDto
    ): Result<LoginResponseDto> {
        return runCatching {
            val response = apiService.googleCallback(request)

            if (!response.isSuccessful) {
                throw Exception("Autentikasi gagal: HTTP ${response.code()}")
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            val token = body.token
                ?: throw Exception("Token autentikasi tidak ditemukan.")

            AuthTokenManager.saveToken(token)

            body
        }
    }

    suspend fun exchangeCode(
        code: String
    ): Result<LoginResponseDto> {
        return runCatching {
            val request = ExchangeCodeRequestDto(code = code)

            val response = apiService.exchangeCode(request)

            if (!response.isSuccessful) {
                throw Exception(
                    "Autentikasi gagal: HTTP ${response.code()}"
                )
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            val token = body.token
                ?: throw Exception("Token autentikasi tidak ditemukan.")

            AuthTokenManager.saveToken(token)

            body
        }
    }

    suspend fun getCurrentUser(): Result<UserDto> {
        return runCatching {
            val response = apiService.getCurrentUser()

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil profil pengguna: HTTP ${response.code()}"
                )
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            body.data
                ?: throw Exception("Data pengguna tidak ditemukan.")
        }
    }

    fun logout() {
        AuthTokenManager.clearToken()
    }
}
