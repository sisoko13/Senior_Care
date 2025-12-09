package com.seniorcare.parent.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.common.util.WeatherHelper;
import com.seniorcare.parent.R;
import com.seniorcare.parent.ui.activity.MainActivity;

/**
 * 날씨 기반 알림 서비스
 * - 주기적으로 현재 위치의 날씨를 확인
 * - 극한 날씨 조건에서 알림 표시
 */
public class WeatherNotificationService extends Service {

    private static final String TAG = "WeatherNotification";
    private static final String CHANNEL_ID = "weather_notification_channel";
    private static final int NOTIFICATION_ID = 1004;
    private static final long CHECK_INTERVAL = 2 * 60 * 60 * 1000; // 2시간마다 체크

    private FirebaseFirestore firestore;
    private PreferenceManager preferenceManager;
    private Handler handler;
    private Runnable weatherCheckRunnable;

    @Override
    public void onCreate() {
        super.onCreate();

        firestore = FirebaseFirestore.getInstance();
        preferenceManager = PreferenceManager.getInstance(this);
        handler = new Handler(Looper.getMainLooper());

        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createServiceNotification());
        startWeatherCheck();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "날씨 알림",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("날씨 기반 건강 알림");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createServiceNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("날씨 모니터링 중")
                .setContentText("날씨를 확인하고 있습니다")
                .setSmallIcon(R.drawable.ic_location)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    private void startWeatherCheck() {
        weatherCheckRunnable = new Runnable() {
            @Override
            public void run() {
                checkWeatherAndNotify();
                handler.postDelayed(this, CHECK_INTERVAL);
            }
        };

        // 즉시 한 번 실행하고, 이후 주기적으로 실행
        handler.post(weatherCheckRunnable);
    }

    private void checkWeatherAndNotify() {
        String userId = preferenceManager.getUserId();
        if (userId == null) return;

        // 최신 위치 정보 가져오기
        firestore.collection("locations")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        DocumentSnapshot doc = querySnapshot.getDocuments().get(0);
                        Double latitude = doc.getDouble("latitude");
                        Double longitude = doc.getDouble("longitude");

                        if (latitude != null && longitude != null) {
                            getWeatherAndCheck(latitude, longitude);
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "위치 정보 조회 실패", e));
    }

    private void getWeatherAndCheck(double latitude, double longitude) {
        WeatherHelper.getWeather(latitude, longitude, new WeatherHelper.WeatherCallback() {
            @Override
            public void onSuccess(WeatherHelper.WeatherInfo weatherInfo) {
                String advice = weatherInfo.getHealthAdvice();

                // 극한 날씨인 경우에만 알림
                if (weatherInfo.temperature < 0 || weatherInfo.temperature > 33) {
                    showWeatherNotification(weatherInfo, advice);
                }
            }

            @Override
            public void onFailure(String error) {
                Log.e(TAG, "날씨 정보 조회 실패: " + error);
            }
        });
    }

    private void showWeatherNotification(WeatherHelper.WeatherInfo weatherInfo, String advice) {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String title;
        String content;

        if (weatherInfo.temperature < 0) {
            title = "⚠️ 한파 주의";
            content = "현재 기온이 " + weatherInfo.getTemperatureText() + "입니다. " + advice;
        } else if (weatherInfo.temperature < 10) {
            title = "🧥 추운 날씨";
            content = "현재 기온이 " + weatherInfo.getTemperatureText() + "입니다. " + advice;
        } else if (weatherInfo.temperature > 35) {
            title = "⚠️ 폭염 주의";
            content = "현재 기온이 " + weatherInfo.getTemperatureText() + "입니다. " + advice;
        } else if (weatherInfo.temperature > 30) {
            title = "🌡️ 더운 날씨";
            content = "현재 기온이 " + weatherInfo.getTemperatureText() + "입니다. " + advice;
        } else {
            return; // 쾌적한 날씨는 알림 안함
        }

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(content)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(content))
                .setSmallIcon(R.drawable.ic_location)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build();

        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            // 고유 ID로 알림 표시 (중복 방지)
            manager.notify(NOTIFICATION_ID + 1, notification);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (handler != null && weatherCheckRunnable != null) {
            handler.removeCallbacks(weatherCheckRunnable);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
