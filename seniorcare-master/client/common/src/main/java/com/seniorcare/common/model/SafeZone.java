package com.seniorcare.common.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

/**
 * 안전구역 엔티티
 */
@Entity(tableName = "safe_zones")
public class SafeZone {

    public static final String TYPE_SAFE = "SAFE";
    public static final String TYPE_DANGER = "DANGER";

    @PrimaryKey
    @NonNull
    private String zoneId;

    private String userId;
    private String name;
    private double latitude;
    private double longitude;
    private int radius;  // 미터 단위
    private String zoneType;  // "SAFE" or "DANGER"
    private boolean notifyOnExit;
    private boolean notifyOnEnter;
    private boolean isActive;
    private long createdAt;
    private long updatedAt;

    public SafeZone() {
        this.zoneId = "";
        this.isActive = true;
        this.notifyOnExit = true;
        this.notifyOnEnter = false;
    }

    // Getters and Setters
    @NonNull
    public String getZoneId() {
        return zoneId;
    }

    public void setZoneId(@NonNull String zoneId) {
        this.zoneId = zoneId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public int getRadius() {
        return radius;
    }

    public void setRadius(int radius) {
        this.radius = radius;
    }

    public String getZoneType() {
        return zoneType;
    }

    public void setZoneType(String zoneType) {
        this.zoneType = zoneType;
    }

    public boolean isNotifyOnExit() {
        return notifyOnExit;
    }

    public void setNotifyOnExit(boolean notifyOnExit) {
        this.notifyOnExit = notifyOnExit;
    }

    public boolean isNotifyOnEnter() {
        return notifyOnEnter;
    }

    public void setNotifyOnEnter(boolean notifyOnEnter) {
        this.notifyOnEnter = notifyOnEnter;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isSafeZone() {
        return TYPE_SAFE.equals(zoneType);
    }

    public boolean isDangerZone() {
        return TYPE_DANGER.equals(zoneType);
    }
}
