package com.qizhi.pwt.ui.admin

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.*
import com.qizhi.pwt.data.repository.AdminRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class AdminDashboardViewModelTest {

    private lateinit var viewModel: AdminDashboardViewModel
    private lateinit var fakeApiService: FakeApiService
    private lateinit var adminRepository: AdminRepository
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeApiService = FakeApiService()
        adminRepository = AdminRepository(fakeApiService)
        viewModel = AdminDashboardViewModel(adminRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_shouldLoadSummary() {
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertNotNull(state.summary)
        assertEquals(100L, state.summary?.totalUsers)
        assertEquals(85L, state.summary?.activeUsers)
        assertEquals(12L, state.summary?.activeProjects)
        assertEquals(250L, state.summary?.entriesToday)
        assertEquals(7L, state.summary?.pendingApprovalsCount)
    }

    @Test
    fun loadSummary_onError_shouldShowError() {
        fakeApiService.shouldFail = true
        viewModel = AdminDashboardViewModel(AdminRepository(fakeApiService))

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.error)
        assertNull(state.summary)
    }

    @Test
    fun loadSummary_retryAfterError_shouldRecover() {
        fakeApiService.shouldFail = true
        viewModel = AdminDashboardViewModel(AdminRepository(fakeApiService))

        var state = viewModel.uiState.value
        assertNotNull(state.error)
        assertNull(state.summary)

        fakeApiService.shouldFail = false
        viewModel.loadSummary()

        state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertNotNull(state.summary)
        assertEquals(100L, state.summary?.totalUsers)
    }

    @Test
    fun loadSummary_setsLoadingState() {
        fakeApiService.delayResponse = true
        viewModel.loadSummary()

        val state = viewModel.uiState.value
        assertTrue(state.isLoading)
    }

    private class FakeApiService : ApiService {
        var shouldFail = false
        var delayResponse = false

        override suspend fun login(request: LoginRequest): Response<LoginResponse> {
            return Response.success(LoginResponse("token", "Bearer", 86400, null))
        }

        override suspend fun getAllUsers(): Response<List<UserResponse>> {
            return Response.success(emptyList())
        }

        override suspend fun getUserById(id: Long): Response<UserResponse> {
            return Response.error(404, ResponseBody.create(null, "{}"))
        }

        override suspend fun createUser(request: UserRequest): Response<UserResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun updateUser(id: Long, request: UserRequest): Response<UserResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun deactivateUser(id: Long): Response<Unit> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun changePassword(request: PasswordChangeRequest): Response<Map<String, String>> {
            return Response.success(mapOf("message" to "ok"))
        }

        override suspend fun checkProjectCode(code: String): Response<Boolean> {
            return Response.success(true)
        }

        override suspend fun getProjects(): Response<List<ProjectResponse>> {
            return Response.success(emptyList())
        }

        override suspend fun createProject(request: ProjectRequest): Response<ProjectResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun updateProject(id: Long, request: ProjectRequest): Response<ProjectResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun assignPm(id: Long, request: AssignPmRequest): Response<ProjectResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun deactivateProject(id: Long): Response<Unit> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun addProjectMember(projectId: Long, request: AddMemberRequest): Response<ProjectMemberResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun removeProjectMember(projectId: Long, userId: Long): Response<ResponseBody> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun getBasicUsers(): Response<List<UserResponse>> {
            return Response.success(emptyList())
        }

        override suspend fun getManagedProjects(): Response<List<ManagedProjectResponse>> {
            return Response.success(emptyList())
        }

        override suspend fun getMyProjects(): Response<List<UserProjectResponse>> {
            return Response.success(emptyList())
        }

        override suspend fun createTimeEntry(request: TimeEntryRequest): Response<TimeEntryResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun getTimeEntries(entryDate: String): Response<List<TimeEntryResponse>> {
            return Response.success(emptyList())
        }

        override suspend fun updateTimeEntry(id: Long, request: TimeEntryUpdateRequest): Response<TimeEntryResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun registerFcmToken(request: FcmTokenRequest): Response<Unit> {
            return Response.success(Unit)
        }

        override suspend fun getPendingEntries(): Response<List<PendingEntryGroup>> {
            return Response.success(emptyList())
        }

        override suspend fun approveEntry(id: Long): Response<PendingEntryResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun rejectEntry(id: Long, request: RejectRequest): Response<PendingEntryResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun getSummary(period: String): Response<List<ProjectSummaryResponse>> {
            return Response.success(emptyList())
        }

        override suspend fun getMyEntries(status: String): Response<List<TimeEntryResponse>> {
            return Response.success(emptyList())
        }

        override suspend fun resubmitEntry(id: Long): Response<TimeEntryResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun overrideEntry(id: Long, request: OverrideRequest): Response<PendingEntryResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun exportData(format: String, dateFrom: String, dateTo: String, projectId: Long?, userId: Long?): Response<ResponseBody> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun getHolidays(year: Int): Response<List<HolidayResponse>> {
            return Response.success(emptyList())
        }

        override suspend fun createHoliday(request: HolidayRequest): Response<HolidayResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun updateHoliday(id: Long, request: HolidayRequest): Response<HolidayResponse> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun deleteHoliday(id: Long): Response<Unit> {
            return Response.error(500, ResponseBody.create(null, "{}"))
        }

        override suspend fun getAdminProjects(): Response<List<ProjectResponse>> {
            return Response.success(emptyList())
        }

        override suspend fun getAdminEntries(projectId: Long?, userId: Long?, dateFrom: String?, dateTo: String?): Response<List<TimeEntryResponse>> {
            return Response.success(emptyList())
        }

        override suspend fun getAdminUsers(): Response<List<UserResponse>> {
            return Response.success(emptyList())
        }

        override suspend fun getAdminSummary(): Response<AdminSummaryResponse> {
            return if (shouldFail) {
                Response.error(500, ResponseBody.create(null, "{}"))
            } else {
                Response.success(AdminSummaryResponse(100L, 85L, 12L, 250L, 7L))
            }
        }
    }
}
