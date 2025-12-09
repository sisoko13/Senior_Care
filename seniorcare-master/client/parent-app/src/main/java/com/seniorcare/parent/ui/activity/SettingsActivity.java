package com.seniorcare.parent.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;
import com.seniorcare.parent.databinding.ActivitySettingsBinding;
import com.seniorcare.parent.service.FallDetectionService;
import com.seniorcare.parent.service.LocationService;

/**
 * 설정 화면
 */
public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding binding;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        preferenceManager = PreferenceManager.getInstance(this);

        setupUI();
        loadSettings();
    }

    private void setupUI() {
        // 뒤로가기
        binding.btnBack.setOnClickListener(v -> finish());

        // 위치 공유 설정
        binding.switchLocationSharing.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.putBoolean("location_sharing_enabled", isChecked);
            if (isChecked) {
                startLocationService();
            } else {
                stopLocationService();
            }
        });

        // 낙상 감지 설정
        binding.switchFallDetection.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.putBoolean("fall_detection_enabled", isChecked);
            if (isChecked) {
                startFallDetectionService();
            } else {
                stopFallDetectionService();
            }
        });

        // 무활동 감지 설정
        binding.switchInactivityDetection.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.putBoolean("inactivity_detection_enabled", isChecked);
        });

        // 날씨 알림 설정
        binding.switchWeatherAlert.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.putBoolean("weather_alert_enabled", isChecked);
        });

        // 스미싱 감지 설정
        binding.switchSmishingDetection.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.putBoolean("smishing_detection_enabled", isChecked);
        });

        // 비상연락처 설정
        binding.layoutEmergencyContact.setOnClickListener(v -> {
            showEmergencyContactDialog();
        });

        // 무활동 시간 설정
        binding.layoutInactivityTime.setOnClickListener(v -> {
            showInactivityTimeDialog();
        });

        // 로그아웃
        binding.btnLogout.setOnClickListener(v -> {
            showLogoutConfirmDialog();
        });
    }

    private void loadSettings() {
        // 저장된 설정 불러오기
        binding.switchLocationSharing.setChecked(
                preferenceManager.getBoolean("location_sharing_enabled", true)
        );
        binding.switchFallDetection.setChecked(
                preferenceManager.getBoolean("fall_detection_enabled", true)
        );
        binding.switchInactivityDetection.setChecked(
                preferenceManager.getBoolean("inactivity_detection_enabled", true)
        );
        binding.switchWeatherAlert.setChecked(
                preferenceManager.getBoolean("weather_alert_enabled", true)
        );
        binding.switchSmishingDetection.setChecked(
                preferenceManager.getBoolean("smishing_detection_enabled", true)
        );

        // 비상연락처 표시
        String emergencyContact = preferenceManager.getString("emergency_contact", "");
        if (!emergencyContact.isEmpty()) {
            binding.tvEmergencyContact.setText(emergencyContact);
        }

        // 무활동 시간 표시
        int inactivityMinutes = preferenceManager.getInt("inactivity_minutes", 60);
        binding.tvInactivityTime.setText(getString(R.string.minutes_format, inactivityMinutes));
    }

    private void startLocationService() {
        Intent intent = new Intent(this, LocationService.class);
        startService(intent);
    }

    private void stopLocationService() {
        Intent intent = new Intent(this, LocationService.class);
        stopService(intent);
    }

    private void startFallDetectionService() {
        Intent intent = new Intent(this, FallDetectionService.class);
        startService(intent);
    }

    private void stopFallDetectionService() {
        Intent intent = new Intent(this, FallDetectionService.class);
        stopService(intent);
    }

    private void showEmergencyContactDialog() {
        android.widget.EditText editText = new android.widget.EditText(this);
        editText.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        editText.setHint("010-0000-0000");

        // 기존 비상연락처가 있으면 표시
        String currentContact = preferenceManager.getString("emergency_contact", "");
        if (!currentContact.isEmpty()) {
            editText.setText(currentContact);
            editText.setSelection(currentContact.length());
        }

        android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(50, 20, 50, 20);
        editText.setLayoutParams(params);

        new AlertDialog.Builder(this)
                .setTitle("비상연락처 설정")
                .setMessage("SOS 발생 시 연락받을 전화번호를 입력하세요")
                .setView(editText)
                .setPositiveButton("저장", (dialog, which) -> {
                    String contact = editText.getText().toString().trim();
                    if (contact.isEmpty()) {
                        Toast.makeText(this, "전화번호를 입력해주세요", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // 전화번호 형식 간단 검증
                    String phonePattern = "^01[0-9]-?[0-9]{3,4}-?[0-9]{4}$";
                    if (!contact.replaceAll("-", "").matches("^01[0-9][0-9]{7,8}$")) {
                        Toast.makeText(this, "올바른 전화번호 형식이 아닙니다", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    preferenceManager.putString("emergency_contact", contact);
                    binding.tvEmergencyContact.setText(contact);
                    Toast.makeText(this, "비상연락처가 저장되었습니다", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("취소", null)
                .show();
    }

    private void showInactivityTimeDialog() {
        String[] options = {"30분", "1시간", "2시간", "3시간"};
        int[] values = {30, 60, 120, 180};

        new AlertDialog.Builder(this)
                .setTitle(R.string.inactivity_time)
                .setItems(options, (dialog, which) -> {
                    int selectedMinutes = values[which];
                    preferenceManager.putInt("inactivity_minutes", selectedMinutes);
                    binding.tvInactivityTime.setText(getString(R.string.minutes_format, selectedMinutes));
                })
                .show();
    }

    private void showLogoutConfirmDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_confirm)
                .setPositiveButton(R.string.btn_logout, (dialog, which) -> {
                    // 서비스 중지
                    stopLocationService();
                    stopFallDetectionService();

                    // 로그아웃 처리
                    preferenceManager.logout();

                    // 로그인 화면으로 이동
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}
