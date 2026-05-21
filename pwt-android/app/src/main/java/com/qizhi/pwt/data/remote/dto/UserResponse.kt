package com.qizhi.pwt.data.remote.dto

data class UserResponse(
    val id: Long,
    val username: String,
    val email: String,
    val displayName: String,
    val role: String,
    val department: String?,
    val active: Boolean,
    val createdAt: String?,
    val temporaryPassword: String? = null
)
