package com.qizhi.pwt.projectmember.dto;

import java.util.List;

public class ManagedProjectResponse {

    private Long id;
    private String name;
    private String code;
    private String status;
    private List<ProjectMemberResponse> members;

    public ManagedProjectResponse() {}

    public ManagedProjectResponse(Long id, String name, String code, String status,
                                   List<ProjectMemberResponse> members) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.status = status;
        this.members = members;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<ProjectMemberResponse> getMembers() { return members; }
    public void setMembers(List<ProjectMemberResponse> members) { this.members = members; }
}
