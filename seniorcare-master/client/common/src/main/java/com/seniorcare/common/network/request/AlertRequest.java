package com.seniorcare.common.network.request;

/**
 * 긴급 알림 요청 DTO
 */
public class AlertRequest {
    private String type;  // SOS, FALL, INACTIVITY, ZONE_EXIT, ZONE_ENTER
    private double latitude;
    private double longitude;
    private String message;
    private String audioFileUrl;

    public AlertRequest(String type, double latitude, double longitude) {
        this.type = type;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getAudioFileUrl() {
        return audioFileUrl;
    }

    public void setAudioFileUrl(String audioFileUrl) {
        this.audioFileUrl = audioFileUrl;
    }
}
