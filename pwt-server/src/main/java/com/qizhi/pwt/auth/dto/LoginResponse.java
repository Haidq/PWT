package com.qizhi.pwt.auth.dto;

public class LoginResponse {

    private String token;
    private String tokenType;
    private long expiresIn;
    private UserInfo user;

    public LoginResponse() {}

    public LoginResponse(String token, long expiresIn, UserInfo user) {
        this.token = token;
        this.tokenType = "Bearer";
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }

    public long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(long expiresIn) { this.expiresIn = expiresIn; }

    public UserInfo getUser() { return user; }
    public void setUser(UserInfo user) { this.user = user; }

    public static class UserInfo {
        private Long id;
        private String username;
        private String displayName;
        private String role;
        private boolean active;

        public UserInfo() {}

        public UserInfo(Long id, String username, String displayName, String role, boolean active) {
            this.id = id;
            this.username = username;
            this.displayName = displayName;
            this.role = role;
            this.active = active;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getDisplayName() { return displayName; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }

        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
    }
}
