package com.qizhi.pwt.approval.dto;

import jakarta.validation.constraints.NotBlank;

public class RejectRequest {

    @NotBlank(message = "Rejection comment is required")
    private String comment;

    public RejectRequest() {}

    public RejectRequest(String comment) {
        this.comment = comment;
    }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
