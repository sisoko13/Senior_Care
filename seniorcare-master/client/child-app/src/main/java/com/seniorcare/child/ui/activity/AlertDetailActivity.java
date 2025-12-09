package com.seniorcare.child.ui.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.seniorcare.child.R;
import com.seniorcare.common.model.Alert;
import com.seniorcare.common.network.ApiClient;
import com.seniorcare.common.network.response.AlertResponse;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 알림 상세 화면
 * - SOS, 낙상, 무활동, 안전구역 이탈 등의 알림 상세 정보 표시
 */
public class AlertDetailActivity extends AppCompatActivity {

    private static final String TAG = "AlertDetailActivity";

    private ImageView ivAlertIcon;
    private TextView tvAlertType;
    private TextView tvAlertTime;
    private TextView tvParentName;
    private TextView tvAlertMessage;
    private TextView tvLocationInfo;
    private Button btnViewLocation;
    private Button btnCallParent;
    private Button btnMarkResolved;
    private ProgressBar progressBar;

    private long alertId;
    private Alert alert;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alert_detail);

        alertId = getIntent().getLongExtra("alert_id", 0);

        initViews();
        loadAlertDetails();
    }

    private void initViews() {
        ivAlertIcon = findViewById(R.id.iv_alert_icon);
        tvAlertType = findViewById(R.id.tv_alert_type);
        tvAlertTime = findViewById(R.id.tv_alert_time);
        tvParentName = findViewById(R.id.tv_parent_name);
        tvAlertMessage = findViewById(R.id.tv_alert_message);
        tvLocationInfo = findViewById(R.id.tv_location_info);
        btnViewLocation = findViewById(R.id.btn_view_location);
        btnCallParent = findViewById(R.id.btn_call_parent);
        btnMarkResolved = findViewById(R.id.btn_mark_resolved);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void loadAlertDetails() {
        setLoading(true);

        ApiClient.getInstance().getService().getAlertDetail(alertId)
                .enqueue(new Callback<AlertResponse>() {
                    @Override
                    public void onResponse(Call<AlertResponse> call, Response<AlertResponse> response) {
                        setLoading(false);

                        if (response.isSuccessful() && response.body() != null) {
                            alert = response.body().getAlert();
                            displayAlertDetails();
                            setupListeners();
                        } else {
                            Toast.makeText(AlertDetailActivity.this,
                                    getString(R.string.error_load_alert), Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }

                    @Override
                    public void onFailure(Call<AlertResponse> call, Throwable t) {
                        setLoading(false);
                        Log.e(TAG, "Failed to load alert details", t);
                        Toast.makeText(AlertDetailActivity.this,
                                getString(R.string.network_error), Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
    }

    private void displayAlertDetails() {
        // 알림 타입별 아이콘 및 색상 설정
        setupAlertTypeUI();

        // 알림 시간
        tvAlertTime.setText(formatTimestamp(alert.getTimestamp()));

        // 부모 이름
        tvParentName.setText(getString(R.string.alert_from, alert.getParentName()));

        // 알림 메시지
        tvAlertMessage.setText(getAlertMessage());

        // 위치 정보
        if (alert.getLatitude() != 0 && alert.getLongitude() != 0) {
            tvLocationInfo.setVisibility(View.VISIBLE);
            tvLocationInfo.setText(getString(R.string.location_info,
                    alert.getLatitude(), alert.getLongitude()));
            btnViewLocation.setVisibility(View.VISIBLE);
        } else {
            tvLocationInfo.setVisibility(View.GONE);
            btnViewLocation.setVisibility(View.GONE);
        }

        // 해결 여부에 따른 버튼 상태
        // 부모 앱에서만 알림을 해결할 수 있도록 버튼 비활성화
        btnMarkResolved.setVisibility(View.GONE);
    }

    private void setupAlertTypeUI() {
        int iconRes;
        int colorRes;
        String typeText;

        switch (alert.getType()) {
            case "SOS":
                iconRes = R.drawable.ic_sos;
                colorRes = R.color.alert_critical;
                typeText = getString(R.string.alert_type_sos);
                break;
            case "FALL":
                iconRes = R.drawable.ic_fall;
                colorRes = R.color.alert_critical;
                typeText = getString(R.string.alert_type_fall);
                break;
            case "INACTIVITY":
                iconRes = R.drawable.ic_inactivity;
                colorRes = R.color.alert_warning;
                typeText = getString(R.string.alert_type_inactivity);
                break;
            case "SAFE_ZONE":
                iconRes = R.drawable.ic_safe_zone;
                colorRes = R.color.alert_warning;
                typeText = getString(R.string.alert_type_safe_zone);
                break;
            case "MEDICATION":
                iconRes = R.drawable.ic_medication;
                colorRes = R.color.alert_info;
                typeText = getString(R.string.alert_type_medication);
                break;
            case "SMISHING":
                iconRes = R.drawable.ic_shield;
                colorRes = R.color.alert_warning;
                typeText = getString(R.string.alert_type_smishing);
                break;
            default:
                iconRes = R.drawable.ic_notification;
                colorRes = R.color.alert_info;
                typeText = alert.getType();
        }

        ivAlertIcon.setImageResource(iconRes);
        ivAlertIcon.setColorFilter(ContextCompat.getColor(this, colorRes));
        tvAlertType.setText(typeText);
        tvAlertType.setTextColor(ContextCompat.getColor(this, colorRes));
    }

    private String getAlertMessage() {
        switch (alert.getType()) {
            case "SOS":
                return getString(R.string.alert_message_sos);
            case "FALL":
                return getString(R.string.alert_message_fall);
            case "INACTIVITY":
                return getString(R.string.alert_message_inactivity);
            case "SAFE_ZONE":
                return getString(R.string.alert_message_safe_zone);
            case "MEDICATION":
                return getString(R.string.alert_message_medication);
            case "SMISHING":
                return getString(R.string.alert_message_smishing, alert.getMessage());
            default:
                return alert.getMessage();
        }
    }

    private void setupListeners() {
        // 위치 보기
        btnViewLocation.setOnClickListener(v -> {
            Intent intent = new Intent(this, LocationMapActivity.class);
            intent.putExtra("parent_id", alert.getParentId());
            startActivity(intent);
        });

        // 전화 걸기
        btnCallParent.setOnClickListener(v -> {
            if (alert.getParentPhone() != null && !alert.getParentPhone().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + alert.getParentPhone()));
                startActivity(intent);
            } else {
                Toast.makeText(this, R.string.error_no_phone, Toast.LENGTH_SHORT).show();
            }
        });

        // 해결 표시 - 부모 앱에서만 가능하므로 비활성화
        // btnMarkResolved.setOnClickListener(v -> markAsResolved());
    }

    private void markAsResolved() {
        setLoading(true);

        ApiClient.getInstance().getService().resolveAlert(alertId)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        setLoading(false);

                        if (response.isSuccessful()) {
                            Toast.makeText(AlertDetailActivity.this,
                                    R.string.alert_resolved_success, Toast.LENGTH_SHORT).show();
                            btnMarkResolved.setEnabled(false);
                            btnMarkResolved.setText(R.string.alert_resolved);
                        } else {
                            Toast.makeText(AlertDetailActivity.this,
                                    R.string.error_resolve_alert, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        setLoading(false);
                        Toast.makeText(AlertDetailActivity.this,
                                R.string.network_error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private String formatTimestamp(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy년 MM월 dd일 HH:mm", Locale.KOREA);
        return sdf.format(new Date(timestamp));
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnViewLocation.setEnabled(!loading);
        btnCallParent.setEnabled(!loading);
        btnMarkResolved.setEnabled(!loading && !alert.isResolved());
    }
}
