package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TeammatesDataDto(
    @SerializedName("team_id")
    val teamId: Int,

    @SerializedName("team_type")
    val teamType: String = "internal",

    @SerializedName("teammates")
    val teammates: List<TeammateDto> = emptyList()
)

data class TeammateDto(
    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("nim")
    val nim: String? = null,

    @SerializedName("role")
    val role: RoleSummaryDto? = null
)
