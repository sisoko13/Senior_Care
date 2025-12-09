package com.seniorcare.child.ui.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.seniorcare.child.databinding.ActivityActivityHistoryBinding;
import com.seniorcare.child.ui.adapter.ActivityAlertAdapter;
import com.seniorcare.common.model.Alert;

import java.util.ArrayList;
import java.util.List;

/**
 * 활동 이력 화면
 * - 알림, SOS, 낙상 등 활동 기록 표시
 */
public class ActivityHistoryActivity extends AppCompatActivity {

    private static final String TAG = "ActivityHistory";

    private ActivityActivityHistoryBinding binding;
    private FirebaseFirestore firestore;
    private ActivityAlertAdapter adapter;

    private String parentId;
    private String parentName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestore = FirebaseFirestore.getInstance();

        parentId = getIntent().getStringExtra("parent_id");
        parentName = getIntent().getStringExtra("parent_name");

        setupUI();
        loadActivityHistory();
    }

    private void setupUI() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        if (parentName != null) {
            binding.toolbar.setTitle(parentName + "님 활동 이력");
        }

        // RecyclerView 설정
        adapter = new ActivityAlertAdapter();
        binding.rvActivityHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvActivityHistory.setAdapter(adapter);
    }

    private void loadActivityHistory() {
        setLoading(true);

        if (parentId == null || parentId.isEmpty()) {
            setLoading(false);
            showNoData(true);
            return;
        }

        // Firestore에서 알림 조회 (모든 알림, 최대 50개)
        firestore.collection("alerts")
                .whereEqualTo("parentId", parentId)
                .limit(50)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    setLoading(false);

                    List<Alert> alerts = new ArrayList<>();

                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Alert alert = new Alert();
                        alert.setAlertId(doc.getId());
                        alert.setParentId(doc.getString("parentId"));
                        alert.setAlertType(doc.getString("type"));
                        alert.setMessage(doc.getString("message"));

                        Long timestamp = doc.getLong("timestamp");
                        alert.setCreatedAt(timestamp != null ? timestamp : 0L);

                        Double latitude = doc.getDouble("latitude");
                        alert.setLatitude(latitude != null ? latitude : 0.0);

                        Double longitude = doc.getDouble("longitude");
                        alert.setLongitude(longitude != null ? longitude : 0.0);

                        Boolean resolved = doc.getBoolean("resolved");
                        alert.setResolved(resolved != null ? resolved : false);

                        alerts.add(alert);
                    }

                    // 클라이언트에서 timestamp 기준으로 정렬 (최신순)
                    alerts.sort((a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));

                    adapter.setAlerts(alerts);
                    showNoData(alerts.isEmpty());
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showNoData(true);
                    Log.e(TAG, "Failed to load activity history", e);
                });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void showNoData(boolean show) {
        binding.tvNoData.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.rvActivityHistory.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}
