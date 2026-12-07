package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SkillDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("role_id")
    val roleId: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("updated_at")
    val updatedAt: String?
)