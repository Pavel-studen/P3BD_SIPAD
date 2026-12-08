package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SystemSettingsDto(
    @SerializedName("is_role_2_required")
    val isRole2Required: Boolean = false,

    @SerializedName("is_role_2_required_label")
    val isRole2RequiredLabel: String? = null,

    @SerializedName("registration_timeline")
    val registrationTimeline: String? = null,

    @SerializedName("team_release_date")
    val teamReleaseDate: String? = null,

    @SerializedName("registration_terms")
    val registrationTerms: String? = null,

    @SerializedName("registration_status")
    val registrationStatus: String? = null,

    @SerializedName("academic_year")
    val academicYear: String? = null
)
