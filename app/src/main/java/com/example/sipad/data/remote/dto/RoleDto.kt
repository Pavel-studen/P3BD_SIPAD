package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RoleDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("code")
    val code: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("skills")
    val skills: List<SkillDto>,

    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("updated_at")
    val updatedAt: String?
)