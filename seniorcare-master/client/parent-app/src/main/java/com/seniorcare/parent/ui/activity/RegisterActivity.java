package com.seniorcare.parent.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.seniorcare.common.firebase.FirebaseAuthManager;
import com.seniorcare.common.network.response.AuthResponse;
import com.seniorcare.common.util.Constants;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;
import com.seniorcare.parent.databinding.ActivityRegisterBinding;

/**
 * 회원가입 화면
 */
public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        preferenceManager = PreferenceManager.getInstance(this);

        setupUI();
    }

    private void setupUI() {
        // 뒤로가기
        binding.btnBack.setOnClickListener(v -> finish());

        // 회원가입 버튼
        binding.btnSubmit.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String name = binding.etName.getText().toString().trim();
        String phoneNumber = binding.etPhoneNumber.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String passwordConfirm = binding.etPasswordConfirm.getText().toString().trim();
        String emergencyContact = binding.etEmergencyContact.getText().toString().trim();

        // 입력 검증
        if (TextUtils.isEmpty(name)) {
            binding.etName.setError(getString(R.string.error_name_required));
            binding.etName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(phoneNumber)) {
            binding.etPhoneNumber.setError(getString(R.string.error_phone_required));
            binding.etPhoneNumber.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            binding.etPassword.setError(getString(R.string.error_password_required));
            binding.etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            binding.etPassword.setError(getString(R.string.error_password_short));
            binding.etPassword.requestFocus();
            return;
        }

        if (!password.equals(passwordConfirm)) {
            binding.etPasswordConfirm.setError(getString(R.string.error_password_mismatch));
            binding.etPasswordConfirm.requestFocus();
            return;
        }

        // 로딩 표시
        showLoading(true);

        // Firebase 회원가입
        FirebaseAuthManager authManager = FirebaseAuthManager.getInstance(this);
        authManager.register(phoneNumber, password, name, Constants.USER_TYPE_PARENT,
                new FirebaseAuthManager.RegisterCallback() {
            @Override
            public void onSuccess(AuthResponse authResponse) {
                showLoading(false);

                // 토큰 및 사용자 정보 저장
                preferenceManager.saveTokens(
                        authResponse.getAccessToken(),
                        authResponse.getRefreshToken()
                );
                preferenceManager.saveUserInfo(
                        authResponse.getUserId(),
                        authResponse.getUserType(),
                        authResponse.getUserName()
                );

                Toast.makeText(RegisterActivity.this,
                        R.string.register_success, Toast.LENGTH_SHORT).show();

                navigateToMain();
            }

            @Override
            public void onFailure(String error) {
                showLoading(false);
                Toast.makeText(RegisterActivity.this,
                        error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnSubmit.setEnabled(!show);
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
