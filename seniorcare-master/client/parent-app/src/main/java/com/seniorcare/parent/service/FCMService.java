package com.seniorcare.parent.service;

import android.app.PendingIntent;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.seniorcare.parent.SeniorCareApp;
import com.seniorcare.parent.R;
import com.seniorcare.parent.ui.activity.MainActivity;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.common.util.Constants;

import java.util.Map;

/**
 * Firebase Cloud Messaging 서비스 (부모님 앱)
 * - 푸시 알림 수신 및 처리
 * - 자녀로부터 연결 요청, 복약 알림 등을 받음
 */
public class FCMService extends FirebaseMessagingService {

    private static final String TAG = "FCMService";

    private static final int NOTIFICATION_ID_CONNECTION = 2001;
    private static final int NOTIFICATION_ID_MEDICATION = 2002;
    private static final int NOTIFICATION_ID_GENERAL = 2003;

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

        String messageType = data.get("type");
        String childName = data.get("child_name");
        String message = data.get("message");

        if (messageType == null) return;

        switch (messageType) {
            case "CONNECTION_REQUEST":
                showConnectionRequestNotification(childName, message);
                break;
            case "MEDICATION_REMINDER":
                showMedicationNotification(childName, message);
                break;
            default:
                showGeneralNotification(message);
                break;
        }
    }

    private void showConnectionRequestNotification(String childName, String message) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE
        );

        String title = "🔔 연결 요청 - " + (childName != null ? childName + "님" : "");
        String body = message != null ? message : "새로운 연결 요청이 있습니다.";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, Constants.CHANNEL_NORMAL)
                .setSmallIcon(R.drawable.ic_warning)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(NOTIFICATION_ID_CONNECTION, builder.build());
    }

    private void showMedicationNotification(String childName, String message) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE
        );

        String title = "💊 복약 알림 - " + (childName != null ? childName + "님" : "");
        String body = message != null ? message : "복약 시간입니다.";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, Constants.CHANNEL_MEDICATION)
                .setSmallIcon(R.drawable.ic_medication)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setDefaults(NotificationCompat.DEFAULT_ALL);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify(NOTIFICATION_ID_MEDICATION, builder.build());
    }

    private void showGeneralNotification(String message) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, Constants.CHANNEL_NORMAL)
                .setSmallIcon(R.drawable.ic_warning)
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
