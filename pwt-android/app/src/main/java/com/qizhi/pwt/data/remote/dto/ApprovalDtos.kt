package com.qizhi.pwt.data.remote.dto

data class PendingEntryResponse(
    val id: Long,
    val projectId: Long,
    val projectName: String,
    val entryDate: String,
    val durationMinutes: Int,
    val note: String?,
    val status: String,
    val submissionTimestamp: String?,
    val originalEntryDate: String?
)

data class PendingEntryGroup(
    val userId: Long,
    val userDisplayName: String,
    val entries: List<PendingEntryResponse>
)

data class RejectRequest(
    val comment: String
)
