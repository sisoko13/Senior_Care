package com.seniorcare.common.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

/**
 * 알림/이벤트 엔티티
 */
@Entity(tableName = "alerts")
public class Alert {

    public static final String TYPE_SOS = "SOS";
    public static final String TYPE_FALL = "FALL";
    public static final String TYPE_INACTIVITY = "INACTIVITY";
    public static final String TYPE_ZONE_EXIT = "ZONE_EXIT";
    public static final String TYPE_ZONE_ENTER = "ZONE_ENTER";
    public static final String TYPE_SMISHING = "SMISHING";
    public static final String TYPE_MEDICATION_MISSED = "MEDICATION_MISSED";
    public static final String TYPE_WEATHER = "WEATHER";

    @PrimaryKey
    @NonNull
    private String alertId;

    private String parentId;
    private String parentName;
    private String parentPhone;
    private String alertType;
    private double latitude;
    private double longitude;
    private String address;
    private String message;
    private String audioFileUrl;
    private boolean isResolved;
    private boolean isRead;
    private long createdAt;
    private long resolvedAt;

    public Alert() {
        this.alertId = "";
    }

    // Getters and Setters
    @NonNull
    public String getAlertId() {
        return alertId;
    }

    public void setAlertId(@NonNull String alertId) {
        this.alertId = alertId;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public String getParentPhone() {
        return parentPhone;
    }

    public void setParentPhone(String parentPhone) {
        this.parentPhone = parentPhone;
    }

    public String getAlertType() {
        return alertType;
    }

    public String getType() {
        return alertType;
    }

    public long getTimestamp() {
        return createdAt;
    }

    public void setAlertType(String alertType) {
        this.alertType = alertType;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

    public boolean isResolved() {
        return isResolved;
    }

    public void setResolved(boolean resolved) {
        isResolved = resolved;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(long resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public boolean isEmergency() {
        return TYPE_SOS.equals(alertType) || TYPE_FALL.equals(alertType);
    }
}
