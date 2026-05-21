package com.qizhi.pwt.shared

import com.qizhi.pwt.data.remote.ApiService
import com.qizhi.pwt.data.remote.dto.FcmTokenRequest
import com.qizhi.pwt.data.remote.dto.AddMemberRequest
import com.qizhi.pwt.data.remote.dto.AssignPmRequest
import com.qizhi.pwt.data.remote.dto.LoginRequest
import com.qizhi.pwt.data.remote.dto.LoginResponse
import com.qizhi.pwt.data.remote.dto.ManagedProjectResponse
import com.qizhi.pwt.data.remote.dto.PasswordChangeRequest
import com.qizhi.pwt.data.remote.dto.ProjectMemberResponse
import com.qizhi.pwt.data.remote.dto.ProjectRequest
import com.qizhi.pwt.data.remote.dto.ProjectResponse
import com.qizhi.pwt.data.remote.dto.TimeEntryRequest
import com.qizhi.pwt.data.remote.dto.TimeEntryResponse
import com.qizhi.pwt.data.remote.dto.TimeEntryUpdateRequest
import com.qizhi.pwt.data.remote.dto.UserProjectResponse
import com.qizhi.pwt.data.remote.dto.UserRequest
import com.qizhi.pwt.data.remote.dto.UserResponse
import okhttp3.ResponseBody
import retrofit2.Response

class FakeApiService : ApiService {
    var shouldFail = false
    private var nextId = 3L
    private val projects = mutableListOf(
        ProjectResponse(1L, "Project Alpha", "ALPHA-001", "First project", 1L, "PMO Admin", "active", "2026-05-17T10:00:00Z"),
        ProjectResponse(2L, "Project Beta", "BETA-001", null, null, null, "active", "2026-05-17T11:00:00Z")
    )
    private var memberIdCounter = 1L
    private val projectMembers = mutableListOf(
        ProjectMemberResponse(1L, 1L, 2L, "PM User", "PM", "2026-05-17T10:00:00Z"),
        ProjectMemberResponse(2L, 1L, 3L, "PMO User", "TEAM_MEMBER", "2026-05-17T10:05:00Z")
    )
    private val users = listOf(
        UserResponse(2L, "pmuser", "pm@test.com", "PM User", "PM", null, true, "2026-01-01T00:00:00Z"),
        UserResponse(3L, "pmouser", "pmo@test.com", "PMO User", "PMO", null, true, "2026-01-02T00:00:00Z"),
        UserResponse(4L, "member", "member@test.com", "Team Member", "TEAM_MEMBER", null, true, "2026-01-03T00:00:00Z")
    )
    private var nextTimeEntryId = 1L
    private val timeEntries = mutableListOf<TimeEntryResponse>()

    override suspend fun login(request: LoginRequest): Response<LoginResponse> {
        return if (shouldFail) {
            Response.error(401, ResponseBody.create(null, "{}"))
        } else {
            val userInfo = LoginResponse.UserInfo(1, "admin", "System Administrator", "ADMIN", true)
            Response.success(LoginResponse("token", "Bearer", 86400, userInfo))
        }
    }

    override suspend fun getAllUsers(): Response<List<UserResponse>> {
        return if (shouldFail) {
            Response.error(500, ResponseBody.create(null, "{}"))
        } else {
            Response.success(users)
        }
    }

    override suspend fun getBasicUsers(): Response<List<UserResponse>> {
        return if (shouldFail) {
            Response.error(500, ResponseBody.create(null, "{}"))
        } else {
            Response.success(users.filter { it.active })
        }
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
        return Response.success(Unit)
    }

    override suspend fun changePassword(request: PasswordChangeRequest): Response<Map<String, String>> {
        return Response.success(mapOf("message" to "Password updated"))
    }

    override suspend fun checkProjectCode(code: String): Response<Boolean> {
        return Response.success(projects.none { it.code.equals(code, ignoreCase = true) })
    }

    override suspend fun getProjects(): Response<List<ProjectResponse>> {
        return if (shouldFail) {
            Response.error(500, ResponseBody.create(null, "{}"))
        } else {
            Response.success(projects.toList())
        }
    }

    override suspend fun createProject(request: ProjectRequest): Response<ProjectResponse> {
        return if (shouldFail) {
            Response.error(409, ResponseBody.create(null, "{}"))
        } else {
            val newProject = ProjectResponse(
                id = nextId++,
                name = request.name,
                code = request.code,
                description = request.description,
                pmUserId = null,
                pmName = null,
                status = "active",
                createdAt = "2026-05-17T12:00:00Z"
            )
            projects.add(newProject)
            Response.success(newProject)
        }
    }

    override suspend fun updateProject(id: Long, request: ProjectRequest): Response<ProjectResponse> {
        val index = projects.indexOfFirst { it.id == id }
        return if (index >= 0 && !shouldFail) {
            val updated = projects[index].copy(
                name = request.name,
                code = request.code,
                description = request.description
            )
            projects[index] = updated
            Response.success(updated)
        } else {
            Response.error(if (shouldFail) 409 else 404, ResponseBody.create(null, "{}"))
        }
    }

