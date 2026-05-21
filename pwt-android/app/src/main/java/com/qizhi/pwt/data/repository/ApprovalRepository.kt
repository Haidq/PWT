package com.qizhi.pwt.data.repository

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.OverrideRequest
import com.qizhi.pwt.data.remote.dto.PendingEntryGroup
import com.qizhi.pwt.data.remote.dto.PendingEntryResponse
import com.qizhi.pwt.data.remote.dto.RejectRequest

class ApprovalRepository(
    private val apiService: ApiService
) {

    suspend fun getPendingEntries(): Result<List<PendingEntryGroup>> {
        return try {
            val response = apiService.getPendingEntries()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun approveEntry(entryId: Long): Result<PendingEntryResponse> {
        return try {
            val response = apiService.approveEntry(entryId)
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    409 -> "Entry was already approved by another user"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun rejectEntry(entryId: Long, comment: String): Result<PendingEntryResponse> {
        return try {
            val response = apiService.rejectEntry(entryId, RejectRequest(comment))
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    400 -> "Rejection comment is required"
                    409 -> "Entry was already processed by another user"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun overrideEntry(entryId: Long, correctedDurationMinutes: Int, correctedNote: String?, auditNote: String): Result<PendingEntryResponse> {
        return try {
            val request = OverrideRequest(correctedDurationMinutes, correctedNote, auditNote)
            val response = apiService.overrideEntry(entryId, request)
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    409 -> "Only approved entries can be overridden"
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
            else -> "Request failed (code $code)"
        }
    }
}
