package com.example.sipad.data.remote

import com.example.sipad.data.remote.dto.ApiResponse
import com.example.sipad.data.remote.dto.ExchangeCodeRequestDto
import com.example.sipad.data.remote.dto.GoogleCallbackRequestDto
import com.example.sipad.data.remote.dto.GoogleRedirectResponseDto
import com.example.sipad.data.remote.dto.LoginResponseDto
import com.example.sipad.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import com.example.sipad.data.remote.dto.TeammatesDataDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.Part
import com.google.gson.JsonObject
import com.example.sipad.data.remote.dto.MyTeamDataDto

interface ApiService {

    @GET("api/v1/auth/google/redirect")
    suspend fun googleRedirect(
        @Query("redirect_uri") redirectUri: String? = null
    ): Response<GoogleRedirectResponseDto>

    @POST("api/v1/auth/google/callback")
    suspend fun googleCallback(
        @Body request: GoogleCallbackRequestDto
    ): Response<LoginResponseDto>

    @POST("api/v1/auth/exchange")
    suspend fun exchangeCode(
        @Body request: ExchangeCodeRequestDto
    ): Response<LoginResponseDto>

    @GET("api/v1/auth/me")
    suspend fun getCurrentUser(): Response<ApiResponse<UserDto>>

    @GET("api/v1/student/my-team")
    suspend fun getMyTeam(): Response<ApiResponse<MyTeamDataDto>>

    @GET("api/v1/complaints/teammates")
    suspend fun getComplaintTeammates(): Response<ApiResponse<TeammatesDataDto>>

    @Multipart
    @POST("api/v1/complaints")
    suspend fun submitComplaint(
        @Part("team_member_id") teamMemberId: RequestBody,
        @Part("reason") reason: RequestBody,
        @Part("description") description: RequestBody,
        @Part("confirmation") confirmation: RequestBody,
        @Part evidenceFiles: List<MultipartBody.Part>
    ): Response<ApiResponse<JsonObject>>
}
