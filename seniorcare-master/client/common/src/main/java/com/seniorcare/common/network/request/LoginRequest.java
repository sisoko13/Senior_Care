package com.seniorcare.common.network.request;

/**
 * 로그인 요청 DTO
 */
public class LoginRequest {
    private String phoneNumber;
    private String password;
    private String fcmToken;

    public LoginRequest(String phoneNumber, String password, String fcmToken) {
        this.phoneNumber = phoneNumber;
        this.password = password;
        this.fcmToken = fcmToken;
    }

    public LoginRequest(String phoneNumber, String password) {
        this(phoneNumber, password, null);
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }
}
