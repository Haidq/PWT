package com.qizhi.pwt.data.remote.dto

data class ProjectRequest(
    val name: String,
    val code: String,
    val description: String? = null
)
