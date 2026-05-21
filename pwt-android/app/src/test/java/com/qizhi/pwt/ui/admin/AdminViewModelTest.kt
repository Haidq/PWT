package com.qizhi.pwt.ui.admin

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.FcmTokenRequest
import com.qizhi.pwt.data.remote.dto.LoginRequest
import com.qizhi.pwt.data.remote.dto.LoginResponse
import com.qizhi.pwt.data.remote.dto.PasswordChangeRequest
import com.qizhi.pwt.data.remote.dto.UserRequest
import com.qizhi.pwt.data.remote.dto.UserResponse
import com.qizhi.pwt.data.repository.AdminRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModelTest {

    private lateinit var viewModel: AdminViewModel
    private lateinit var fakeApiService: FakeApiService
    private lateinit var adminRepository: AdminRepository
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeApiService = FakeApiService()
        adminRepository = AdminRepository(fakeApiService)
        viewModel = AdminViewModel(adminRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_shouldLoadUsers() {
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(2, state.users.size)
        assertFalse(state.showCreateForm)
        assertFalse(state.showEditForm)
        assertNull(state.editingUser)
        assertNull(state.userToDeactivate)
        assertFalse(state.isSaving)
    }

    @Test
    fun refresh_shouldReloadUsers() {
        viewModel.refresh()
        val state = viewModel.uiState.value
        assertEquals(2, state.users.size)
        assertFalse(state.isRefreshing)
    }

    @Test
    fun showCreateForm_shouldUpdateState() {
        viewModel.showCreateForm()
        assertTrue(viewModel.uiState.value.showCreateForm)
    }

    @Test
    fun dismissForm_shouldResetFormState() {
        viewModel.showCreateForm()
        viewModel.dismissForm()
        assertFalse(viewModel.uiState.value.showCreateForm)
    }

    @Test
    fun showEditForm_shouldSetEditingUser() {
        val user = viewModel.uiState.value.users.first()
        viewModel.showEditForm(user)
        assertTrue(viewModel.uiState.value.showEditForm)
        assertEquals(user, viewModel.uiState.value.editingUser)
    }

    @Test
    fun showDeactivateDialog_shouldSetUserToDeactivate() {
        val user = viewModel.uiState.value.users.first()
        viewModel.showDeactivateDialog(user)
        assertEquals(user, viewModel.uiState.value.userToDeactivate)
    }

    @Test
    fun dismissDeactivateDialog_shouldClearUserToDeactivate() {
        val user = viewModel.uiState.value.users.first()
        viewModel.showDeactivateDialog(user)
        viewModel.dismissDeactivateDialog()
        assertNull(viewModel.uiState.value.userToDeactivate)
    }

    @Test
    fun createUser_shouldAddUserAndFireEvent() = runTest {
        viewModel.showCreateForm()

        val request = UserRequest("newuser", "new@pwt.local", "New User", "TEAM_MEMBER", null)
        viewModel.createUser(request)

        val state = viewModel.uiState.value
        assertFalse(state.showCreateForm)
        assertFalse(state.isSaving)

        assertEquals(3, state.users.size)
        assertTrue(state.users.any { it.username == "newuser" })

        val event = viewModel.events.value
        assertTrue(event is AdminEvent.UserCreated)
        assertEquals("newuser", (event as AdminEvent.UserCreated).username)
    }

    @Test
    fun createUser_onError_shouldShowError() = runTest {
        fakeApiService.shouldFail = true
        viewModel.showCreateForm()

        val request = UserRequest("newuser", "new@pwt.local", "New User", "TEAM_MEMBER", null)
        viewModel.createUser(request)

        val state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertNotNull(state.error)

        val event = viewModel.events.value
        assertTrue(event is AdminEvent.ShowSnackbar)
    }

    @Test
    fun updateUser_shouldModifyUser() = runTest {
        val user = viewModel.uiState.value.users.first()
        viewModel.showEditForm(user)

        val request = UserRequest("admin", "updated@email.com", "Updated Admin", "ADMIN", "IT")
        viewModel.updateUser(1L, request)

        val state = viewModel.uiState.value
        assertFalse(state.showEditForm)
        assertNull(state.editingUser)
        assertFalse(state.isSaving)

        val updated = state.users.find { it.id == 1L }
        assertEquals("updated@email.com", updated?.email)
    }

    @Test
    fun updateUser_onError_shouldShowError() = runTest {
        fakeApiService.shouldFail = true
        val user = viewModel.uiState.value.users.first()
        viewModel.showEditForm(user)

        val request = UserRequest("admin", "email", "Name", "ADMIN", null)
        viewModel.updateUser(1L, request)

        val state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertNotNull(state.error)
    }

    @Test
    fun deactivateUser_shouldRemoveAccess() = runTest {
        val user = viewModel.uiState.value.users[1] // non-admin user
        viewModel.showDeactivateDialog(user)
        viewModel.deactivateUser()

        val state = viewModel.uiState.value
        assertNull(state.userToDeactivate)
        assertFalse(state.isSaving)

        val deactivated = state.users.find { it.id == user.id }
        assertFalse(deactivated?.active ?: true)

        val event = viewModel.events.value
        assertTrue(event is AdminEvent.UserDeactivated)
    }

    @Test
    fun deactivateUser_onError_shouldShowError() = runTest {
        fakeApiService.shouldFail = true
        val user = viewModel.uiState.value.users.first()
        viewModel.showDeactivateDialog(user)
        viewModel.deactivateUser()

        val state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertNotNull(state.error)
    }

    @Test
    fun loadUsers_onError_shouldShowError() {
        fakeApiService.shouldFail = true

        // Recreate viewModel with failing API
        viewModel = AdminViewModel(AdminRepository(fakeApiService))

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.error)
        assertTrue(state.users.isEmpty())
    }

    @Test
    fun events_shouldBeConsumedOnClear() {
        viewModel.clearEvent()
        assertNull(viewModel.events.value)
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
            return if (user != null) Response.success(user)
            else Response.error(404, ResponseBody.create(null, "{}"))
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
            if (shouldFail) return Response.error(409, ResponseBody.create(null, "{}"))
            val index = users.indexOfFirst { it.id == id }
            return if (index >= 0) {
                users[index] = users[index].copy(
                    email = request.email,
                    displayName = request.displayName,
                    role = request.role,
                    department = request.department
                )
                Response.success(users[index])
            } else {
                Response.error(404, ResponseBody.create(null, "{}"))
            }
        }

        override suspend fun deactivateUser(id: Long): Response<Unit> {
            if (shouldFail) return Response.error(409, ResponseBody.create(null, "{}"))
            val index = users.indexOfFirst { it.id == id }
            return if (index >= 0) {
                users[index] = users[index].copy(active = false)
                Response.success(Unit)
            } else {
                Response.error(404, ResponseBody.create(null, "{}"))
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
