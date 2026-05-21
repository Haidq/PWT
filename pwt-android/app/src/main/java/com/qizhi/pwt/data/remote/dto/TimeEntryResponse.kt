package com.qizhi.pwt.data.remote.dto

data class TimeEntryResponse(
    val id: Long,
    val userId: Long? = null,
    val userName: String? = null,
    val projectId: Long,
    val projectName: String,
    val entryDate: String,
    val durationMinutes: Int,
    val note: String?,
    val status: String,
    val submissionTimestamp: String?,
    val originalEntryDate: String?,
    val createdAt: String?,
    val rejectionReason: String? = null,
    val rejectedByPmName: String? = null
)
