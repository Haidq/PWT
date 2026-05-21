package com.qizhi.pwt.data.repository

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.FcmTokenRequest
import com.qizhi.pwt.data.remote.dto.LoginRequest
import com.qizhi.pwt.data.remote.dto.LoginResponse
import com.qizhi.pwt.util.TokenManager
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class AuthRepositoryTest {

    private lateinit var repository: AuthRepository
    private lateinit var fakeApiService: FakeApiService
    private lateinit var fakeTokenManager: FakeTokenManager

    @Before
    fun setUp() {
        fakeApiService = FakeApiService()
        fakeTokenManager = FakeTokenManager()
        repository = AuthRepository(fakeApiService, fakeTokenManager)
    }

    @Test
    fun loginWithValidCredentials_shouldReturnSuccessAndStoreToken() = runTest {
        val result = repository.login("admin", "admin123")

        assertTrue(result.isSuccess)
        assertEquals("test-jwt-token", result.getOrNull()?.token)
        assertEquals("admin", result.getOrNull()?.user?.username)
        assertEquals("test-jwt-token", fakeTokenManager.getToken())
    }

    @Test
    fun loginWithInvalidCredentials_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true

        val result = repository.login("admin", "wrong")

        assertTrue(result.isFailure)
    }

    @Test
    fun isLoggedIn_withToken_shouldReturnTrue() {
        fakeTokenManager.saveToken("test-token")
        assertTrue(repository.isLoggedIn())
    }

    @Test
    fun isLoggedIn_withoutToken_shouldReturnFalse() {
        assertFalse(repository.isLoggedIn())
    }

    @Test
    fun logout_shouldClearToken() {
        fakeTokenManager.saveToken("test-token")
        repository.logout()
        assertNull(fakeTokenManager.getToken())
        assertFalse(repository.isLoggedIn())
    }

    private class FakeApiService : ApiService {
        var shouldFail = false

        override suspend fun login(request: LoginRequest): Response<LoginResponse> {
            return if (shouldFail) {
                Response.error(401, okhttp3.ResponseBody.create(null, "{}"))
            } else {
                val userInfo = LoginResponse.UserInfo(
                    id = 1,
                    username = "admin",
                    displayName = "System Administrator",
                    role = "ADMIN",
                    active = true
                )
                val response = LoginResponse(
                    token = "test-jwt-token",
                    tokenType = "Bearer",
                    expiresIn = 86400,
                    user = userInfo
                )
                Response.success(response)
            }
        }

        override suspend fun registerFcmToken(request: FcmTokenRequest): Response<Unit> {
            return Response.success(Unit)
        }
    }

    private class FakeTokenManager : TokenManagerFake() {
        private var token: String? = null

        override fun saveToken(t: String) { token = t }
        override fun getToken(): String? = token
        override fun hasToken(): Boolean = token != null
        override fun clearToken() { token = null }
    }
}

abstract class TokenManagerFake {
    abstract fun saveToken(token: String)
    abstract fun getToken(): String?
    abstract fun hasToken(): Boolean
    abstract fun clearToken()
}
