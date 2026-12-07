package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginResponseDto(

    @SerializedName("status")
    val status: String,

    @SerializedName("message")
    val message: String,

    @SerializedName("token")
    val token: String?,

    @SerializedName("token_type")
    val tokenType: String?,

    @SerializedName("user")
    val user: UserDto?
)