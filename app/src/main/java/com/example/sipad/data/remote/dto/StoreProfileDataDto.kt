package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StoreProfileDataDto(

    @SerializedName("profile")
    val profile: StudentProfileDto,

    @SerializedName("evaluation")
    val evaluation: EvaluationDto?
)