package com.seniorcare.parent.ui.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.firestore.FirebaseFirestore;
import com.seniorcare.common.model.Alert;
import com.seniorcare.common.network.ApiClient;
import com.seniorcare.common.network.ApiService;
import com.seniorcare.common.network.request.AlertRequest;
import com.seniorcare.common.network.response.ApiResponse;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;
import com.seniorcare.parent.databinding.ActivityFallDetectedBinding;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 낙상 감지 확인 화면
 * - 30초 카운트다운 후 자동으로 긴급 알림 발송
 * - 사용자가 괜찮다면 취소 가능
 */
public class FallDetectedActivity extends AppCompatActivity {

    private static final String TAG = "FallDetectedActivity";
    private static final int COUNTDOWN_SECONDS = 30;

    private ActivityFallDetectedBinding binding;
    private PreferenceManager preferenceManager;
    private ApiService apiService;
    private FusedLocationProviderClient fusedLocationClient;
    private FirebaseFirestore firestore;

    private CountDownTimer countDownTimer;
    private boolean isAlertSent = false;
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;
    private String currentAlertId = null; // 현재 발송된 알림 ID 추적

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 화면 켜진 상태 유지, 잠금화면 위에 표시
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        );

        binding = ActivityFallDetectedBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        preferenceManager = PreferenceManager.getInstance(this);
        apiService = ApiClient.getInstance().getApiService();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        firestore = FirebaseFirestore.getInstance();

        setupUI();
        getCurrentLocation();
        startCountdown();
    }

    private void setupUI() {
        // 괜찮아요 버튼 (취소)
        binding.btnImOkay.setOnClickListener(v -> {
            cancelAlert();
        });

        // 도움 요청 버튼 (즉시 발송)
        binding.btnNeedHelp.setOnClickListener(v -> {
            if (countDownTimer != null) {
                countDownTimer.cancel();
            }
            sendFallAlert();
        });
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        currentLatitude = location.getLatitude();
                        currentLongitude = location.getLongitude();
                    }
                });
    }

    private void startCountdown() {
        countDownTimer = new CountDownTimer(COUNTDOWN_SECONDS * 1000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) (millisUntilFinished / 1000);
                binding.tvCountdown.setText(String.valueOf(seconds));
                binding.tvMessage.setText(getString(R.string.fall_detected_countdown, seconds));
            }

            @Override
            public void onFinish() {
                sendFallAlert();
            }
        }.start();
    }

    private void sendFallAlert() {
        if (isAlertSent) return;
        isAlertSent = true;

        binding.tvCountdown.setText("!");
        binding.tvMessage.setText(R.string.fall_alert_sending);
        binding.btnImOkay.setEnabled(false);
        binding.btnNeedHelp.setEnabled(false);

        // Firestore에 낙상 알림 저장
        String parentId = preferenceManager.getUserId();
        if (parentId == null || parentId.isEmpty()) {
            binding.tvMessage.setText(R.string.fall_alert_failed);
            binding.btnImOkay.setEnabled(true);
            isAlertSent = false;
            return;
        }

        Map<String, Object> alertData = new HashMap<>();
        alertData.put("parentId", parentId);
        alertData.put("type", "FALL");
        alertData.put("latitude", currentLatitude);
        alertData.put("longitude", currentLongitude);
        alertData.put("message", "낙상이 감지되었습니다!");
        alertData.put("timestamp", System.currentTimeMillis());
        alertData.put("resolved", false);

        firestore.collection("alerts")
                .add(alertData)
                .addOnSuccessListener(documentReference -> {
                    currentAlertId = documentReference.getId();
                    Log.d(TAG, "Fall alert saved: " + currentAlertId);
                    binding.tvMessage.setText(R.string.fall_alert_sent);
                    binding.tvCountdown.setText("✓");

                    // "괜찮아요" 버튼을 "확인" 버튼으로 변경
                    binding.btnImOkay.setText("확인");
                    binding.btnImOkay.setEnabled(true);
                    binding.btnImOkay.setOnClickListener(v -> {
                        resolveAlert();
                    });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save fall alert", e);
                    binding.tvMessage.setText(R.string.fall_alert_failed);
                    binding.btnImOkay.setEnabled(true);
                    isAlertSent = false;
                });

        /* REST API 버전 (비활성화)
        String userId = preferenceManager.getUserId();
        AlertRequest request = new AlertRequest(
                userId,
                Alert.TYPE_FALL,
                currentLatitude,
                currentLongitude,
                "낙상 감지 자동 알림"
        );

        apiService.sendAlert(request).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    binding.tvMessage.setText(R.string.fall_alert_sent);
                    binding.tvCountdown.setText("✓");

                    // 5초 후 종료
                    binding.getRoot().postDelayed(() -> finish(), 5000);
                } else {
                    binding.tvMessage.setText(R.string.fall_alert_failed);
                    binding.btnImOkay.setEnabled(true);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                binding.tvMessage.setText(R.string.fall_alert_failed);
                binding.btnImOkay.setEnabled(true);
            }
        });
        */
    }

    /**
     * 알림 해결 처리
     */
    private void resolveAlert() {
        if (currentAlertId != null) {
            Log.d(TAG, "Resolving fall alert: " + currentAlertId);
            firestore.collection("alerts")
                    .document(currentAlertId)
                    .update("resolved", true)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Fall alert resolved successfully");
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to resolve fall alert", e);
                        // 실패해도 화면은 닫음
                        finish();
                    });
        } else {
            // alertId가 없으면 그냥 종료 (알림 발송 전 취소)
            finish();
        }
    }

    private void cancelAlert() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        resolveAlert(); // 취소도 해결 처리
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    @Override
    public void onBackPressed() {
        // 뒤로가기 시 취소로 처리
        cancelAlert();
    }
}
