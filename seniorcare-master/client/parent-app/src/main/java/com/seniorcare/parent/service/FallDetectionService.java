package com.seniorcare.parent.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.IBinder;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;
import com.seniorcare.parent.ui.activity.FallDetectedActivity;
import com.seniorcare.parent.ui.activity.MainActivity;

/**
 * 낙상 감지 서비스
 * - 가속도 센서를 이용한 낙상 감지
 * - 온디바이스 처리로 실시간 감지
 */
public class FallDetectionService extends Service implements SensorEventListener {

    private static final String TAG = "FallDetectionService";
    private static final String CHANNEL_ID = "fall_detection_channel";
    private static final int NOTIFICATION_ID = 1002;

    // 낙상 감지 임계값 (테스트용으로 낮춤)
    private static final float FALL_THRESHOLD = 5.0f; // 자유낙하 감지 (중력 가속도 이하) - 원래 2.5f
    private static final float IMPACT_THRESHOLD = 15.0f; // 충격 감지 - 원래 25.0f
    private static final long FALL_TIME_THRESHOLD = 300; // 낙하 시간 (ms) - 원래 500
    private static final long IMPACT_TIMEOUT = 1500; // 충격 감지 대기 시간 (ms) - 원래 1000

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private PreferenceManager preferenceManager;

    private boolean isFalling = false;
    private long fallStartTime = 0;
    private float[] gravity = new float[3];
    private long lastLogTime = 0; // 로그 스로틀링용
    private static final long LOG_INTERVAL = 2000; // 2초마다 로그 출력

    @Override
    public void onCreate() {
        super.onCreate();

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        preferenceManager = PreferenceManager.getInstance(this);

        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "FallDetectionService started");

        // Foreground 서비스 시작
        startForeground(NOTIFICATION_ID, createNotification());

        // 센서 리스너 등록
        if (accelerometer != null) {
            boolean registered = sensorManager.registerListener(
                    this,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_GAME
            );
            Log.d(TAG, "Accelerometer registered: " + registered);
            Log.d(TAG, "Sensor name: " + accelerometer.getName());
            Log.d(TAG, "Sensor max range: " + accelerometer.getMaximumRange());
        } else {
            Log.e(TAG, "Accelerometer not available on this device!");
        }

        return START_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.fall_detection_channel),
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription(getString(R.string.fall_detection_desc));

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createNotification() {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(getString(R.string.fall_detection_on))
                .setSmallIcon(R.drawable.ic_shield)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) return;

        // 저주파 필터로 중력 성분 분리
        final float alpha = 0.8f;
        gravity[0] = alpha * gravity[0] + (1 - alpha) * event.values[0];
        gravity[1] = alpha * gravity[1] + (1 - alpha) * event.values[1];
        gravity[2] = alpha * gravity[2] + (1 - alpha) * event.values[2];

        // 선형 가속도 계산 (중력 제거)
        float linearAccelX = event.values[0] - gravity[0];
        float linearAccelY = event.values[1] - gravity[1];
        float linearAccelZ = event.values[2] - gravity[2];

        // 전체 가속도 크기
        float totalAccel = (float) Math.sqrt(
                linearAccelX * linearAccelX +
                linearAccelY * linearAccelY +
                linearAccelZ * linearAccelZ
        );

        // 원시 가속도 크기 (중력 포함)
        float rawAccel = (float) Math.sqrt(
                event.values[0] * event.values[0] +
                event.values[1] * event.values[1] +
                event.values[2] * event.values[2]
        );

        long currentTime = System.currentTimeMillis();

        // 디버그 로그 (2초마다)
        if (currentTime - lastLogTime > LOG_INTERVAL) {
            Log.d(TAG, String.format("Sensor data - Raw: %.2f, Linear: %.2f, Falling: %b",
                    rawAccel, totalAccel, isFalling));
            lastLogTime = currentTime;
        }

        // 자유낙하 감지 (중력 가속도보다 현저히 낮음)
        if (!isFalling && rawAccel < FALL_THRESHOLD) {
            isFalling = true;
            fallStartTime = currentTime;
            Log.w(TAG, "Free fall detected! Raw Acceleration: " + rawAccel);
        }

        // 낙하 후 충격 감지
        if (isFalling) {
            long fallDuration = currentTime - fallStartTime;

            // 충격 감지
            if (totalAccel > IMPACT_THRESHOLD && fallDuration >= FALL_TIME_THRESHOLD) {
                Log.w(TAG, "Fall impact detected! Linear Acceleration: " + totalAccel +
                          ", Fall duration: " + fallDuration + "ms");
                onFallDetected();
                isFalling = false;
            }
            // 타임아웃
            else if (fallDuration > IMPACT_TIMEOUT) {
                Log.d(TAG, "Fall detection timeout after " + fallDuration + "ms");
                isFalling = false;
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // 정확도 변경 처리 불필요
    }

    private void onFallDetected() {
        Log.w(TAG, "FALL DETECTED!");

        // 진동 알림
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(
                        new long[]{0, 500, 200, 500}, -1
                ));
            } else {
                vibrator.vibrate(new long[]{0, 500, 200, 500}, -1);
            }
        }

        // 낙상 감지 액티비티 실행
        Intent intent = new Intent(this, FallDetectedActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        Log.d(TAG, "FallDetectionService destroyed");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
