package com.qizhi.pwt.data.remote.dto

import java.time.LocalDate

data class ExportRequest(
    val format: String, // "csv" or "xlsx"
    val dateFrom: LocalDate,
    val dateTo: LocalDate,
    val projectId: Long? = null,
    val userId: Long? = null
)
