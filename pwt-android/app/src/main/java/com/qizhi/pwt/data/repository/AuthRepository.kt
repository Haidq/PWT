package com.qizhi.pwt.data.repository

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.LoginRequest
import com.qizhi.pwt.data.remote.dto.LoginResponse
import com.qizhi.pwt.util.TokenManager

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    suspend fun login(username: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(username, password))
            if (response.isSuccessful) {
                val loginResponse = response.body()!!
                tokenManager.saveToken(loginResponse.token)
                tokenManager.saveUserInfo(loginResponse.user.role, loginResponse.user.displayName)
                Result.success(loginResponse)
            } else {
                Result.failure(Exception("Invalid username or password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUserRole(): String? {
        return tokenManager.getUserRole()
    }

    fun getUserDisplayName(): String? {
        return tokenManager.getUserDisplayName()
    }

    fun isLoggedIn(): Boolean {
        return tokenManager.hasToken()
    }

    fun logout() {
        tokenManager.clearToken()
        tokenManager.clearUserInfo()
    }

    fun getToken(): String? {
        return tokenManager.getToken()
    }
}
