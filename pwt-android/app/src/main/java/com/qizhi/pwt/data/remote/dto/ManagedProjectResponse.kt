package com.qizhi.pwt.data.remote.dto

data class ManagedProjectResponse(
    val id: Long,
    val name: String,
    val code: String,
    val status: String,
    val members: List<ProjectMemberResponse>
)
