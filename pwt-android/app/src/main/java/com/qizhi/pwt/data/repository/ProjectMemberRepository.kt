package com.qizhi.pwt.data.repository

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.AddMemberRequest
import com.qizhi.pwt.data.remote.dto.ManagedProjectResponse
import com.qizhi.pwt.data.remote.dto.ProjectMemberResponse
import com.qizhi.pwt.data.remote.dto.UserProjectResponse
import com.qizhi.pwt.data.remote.dto.UserResponse

class ProjectMemberRepository(
    private val apiService: ApiService
) {

    suspend fun addMember(projectId: Long, userId: Long): Result<ProjectMemberResponse> {
        return try {
            val response = apiService.addProjectMember(projectId, AddMemberRequest(userId))
            if (response.isSuccessful) {
                Result.success(response.body() ?: return Result.failure(Exception("Empty response body")))
            } else {
                val msg = when (response.code()) {
                    400 -> "User is already a member of this project"
                    403 -> "Only the project PM can manage members"
                    else -> errorMessage(response.code())
                }
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeMember(projectId: Long, userId: Long): Result<Unit> {
        return try {
            val response = apiService.removeProjectMember(projectId, userId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBasicUsers(): Result<List<UserResponse>> {
        return try {
            val response = apiService.getBasicUsers()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getManagedProjects(): Result<List<ManagedProjectResponse>> {
        return try {
            val response = apiService.getManagedProjects()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(errorMessage(response.code())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMyProjects(): Result<List<UserProjectResponse>> {
        return try {
            val response = apiService.getMyProjects()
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
            404 -> "Member not found."
            409 -> "User is already a member of this project."
            else -> "Request failed (code $code)"
        }
    }
}
