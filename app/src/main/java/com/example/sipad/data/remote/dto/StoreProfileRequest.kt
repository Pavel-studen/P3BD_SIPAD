package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StoreProfileRequest(

    @SerializedName("name")
    val name: String?,

    @SerializedName("nim")
    val nim: String,

    @SerializedName("role_1_id")
    val role1Id: Int,

    @SerializedName("role_2_id")
    val role2Id: Int?,

    @SerializedName("skill_ids")
    val skillIds: List<Int>,

    @SerializedName("portfolio_link")
    val portfolioLink: String?
)