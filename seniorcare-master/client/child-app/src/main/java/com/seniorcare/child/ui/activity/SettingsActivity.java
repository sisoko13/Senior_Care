package com.seniorcare.child.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.seniorcare.child.R;
import com.seniorcare.common.util.PreferenceManager;

/**
 * 보호자 앱 설정 화면
 * - 알림 설정
 * - 계정 정보
 * - 로그아웃
 */
public class SettingsActivity extends AppCompatActivity {

    private TextView tvUserName;
    private TextView tvUserEmail;
    private SwitchCompat switchAllNotifications;
    private SwitchCompat switchSOSNotifications;
    private SwitchCompat switchFallNotifications;
    private SwitchCompat switchInactivityNotifications;
    private SwitchCompat switchSafeZoneNotifications;
    private SwitchCompat switchMedicationNotifications;
    private Button btnChangePassword;
    private Button btnLogout;
    private Button btnDeleteAccount;

    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        preferenceManager = PreferenceManager.getInstance(this);

        initViews();
        loadUserInfo();
        loadNotificationSettings();
        setupListeners();
    }

    private void initViews() {
        tvUserName = findViewById(R.id.tv_user_name);
        tvUserEmail = findViewById(R.id.tv_user_email);
        switchAllNotifications = findViewById(R.id.switch_all_notifications);
        switchSOSNotifications = findViewById(R.id.switch_sos_notifications);
        switchFallNotifications = findViewById(R.id.switch_fall_notifications);
        switchInactivityNotifications = findViewById(R.id.switch_inactivity_notifications);
        switchSafeZoneNotifications = findViewById(R.id.switch_safe_zone_notifications);
        switchMedicationNotifications = findViewById(R.id.switch_medication_notifications);
        btnChangePassword = findViewById(R.id.btn_change_password);
        btnLogout = findViewById(R.id.btn_logout);
        btnDeleteAccount = findViewById(R.id.btn_delete_account);
    }

    private void loadUserInfo() {
        String userName = preferenceManager.getString("user_name", "사용자");
        String userEmail = preferenceManager.getString("user_email", "");

        tvUserName.setText(userName);
        tvUserEmail.setText(userEmail);
    }

    private void loadNotificationSettings() {
        // 전체 알림 설정
        boolean allEnabled = preferenceManager.getBoolean("notifications_enabled", true);
        switchAllNotifications.setChecked(allEnabled);

        // 개별 알림 설정
        switchSOSNotifications.setChecked(
                preferenceManager.getBoolean("notification_sos", true));
        switchFallNotifications.setChecked(
                preferenceManager.getBoolean("notification_fall", true));
        switchInactivityNotifications.setChecked(
                preferenceManager.getBoolean("notification_inactivity", true));
        switchSafeZoneNotifications.setChecked(
                preferenceManager.getBoolean("notification_safe_zone", true));
        switchMedicationNotifications.setChecked(
                preferenceManager.getBoolean("notification_medication", true));

        // 전체 알림이 꺼져있으면 개별 알림도 비활성화
        updateIndividualSwitchesState(allEnabled);
    }

    private void setupListeners() {
        // 전체 알림 토글
        switchAllNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.setBoolean("notifications_enabled", isChecked);
            updateIndividualSwitchesState(isChecked);

            if (!isChecked) {
                Toast.makeText(this, R.string.all_notifications_disabled, Toast.LENGTH_SHORT).show();
            }
        });

        // 개별 알림 토글
        switchSOSNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.setBoolean("notification_sos", isChecked);
        });

        switchFallNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.setBoolean("notification_fall", isChecked);
        });

        switchInactivityNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.setBoolean("notification_inactivity", isChecked);
        });

        switchSafeZoneNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.setBoolean("notification_safe_zone", isChecked);
        });

        switchMedicationNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferenceManager.setBoolean("notification_medication", isChecked);
        });

        // 비밀번호 변경
        btnChangePassword.setOnClickListener(v -> {
            // TODO: 비밀번호 변경 화면으로 이동
            Toast.makeText(this, R.string.feature_coming_soon, Toast.LENGTH_SHORT).show();
        });

        // 로그아웃
        btnLogout.setOnClickListener(v -> showLogoutDialog());

        // 계정 삭제
        btnDeleteAccount.setOnClickListener(v -> showDeleteAccountDialog());
    }

    private void updateIndividualSwitchesState(boolean enabled) {
        switchSOSNotifications.setEnabled(enabled);
        switchFallNotifications.setEnabled(enabled);
        switchInactivityNotifications.setEnabled(enabled);
        switchSafeZoneNotifications.setEnabled(enabled);
        switchMedicationNotifications.setEnabled(enabled);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setPositiveButton(R.string.logout, (dialog, which) -> performLogout())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showDeleteAccountDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_account_title)
                .setMessage(R.string.delete_account_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> performDeleteAccount())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void performLogout() {
        // 토큰 삭제
        preferenceManager.remove("access_token");
        preferenceManager.remove("refresh_token");
        preferenceManager.remove("user_id");
        preferenceManager.remove("user_name");
        preferenceManager.remove("user_email");
        preferenceManager.remove("user_role");

        Toast.makeText(this, R.string.logout_success, Toast.LENGTH_SHORT).show();

        // 로그인 화면으로 이동
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void performDeleteAccount() {
        // TODO: 서버에 계정 삭제 요청
        Toast.makeText(this, R.string.feature_coming_soon, Toast.LENGTH_SHORT).show();
    }
}
