package com.seniorcare.parent.receiver;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;
import com.seniorcare.parent.ui.activity.MedicationActivity;

import java.util.HashMap;
import java.util.Map;

/**
 * 복약 알림 리시버
 * - 설정된 시간에 복약 알림 표시
 * - Firestore에 알림 생성
 * - 5분 후 타임아웃 알람 설정
 */
public class MedicationAlarmReceiver extends BroadcastReceiver {

    private static final String TAG = "MedicationAlarmReceiver";
    private static final String CHANNEL_ID = "medication_channel";
    private static final int NOTIFICATION_ID = 4001;

    // Actions
    private static final String ACTION_MEDICATION_REMINDER = "com.seniorcare.parent.MEDICATION_REMINDER";
    private static final String ACTION_MEDICATION_TIMEOUT = "com.seniorcare.parent.MEDICATION_TIMEOUT";

    // Timeout duration: 5 minutes
    private static final long TIMEOUT_MILLIS = 5 * 60 * 1000;

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (ACTION_MEDICATION_TIMEOUT.equals(action)) {
            // 5분 타임아웃 처리
            handleMedicationTimeout(context, intent);
        } else {
            // 복약 시간 알림
            handleMedicationReminder(context, intent);
        }
    }

    private void handleMedicationReminder(Context context, Intent intent) {
        String medicationId = intent.getStringExtra("medication_id");
        String medicationName = intent.getStringExtra("medication_name");
        String dosage = intent.getStringExtra("dosage");

        if (medicationName == null) {
            medicationName = "약";
        }

        // Firestore에 알림 생성하지 않음 (알림만 표시)
        // 사용자가 5분 이내에 복용하면 MEDICATION_TAKEN 알림 생성
        // 5분 이내에 복용하지 않으면 MEDICATION 알림 생성

        // 5분 후 타임아웃 알람 설정
        scheduleTimeoutAlarm(context, medicationId, medicationName, dosage);

        createNotificationChannel(context);
        showMedicationNotification(context, medicationName, dosage);
        vibrate(context);
    }

    private void handleMedicationTimeout(Context context, Intent intent) {
        String medicationId = intent.getStringExtra("medication_id");
        String medicationName = intent.getStringExtra("medication_name");

        Log.d(TAG, "Medication timeout - checking if medication was taken: " + medicationName);

        // Firestore에서 최근 5분간 복약 기록이 있는지 확인
        PreferenceManager preferenceManager = PreferenceManager.getInstance(context);
        String parentId = preferenceManager.getUserId();

        if (parentId == null) {
            Log.e(TAG, "Parent ID is null, cannot check medication records");
            return;
        }

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        long fiveMinutesAgo = System.currentTimeMillis() - TIMEOUT_MILLIS;

        firestore.collection("medication_records")
                .whereEqualTo("medicationId", medicationId)
                .whereEqualTo("userId", parentId)
                .whereGreaterThan("timestamp", fiveMinutesAgo)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        // 복약 기록이 없음 - 미복용 알림 생성
                        Log.d(TAG, "No medication record found - creating missed medication alert");
                        createMissedMedicationAlert(context, parentId, medicationName);
                    } else {
                        // 복약 기록이 있음 - 알림 생성하지 않음
                        Log.d(TAG, "Medication was taken - no alert needed");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to check medication records", e);
                });
    }

    /**
     * 5분 후 타임아웃 알람 설정
     */
    private void scheduleTimeoutAlarm(Context context, String medicationId, String medicationName, String dosage) {
        Intent timeoutIntent = new Intent(context, MedicationAlarmReceiver.class);
        timeoutIntent.setAction(ACTION_MEDICATION_TIMEOUT);
        timeoutIntent.putExtra("medication_id", medicationId);
        timeoutIntent.putExtra("medication_name", medicationName);
        timeoutIntent.putExtra("dosage", dosage);

        // medicationId의 hashCode를 request code로 사용하여 각 약마다 고유한 알람 생성
        int requestCode = 5000 + (medicationId != null ? medicationId.hashCode() : 0);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                timeoutIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            long triggerTime = System.currentTimeMillis() + TIMEOUT_MILLIS;
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            Log.d(TAG, "Timeout alarm scheduled for " + medicationName + " at " + triggerTime);
        }
    }

    /**
     * 복약 미완료 알림 생성 (자식 앱에 전송)
     */
    private void createMissedMedicationAlert(Context context, String parentId, String medicationName) {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        Map<String, Object> alertData = new HashMap<>();
        alertData.put("parentId", parentId);
        alertData.put("type", "MEDICATION");
        alertData.put("message", medicationName + " 복용하지 않음");
        alertData.put("timestamp", System.currentTimeMillis());
        alertData.put("resolved", false); // 미복용은 해결 필요 (메인 화면 상태 변경)

        firestore.collection("alerts")
                .add(alertData)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Missed medication alert saved: " + documentReference.getId());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save missed medication alert", e);
                });
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.medication_channel),
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(context.getString(R.string.medication_channel_desc));
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 1000, 500, 1000});

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void showMedicationNotification(Context context, String medicationName, String dosage) {
        Intent intent = new Intent(context, MedicationActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String contentText = dosage != null && !dosage.isEmpty() ?
                medicationName + " " + dosage + " 복용 시간입니다" :
                medicationName + " 복용 시간입니다";

        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_medication)
                .setContentTitle(context.getString(R.string.medication_reminder))
                .setContentText(contentText)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText(contentText + "\n\n약을 드셨으면 알림을 눌러주세요."))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setSound(soundUri)
                .setAutoCancel(true)
                .setColor(context.getResources().getColor(R.color.primary, null))
                .addAction(R.drawable.ic_check,
                        context.getString(R.string.btn_took_medication),
                        pendingIntent);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void vibrate(Context context) {
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(
                        new long[]{0, 1000, 500, 1000, 500, 1000}, -1
                ));
            } else {
                vibrator.vibrate(new long[]{0, 1000, 500, 1000, 500, 1000}, -1);
            }
        }
    }
}
