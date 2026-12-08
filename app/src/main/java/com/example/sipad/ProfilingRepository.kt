package com.example.sipad

import com.example.sipad.data.remote.ApiErrorParser
import com.example.sipad.data.remote.ApiService
import com.example.sipad.data.remote.dto.ProfilingDataDto
import com.example.sipad.data.remote.dto.StoreProfileDataDto
import com.example.sipad.data.remote.dto.StoreProfileRequest
import com.example.sipad.data.remote.dto.SystemSettingsDto
import okhttp3.MultipartBody

class ProfilingRepository(
    private val apiService: ApiService
) {

    suspend fun getProfilingConfig(): Result<ProfilingDataDto> {
        return runCatching {
            val response = apiService.getProfilingConfig()
            if (!response.isSuccessful) {
                throw ApiErrorParser.toException(response, "Gagal memuat konfigurasi profiling.")
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            body.data ?: throw Exception("Data konfigurasi profiling tidak ditemukan.")
        }
    }

    suspend fun getSystemSettings(): Result<SystemSettingsDto> {
        return runCatching {
            val response = apiService.getSettings()
            if (!response.isSuccessful) {
                throw ApiErrorParser.toException(response, "Gagal memuat pengaturan sistem.")
            }
            val body = response.body() ?: throw Exception("Response kosong.")
            body.data ?: throw Exception("Data pengaturan kosong.")
        }
    }

    suspend fun storeProfile(request: StoreProfileRequest): Result<StoreProfileDataDto> {
        return runCatching {
            val response = apiService.storeProfile(request)
            if (!response.isSuccessful) {
                throw ApiErrorParser.toException(response, "Gagal menyimpan profil dan skillset.")
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            body.data ?: throw Exception("Data evaluasi profil tidak ditemukan.")
        }
    }

    suspend fun uploadAvatar(part: MultipartBody.Part): Result<String> {
        return runCatching {
            val response = apiService.uploadAvatar(part)
            if (!response.isSuccessful) {
                throw ApiErrorParser.toException(response, "Gagal mengunggah foto profil.")
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            body.data?.avatarLink
                ?: throw Exception("URL foto profil tidak ditemukan.")
        }
    }
}
