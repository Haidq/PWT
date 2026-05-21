package com.qizhi.pwt.data.repository

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.ProjectSummaryResponse

class DashboardRepository(
    private val apiService: ApiService
) {

    suspend fun getSummary(period: String = "daily"): Result<List<ProjectSummaryResponse>> {
        return try {
            val response = apiService.getSummary(period)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun errorMessage(code: Int): String {
        return when (code) {
            401 -> "Session expired. Please login again."
            403 -> "Access denied."
            404 -> "Not found."
            else -> "Request failed (code $code)"
        }
    }
}
