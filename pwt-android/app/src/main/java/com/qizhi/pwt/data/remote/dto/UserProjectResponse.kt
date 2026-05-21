package com.qizhi.pwt.data.remote.dto

data class UserProjectResponse(
    val id: Long,
    val name: String,
    val code: String,
    val status: String,
    val memberSince: String?
)
