package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TeammatesDataDto(
    @SerializedName("team_id")
    val teamId: Int,

    @SerializedName("team_type")
    val teamType: String,

    @SerializedName("teammates")
    val teammates: List<TeammateDto>
)

data class TeammateDto(
    @SerializedName("user_id")
    val userId: Int?,

    @SerializedName("team_member_id")
    val teamMemberId: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String?,

    @SerializedName("nim")
    val nim: String?,

    @SerializedName("role")
    val role: String?
)
