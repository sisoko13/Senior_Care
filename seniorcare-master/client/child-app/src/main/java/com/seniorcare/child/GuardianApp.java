package com.seniorcare.child;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.seniorcare.child.service.AlertMonitorService;
import com.seniorcare.common.util.PreferenceManager;

/**
 * 보호자 앱 Application 클래스
 */
public class GuardianApp extends Application {

    private static final String TAG = "GuardianApp";

    public static final String CHANNEL_ID_EMERGENCY = "emergency_channel";
    public static final String CHANNEL_ID_NORMAL = "normal_channel";
    public static final String CHANNEL_ID_CHECKIN = "checkin_channel";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "GuardianApp onCreate() called");
        createNotificationChannels();
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = getSystemService(NotificationManager.class);

            // 긴급 알림 채널
            NotificationChannel emergencyChannel = new NotificationChannel(
                    CHANNEL_ID_EMERGENCY,
                    getString(R.string.channel_emergency_name),
                    NotificationManager.IMPORTANCE_HIGH
            );
            emergencyChannel.setDescription(getString(R.string.channel_emergency_desc));
            emergencyChannel.enableVibration(true);
            emergencyChannel.setVibrationPattern(new long[]{0, 500, 200, 500, 200, 500});
            manager.createNotificationChannel(emergencyChannel);

            // 일반 알림 채널
            NotificationChannel normalChannel = new NotificationChannel(
                    CHANNEL_ID_NORMAL,
                    getString(R.string.channel_normal_name),
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            normalChannel.setDescription(getString(R.string.channel_normal_desc));
            manager.createNotificationChannel(normalChannel);

            // 체크인 알림 채널
            NotificationChannel checkinChannel = new NotificationChannel(
                    CHANNEL_ID_CHECKIN,
                    getString(R.string.channel_checkin_name),
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            checkinChannel.setDescription(getString(R.string.channel_checkin_desc));
            manager.createNotificationChannel(checkinChannel);
        }
    }
}
