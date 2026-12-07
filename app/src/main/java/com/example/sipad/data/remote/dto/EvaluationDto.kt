package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class EvaluationDto(

    @SerializedName("id")
    val id: Int,

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("score_role_1")
    val scoreRole1: Double?,

    @SerializedName("score_role_2")
    val scoreRole2: Double?,

    @SerializedName("recommended_score")
    val recommendedScore: Double?,

    @SerializedName("recommended_role_id")
    val recommendedRoleId: Int?,

    @SerializedName("recommended_role")
    val recommendedRole: RoleSummaryDto?,

    @SerializedName("final_role_id")
    val finalRoleId: Int?,

    @SerializedName("final_role")
    val finalRole: RoleSummaryDto?,

    @SerializedName("is_overridden")
    val isOverridden: Boolean,

    @SerializedName("is_locked")
    val isLocked: Boolean
)