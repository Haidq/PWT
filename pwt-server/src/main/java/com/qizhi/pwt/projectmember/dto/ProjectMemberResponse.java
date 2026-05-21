package com.qizhi.pwt.projectmember.dto;

import java.time.Instant;

public class ProjectMemberResponse {

    private Long id;
    private Long projectId;
    private Long userId;
    private String userName;
    private String roleInProject;
    private Instant createdAt;

    public ProjectMemberResponse() {}

    public ProjectMemberResponse(Long id, Long projectId, Long userId, String userName,
                                  String roleInProject, Instant createdAt) {
        this.id = id;
        this.projectId = projectId;
        this.userId = userId;
        this.userName = userName;
        this.roleInProject = roleInProject;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getRoleInProject() { return roleInProject; }
    public void setRoleInProject(String roleInProject) { this.roleInProject = roleInProject; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
