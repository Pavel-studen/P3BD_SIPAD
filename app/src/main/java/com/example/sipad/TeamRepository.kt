package com.example.sipad

import com.example.sipad.data.remote.ApiService
import com.example.sipad.data.remote.dto.TeamDto

class TeamRepository(
    private val apiService: ApiService
) {

    suspend fun getMyTeam(): Result<TeamDto> {
        return runCatching {
            val response = apiService.getMyTeam()

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil data kelompok: HTTP ${response.code()}"
                )
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            val data = body.data
                ?: throw Exception("Data kelompok tidak ditemukan.")

            if (!data.hasTeam || data.team == null) {
                throw Exception("Kamu belum tergabung dalam kelompok.")
            }

            data.team
        }
    }
}
