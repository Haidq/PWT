package com.qizhi.pwt.admin.dto;

public class AdminSummaryResponse {

    private long totalUsers;
    private long activeUsers;
    private long activeProjects;
    private long entriesToday;
    private long pendingApprovalsCount;

    public AdminSummaryResponse() {}

    public AdminSummaryResponse(long totalUsers, long activeUsers, long activeProjects,
                                long entriesToday, long pendingApprovalsCount) {
        this.totalUsers = totalUsers;
        this.activeUsers = activeUsers;
        this.activeProjects = activeProjects;
        this.entriesToday = entriesToday;
        this.pendingApprovalsCount = pendingApprovalsCount;
    }

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }

    public long getActiveUsers() { return activeUsers; }
    public void setActiveUsers(long activeUsers) { this.activeUsers = activeUsers; }

    public long getActiveProjects() { return activeProjects; }
    public void setActiveProjects(long activeProjects) { this.activeProjects = activeProjects; }

    public long getEntriesToday() { return entriesToday; }
    public void setEntriesToday(long entriesToday) { this.entriesToday = entriesToday; }

    public long getPendingApprovalsCount() { return pendingApprovalsCount; }
    public void setPendingApprovalsCount(long pendingApprovalsCount) { this.pendingApprovalsCount = pendingApprovalsCount; }
}
