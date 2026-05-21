package com.qizhi.pwt.data.remote.dto

data class TimeEntryUpdateRequest(
    val durationMinutes: Int? = null,
    val note: String? = null
)
