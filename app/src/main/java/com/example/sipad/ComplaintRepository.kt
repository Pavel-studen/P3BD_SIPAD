package com.example.sipad

import com.example.sipad.data.remote.ApiErrorParser
import com.example.sipad.data.remote.ApiService
import com.example.sipad.data.remote.dto.ComplaintDto
import com.example.sipad.data.remote.dto.TeammateDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ComplaintRepository(
    private val apiService: ApiService
) {

    suspend fun getTeammates(): Result<List<TeammateDto>> {
        return runCatching {
            val response = apiService.getTeammates()

            if (!response.isSuccessful) {
                throw ApiErrorParser.toException(
                    response,
                    "Anda belum terdaftar dalam kelompok sehingga belum dapat membuat pengaduan."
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

    suspend fun getComplaints(): Result<List<ComplaintDto>> {
        return runCatching {
            val response = apiService.getComplaints()

            if (!response.isSuccessful) {
                throw ApiErrorParser.toException(response, "Gagal memuat riwayat pengaduan.")
            }

            val body = response.body()
                ?: throw Exception("Response dari server kosong.")

            if (body.status != "success") {
                throw Exception(body.message)
            }

            body.data.orEmpty()
        }
    }

    suspend fun submitComplaint(
        reportedId: Int,
        reason: String,
        details: String,
        evidenceFile: MultipartBody.Part
    ): Result<String> {
        return runCatching {
            val textMediaType = "text/plain".toMediaType()
            val combinedDescription = StudentLogicUtils.buildCombinedComplaintDescription(reason, details)

            val response = apiService.submitComplaint(
                reportedId = reportedId.toString().toRequestBody(textMediaType),
                description = combinedDescription.toRequestBody(textMediaType),
                evidenceFile = evidenceFile
            )

            if (!response.isSuccessful) {
                throw ApiErrorParser.toException(response, "Gagal mengirim pengaduan.")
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
