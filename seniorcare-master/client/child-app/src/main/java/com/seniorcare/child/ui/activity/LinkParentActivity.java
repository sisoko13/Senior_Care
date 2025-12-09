package com.seniorcare.child.ui.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.seniorcare.child.R;
import com.seniorcare.common.firebase.FirebaseDataManager;
import com.seniorcare.common.util.PreferenceManager;

/**
 * 부모(시니어) 연결 화면
 * - 부모님 전화번호를 입력하여 연결 요청
 */
public class LinkParentActivity extends AppCompatActivity {

    private EditText etParentPhone;
    private Button btnSendRequest;
    private ProgressBar progressBar;
    private TextView tvInstructions;

    private PreferenceManager preferenceManager;
    private FirebaseDataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_link_parent);

        preferenceManager = PreferenceManager.getInstance(this);
        dataManager = FirebaseDataManager.getInstance(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        etParentPhone = findViewById(R.id.et_link_code);
        btnSendRequest = findViewById(R.id.btn_link);
        progressBar = findViewById(R.id.progress_bar);
        tvInstructions = findViewById(R.id.tv_instructions);

        // 안내 문구 변경
        tvInstructions.setText("부모님의 전화번호를 입력하세요.\n부모님이 연결 요청을 수락하면 연결됩니다.");
    }

    private void setupListeners() {
        btnSendRequest.setOnClickListener(v -> sendConnectionRequest());
    }

    private void sendConnectionRequest() {
        String parentPhone = etParentPhone.getText().toString().trim();

        // 전화번호 검증
        if (TextUtils.isEmpty(parentPhone)) {
            etParentPhone.setError("부모님 전화번호를 입력하세요");
            etParentPhone.requestFocus();
            return;
        }

        if (!isValidPhoneNumber(parentPhone)) {
            etParentPhone.setError("올바른 전화번호 형식이 아닙니다 (예: 01012345678)");
            etParentPhone.requestFocus();
            return;
        }

        // 부모 연결 요청
        performConnectionRequest(parentPhone);
    }

    private boolean isValidPhoneNumber(String phone) {
        // 한국 전화번호 형식 검증
        return phone.matches("^01(?:0|1|[6-9])-?(?:\\d{3}|\\d{4})-?\\d{4}$");
    }

    private void performConnectionRequest(String parentPhone) {
        setLoading(true);

        String childId = preferenceManager.getUserId();
        dataManager.createConnectionRequest(childId, parentPhone, new FirebaseDataManager.SaveCallback() {
            @Override
            public void onSuccess() {
                setLoading(false);
                Toast.makeText(LinkParentActivity.this,
                        "연결 요청을 보냈습니다.\n부모님이 수락하면 연결됩니다.",
                        Toast.LENGTH_LONG).show();
                finish();
            }

            @Override
            public void onFailure(String error) {
                setLoading(false);
                Toast.makeText(LinkParentActivity.this,
                        "연결 요청 실패: " + error,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSendRequest.setEnabled(!loading);
        etParentPhone.setEnabled(!loading);
    }
}
