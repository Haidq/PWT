package com.qizhi.pwt.data.remote.dto

data class PasswordChangeRequest(
    val currentPassword: String,
    val newPassword: String
)
