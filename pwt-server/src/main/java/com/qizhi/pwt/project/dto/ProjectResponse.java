package com.qizhi.pwt.project.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProjectResponse {

    private Long id;
    private String name;
    private String code;
    private String description;
    private Long pmUserId;
    private String pmName;
    private String status;
    private Instant createdAt;
    private int memberCount;
    private String message;

    public ProjectResponse() {}

    public ProjectResponse(Long id, String name, String code, String description,
                           Long pmUserId, String pmName, String status, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.description = description;
        this.pmUserId = pmUserId;
        this.pmName = pmName;
        this.status = status;
        this.createdAt = createdAt;
        this.memberCount = 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getPmUserId() { return pmUserId; }
    public void setPmUserId(Long pmUserId) { this.pmUserId = pmUserId; }

    public String getPmName() { return pmName; }
    public void setPmName(String pmName) { this.pmName = pmName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public int getMemberCount() { return memberCount; }
    public void setMemberCount(int memberCount) { this.memberCount = memberCount; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
