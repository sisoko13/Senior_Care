package com.seniorcare.parent.service;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.seniorcare.common.model.Alert;
import com.seniorcare.common.network.ApiClient;
import com.seniorcare.common.network.ApiService;
import com.seniorcare.common.network.request.AlertRequest;
import com.seniorcare.common.network.response.ApiResponse;
import com.seniorcare.common.util.PreferenceManager;

import retrofit2.Call;
import retrofit2.Response;

/**
 * 무활동 감지 서비스 (WorkManager 기반)
 * - 주기적으로 사용자 활동 상태 확인
 * - 설정된 시간 동안 움직임이 없으면 알림 발송
 */
public class InactivityService extends Worker implements SensorEventListener {

    private static final String TAG = "InactivityService";
    private static final float MOVEMENT_THRESHOLD = 0.5f; // 움직임 감지 임계값

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private PreferenceManager preferenceManager;
    private ApiService apiService;

    private long lastMovementTime;
    private float lastX, lastY, lastZ;
    private boolean isFirstReading = true;

    public InactivityService(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        preferenceManager = PreferenceManager.getInstance(context);
        apiService = ApiClient.getInstance().getApiService();
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "InactivityService checking...");

        if (!preferenceManager.getBoolean("inactivity_detection_enabled", true)) {
            return Result.success();
        }

        // 마지막 움직임 시간 확인
        long lastActivity = preferenceManager.getLong("last_activity_time", System.currentTimeMillis());
        int inactivityMinutes = preferenceManager.getInt("inactivity_minutes", 60);
        long inactivityThreshold = inactivityMinutes * 60 * 1000L;

        long currentTime = System.currentTimeMillis();
        long inactiveDuration = currentTime - lastActivity;

        if (inactiveDuration >= inactivityThreshold) {
            Log.w(TAG, "Inactivity detected! Duration: " + (inactiveDuration / 60000) + " minutes");
            sendInactivityAlert();
        }

        return Result.success();
    }

    private void sendInactivityAlert() {
        String userId = preferenceManager.getUserId();
        if (userId == null) return;

        // 이미 알림을 보냈는지 확인
        long lastAlertTime = preferenceManager.getLong("last_inactivity_alert", 0);
        long currentTime = System.currentTimeMillis();

        // 1시간 내에 중복 알림 방지
        if (currentTime - lastAlertTime < 3600000) {
            return;
        }

        // TODO: Firebase Firestore로 무활동 알림 저장 구현
        Log.d(TAG, "Inactivity detected");
        preferenceManager.putLong("last_inactivity_alert", currentTime);

        /* REST API 버전 (비활성화)
        AlertRequest request = new AlertRequest(
                userId,
                Alert.TYPE_INACTIVITY,
                0, 0, // 위치 정보는 별도 조회
                "장시간 무활동 감지"
        );

        try {
            Call<ApiResponse<Void>> call = apiService.sendAlert(request);
            Response<ApiResponse<Void>> response = call.execute();

            if (response.isSuccessful()) {
                Log.d(TAG, "Inactivity alert sent successfully");
                preferenceManager.putLong("last_inactivity_alert", currentTime);
            } else {
                Log.e(TAG, "Failed to send inactivity alert: " + response.code());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error sending inactivity alert", e);
        }
        */
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) return;

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        if (isFirstReading) {
            lastX = x;
            lastY = y;
            lastZ = z;
            isFirstReading = false;
            return;
        }

        float deltaX = Math.abs(x - lastX);
        float deltaY = Math.abs(y - lastY);
        float deltaZ = Math.abs(z - lastZ);

        if (deltaX > MOVEMENT_THRESHOLD || deltaY > MOVEMENT_THRESHOLD || deltaZ > MOVEMENT_THRESHOLD) {
            lastMovementTime = System.currentTimeMillis();
            preferenceManager.putLong("last_activity_time", lastMovementTime);
        }

        lastX = x;
        lastY = y;
        lastZ = z;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // 정확도 변경 처리 불필요
    }
}
