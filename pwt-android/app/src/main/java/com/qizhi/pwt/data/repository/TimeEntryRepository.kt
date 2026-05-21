package com.qizhi.pwt.data.repository

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.TimeEntryRequest
import com.qizhi.pwt.data.remote.dto.TimeEntryResponse
import com.qizhi.pwt.data.remote.dto.TimeEntryUpdateRequest

class TimeEntryRepository(
    private val apiService: ApiService
) {

    suspend fun createTimeEntry(
        projectId: Long,
        entryDate: String,
        durationMinutes: Int,
        note: String?
    ): Result<TimeEntryResponse> {
        return try {
            val request = TimeEntryRequest(projectId, entryDate, durationMinutes, note)
            val response = apiService.createTimeEntry(request)
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    400 -> "Validation error"
                    403 -> "Not authorized for this project"
                    409 -> "Conflict"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTimeEntries(entryDate: String): Result<List<TimeEntryResponse>> {
        return try {
            val response = apiService.getTimeEntries(entryDate)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Empty response body"))
                }
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRejectedEntries(): Result<List<TimeEntryResponse>> {
        return try {
            val response = apiService.getMyEntries("REJECTED")
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resubmitEntry(entryId: Long): Result<TimeEntryResponse> {
        return try {
            val response = apiService.resubmitEntry(entryId)
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    409 -> "Only rejected entries can be resubmitted"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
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
            409 -> "Conflict occurred."
            else -> "Request failed (code $code)"
        }
    }

    suspend fun updateTimeEntry(
        entryId: Long,
        durationMinutes: Int?,
        note: String?
    ): Result<TimeEntryResponse> {
        return try {
            val request = TimeEntryUpdateRequest(durationMinutes, note)
            val response = apiService.updateTimeEntry(entryId, request)
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    409 -> "Cannot modify an approved entry"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
