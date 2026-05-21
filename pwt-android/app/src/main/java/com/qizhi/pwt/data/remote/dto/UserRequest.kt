package com.qizhi.pwt.data.remote.dto

data class UserRequest(
    val username: String,
    val email: String,
    val displayName: String,
    val role: String,
    val department: String?
)
