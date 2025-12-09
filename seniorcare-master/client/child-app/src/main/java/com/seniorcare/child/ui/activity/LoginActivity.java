package com.seniorcare.child.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.seniorcare.child.R;
import com.seniorcare.child.databinding.ActivityLoginBinding;
import com.seniorcare.common.firebase.FirebaseAuthManager;
import com.seniorcare.common.network.response.AuthResponse;
import com.seniorcare.common.util.PreferenceManager;

/**
 * 보호자 앱 로그인 화면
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

        if (preferenceManager.isLoggedIn()) {
            navigateToMain();
            return;
        }

        setupUI();
    }

    private void setupUI() {
        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        String phoneNumber = binding.etPhoneNumber.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(phoneNumber)) {
            binding.etPhoneNumber.setError(getString(R.string.error_phone_required));
            return;
        }

        if (TextUtils.isEmpty(password)) {
            binding.etPassword.setError(getString(R.string.error_password_required));
            return;
        }

        showLoading(true);

        FirebaseAuthManager authManager = FirebaseAuthManager.getInstance(this);
        authManager.login(phoneNumber, password, new FirebaseAuthManager.LoginCallback() {
            @Override
            public void onSuccess(AuthResponse authResponse) {
                showLoading(false);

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
