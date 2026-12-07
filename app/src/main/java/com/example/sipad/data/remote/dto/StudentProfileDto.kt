package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StudentProfileDto(
    @SerializedName("nim")
    val nim: String?,

    @SerializedName("role_1_id")
    val role1Id: Int?,

    @SerializedName("role_2_id")
    val role2Id: Int?,

    @SerializedName("portfolio_link")
    val portfolioLink: String?,

    @SerializedName("is_bypass")
    val isBypass: Boolean,

    @SerializedName("selected_skill_ids")
    val selectedSkillIds: List<Int>
)