package com.qizhi.pwt.data.repository

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.FcmTokenRequest
import com.qizhi.pwt.data.remote.dto.LoginRequest
import com.qizhi.pwt.data.remote.dto.LoginResponse
import com.qizhi.pwt.data.remote.dto.PasswordChangeRequest
import com.qizhi.pwt.data.remote.dto.UserRequest
import com.qizhi.pwt.data.remote.dto.UserResponse
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class AdminRepositoryTest {

    private lateinit var repository: AdminRepository
    private lateinit var fakeApiService: FakeApiService

    @Before
    fun setUp() {
        fakeApiService = FakeApiService()
        repository = AdminRepository(fakeApiService)
    }

    @Test
    fun getAllUsers_shouldReturnUserList() = runTest {
        val result = repository.getAllUsers()

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        assertEquals("admin", result.getOrNull()?.get(0)?.username)
    }

    @Test
    fun getAllUsers_onError_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true

        val result = repository.getAllUsers()

        assertTrue(result.isFailure)
    }

    @Test
    fun getUserById_shouldReturnUser() = runTest {
        val result = repository.getUserById(1L)

        assertTrue(result.isSuccess)
        assertEquals("admin", result.getOrNull()?.username)
        assertEquals("ADMIN", result.getOrNull()?.role)
    }

    @Test
    fun getUserById_notFound_shouldReturnFailure() = runTest {
        val result = repository.getUserById(999L)

        assertTrue(result.isFailure)
    }

    @Test
    fun createUser_shouldReturnNewUserWithTempPassword() = runTest {
        val request = UserRequest("jwang", "jwang@pwt.local", "Wang Jiawei", "PM", "Engineering")
        val result = repository.createUser(request)

        assertTrue(result.isSuccess)
        assertEquals("jwang", result.getOrNull()?.username)
        assertNotNull(result.getOrNull()?.temporaryPassword)
    }

    @Test
    fun createUser_duplicate_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true
        val request = UserRequest("admin", "other@pwt.local", "Other", "TEAM_MEMBER", null)

        val result = repository.createUser(request)

        assertTrue(result.isFailure)
        assertEquals("Username or email already exists", result.exceptionOrNull()?.message)
    }

    @Test
    fun updateUser_shouldReturnUpdatedUser() = runTest {
        val request = UserRequest("admin", "new@email.com", "Updated", "ADMIN", null)
        val result = repository.updateUser(1L, request)

        assertTrue(result.isSuccess)
        assertEquals("new@email.com", result.getOrNull()?.email)
    }

    @Test
    fun deactivateUser_shouldSucceed() = runTest {
        val result = repository.deactivateUser(2L)

        assertTrue(result.isSuccess)
    }

    @Test
    fun deactivateLastAdmin_shouldReturnFailure() = runTest {
        fakeApiService.shouldFail = true
        val result = repository.deactivateUser(1L)

        assertTrue(result.isFailure)
    }

    private class FakeApiService : ApiService {
        var shouldFail = false
        private var nextId = 3L
        private val users = mutableListOf(
            UserResponse(1L, "admin", "admin@pwt.local", "System Administrator", "ADMIN", null, true, "2026-01-01T00:00:00Z"),
            UserResponse(2L, "user1", "user1@pwt.local", "User One", "TEAM_MEMBER", "Engineering", true, "2026-01-02T00:00:00Z")
        )

        override suspend fun login(request: LoginRequest): Response<LoginResponse> {
            return if (shouldFail) {
                Response.error(401, ResponseBody.create(null, "{}"))
            } else {
                val userInfo = LoginResponse.UserInfo(1, "admin", "System Administrator", "ADMIN", true)
                Response.success(LoginResponse("test-jwt-token", "Bearer", 86400, userInfo))
            }
        }

        override suspend fun getAllUsers(): Response<List<UserResponse>> {
            return if (shouldFail) {
                Response.error(500, ResponseBody.create(null, "{}"))
            } else {
                Response.success(users.toList())
            }
        }

        override suspend fun getUserById(id: Long): Response<UserResponse> {
            val user = users.find { it.id == id }
            return if (user != null) {
                Response.success(user)
            } else {
                Response.error(404, ResponseBody.create(null, "{}"))
            }
        }

        override suspend fun createUser(request: UserRequest): Response<UserResponse> {
            return if (shouldFail) {
                Response.error(409, ResponseBody.create(null, "{}"))
            } else {
                val newUser = UserResponse(
                    id = nextId++,
                    username = request.username,
                    email = request.email,
                    displayName = request.displayName,
                    role = request.role,
                    department = request.department,
                    active = true,
                    createdAt = "2026-01-03T00:00:00Z",
                    temporaryPassword = "TempPass123!"
                )
                users.add(newUser)
                Response.success(newUser)
            }
        }

        override suspend fun updateUser(id: Long, request: UserRequest): Response<UserResponse> {
            val index = users.indexOfFirst { it.id == id }
            return if (index >= 0) {
                val updated = users[index].copy(
                    email = request.email,
                    displayName = request.displayName,
                    role = request.role,
                    department = request.department
                )
                users[index] = updated
                Response.success(updated)
            } else {
                Response.error(404, ResponseBody.create(null, "{}"))
            }
        }

        override suspend fun deactivateUser(id: Long): Response<Unit> {
            return if (shouldFail) {
                Response.error(409, ResponseBody.create(null, "{}"))
            } else {
                val index = users.indexOfFirst { it.id == id }
                if (index >= 0) {
                    users[index] = users[index].copy(active = false)
                    Response.success(Unit)
                } else {
                    Response.error(404, ResponseBody.create(null, "{}"))
                }
            }
        }

        override suspend fun changePassword(request: PasswordChangeRequest): Response<Map<String, String>> {
            return Response.success(mapOf("message" to "Password updated successfully"))
        }

        override suspend fun registerFcmToken(request: FcmTokenRequest): Response<Unit> {
            return Response.success(Unit)
        }
    }
}
