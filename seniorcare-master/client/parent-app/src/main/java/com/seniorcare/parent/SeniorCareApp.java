package com.seniorcare.parent;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import com.seniorcare.common.util.Constants;

/**
 * 시니어케어 부모용 앱 Application 클래스
 */
public class SeniorCareApp extends Application {

    private static SeniorCareApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        // 알림 채널 생성
        createNotificationChannels();
    }

    public static SeniorCareApp getInstance() {
        return instance;
    }

    /**
     * 알림 채널 생성 (Android 8.0+)
     */
    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = getSystemService(NotificationManager.class);

            // 긴급 알림 채널
            NotificationChannel emergencyChannel = new NotificationChannel(
                    Constants.CHANNEL_EMERGENCY,
                    getString(R.string.channel_emergency_name),
                    NotificationManager.IMPORTANCE_HIGH
            );
            emergencyChannel.setDescription(getString(R.string.channel_emergency_desc));
            emergencyChannel.enableVibration(true);
            emergencyChannel.setVibrationPattern(new long[]{0, 500, 200, 500, 200, 500});
            manager.createNotificationChannel(emergencyChannel);

            // 일반 알림 채널
            NotificationChannel normalChannel = new NotificationChannel(
                    Constants.CHANNEL_NORMAL,
                    getString(R.string.channel_normal_name),
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            normalChannel.setDescription(getString(R.string.channel_normal_desc));
            manager.createNotificationChannel(normalChannel);

            // 복약 알림 채널
            NotificationChannel medicationChannel = new NotificationChannel(
                    Constants.CHANNEL_MEDICATION,
                    getString(R.string.channel_medication_name),
                    NotificationManager.IMPORTANCE_HIGH
            );
            medicationChannel.setDescription(getString(R.string.channel_medication_desc));
            medicationChannel.enableVibration(true);
            manager.createNotificationChannel(medicationChannel);

            // 위치 서비스 채널
            NotificationChannel locationChannel = new NotificationChannel(
                    Constants.CHANNEL_LOCATION,
                    getString(R.string.channel_location_name),
                    NotificationManager.IMPORTANCE_LOW
            );
            locationChannel.setDescription(getString(R.string.channel_location_desc));
            manager.createNotificationChannel(locationChannel);
        }
    }
}
