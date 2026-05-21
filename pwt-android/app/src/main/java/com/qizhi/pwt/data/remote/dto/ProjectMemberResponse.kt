package com.qizhi.pwt.data.remote.dto

data class ProjectMemberResponse(
    val id: Long,
    val projectId: Long,
    val userId: Long,
    val userName: String,
    val roleInProject: String,
    val createdAt: String?
)
