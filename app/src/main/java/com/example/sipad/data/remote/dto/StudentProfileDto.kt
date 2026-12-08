package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StudentProfileDto(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("user_id")
    val userId: Int? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("nim")
    val nim: String? = null,

    @SerializedName("is_bypass")
    val isBypass: Boolean = false,

    @SerializedName("role_1_id")
    val role1Id: Int? = null,

    @SerializedName("role_2_id")
    val role2Id: Int? = null,

    @SerializedName("team_id")
    val teamId: Int? = null,

    @SerializedName("portfolio_link")
    val portfolioLink: String? = null,

    @SerializedName("selected_skill_ids")
    val selectedSkillIds: List<Int>? = null
)
