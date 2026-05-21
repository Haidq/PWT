package com.qizhi.pwt.approval.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TeamMemberBreakdown {

    private Long userId;
    private String userDisplayName;
    private int totalMinutes;
    private long pendingCount;
    private long approvedCount;
    private long rejectedCount;

    public TeamMemberBreakdown() {}

    public TeamMemberBreakdown(Long userId, String userDisplayName, int totalMinutes,
                               long pendingCount, long approvedCount, long rejectedCount) {
        this.userId = userId;
        this.userDisplayName = userDisplayName;
        this.totalMinutes = totalMinutes;
        this.pendingCount = pendingCount;
        this.approvedCount = approvedCount;
        this.rejectedCount = rejectedCount;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserDisplayName() { return userDisplayName; }
    public void setUserDisplayName(String userDisplayName) { this.userDisplayName = userDisplayName; }

    public int getTotalMinutes() { return totalMinutes; }
    public void setTotalMinutes(int totalMinutes) { this.totalMinutes = totalMinutes; }

    public long getPendingCount() { return pendingCount; }
    public void setPendingCount(long pendingCount) { this.pendingCount = pendingCount; }

    public long getApprovedCount() { return approvedCount; }
    public void setApprovedCount(long approvedCount) { this.approvedCount = approvedCount; }

    public long getRejectedCount() { return rejectedCount; }
    public void setRejectedCount(long rejectedCount) { this.rejectedCount = rejectedCount; }
}
