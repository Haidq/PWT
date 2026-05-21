package com.qizhi.pwt.data.remote

import com.qizhi.pwt.data.remote.dto.FcmTokenRequest
import com.qizhi.pwt.data.remote.dto.AddMemberRequest
import com.qizhi.pwt.data.remote.dto.AssignPmRequest
import com.qizhi.pwt.data.remote.dto.LoginRequest
import com.qizhi.pwt.data.remote.dto.LoginResponse
import com.qizhi.pwt.data.remote.dto.ManagedProjectResponse
import com.qizhi.pwt.data.remote.dto.PasswordChangeRequest
import com.qizhi.pwt.data.remote.dto.ProjectMemberResponse
import com.qizhi.pwt.data.remote.dto.ProjectRequest
import com.qizhi.pwt.data.remote.dto.ProjectSummaryResponse
import com.qizhi.pwt.data.remote.dto.ProjectResponse
import com.qizhi.pwt.data.remote.dto.TimeEntryRequest
import com.qizhi.pwt.data.remote.dto.TimeEntryResponse
import com.qizhi.pwt.data.remote.dto.TimeEntryUpdateRequest
import com.qizhi.pwt.data.remote.dto.UserProjectResponse
import com.qizhi.pwt.data.remote.dto.UserRequest
import com.qizhi.pwt.data.remote.dto.UserResponse
import com.qizhi.pwt.data.remote.dto.HolidayRequest
import com.qizhi.pwt.data.remote.dto.HolidayResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface ApiService {

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/v1/users")
    suspend fun getAllUsers(): Response<List<UserResponse>>

    @GET("api/v1/users/{id}")
    suspend fun getUserById(@Path("id") id: Long): Response<UserResponse>

    @POST("api/v1/users")
    suspend fun createUser(@Body request: UserRequest): Response<UserResponse>

    @PUT("api/v1/users/{id}")
    suspend fun updateUser(@Path("id") id: Long, @Body request: UserRequest): Response<UserResponse>

    @DELETE("api/v1/users/{id}")
    suspend fun deactivateUser(@Path("id") id: Long): Response<Unit>

    @PUT("api/v1/users/me/password")
    suspend fun changePassword(@Body request: PasswordChangeRequest): Response<Map<String, String>>

    @GET("api/v1/projects/check-code")
    suspend fun checkProjectCode(@Query("code") code: String): Response<Boolean>

    @GET("api/v1/projects")
    suspend fun getProjects(): Response<List<ProjectResponse>>

    @POST("api/v1/projects")
    suspend fun createProject(@Body request: ProjectRequest): Response<ProjectResponse>

    @PUT("api/v1/projects/{id}")
    suspend fun updateProject(@Path("id") id: Long, @Body request: ProjectRequest): Response<ProjectResponse>

    @PUT("api/v1/projects/{id}/assign-pm")
    suspend fun assignPm(@Path("id") id: Long, @Body request: AssignPmRequest): Response<ProjectResponse>

    @DELETE("api/v1/projects/{id}")
    suspend fun deactivateProject(@Path("id") id: Long): Response<Unit>

    @POST("api/v1/projects/{projectId}/members")
    suspend fun addProjectMember(
        @Path("projectId") projectId: Long,
        @Body request: AddMemberRequest
    ): Response<ProjectMemberResponse>

    @DELETE("api/v1/projects/{projectId}/members/{userId}")
    suspend fun removeProjectMember(
        @Path("projectId") projectId: Long,
        @Path("userId") userId: Long
    ): Response<ResponseBody>

    @GET("api/v1/users/basic")
    suspend fun getBasicUsers(): Response<List<UserResponse>>

    @GET("api/v1/projects/managed")
    suspend fun getManagedProjects(): Response<List<ManagedProjectResponse>>

    @GET("api/v1/me/projects")
    suspend fun getMyProjects(): Response<List<UserProjectResponse>>

    @POST("api/v1/time-entries")
    suspend fun createTimeEntry(@Body request: TimeEntryRequest): Response<TimeEntryResponse>

    @GET("api/v1/time-entries")
    suspend fun getTimeEntries(@Query("entryDate") entryDate: String): Response<List<TimeEntryResponse>>

    @PUT("api/v1/time-entries/{id}")
    suspend fun updateTimeEntry(@Path("id") id: Long, @Body request: TimeEntryUpdateRequest): Response<TimeEntryResponse>

    @POST("api/v1/fcm-token")
    suspend fun registerFcmToken(@Body request: FcmTokenRequest): Response<Unit>

    // --- Approval endpoints (Story 3.1) ---

    @GET("api/v1/projects/managed/entries/pending")
    suspend fun getPendingEntries(): Response<List<PendingEntryGroup>>

    @POST("api/v1/time-entries/{id}/approve")
    suspend fun approveEntry(@Path("id") id: Long): Response<PendingEntryResponse>

    @POST("api/v1/time-entries/{id}/reject")
    suspend fun rejectEntry(@Path("id") id: Long, @Body request: RejectRequest): Response<PendingEntryResponse>

    // --- Dashboard & Summary (Story 3.2) ---

    @GET("api/v1/projects/managed/summary")
    suspend fun getSummary(@Query("period") period: String = "daily"): Response<List<ProjectSummaryResponse>>

    @GET("api/v1/me/entries")
    suspend fun getMyEntries(@Query("status") status: String): Response<List<TimeEntryResponse>>

    @POST("api/v1/time-entries/{id}/resubmit")
    suspend fun resubmitEntry(@Path("id") id: Long): Response<TimeEntryResponse>

    @POST("api/v1/time-entries/{id}/override")
    suspend fun overrideEntry(@Path("id") id: Long, @Body request: OverrideRequest): Response<PendingEntryResponse>

    // --- Export (Story 3.3) ---

    @Streaming
    @GET("api/v1/reports/export")
    suspend fun exportData(
        @Query("format") format: String,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String,
        @Query("projectId") projectId: Long? = null,
        @Query("userId") userId: Long? = null
    ): Response<ResponseBody>

    // --- Holiday Calendar (Story 4.1) ---

    @GET("api/v1/holidays")
    suspend fun getHolidays(@Query("year") year: Int): Response<List<HolidayResponse>>

    @POST("api/v1/holidays")
    suspend fun createHoliday(@Body request: HolidayRequest): Response<HolidayResponse>

    @PUT("api/v1/holidays/{id}")
    suspend fun updateHoliday(@Path("id") id: Long, @Body request: HolidayRequest): Response<HolidayResponse>

    @DELETE("api/v1/holidays/{id}")
    suspend fun deleteHoliday(@Path("id") id: Long): Response<Unit>

    // --- Admin Dashboard (Story 4.2) ---

    @GET("api/v1/admin/projects")
    suspend fun getAdminProjects(): Response<List<ProjectResponse>>

    @GET("api/v1/admin/entries")
    suspend fun getAdminEntries(
        @Query("projectId") projectId: Long? = null,
        @Query("userId") userId: Long? = null,
        @Query("dateFrom") dateFrom: String? = null,
        @Query("dateTo") dateTo: String? = null
    ): Response<List<TimeEntryResponse>>

    @GET("api/v1/admin/users")
    suspend fun getAdminUsers(): Response<List<UserResponse>>

    @GET("api/v1/admin/summary")
    suspend fun getAdminSummary(): Response<AdminSummaryResponse>
}
