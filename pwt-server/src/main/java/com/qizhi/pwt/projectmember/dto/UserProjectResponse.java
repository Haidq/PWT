package com.qizhi.pwt.projectmember.dto;

import java.time.Instant;

public class UserProjectResponse {

    private Long id;
    private String name;
    private String code;
    private String status;
    private Instant memberSince;

    public UserProjectResponse() {}

    public UserProjectResponse(Long id, String name, String code, String status, Instant memberSince) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.status = status;
        this.memberSince = memberSince;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getMemberSince() { return memberSince; }
    public void setMemberSince(Instant memberSince) { this.memberSince = memberSince; }
}
