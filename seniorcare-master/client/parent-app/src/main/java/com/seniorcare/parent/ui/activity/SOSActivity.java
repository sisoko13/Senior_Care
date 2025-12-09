package com.seniorcare.parent.ui.activity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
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
import com.seniorcare.parent.databinding.ActivitySosBinding;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * SOS 긴급 상황 화면
 * - 5초 카운트다운 후 자동 발송
 * - 자동 녹음 시작
 * - 위치 정보 전송
 */
public class SOSActivity extends AppCompatActivity {

    private static final String TAG = "SOSActivity";
    private static final int COUNTDOWN_SECONDS = 5;
    private static final int PERMISSION_REQUEST_AUDIO = 200;

    private ActivitySosBinding binding;
    private PreferenceManager preferenceManager;
    private ApiService apiService;
    private FusedLocationProviderClient fusedLocationClient;
    private FirebaseFirestore firestore;

    private CountDownTimer countDownTimer;
    private MediaRecorder mediaRecorder;
    private String currentRecordingPath;
    private boolean isSOSSent = false;
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;
    private String currentAlertId = null; // 현재 발송된 알림 ID 추적

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 화면 켜진 상태 유지
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        );

        binding = ActivitySosBinding.inflate(getLayoutInflater());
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
        // 취소 버튼
        binding.btnCancel.setOnClickListener(v -> cancelSOS());

        // 즉시 발송 버튼
        binding.btnSendNow.setOnClickListener(v -> {
            if (countDownTimer != null) {
                countDownTimer.cancel();
            }
            sendSOS();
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
                binding.tvMessage.setText(getString(R.string.sos_countdown_message, seconds));
            }

            @Override
            public void onFinish() {
                sendSOS();
            }
        }.start();
    }

    private void sendSOS() {
        if (isSOSSent) return;
        isSOSSent = true;

        binding.tvCountdown.setText("!");
        binding.tvMessage.setText(R.string.sos_sending);
        binding.btnCancel.setEnabled(false);
        binding.btnSendNow.setEnabled(false);

        // 녹음 시작
        startRecording();

        // Firestore에 SOS 알림 저장
        String parentId = preferenceManager.getUserId();
        if (parentId == null || parentId.isEmpty()) {
            binding.tvMessage.setText(R.string.sos_sent_failed);
            binding.btnCancel.setEnabled(true);
            isSOSSent = false;
            return;
        }

        Map<String, Object> alertData = new HashMap<>();
        alertData.put("parentId", parentId);
        alertData.put("type", "SOS");
        alertData.put("latitude", currentLatitude);
        alertData.put("longitude", currentLongitude);
        alertData.put("message", "긴급 SOS 호출이 발생했습니다!");
        alertData.put("timestamp", System.currentTimeMillis());
        alertData.put("resolved", false);

        firestore.collection("alerts")
                .add(alertData)
                .addOnSuccessListener(documentReference -> {
                    currentAlertId = documentReference.getId(); // 알림 ID 저장
                    Log.d(TAG, "SOS alert saved: " + currentAlertId);
                    binding.tvMessage.setText(R.string.sos_sent_success);
                    binding.tvCountdown.setText("✓");
                    binding.tvCountdown.setTextColor(getColor(android.R.color.holo_green_light));

                    // 취소 버튼을 "확인" 버튼으로 변경
                    binding.btnCancel.setText("확인");
                    binding.btnCancel.setEnabled(true);
                    binding.btnCancel.setOnClickListener(v -> {
                        resolveAlert(); // 알림 해결 처리
                    });

                    // 비상 모드 유지 - 자동 종료하지 않음
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save SOS alert", e);
                    binding.tvMessage.setText(R.string.sos_sent_failed);
                    binding.btnCancel.setEnabled(true);
                    isSOSSent = false;
                });

        /* REST API 버전 (비활성화)
        String userId = preferenceManager.getUserId();
        AlertRequest request = new AlertRequest(
                userId,
                Alert.TYPE_SOS,
                currentLatitude,
                currentLongitude,
                "SOS 긴급 호출"
        );

        apiService.sendAlert(request).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    binding.tvMessage.setText(R.string.sos_sent_success);
                    binding.tvCountdown.setText("✓");

                    // 10초 후 녹음 중지 및 종료
                    binding.getRoot().postDelayed(() -> {
                        stopRecording();
                        finish();
                    }, 10000);
                } else {
                    binding.tvMessage.setText(R.string.sos_sent_failed);
                    binding.btnCancel.setEnabled(true);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                binding.tvMessage.setText(R.string.sos_sent_failed);
                binding.btnCancel.setEnabled(true);
            }
        });
        */
    }

    private void startRecording() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    PERMISSION_REQUEST_AUDIO);
            return;
        }

        try {
            // 녹음 파일 경로 설정
            File recordDir = new File(getExternalFilesDir(Environment.DIRECTORY_MUSIC), "sos_recordings");
            if (!recordDir.exists()) {
                recordDir.mkdirs();
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            currentRecordingPath = new File(recordDir, "SOS_" + timestamp + ".m4a").getAbsolutePath();

            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            mediaRecorder.setOutputFile(currentRecordingPath);
            mediaRecorder.prepare();
            mediaRecorder.start();

            binding.tvRecordingStatus.setText(R.string.recording_in_progress);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, R.string.error_recording_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void stopRecording() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;

                // 녹음 파일 업로드 (TODO: 서버 업로드 구현)
                if (currentRecordingPath != null) {
                    // uploadRecording(currentRecordingPath);
                }
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 알림 해결 처리
     * - Firestore의 알림을 resolved: true로 업데이트
     * - 자식 앱의 알림이 자동으로 사라지도록 함
     */
    private void resolveAlert() {
        if (currentAlertId != null) {
            Log.d(TAG, "Resolving alert: " + currentAlertId);
            firestore.collection("alerts")
                    .document(currentAlertId)
                    .update("resolved", true)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Alert resolved successfully");
                        stopRecording();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to resolve alert", e);
                        // 실패해도 화면은 닫음
                        stopRecording();
                        finish();
                    });
        } else {
            // alertId가 없으면 그냥 종료 (SOS 발송 전 취소)
            stopRecording();
            finish();
        }
    }

    private void cancelSOS() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        resolveAlert(); // 취소도 해결 처리
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_AUDIO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startRecording();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        stopRecording();
    }

    @Override
    public void onBackPressed() {
        // 뒤로가기 비활성화 (취소 버튼 사용 유도)
        Toast.makeText(this, R.string.sos_use_cancel_button, Toast.LENGTH_SHORT).show();
    }
}
