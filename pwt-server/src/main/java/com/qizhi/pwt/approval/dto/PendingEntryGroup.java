package com.qizhi.pwt.approval.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PendingEntryGroup {

    private Long userId;
    private String userDisplayName;
    private List<PendingEntryResponse> entries;

    public PendingEntryGroup() {}

    public PendingEntryGroup(Long userId, String userDisplayName, List<PendingEntryResponse> entries) {
        this.userId = userId;
        this.userDisplayName = userDisplayName;
        this.entries = entries;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserDisplayName() { return userDisplayName; }
    public void setUserDisplayName(String userDisplayName) { this.userDisplayName = userDisplayName; }

    public List<PendingEntryResponse> getEntries() { return entries; }
    public void setEntries(List<PendingEntryResponse> entries) { this.entries = entries; }
}
