package com.seniorcare.parent.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.seniorcare.common.firebase.FirebaseAuthManager;
import com.seniorcare.common.network.response.AuthResponse;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;
import com.seniorcare.parent.databinding.ActivityLoginBinding;

/**
 * 로그인 화면
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        preferenceManager = PreferenceManager.getInstance(this);

        // 이미 로그인 되어있으면 메인으로 이동
        if (preferenceManager.isLoggedIn()) {
            navigateToMain();
            return;
        }

        setupUI();
    }

    private void setupUI() {
        // 로그인 버튼
        binding.btnLogin.setOnClickListener(v -> attemptLogin());

        // 회원가입 버튼
        binding.btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        String phoneNumber = binding.etPhoneNumber.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        // 입력 검증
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

        // 로딩 표시
        showLoading(true);

        // Firebase 로그인
        FirebaseAuthManager authManager = FirebaseAuthManager.getInstance(this);
        authManager.login(phoneNumber, password, new FirebaseAuthManager.LoginCallback() {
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

                navigateToMain();
            }

            @Override
            public void onFailure(String error) {
                showLoading(false);
                Toast.makeText(LoginActivity.this,
                        error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!show);
        binding.btnRegister.setEnabled(!show);
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
