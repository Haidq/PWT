package com.qizhi.pwt.data.remote.dto

data class ProjectResponse(
    val id: Long,
    val name: String,
    val code: String,
    val description: String?,
    val pmUserId: Long?,
    val pmName: String?,
    val status: String,
    val createdAt: String?,
    val memberCount: Int = 0
)
