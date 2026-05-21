package com.qizhi.pwt.data.remote.dto

data class AdminSummaryResponse(
    val totalUsers: Long,
    val activeUsers: Long,
    val activeProjects: Long,
    val entriesToday: Long,
    val pendingApprovalsCount: Long
)
