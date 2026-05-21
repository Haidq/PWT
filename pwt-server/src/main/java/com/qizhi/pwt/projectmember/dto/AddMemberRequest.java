package com.qizhi.pwt.projectmember.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class AddMemberRequest {

    @NotNull
    @Min(1)
    private Long userId;

    public AddMemberRequest() {}

    public AddMemberRequest(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
