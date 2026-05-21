package com.qizhi.pwt.data.repository

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.AssignPmRequest
import com.qizhi.pwt.data.remote.dto.ProjectRequest
import com.qizhi.pwt.data.remote.dto.ProjectResponse

class ProjectRepository(
    private val apiService: ApiService
) {

    suspend fun checkCode(code: String): Result<Boolean> {
        return try {
            val response = apiService.checkProjectCode(code)
            if (response.isSuccessful) {
                Result.success(response.body() ?: true)
            } else {
                Result.success(true) // default to available on error
            }
        } catch (e: Exception) {
            Result.success(true) // default to available on network error
        }
    }

    suspend fun getProjects(): Result<List<ProjectResponse>> {
        return try {
            val response = apiService.getProjects()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createProject(request: ProjectRequest): Result<ProjectResponse> {
        return try {
            val response = apiService.createProject(request)
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    409 -> "Project code already exists"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProject(id: Long, request: ProjectRequest): Result<ProjectResponse> {
        return try {
            val response = apiService.updateProject(id, request)
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    409 -> "Project code already exists"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun assignPm(projectId: Long, pmUserId: Long): Result<ProjectResponse> {
        return try {
            val response = apiService.assignPm(projectId, AssignPmRequest(pmUserId))
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    400 -> "User must have PM or PMO role"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deactivateProject(id: Long): Result<Unit> {
        return try {
            val response = apiService.deactivateProject(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val msg = when (response.code()) {
                    409 -> "Project is already inactive"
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
            403 -> "Access denied. PMO privileges required."
            404 -> "Project not found."
            else -> "Request failed (code $code)"
        }
    }
}
