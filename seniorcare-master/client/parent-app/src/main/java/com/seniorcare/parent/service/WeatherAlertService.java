package com.seniorcare.parent.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.seniorcare.common.network.AirKoreaClient;
import com.seniorcare.common.network.WeatherClient;
import com.seniorcare.common.network.response.AirQualityResponse;
import com.seniorcare.common.network.response.WeatherResponse;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;
import com.seniorcare.parent.ui.activity.MainActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Response;

/**
 * 날씨 기반 안전 알림 서비스 (WorkManager 기반)
 * - 미세먼지/초미세먼지 정보 조회 (에어코리아 API)
 * - 기온/강수/풍속 정보 조회 (기상청 단기예보 API)
 * - 시니어 안전을 위한 날씨 알림
 */
public class WeatherAlertService extends Worker {

    private static final String TAG = "WeatherAlertService";
    private static final String CHANNEL_ID = "weather_alert_channel";
    private static final int NOTIFICATION_ID_DUST = 2001;
    private static final int NOTIFICATION_ID_WEATHER = 2002;

    // 미세먼지 기준 (μg/m³)
    private static final int PM10_BAD = 81;
    private static final int PM10_VERY_BAD = 151;
    private static final int PM25_BAD = 36;
    private static final int PM25_VERY_BAD = 76;

    // 기온 기준 (℃)
    private static final double TEMP_COLD = -10.0;   // 한파
    private static final double TEMP_HOT = 33.0;     // 폭염

    // 풍속 기준 (m/s)
    private static final double WIND_STRONG = 10.0;  // 강풍

    private PreferenceManager preferenceManager;

    public WeatherAlertService(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
        preferenceManager = PreferenceManager.getInstance(context);
        createNotificationChannel(context);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "WeatherAlertService checking...");

        if (!preferenceManager.getBoolean("weather_alert_enabled", true)) {
            return Result.success();
        }

        try {
            // 대기질 확인 (에어코리아)
            checkAirQuality();

            // 날씨 확인 (기상청)
            checkWeather();
        } catch (Exception e) {
            Log.e(TAG, "Error in weather alert service", e);
        }

