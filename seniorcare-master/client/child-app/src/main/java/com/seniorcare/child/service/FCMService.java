package com.seniorcare.child.service;

import android.app.PendingIntent;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.seniorcare.child.GuardianApp;
import com.seniorcare.child.R;
import com.seniorcare.child.ui.activity.AlertDetailActivity;
import com.seniorcare.child.ui.activity.MainActivity;
import com.seniorcare.common.network.ApiClient;
import com.seniorcare.common.network.ApiService;
import com.seniorcare.common.util.PreferenceManager;

import java.util.Map;

/**
 * Firebase Cloud Messaging 서비스
 * - 푸시 알림 수신 및 처리
 */
public class FCMService extends FirebaseMessagingService {

    private static final String TAG = "FCMService";

    private static final int NOTIFICATION_ID_SOS = 1001;
    private static final int NOTIFICATION_ID_FALL = 1002;
    private static final int NOTIFICATION_ID_INACTIVITY = 1003;
    private static final int NOTIFICATION_ID_CHECKIN = 1004;
    private static final int NOTIFICATION_ID_GENERAL = 1005;

    private Ringtone emergencyRingtone;

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "New FCM token: " + token);

        PreferenceManager preferenceManager = PreferenceManager.getInstance(this);
        preferenceManager.saveFcmToken(token);

        // 서버에 토큰 등록
        if (preferenceManager.isLoggedIn()) {
            sendTokenToServer(token);
        }
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Log.d(TAG, "Message received from: " + remoteMessage.getFrom());

        Map<String, String> data = remoteMessage.getData();
        if (data.isEmpty()) {
            return;
        }

        String alertType = data.get("type");
        String parentId = data.get("parent_id");
        String parentName = data.get("parent_name");
        String message = data.get("message");
        String alertId = data.get("alert_id");

        if (alertType == null) return;

        switch (alertType) {
            case "SOS":
                showSOSNotification(parentName, message, alertId);
                break;
            case "FALL":
                showFallNotification(parentName, message, alertId);
                break;
            case "INACTIVITY":
                showInactivityNotification(parentName, message, alertId);
                break;
            case "CHECKIN":
                showCheckinNotification(parentName, message);
                break;
            case "SAFE_ZONE_EXIT":
                showSafeZoneNotification(parentName, message, alertId);
                break;
            default:
                showGeneralNotification(message);
                break;
        }
    }

    private void showSOSNotification(String parentName, String message, String alertId) {
        // 긴급 사운드 및 진동 재생
        playEmergencySound();
        vibrateEmergency();

        Intent intent = new Intent(this, AlertDetailActivity.class);
        intent.putExtra("alert_id", alertId);
        intent.putExtra("alert_type", "SOS");
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE
        );

        String title = "🚨 긴급! " + (parentName != null ? parentName + "님" : "");
        String body = message != null ? message : "SOS 긴급 호출이 발생했습니다!";

        // 알림 사운드 URI
        Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (alarmSound == null) {
            alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, GuardianApp.CHANNEL_ID_EMERGENCY)
                .setSmallIcon(R.drawable.ic_warning)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setSound(alarmSound, AudioManager.STREAM_ALARM)
                .setVibrate(new long[]{0, 1000, 500, 1000})
                .setFullScreenIntent(pendingIntent, true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        try {
            notificationManager.notify(NOTIFICATION_ID_SOS, builder.build());
        } catch (SecurityException e) {
            Log.e(TAG, "알림 권한 없음", e);
        }
    }

    /**
     * 긴급 사운드 재생
     */
    private void playEmergencySound() {
        try {
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            }

            emergencyRingtone = RingtoneManager.getRingtone(getApplicationContext(), alarmUri);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                AudioAttributes attributes = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build();
                emergencyRingtone.setAudioAttributes(attributes);
            } else {
                emergencyRingtone.setStreamType(AudioManager.STREAM_ALARM);
            }

            emergencyRingtone.play();

            // 10초 후 자동으로 중지
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                if (emergencyRingtone != null && emergencyRingtone.isPlaying()) {
                    emergencyRingtone.stop();
                }
            }, 10000);
        } catch (Exception e) {
            Log.e(TAG, "긴급 사운드 재생 실패", e);
        }
    }

    /**
     * 긴급 진동
     */
    private void vibrateEmergency() {
        try {
            Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    VibrationEffect effect = VibrationEffect.createWaveform(
                            new long[]{0, 500, 200, 500, 200, 500}, -1);
                    vibrator.vibrate(effect);
                } else {
                    vibrator.vibrate(new long[]{0, 500, 200, 500, 200, 500}, -1);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "진동 실행 실패", e);
        }
    }

    private void showFallNotification(String parentName, String message, String alertId) {
        Intent intent = new Intent(this, AlertDetailActivity.class);
        intent.putExtra("alert_id", alertId);
        intent.putExtra("alert_type", "FALL");
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE
        );

        String title = "⚠️ 낙상 감지! " + (parentName != null ? parentName + "님" : "");
        String body = message != null ? message : "낙상이 감지되었습니다. 확인이 필요합니다.";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, GuardianApp.CHANNEL_ID_EMERGENCY)
                .setSmallIcon(R.drawable.ic_warning)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setDefaults(NotificationCompat.DEFAULT_ALL);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(NOTIFICATION_ID_FALL, builder.build());
    }

    private void showInactivityNotification(String parentName, String message, String alertId) {
        Intent intent = new Intent(this, AlertDetailActivity.class);
        intent.putExtra("alert_id", alertId);
        intent.putExtra("alert_type", "INACTIVITY");
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE
        );

        String title = "📍 무활동 감지 - " + (parentName != null ? parentName + "님" : "");
        String body = message != null ? message : "장시간 움직임이 없습니다.";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, GuardianApp.CHANNEL_ID_NORMAL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(NOTIFICATION_ID_INACTIVITY, builder.build());
    }

    private void showCheckinNotification(String parentName, String message) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE
        );

        String title = "✅ 체크인 완료 - " + (parentName != null ? parentName + "님" : "");
        String body = message != null ? message : "체크인이 완료되었습니다.";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, GuardianApp.CHANNEL_ID_CHECKIN)
                .setSmallIcon(R.drawable.ic_check)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(NOTIFICATION_ID_CHECKIN, builder.build());
    }

    private void showSafeZoneNotification(String parentName, String message, String alertId) {
        Intent intent = new Intent(this, AlertDetailActivity.class);
        intent.putExtra("alert_id", alertId);
        intent.putExtra("alert_type", "SAFE_ZONE_EXIT");
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE
        );

        String title = "📍 안전구역 이탈 - " + (parentName != null ? parentName + "님" : "");
        String body = message != null ? message : "안전구역을 벗어났습니다.";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, GuardianApp.CHANNEL_ID_NORMAL)
                .setSmallIcon(R.drawable.ic_location)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(NOTIFICATION_ID_GENERAL, builder.build());
    }

    private void showGeneralNotification(String message) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, GuardianApp.CHANNEL_ID_NORMAL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(NOTIFICATION_ID_GENERAL, builder.build());
    }

    private void sendTokenToServer(String token) {
        // TODO: 서버에 FCM 토큰 등록 API 호출
        Log.d(TAG, "Sending FCM token to server...");
    }
}
