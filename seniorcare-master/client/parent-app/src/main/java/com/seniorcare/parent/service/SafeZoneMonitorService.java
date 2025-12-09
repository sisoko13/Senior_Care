package com.seniorcare.parent.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 안전구역 이탈 감지 서비스
 */
public class SafeZoneMonitorService extends Service {

    private static final String TAG = "SafeZoneMonitor";
    private static final String CHANNEL_ID = "safe_zone_monitor_channel";
    private static final int NOTIFICATION_ID = 1003;

    private FirebaseFirestore firestore;
    private PreferenceManager preferenceManager;
    private ListenerRegistration locationListener;
    private List<SafeZone> safeZones = new ArrayList<>();

    @Override
    public void onCreate() {
        super.onCreate();

        firestore = FirebaseFirestore.getInstance();
        preferenceManager = PreferenceManager.getInstance(this);

        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createNotification());

        loadSafeZones();
        startLocationMonitoring();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "안전구역 모니터링",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("안전구역 모니터링 중")
                .setContentText("위치를 확인하고 있습니다")
                .setSmallIcon(R.drawable.ic_location)
                .setOngoing(true)
                .build();
    }

    /**
     * 안전구역 목록 로드
     */
    private void loadSafeZones() {
        String userId = preferenceManager.getUserId();
        if (userId == null) return;

        firestore.collection("safe_zones")
                .whereEqualTo("userId", userId)
                .whereEqualTo("isActive", true)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.e(TAG, "안전구역 로드 실패", error);
                        return;
                    }

                    if (snapshots != null) {
                        safeZones.clear();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            SafeZone zone = new SafeZone();
                            zone.id = doc.getId();
                            zone.name = doc.getString("name");
                            zone.latitude = doc.getDouble("latitude");
                            zone.longitude = doc.getDouble("longitude");
                            zone.radius = doc.getLong("radius");

                            if (zone.latitude != null && zone.longitude != null && zone.radius != null) {
                                safeZones.add(zone);
                            }
                        }
                        Log.d(TAG, "안전구역 " + safeZones.size() + "개 로드됨");
                    }
                });
    }

    /**
     * 위치 모니터링 시작
     */
    private void startLocationMonitoring() {
        String userId = preferenceManager.getUserId();
        if (userId == null) return;

        locationListener = firestore.collection("locations")
                .whereEqualTo("userId", userId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.e(TAG, "위치 모니터링 오류", error);
                        return;
                    }

                    if (snapshots != null && !snapshots.isEmpty()) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Double latitude = doc.getDouble("latitude");
                            Double longitude = doc.getDouble("longitude");

                            if (latitude != null && longitude != null) {
                                checkSafeZone(latitude, longitude);
                            }
                        }
                    }
                });
    }

    /**
     * 안전구역 이탈 여부 확인
     */
    private void checkSafeZone(double latitude, double longitude) {
        if (safeZones.isEmpty()) {
            return; // 안전구역이 없으면 체크 안함
        }

        boolean isInAnySafeZone = false;

        for (SafeZone zone : safeZones) {
            float[] distance = new float[1];
            Location.distanceBetween(
                    latitude, longitude,
                    zone.latitude, zone.longitude,
                    distance
            );

            if (distance[0] <= zone.radius) {
                isInAnySafeZone = true;
                break;
            }
        }

        // 모든 안전구역을 벗어난 경우 알림 생성
        if (!isInAnySafeZone) {
            createSafeZoneAlert(latitude, longitude);
        }
    }

    /**
     * 안전구역 이탈 알림 생성
     */
    private void createSafeZoneAlert(double latitude, double longitude) {
        String userId = preferenceManager.getUserId();
        if (userId == null) return;

        // 중복 알림 방지: 최근 10분 이내에 같은 알림이 있는지 확인
        long tenMinutesAgo = System.currentTimeMillis() - (10 * 60 * 1000);

        firestore.collection("alerts")
                .whereEqualTo("parentId", userId)
                .whereEqualTo("type", "SAFE_ZONE")
                .whereEqualTo("resolved", false)
                .whereGreaterThan("timestamp", tenMinutesAgo)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        // 중복 알림이 없으면 새로 생성
                        Map<String, Object> alert = new HashMap<>();
                        alert.put("parentId", userId);
                        alert.put("type", "SAFE_ZONE");
                        alert.put("message", "안전구역을 벗어났습니다");
                        alert.put("latitude", latitude);
                        alert.put("longitude", longitude);
                        alert.put("timestamp", System.currentTimeMillis());
                        alert.put("resolved", false);

                        firestore.collection("alerts")
                                .add(alert)
                                .addOnSuccessListener(documentReference ->
                                    Log.d(TAG, "안전구역 이탈 알림 생성됨"))
                                .addOnFailureListener(e ->
                                    Log.e(TAG, "알림 생성 실패", e));
                    }
                });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (locationListener != null) {
            locationListener.remove();
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private static class SafeZone {
        String id;
        String name;
        Double latitude;
        Double longitude;
        Long radius;
    }
}
