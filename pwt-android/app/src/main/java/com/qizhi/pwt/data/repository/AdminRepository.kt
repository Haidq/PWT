package com.qizhi.pwt.data.repository

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.AdminSummaryResponse
import com.qizhi.pwt.data.remote.dto.ProjectResponse
import com.qizhi.pwt.data.remote.dto.TimeEntryResponse
import com.qizhi.pwt.data.remote.dto.UserRequest
import com.qizhi.pwt.data.remote.dto.UserResponse

class AdminRepository(
    private val apiService: ApiService
) {

    suspend fun getAllUsers(): Result<List<UserResponse>> {
        return try {
            val response = apiService.getAllUsers()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserById(id: Long): Result<UserResponse> {
        return try {
            val response = apiService.getUserById(id)
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createUser(request: UserRequest): Result<UserResponse> {
        return try {
            val response = apiService.createUser(request)
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    409 -> "Username or email already exists"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUser(id: Long, request: UserRequest): Result<UserResponse> {
        return try {
            val response = apiService.updateUser(id, request)
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    409 -> "Email already exists"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deactivateUser(id: Long): Result<Unit> {
        return try {
            val response = apiService.deactivateUser(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val msg = when (response.code()) {
                    409 -> "Cannot deactivate: user is the last active admin or already inactive"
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
            403 -> "Access denied. Admin privileges required."
            404 -> "User not found."
            else -> "Request failed (code $code)"
        }
    }

    // --- Admin Dashboard (Story 4.2) ---

    suspend fun getAdminProjects(): Result<List<ProjectResponse>> {
        return try {
            val response = apiService.getAdminProjects()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAdminEntries(
        projectId: Long? = null,
        userId: Long? = null,
        dateFrom: String? = null,
        dateTo: String? = null
    ): Result<List<TimeEntryResponse>> {
        return try {
            val response = apiService.getAdminEntries(projectId, userId, dateFrom, dateTo)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAdminUsers(): Result<List<UserResponse>> {
        return try {
            val response = apiService.getAdminUsers()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAdminSummary(): Result<AdminSummaryResponse> {
        return try {
            val response = apiService.getAdminSummary()
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
