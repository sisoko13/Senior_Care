package com.seniorcare.common.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import androidx.annotation.NonNull;

import com.seniorcare.common.database.Converters;

import java.util.List;

/**
 * 복약 정보 엔티티
 */
@Entity(tableName = "medications")
@TypeConverters(Converters.class)
public class Medication {

    @PrimaryKey
    @NonNull
    private String medicationId;

    private String userId;
    private String name;
    private String dosage;
    private List<String> times;      // ["08:00", "20:00"]
    private List<String> days;       // ["MON", "TUE", ...]
    private String instruction;      // 식전, 식후, 취침전
    private String memo;
    private String imageUrl;
    private boolean isActive;
    private long createdAt;
    private long updatedAt;

    public Medication() {
        this.medicationId = "";
        this.isActive = true;
    }

    // Getters and Setters
    @NonNull
    public String getMedicationId() {
        return medicationId;
    }

    public void setMedicationId(@NonNull String medicationId) {
        this.medicationId = medicationId;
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

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public List<String> getTimes() {
        return times;
    }

    public void setTimes(List<String> times) {
        this.times = times;
    }

    public List<String> getDays() {
        return days;
    }

    public void setDays(List<String> days) {
        this.days = days;
    }

    public String getInstruction() {
        return instruction;
    }

    public void setInstruction(String instruction) {
        this.instruction = instruction;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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
}
