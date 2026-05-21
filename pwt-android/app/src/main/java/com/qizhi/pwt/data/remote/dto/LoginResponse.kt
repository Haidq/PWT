package com.qizhi.pwt.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    val token: String,
    val tokenType: String,
    val expiresIn: Long,
    val user: UserInfo
) {
    data class UserInfo(
        val id: Long,
        val username: String,
        val displayName: String,
        val role: String,
        val active: Boolean
    )
}