        return Result.success();
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.weather_alert_channel),
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(context.getString(R.string.weather_alert_desc_channel));

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * 대기질 확인 (에어코리아 API)
     */
    private void checkAirQuality() {
        try {
            // 서울 기본 (실제로는 GPS 기반 측정소 찾기 필요)
            String sidoName = "서울";

            Call<AirQualityResponse> call = AirKoreaClient.getInstance().getService()
                    .getSidoAirQuality(
                            AirKoreaClient.API_KEY,
                            sidoName,
                            "json",
                            10,
                            1,
                            "1.0"
                    );

            Response<AirQualityResponse> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                AirQualityResponse airResponse = response.body();

                if (airResponse.getResponse().getHeader().isSuccess()) {
                    List<AirQualityResponse.AirQualityItem> items =
                            airResponse.getResponse().getBody().getItems();

                    if (items != null && !items.isEmpty()) {
                        AirQualityResponse.AirQualityItem item = items.get(0);

                        // 긴급 알림 (매우나쁨)
                        if (item.needsUrgentAlert()) {
                            if (item.getPm10Value() >= PM10_VERY_BAD) {
                                showDustAlert("미세먼지", item.getPm10Value(), "매우나쁨",
                                        "🚨 외출을 삼가주세요. 외출 시 마스크 필수!");
                            }
                            if (item.getPm25Value() >= PM25_VERY_BAD) {
                                showDustAlert("초미세먼지", item.getPm25Value(), "매우나쁨",
                                        "🚨 실내 활동을 권장합니다. KF94 마스크 착용!");
                            }
                        }
                        // 일반 알림 (나쁨)
                        else if (item.needsAlert()) {
                            if (item.getPm10Grade() == 3) {
                                showDustAlert("미세먼지", item.getPm10Value(), "나쁨",
                                        "⚠️ 장시간 외출을 피하시고, 마스크를 착용하세요.");
                            }
                            if (item.getPm25Grade() == 3) {
                                showDustAlert("초미세먼지", item.getPm25Value(), "나쁨",
                                        "⚠️ 외출 시 마스크 착용을 권장합니다.");
                            }
                        }

                        Log.d(TAG, "Air quality checked: PM10=" + item.getPm10Value() +
                                ", PM2.5=" + item.getPm25Value());
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking air quality", e);
        }
    }

    /**
     * 날씨 확인 (기상청 단기예보 API)
     */
    private void checkWeather() {
        try {
            // 서울 시청 기준 좌표 (실제로는 GPS 기반 변환 필요)
            int nx = 60;
            int ny = 127;

            // 현재 날짜/시간
            Calendar now = Calendar.getInstance();
            String baseDate = new SimpleDateFormat("yyyyMMdd", Locale.KOREA).format(now.getTime());
            String baseTime = getBaseTime(now);

            Call<WeatherResponse> call = WeatherClient.getInstance().getService()
                    .getUltraShortForecast(
                            WeatherClient.API_KEY,
                            60,
                            1,
                            "JSON",
                            baseDate,
                            baseTime,
                            nx,
                            ny
                    );

            Response<WeatherResponse> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                WeatherResponse weatherResponse = response.body();

                if (weatherResponse.getResponse().getHeader().isSuccess()) {
                    List<WeatherResponse.WeatherItem> items =
                            weatherResponse.getResponse().getBody().getItems().getItem();

                    if (items != null) {
                        analyzeWeatherData(items);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking weather", e);
        }
    }

    /**
     * 기상청 API 발표시각 계산
     * 초단기예보: 매시각 30분 발표 (30분 이전이면 1시간 전 데이터)
     */
    private String getBaseTime(Calendar cal) {
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);

        // 30분 이전이면 이전 시간대 사용
        if (minute < 30) {
            hour = hour - 1;
            if (hour < 0) hour = 23;
        }

        return String.format(Locale.KOREA, "%02d30", hour);
    }

    /**
     * 날씨 데이터 분석 및 알림
     */
    private void analyzeWeatherData(List<WeatherResponse.WeatherItem> items) {
        Double temperature = null;
        Double windSpeed = null;
        Integer precipitation = null;

        for (WeatherResponse.WeatherItem item : items) {
            switch (item.getCategory()) {
                case WeatherResponse.Category.TMP:
                    temperature = (Double) item.getParsedValue();
                    break;
                case WeatherResponse.Category.WSD:
                    windSpeed = (Double) item.getParsedValue();
                    break;
                case WeatherResponse.Category.PTY:
                    precipitation = (Integer) item.getParsedValue();
                    break;
            }
        }

        // 한파 경보
        if (temperature != null && temperature <= TEMP_COLD) {
            showWeatherAlert("❄️ 한파 주의",
                    "기온이 " + temperature + "℃입니다. 외출 시 따뜻하게 입으세요.");
        }

        // 폭염 경보
        if (temperature != null && temperature >= TEMP_HOT) {
            showWeatherAlert("🌡️ 폭염 주의",
                    "기온이 " + temperature + "℃입니다. 충분한 수분 섭취가 필요합니다.");
        }

        // 강풍 경보
        if (windSpeed != null && windSpeed >= WIND_STRONG) {
            showWeatherAlert("💨 강풍 주의",
                    "풍속이 " + windSpeed + "m/s입니다. 외출 시 주의하세요.");
        }

        // 강수 알림
        if (precipitation != null && precipitation > 0) {
            String msg = "";
            switch (precipitation) {
                case WeatherResponse.PrecipitationType.RAIN:
                    msg = "비가 올 예정입니다. 우산을 준비하세요.";
                    break;
                case WeatherResponse.PrecipitationType.SNOW:
                    msg = "눈이 올 예정입니다. 미끄럼 주의!";
                    break;
                case WeatherResponse.PrecipitationType.RAIN_SNOW:
                    msg = "눈/비가 올 예정입니다. 외출 시 주의하세요.";
                    break;
            }
            if (!msg.isEmpty()) {
                showWeatherAlert("🌧️ 강수 예보", msg);
            }
        }

        Log.d(TAG, "Weather analyzed: temp=" + temperature + "℃, wind=" + windSpeed + "m/s");
    }

    private void showDustAlert(String dustType, int value, String grade, String message) {
        Context context = getApplicationContext();

        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String title = dustType + " " + grade + " (" + value + "μg/m³)";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_weather)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.notify(NOTIFICATION_ID_DUST, builder.build());
    }

    private void showWeatherAlert(String title, String message) {
        Context context = getApplicationContext();

        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_weather)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.notify(NOTIFICATION_ID_WEATHER, builder.build());
    }
}
