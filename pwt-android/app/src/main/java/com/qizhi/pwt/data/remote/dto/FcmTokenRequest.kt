package com.qizhi.pwt.data.remote.dto

data class FcmTokenRequest(
    val token: String,
    val deviceName: String? = null
)
