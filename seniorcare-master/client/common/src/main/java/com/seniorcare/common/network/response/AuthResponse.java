package com.seniorcare.common.network.response;

/**
 * 인증 응답 DTO
 */
public class AuthResponse {
    private String userId;
    private String phoneNumber;
    private String name;
    private String userType;
    private String accessToken;
    private String refreshToken;
    private int expiresIn;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public int getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(int expiresIn) {
        this.expiresIn = expiresIn;
    }

    // Compatibility methods
    public String getUserName() {
        return name;
    }

    public UserInfo getUser() {
        return new UserInfo(userId, name, phoneNumber, userType);
    }

    // Inner class for user info
    public static class UserInfo {
        private String id;
        private String name;
        private String email;
        private String role;

        public UserInfo(String id, String name, String email, String role) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
        }

        public long getId() {
            try {
                return Long.parseLong(id);
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getRole() {
            return role;
        }
    }
}
