package com.qizhi.pwt.data.remote.dto

data class TeamMemberBreakdown(
    val userId: Long,
    val userDisplayName: String,
    val totalMinutes: Int,
    val pendingCount: Long,
    val approvedCount: Long,
    val rejectedCount: Long
)

data class ProjectSummaryResponse(
    val projectId: Long,
    val projectName: String,
    val projectCode: String,
    val totalMinutes: Int,
    val pendingCount: Long,
    val approvedCount: Long,
    val rejectedCount: Long,
    val members: List<TeamMemberBreakdown>?,
    val previousWeekTotalMinutes: Int?
)
