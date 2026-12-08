package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ComplaintDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("team_id")
    val teamId: Int,

    @SerializedName("description")
    val description: String = "",

    @SerializedName("evidence_file_path")
    val evidenceFilePath: String? = null,

    @SerializedName("evidence_exists")
    val evidenceExists: Boolean = false,

    @SerializedName("evidence_download_url")
    val evidenceDownloadUrl: String? = null,

    @SerializedName("reporter")
    val reporter: ComplaintUserDto? = null,

    @SerializedName("reported")
    val reported: ComplaintUserDto? = null,

    @SerializedName("reviewed_by")
    val reviewedBy: ComplaintUserDto? = null,

    @SerializedName("reviewed_at")
    val reviewedAt: String? = null,

    @SerializedName("is_reviewed")
    val isReviewed: Boolean = false,

    @SerializedName("created_at")
    val createdAt: String? = null
)

data class ComplaintUserDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("nim")
    val nim: String? = null
)
