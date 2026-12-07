package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RoleSummaryDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("code")
    val code: String,

    @SerializedName("name")
    val name: String
)