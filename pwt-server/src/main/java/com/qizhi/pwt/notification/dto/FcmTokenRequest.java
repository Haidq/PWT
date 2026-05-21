package com.qizhi.pwt.notification.dto;

import jakarta.validation.constraints.NotBlank;

public class FcmTokenRequest {

    @NotBlank(message = "Token must not be blank")
    private String token;

    private String deviceName;

    public FcmTokenRequest() {}

    public FcmTokenRequest(@NotBlank String token, String deviceName) {
        this.token = token;
        this.deviceName = deviceName;
    }

    public @NotBlank String getToken() { return token; }
    public void setToken(@NotBlank String token) { this.token = token; }

    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
}
