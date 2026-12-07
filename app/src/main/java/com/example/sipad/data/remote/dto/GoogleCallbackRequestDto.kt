package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GoogleCallbackRequestDto(

    @SerializedName("code")
    val code: String? = null,

    @SerializedName("token")
    val token: String? = null,

    @SerializedName("redirect_uri")
    val redirectUri: String? = null
)