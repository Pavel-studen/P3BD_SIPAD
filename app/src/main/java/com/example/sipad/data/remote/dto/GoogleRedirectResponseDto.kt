package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GoogleRedirectResponseDto(

    @SerializedName("status")
    val status: String,

    @SerializedName("message")
    val message: String,

    @SerializedName("url")
    val url: String?
)