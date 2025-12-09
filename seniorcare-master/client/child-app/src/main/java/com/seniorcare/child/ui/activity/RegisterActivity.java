package com.seniorcare.child.ui.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.seniorcare.child.R;
import com.seniorcare.common.firebase.FirebaseAuthManager;
import com.seniorcare.common.network.response.AuthResponse;
import com.seniorcare.common.util.PreferenceManager;

/**
 * 보호자 회원가입 화면
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etPasswordConfirm;
    private EditText etPhone;
    private Button btnRegister;
    private ProgressBar progressBar;

    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        preferenceManager = PreferenceManager.getInstance(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etPasswordConfirm = findViewById(R.id.et_password_confirm);
        etPhone = findViewById(R.id.et_phone);
        btnRegister = findViewById(R.id.btn_register);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        // 입력값 검증
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String passwordConfirm = etPasswordConfirm.getText().toString();
        String phone = etPhone.getText().toString().trim();

        // 이름 검증
        if (TextUtils.isEmpty(name)) {
            etName.setError(getString(R.string.error_name_required));
            etName.requestFocus();
            return;
        }

        // 이메일 검증
        if (TextUtils.isEmpty(email)) {
            etEmail.setError(getString(R.string.error_email_required));
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_invalid_email));
            etEmail.requestFocus();
            return;
        }

        // 비밀번호 검증
        if (TextUtils.isEmpty(password)) {
            etPassword.setError(getString(R.string.error_password_required));
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError(getString(R.string.error_password_too_short));
            etPassword.requestFocus();
            return;
        }

        // 비밀번호 확인 검증
        if (!password.equals(passwordConfirm)) {
            etPasswordConfirm.setError(getString(R.string.error_password_mismatch));
            etPasswordConfirm.requestFocus();
            return;
        }

        // 전화번호 검증
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError(getString(R.string.error_phone_required));
            etPhone.requestFocus();
            return;
        }

        if (!isValidPhoneNumber(phone)) {
            etPhone.setError(getString(R.string.error_invalid_phone));
            etPhone.requestFocus();
            return;
        }

        // 회원가입 요청
        performRegister(name, email, password, phone);
    }

    private boolean isValidPhoneNumber(String phone) {
        // 한국 전화번호 형식 검증 (010-xxxx-xxxx 또는 01012345678)
        return phone.matches("^01(?:0|1|[6-9])-?(?:\\d{3}|\\d{4})-?\\d{4}$");
    }

    private void performRegister(String name, String email, String password, String phone) {
        setLoading(true);

        FirebaseAuthManager authManager = FirebaseAuthManager.getInstance(this);
        authManager.register(phone, password, name, "CHILD", new FirebaseAuthManager.RegisterCallback() {
            @Override
            public void onSuccess(AuthResponse authResponse) {
                setLoading(false);

                // 토큰 및 사용자 정보 저장
                preferenceManager.setString("access_token", authResponse.getAccessToken());
                preferenceManager.setString("refresh_token", authResponse.getRefreshToken());
                preferenceManager.setLong("user_id", authResponse.getUser().getId());
                preferenceManager.setString("user_name", authResponse.getUser().getName());
                preferenceManager.setString("user_email", authResponse.getUser().getEmail());
                preferenceManager.setString("user_role", authResponse.getUser().getRole());

                Toast.makeText(RegisterActivity.this,
                        getString(R.string.register_success), Toast.LENGTH_SHORT).show();

                // 회원가입 성공 시 메인 화면으로 이동
                finish();
            }

            @Override
            public void onFailure(String error) {
                setLoading(false);
                Toast.makeText(RegisterActivity.this,
                        error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
        etName.setEnabled(!loading);
        etEmail.setEnabled(!loading);
        etPassword.setEnabled(!loading);
        etPasswordConfirm.setEnabled(!loading);
        etPhone.setEnabled(!loading);
    }
}
