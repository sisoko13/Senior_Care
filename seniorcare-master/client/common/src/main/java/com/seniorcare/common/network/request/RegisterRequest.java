package com.seniorcare.common.network.request;

/**
 * 회원가입 요청 DTO
 */
public class RegisterRequest {
    private String phoneNumber;
    private String password;
    private String name;
    private String birthDate;
    private String userType;  // "PARENT" or "CHILD"
    private String emergencyContact;
    private String fcmToken;

    public RegisterRequest() {
    }

    public RegisterRequest(String email, String password, String name, String phone, String userType) {
        this.phoneNumber = phone;
        this.password = password;
        this.name = name;
        this.emergencyContact = email;
        this.userType = userType;
    }

    // Builder pattern
    public static class Builder {
        private RegisterRequest request = new RegisterRequest();

        public Builder phoneNumber(String phoneNumber) {
            request.phoneNumber = phoneNumber;
            return this;
        }

        public Builder password(String password) {
            request.password = password;
            return this;
        }

        public Builder name(String name) {
            request.name = name;
            return this;
        }

        public Builder birthDate(String birthDate) {
            request.birthDate = birthDate;
            return this;
        }

        public Builder userType(String userType) {
            request.userType = userType;
            return this;
        }

        public Builder emergencyContact(String emergencyContact) {
            request.emergencyContact = emergencyContact;
            return this;
        }

        public Builder fcmToken(String fcmToken) {
            request.fcmToken = fcmToken;
            return this;
        }

        public RegisterRequest build() {
            return request;
        }
    }

    // Getters
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public String getUserType() {
        return userType;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public String getFcmToken() {
        return fcmToken;
    }
}
