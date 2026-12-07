package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProfilingDataDto(

    @SerializedName("config")
    val config: ProfilingConfigDto,

    @SerializedName("current_profile")
    val currentProfile: StudentProfileDto?,

    @SerializedName("roles")
    val roles: List<RoleDto>
)