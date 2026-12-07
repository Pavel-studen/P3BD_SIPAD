package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProfilingConfigDto(
    @SerializedName("is_bypass")
    val isBypass: Boolean,

    @SerializedName("is_role_2_required")
    val isRole2Required: Boolean,

    @SerializedName("allow_role_2")
    val allowRole2: Boolean,

    @SerializedName("role_2_status")
    val role2Status: String,

    @SerializedName("is_locked")
    val isLocked: Boolean
)