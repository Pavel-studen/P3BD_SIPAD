package com.example.sipad

import com.example.sipad.data.remote.ApiErrorParser
import com.example.sipad.data.remote.ApiService
import com.example.sipad.data.remote.dto.MyTeamDataDto

class TeamRepository(
    private val apiService: ApiService
) {

    suspend fun getMyTeam(): Result<MyTeamDataDto> {
        return runCatching {
            val response = apiService.getMyTeam()

            if (!response.isSuccessful) {
                throw ApiErrorParser.toException(response, "Gagal mengambil data kelompok.")
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            body.data
                ?: throw Exception("Data kelompok tidak ditemukan.")
        }
    }
}
