package com.example.sipad

import com.example.sipad.data.remote.ApiService
import com.example.sipad.data.remote.dto.TeammateDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class ComplaintRepository(
    private val apiService: ApiService
) {

    suspend fun getTeammates(): Result<List<TeammateDto>> {
        return runCatching {
            val response = apiService.getComplaintTeammates()

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil daftar rekan: HTTP ${response.code()}"
                )
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            body.data?.teammates
                ?: throw Exception("Daftar rekan satu tim tidak ditemukan.")
        }
    }

    suspend fun submitComplaint(
        teamMemberId: Int,
        reason: String,
        description: String,
        evidenceFiles: List<MultipartBody.Part>
    ): Result<String> {
        return runCatching {
            val mediaType = "text/plain".toMediaType()

            fun String.toPart(): RequestBody {
                return toRequestBody(mediaType)
            }

            val response = apiService.submitComplaint(
                teamMemberId = teamMemberId.toString().toPart(),
                reason = reason.toPart(),
                description = description.toPart(),
                confirmation = "1".toPart(),
                evidenceFiles = evidenceFiles
            )

            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengirim pengaduan: HTTP ${response.code()}"
                )
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            body.message
        }
    }
}
