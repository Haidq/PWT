package com.qizhi.pwt.approval.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProjectSummaryResponse {

    private Long projectId;
    private String projectName;
    private String projectCode;
    private int totalMinutes;
    private long pendingCount;
    private long approvedCount;
    private long rejectedCount;
    private List<TeamMemberBreakdown> members;
    private Integer previousWeekTotalMinutes;

    public ProjectSummaryResponse() {}

    public ProjectSummaryResponse(Long projectId, String projectName, String projectCode,
                                  int totalMinutes, long pendingCount, long approvedCount,
                                  long rejectedCount, List<TeamMemberBreakdown> members,
                                  Integer previousWeekTotalMinutes) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.projectCode = projectCode;
        this.totalMinutes = totalMinutes;
        this.pendingCount = pendingCount;
        this.approvedCount = approvedCount;
        this.rejectedCount = rejectedCount;
        this.members = members;
        this.previousWeekTotalMinutes = previousWeekTotalMinutes;
    }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getProjectCode() { return projectCode; }
    public void setProjectCode(String projectCode) { this.projectCode = projectCode; }

    public int getTotalMinutes() { return totalMinutes; }
    public void setTotalMinutes(int totalMinutes) { this.totalMinutes = totalMinutes; }

    public long getPendingCount() { return pendingCount; }
    public void setPendingCount(long pendingCount) { this.pendingCount = pendingCount; }

    public long getApprovedCount() { return approvedCount; }
    public void setApprovedCount(long approvedCount) { this.approvedCount = approvedCount; }

    public long getRejectedCount() { return rejectedCount; }
    public void setRejectedCount(long rejectedCount) { this.rejectedCount = rejectedCount; }

    public List<TeamMemberBreakdown> getMembers() { return members; }
    public void setMembers(List<TeamMemberBreakdown> members) { this.members = members; }

    public Integer getPreviousWeekTotalMinutes() { return previousWeekTotalMinutes; }
    public void setPreviousWeekTotalMinutes(Integer previousWeekTotalMinutes) { this.previousWeekTotalMinutes = previousWeekTotalMinutes; }
}
