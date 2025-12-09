package com.seniorcare.common.network.response;

import com.seniorcare.common.model.SafeZone;

import java.util.List;

/**
 * 안전구역 목록 조회 응답
 */
public class SafeZoneResponse {
    private List<SafeZone> safeZones;

    public List<SafeZone> getSafeZones() {
        return safeZones;
    }

    public void setSafeZones(List<SafeZone> safeZones) {
        this.safeZones = safeZones;
    }
}
