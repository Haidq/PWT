package com.qizhi.pwt.project.dto;

import jakarta.validation.constraints.NotNull;

public class AssignPmRequest {

    @NotNull(message = "PM user ID is required")
    private Long pmUserId;

    public AssignPmRequest() {}

    public AssignPmRequest(Long pmUserId) {
        this.pmUserId = pmUserId;
    }

    public Long getPmUserId() { return pmUserId; }
    public void setPmUserId(Long pmUserId) { this.pmUserId = pmUserId; }
}
