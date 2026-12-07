package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class UserDto(

    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String?,

    @SerializedName("nip")
    val nip: String?,

    @SerializedName("email")
    val email: String,

    @SerializedName("google_id_sub")
    val googleIdSub: String?,

    @SerializedName("user_role")
    val userRole: String,

    @SerializedName("role")
    val role: String,

    @SerializedName("role_label")
    val roleLabel: String?,

    @SerializedName("avatar_link")
    val avatarLink: String?,

    @SerializedName("status")
    val status: String,

    @SerializedName("is_bypass")
    val isBypass: Boolean,

    @SerializedName("has_profile")
    val hasProfile: Boolean,

    @SerializedName("is_locked")
    val isLocked: Boolean,

    @SerializedName("student_profile")
    val studentProfile: StudentProfileDto?,

    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("updated_at")
    val updatedAt: String?
)