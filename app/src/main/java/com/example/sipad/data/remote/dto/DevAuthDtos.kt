package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DevUserDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("email")
    val email: String,

    @SerializedName("user_role")
    val userRole: String = "student",

    @SerializedName("status")
    val status: String = "active"
)

data class DevGenerateTokenRequestDto(
    @SerializedName("email")
    val email: String,

    @SerializedName("role")
    val role: String = "student"
)
