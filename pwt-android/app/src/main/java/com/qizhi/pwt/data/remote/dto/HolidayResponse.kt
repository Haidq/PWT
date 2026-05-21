package com.qizhi.pwt.data.remote.dto

data class HolidayResponse(
    val id: Long,
    val date: String,
    val name: String,
    val type: String,
    val createdAt: String?,
    val updatedAt: String?
)
