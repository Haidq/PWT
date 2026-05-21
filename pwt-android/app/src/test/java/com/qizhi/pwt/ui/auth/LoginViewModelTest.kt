package com.qizhi.pwt.ui.auth

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.FcmTokenRequest
import com.qizhi.pwt.data.remote.dto.LoginRequest
import com.qizhi.pwt.data.remote.dto.LoginResponse
import com.qizhi.pwt.data.repository.AuthRepository
import com.qizhi.pwt.util.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private lateinit var viewModel: LoginViewModel
    private lateinit var fakeApiService: FakeApiService
    private lateinit var authRepository: AuthRepository
    private lateinit var fakeTokenManager: FakeTokenManager
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeApiService = FakeApiService()
        fakeTokenManager = FakeTokenManager()
        authRepository = AuthRepository(fakeApiService, fakeTokenManager)
        viewModel = LoginViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_shouldHaveEmptyFields() {
        val state = viewModel.uiState.value
        assertEquals("", state.username)
        assertEquals("", state.password)
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertFalse(state.isLoggedIn)
    }

    @Test
    fun onUsernameChanged_shouldUpdateUsername() {
        viewModel.onUsernameChanged("admin")
        assertEquals("admin", viewModel.uiState.value.username)
    }

    @Test
    fun onPasswordChanged_shouldUpdatePassword() {
        viewModel.onPasswordChanged("admin123")
        assertEquals("admin123", viewModel.uiState.value.password)
    }

    @Test
    fun loginWithEmptyFields_shouldShowValidationError() {
        viewModel.login()
        assertEquals("Username and password are required", viewModel.uiState.value.error)
    }

    @Test
    fun loginWithValidCredentials_shouldNavigateToHome() = runTest {
        viewModel.onUsernameChanged("admin")
        viewModel.onPasswordChanged("admin123")

        viewModel.login()

        val state = viewModel.uiState.value
        assertTrue(state.isLoggedIn)
        assertNull(state.error)
        assertFalse(state.isLoading)

        val event = viewModel.events.value
        assertTrue(event is LoginEvent.NavigateToHome)
    }

    @Test
    fun loginWithInvalidCredentials_shouldShowError() = runTest {
        fakeApiService.shouldFail = true
        viewModel.onUsernameChanged("admin")
        viewModel.onPasswordChanged("wrong")

        viewModel.login()

        val state = viewModel.uiState.value
        assertFalse(state.isLoggedIn)
        assertNotNull(state.error)
        assertFalse(state.isLoading)
    }

    @Test
    fun changingUsername_shouldClearError() {
        viewModel.onUsernameChanged("")
        viewModel.onPasswordChanged("")
        viewModel.login()
        assertNotNull(viewModel.uiState.value.error)

        viewModel.onUsernameChanged("admin")
        assertNull(viewModel.uiState.value.error)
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
