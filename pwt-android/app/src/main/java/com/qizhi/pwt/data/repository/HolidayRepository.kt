package com.qizhi.pwt.data.repository

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.HolidayRequest
import com.qizhi.pwt.data.remote.dto.HolidayResponse

class HolidayRepository(
    private val apiService: ApiService
) {

    suspend fun getHolidays(year: Int): Result<List<HolidayResponse>> {
        return try {
            val response = apiService.getHolidays(year)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createHoliday(request: HolidayRequest): Result<HolidayResponse> {
        return try {
            val response = apiService.createHoliday(request)
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    409 -> "Holiday already exists for this date"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateHoliday(id: Long, request: HolidayRequest): Result<HolidayResponse> {
        return try {
            val response = apiService.updateHoliday(id, request)
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    409 -> "Holiday already exists for this date"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHoliday(id: Long): Result<Unit> {
        return try {
            val response = apiService.deleteHoliday(id)
            if (response.isSuccessful) {
                Result.success(Unit)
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
            403 -> "Access denied. Admin privileges required."
            404 -> "Holiday not found."
            else -> "Request failed (code $code)"
        }
    }
}
