package com.example.sipad.data.remote.dto

data class ComplaintRequestDto(
    val teamMemberId: Int,
    val reason: String,
    val description: String,
    val confirmation: Boolean
)
