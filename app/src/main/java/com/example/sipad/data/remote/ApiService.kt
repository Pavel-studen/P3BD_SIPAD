package com.example.sipad.data.remote

import com.example.sipad.data.remote.dto.ApiResponse
import com.example.sipad.data.remote.dto.AvatarUploadDataDto
import com.example.sipad.data.remote.dto.ComplaintDto
import com.example.sipad.data.remote.dto.DevGenerateTokenRequestDto
import com.example.sipad.data.remote.dto.DevUserDto
import com.example.sipad.data.remote.dto.GoogleCallbackRequestDto
import com.example.sipad.data.remote.dto.GoogleRedirectResponseDto
import com.example.sipad.data.remote.dto.LoginResponseDto
import com.example.sipad.data.remote.dto.MyTeamDataDto
import com.example.sipad.data.remote.dto.ProfilingDataDto
import com.example.sipad.data.remote.dto.StoreProfileDataDto
import com.example.sipad.data.remote.dto.StoreProfileRequest
import com.example.sipad.data.remote.dto.SystemSettingsDto
import com.example.sipad.data.remote.dto.TeammatesDataDto
import com.example.sipad.data.remote.dto.UserDto
import com.google.gson.JsonObject
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface ApiService {

    // --- Auth & SSO ---
    @GET("api/v1/auth/google/redirect")
    suspend fun googleRedirect(
        @Query("redirect_uri") redirectUri: String? = null,
        @Query("platform") platform: String? = "mobile"
    ): Response<GoogleRedirectResponseDto>

    @POST("api/v1/auth/google/callback")
    suspend fun googleCallback(
        @Body request: GoogleCallbackRequestDto
    ): Response<LoginResponseDto>

    @GET("api/v1/auth/me")
    suspend fun getCurrentUser(): Response<ApiResponse<UserDto>>

    @POST("api/v1/auth/logout")
    suspend fun logout(): Response<ApiResponse<JsonObject>>

    // --- System Settings ---
    @GET("api/v1/settings")
    suspend fun getSettings(): Response<ApiResponse<SystemSettingsDto>>

    // --- Student Profiling ---
    @GET("api/v1/student/profiling-config")
    suspend fun getProfilingConfig(): Response<ApiResponse<ProfilingDataDto>>

    @POST("api/v1/student/profile")
    suspend fun storeProfile(
        @Body request: StoreProfileRequest
    ): Response<ApiResponse<StoreProfileDataDto>>

    @Multipart
    @POST("api/v1/student/avatar")
    suspend fun uploadAvatar(
        @Part avatar: MultipartBody.Part
    ): Response<ApiResponse<AvatarUploadDataDto>>

    // --- Team Announcement ---
    @GET("api/v1/student/my-team")
    suspend fun getMyTeam(): Response<ApiResponse<MyTeamDataDto>>

    // --- Digital Complaint Box ---
    @GET("api/v1/student/teammates")
    suspend fun getTeammates(): Response<ApiResponse<TeammatesDataDto>>

    @GET("api/v1/complaints")
    suspend fun getComplaints(): Response<ApiResponse<List<ComplaintDto>>>

    @Multipart
    @POST("api/v1/complaints")
    suspend fun submitComplaint(
        @Part("reported_id") reportedId: RequestBody,
        @Part("description") description: RequestBody,
        @Part evidenceFile: MultipartBody.Part
    ): Response<ApiResponse<ComplaintDto>>

    // --- Dev Sandbox (Local/Debug only) ---
    @GET("api/v1/dev/users")
    suspend fun getDevUsers(): Response<ApiResponse<List<DevUserDto>>>

    @POST("api/v1/dev/generate-token")
    suspend fun devGenerateToken(
        @Body request: DevGenerateTokenRequestDto
    ): Response<LoginResponseDto>
}
