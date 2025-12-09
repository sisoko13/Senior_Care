package com.seniorcare.child.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.seniorcare.child.R;
import com.seniorcare.child.ui.activity.MainActivity;
import com.seniorcare.common.util.PreferenceManager;

/**
 * 알림 모니터링 서비스
 * - Firestore의 alerts 컬렉션을 실시간 감시
 * - 새로운 알림 발생 시 로컬 알림 표시
 */
public class AlertMonitorService extends Service {

    private static final String TAG = "AlertMonitorService";
    private static final String CHANNEL_ID = "alert_monitor_channel";
    private static final int NOTIFICATION_ID = 2001;

    private FirebaseFirestore firestore;
    private ListenerRegistration alertListener;
    private PreferenceManager preferenceManager;
    private String connectedParentId;
    private NotificationManager notificationManager;
    private java.util.Map<String, Integer> alertNotificationIds = new java.util.HashMap<>(); // alertId -> notificationId 매핑
    private boolean isFirstSnapshot = true; // 첫 스냅샷 체크용

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "AlertMonitorService onCreate() called");

        firestore = FirebaseFirestore.getInstance();
        preferenceManager = PreferenceManager.getInstance(this);
        notificationManager = getSystemService(NotificationManager.class);

        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createForegroundNotification());

        Log.d(TAG, "Starting to load connected parent");
        // 연결된 부모 ID 가져오기
        loadConnectedParent();
    }

    private void loadConnectedParent() {
        String childId = preferenceManager.getUserId();
        Log.d(TAG, "loadConnectedParent() - childId: " + childId);

        if (childId == null) {
            Log.w(TAG, "Cannot load connected parent: childId is null");
            return;
        }

        Log.d(TAG, "Querying connections for childId: " + childId);
        firestore.collection("connections")
                .whereEqualTo("childId", childId)
                .whereEqualTo("status", "ACCEPTED")
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    Log.d(TAG, "Connection query success. Documents found: " + querySnapshot.size());
                    if (!querySnapshot.isEmpty()) {
                        connectedParentId = querySnapshot.getDocuments().get(0).getString("parentId");
                        Log.d(TAG, "Connected parent ID: " + connectedParentId);
                        startMonitoring();
                    } else {
                        Log.w(TAG, "No connected parent found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to get connected parent", e);
                });
    }

    private void startMonitoring() {
        if (connectedParentId == null) {
            Log.w(TAG, "Cannot start monitoring: connectedParentId is null");
            return;
        }

        Log.d(TAG, "Starting alert monitoring for parent: " + connectedParentId);

        // 미해결 알림 모두 감시 (시간 제한 없음)
        // Note: orderBy 제거 (복합 인덱스 필요하므로)
        alertListener = firestore.collection("alerts")
                .whereEqualTo("parentId", connectedParentId)
                .whereEqualTo("resolved", false)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Alert listener error", error);
                        return;
                    }

                    if (snapshots == null || snapshots.isEmpty()) {
                        // 첫 스냅샷이 비어있어도 플래그 변경
                        if (isFirstSnapshot) {
                            isFirstSnapshot = false;
                            Log.d(TAG, "First snapshot processed (empty), now monitoring for new alerts");
                        }
                        return;
                    }

                    // 첫 스냅샷은 무시 (기존 데이터)
                    if (isFirstSnapshot) {
                        isFirstSnapshot = false;
                        Log.d(TAG, "First snapshot ignored, found " + snapshots.size() + " existing alerts");
                        return;
                    }

                    // 두 번째 스냅샷부터만 처리 (실시간 변경사항)
                    for (DocumentChange change : snapshots.getDocumentChanges()) {
                        if (change.getType() == DocumentChange.Type.ADDED) {
                            String type = change.getDocument().getString("type");
                            String message = change.getDocument().getString("message");
                            String alertId = change.getDocument().getId();

                            Log.d(TAG, "New alert detected: " + type + " - " + message);
                            showAlertNotification(type, message, alertId);
                        } else if (change.getType() == DocumentChange.Type.REMOVED) {
                            // 알림이 해결되어 제거됨
                            String alertId = change.getDocument().getId();
                            cancelAlertNotification(alertId);
                        }
                    }
                });
    }

    private void showAlertNotification(String type, String message, String alertId) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("alert_id", alertId);
        intent.putExtra("alert_type", type);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String title;
        int priority;

        switch (type) {
            case "SOS":
                title = "🚨 긴급 SOS 발생!";
                priority = NotificationCompat.PRIORITY_MAX;
                break;
            case "FALL":
                title = "⚠️ 낙상 감지!";
                priority = NotificationCompat.PRIORITY_HIGH;
                break;
            case "INACTIVITY":
                title = "💤 무활동 감지";
                priority = NotificationCompat.PRIORITY_DEFAULT;
                break;
            default:
                title = "알림";
                priority = NotificationCompat.PRIORITY_DEFAULT;
                break;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(priority)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setVibrate(new long[]{0, 500, 250, 500})
                .setDefaults(NotificationCompat.DEFAULT_SOUND); // 소리 추가

        if (type.equals("SOS") || type.equals("FALL")) {
            builder.setFullScreenIntent(pendingIntent, true);
        }

        if (notificationManager != null) {
            int notificationId = (int) System.currentTimeMillis();
            notificationManager.notify(notificationId, builder.build());

            // alertId와 notificationId 매핑 저장
            alertNotificationIds.put(alertId, notificationId);
            Log.d(TAG, "Alert notification shown: alertId=" + alertId + ", notificationId=" + notificationId);
        }
    }

    /**
     * 알림 취소
     */
    private void cancelAlertNotification(String alertId) {
        Integer notificationId = alertNotificationIds.get(alertId);
        if (notificationId != null && notificationManager != null) {
            notificationManager.cancel(notificationId);
            alertNotificationIds.remove(alertId);
            Log.d(TAG, "Alert notification cancelled: alertId=" + alertId + ", notificationId=" + notificationId);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "알림 모니터링",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("부모님의 긴급 알림을 실시간으로 받습니다");
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 500, 250, 500});
            channel.setSound(
                    android.provider.Settings.System.DEFAULT_NOTIFICATION_URI,
                    new android.media.AudioAttributes.Builder()
                            .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
            );

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createForegroundNotification() {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("부모님 모니터링 중")
                .setContentText("긴급 알림을 실시간으로 확인합니다")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (alertListener != null) {
            alertListener.remove();
        }
        Log.d(TAG, "AlertMonitorService destroyed");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