    override suspend fun assignPm(id: Long, request: AssignPmRequest): Response<ProjectResponse> {
        return if (shouldFail) {
            Response.error(400, ResponseBody.create(null, "{}"))
        } else {
            val index = projects.indexOfFirst { it.id == id }
            if (index >= 0) {
                val updated = projects[index].copy(pmUserId = request.pmUserId, pmName = "PM User")
                projects[index] = updated
                Response.success(updated)
            } else {
                Response.error(404, ResponseBody.create(null, "{}"))
            }
        }
    }

    override suspend fun deactivateProject(id: Long): Response<Unit> {
        return if (shouldFail) {
            Response.error(409, ResponseBody.create(null, "{}"))
        } else {
            val index = projects.indexOfFirst { it.id == id }
            if (index >= 0) {
                projects[index] = projects[index].copy(status = "inactive")
                Response.success(Unit)
            } else {
                Response.error(404, ResponseBody.create(null, "{}"))
            }
        }
    }

    override suspend fun addProjectMember(
        projectId: Long,
        request: AddMemberRequest
    ): Response<ProjectMemberResponse> {
        return if (shouldFail) {
            Response.error(400, ResponseBody.create(null, "{}"))
        } else {
            val user = users.firstOrNull { it.id == request.userId }
                ?: return Response.error(400, ResponseBody.create(null, "{}"))
            val member = ProjectMemberResponse(
                id = memberIdCounter++,
                projectId = projectId,
                userId = request.userId,
                userName = user.displayName,
                roleInProject = "TEAM_MEMBER",
                createdAt = "2026-05-17T12:00:00Z"
            )
            projectMembers.add(member)
            Response.success(member)
        }
    }

    override suspend fun removeProjectMember(
        projectId: Long,
        userId: Long
    ): Response<ResponseBody> {
        return if (shouldFail) {
            Response.error(404, ResponseBody.create(null, "{}"))
        } else {
            projectMembers.removeAll { it.projectId == projectId && it.userId == userId }
            Response.success(ResponseBody.create(null, ""))
        }
    }

    override suspend fun getManagedProjects(): Response<List<ManagedProjectResponse>> {
        return if (shouldFail) {
            Response.error(500, ResponseBody.create(null, "{}"))
        } else {
            val managed = projects.filter { it.pmUserId != null }.map { project ->
                ManagedProjectResponse(
                    id = project.id,
                    name = project.name,
                    code = project.code,
                    status = project.status,
                    members = projectMembers.filter { it.projectId == project.id }
                )
            }
            Response.success(managed)
        }
    }

    override suspend fun getMyProjects(): Response<List<UserProjectResponse>> {
        return if (shouldFail) {
            Response.error(500, ResponseBody.create(null, "{}"))
        } else {
            val myProjects = projectMembers.map { member ->
                val project = projects.find { it.id == member.projectId }
                UserProjectResponse(
                    id = project?.id ?: 0,
                    name = project?.name ?: "",
                    code = project?.code ?: "",
                    status = project?.status ?: "active",
                    memberSince = member.createdAt
                )
            }
            Response.success(myProjects)
        }
    }

    override suspend fun createTimeEntry(request: TimeEntryRequest): Response<TimeEntryResponse> {
        return if (shouldFail) {
            Response.error(500, ResponseBody.create(null, "{}"))
        } else {
            val project = projects.find { it.id == request.projectId }
            val entry = TimeEntryResponse(
                id = nextTimeEntryId++,
                projectId = request.projectId,
                projectName = project?.name ?: "Unknown",
                entryDate = request.entryDate,
                durationMinutes = request.durationMinutes,
                note = request.note,
                status = "PENDING",
                submissionTimestamp = "2026-05-18T10:00:00Z",
                originalEntryDate = request.entryDate,
                createdAt = "2026-05-18T10:00:00Z"
            )
            timeEntries.add(entry)
            Response.success(entry)
        }
    }

    override suspend fun getTimeEntries(entryDate: String): Response<List<TimeEntryResponse>> {
        return if (shouldFail) {
            Response.error(500, ResponseBody.create(null, "{}"))
        } else {
            val filtered = timeEntries.filter { it.entryDate == entryDate }
            Response.success(filtered)
        }
    }

    override suspend fun updateTimeEntry(id: Long, request: TimeEntryUpdateRequest): Response<TimeEntryResponse> {
        return if (shouldFail) {
            Response.error(500, ResponseBody.create(null, "{}"))
        } else {
            val index = timeEntries.indexOfFirst { it.id == id }
            if (index >= 0) {
                val entry = timeEntries[index]
                val updated = entry.copy(
                    durationMinutes = request.durationMinutes ?: entry.durationMinutes,
                    note = request.note ?: entry.note
                )
                timeEntries[index] = updated
                Response.success(updated)
            } else {
                Response.error(404, ResponseBody.create(null, "{}"))
            }
        }
    }

    override suspend fun registerFcmToken(request: FcmTokenRequest): Response<Unit> {
        return if (shouldFail) {
            Response.error(500, ResponseBody.create(null, "{}"))
        } else {
            Response.success(Unit)
        }
    }
}
