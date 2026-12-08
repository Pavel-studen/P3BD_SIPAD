package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AvatarUploadDataDto(
    @SerializedName("avatar_link")
    val avatarLink: String? = null
)
