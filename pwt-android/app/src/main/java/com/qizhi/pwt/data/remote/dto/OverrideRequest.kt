package com.qizhi.pwt.data.remote.dto

data class OverrideRequest(
    val correctedDurationMinutes: Int,
    val correctedNote: String?,
    val auditNote: String
)
