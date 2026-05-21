package com.qizhi.pwt.data.remote.dto

data class TimeEntryRequest(
    val projectId: Long,
    val entryDate: String, // ISO date string "yyyy-MM-dd"
    val durationMinutes: Int,
    val note: String? = null
)
