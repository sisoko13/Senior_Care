package com.seniorcare.child.ui.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.seniorcare.child.R;
import com.seniorcare.child.databinding.ActivityMainBinding;
import com.seniorcare.common.firebase.FirebaseDataManager;
import com.seniorcare.common.util.PreferenceManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 보호자 앱 메인 화면
 * - 연결된 부모님(피보호자) 목록 표시
 * - 각 부모님의 현재 상태 표시
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int REQUEST_NOTIFICATION_PERMISSION = 1001;

    private ActivityMainBinding binding;
    private PreferenceManager preferenceManager;
    private FirebaseDataManager dataManager;
    private ParentListAdapter adapter;
    private List<ParentInfo> parentList = new ArrayList<>();
    private Geocoder geocoder;
    private boolean isFirstAlertSnapshot = true; // 첫 번째 알림 스냅샷 플래그

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        preferenceManager = PreferenceManager.getInstance(this);
        dataManager = FirebaseDataManager.getInstance(this);
        geocoder = new Geocoder(this, Locale.KOREA);

        // 로그인 체크
        if (!preferenceManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        ensureFirebaseAuthentication();
    }

    private void setupUI() {
        // 알림 권한 요청 (Android 13+)
        requestNotificationPermission();

        // 사용자 이름 표시
        String userName = preferenceManager.getUserName();
        if (userName != null) {
            binding.tvUserName.setText(userName + "님");
        }

        // RecyclerView 설정
        adapter = new ParentListAdapter();
        binding.rvParents.setLayoutManager(new LinearLayoutManager(this));
        binding.rvParents.setAdapter(adapter);

        // SwipeRefresh 설정
        binding.swipeRefresh.setOnRefreshListener(this::loadConnectedParents);

        // 부모 추가 버튼
        binding.fabAddParent.setOnClickListener(v -> {
            startActivity(new Intent(this, LinkParentActivity.class));
        });

        // 설정 버튼
        binding.btnSettings.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
        });

        // 알림 모니터 서비스 시작
        startAlertMonitorService();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_NOTIFICATION_PERMISSION);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "알림 권한이 허용되었습니다", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "알림 권한이 필요합니다", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void startAlertMonitorService() {
        Intent serviceIntent = new Intent(this, com.seniorcare.child.service.AlertMonitorService.class);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
    }

    private void loadConnectedParents() {
        binding.swipeRefresh.setRefreshing(true);

        // 플래그 리셋 (새로 로드할 때마다 첫 스냅샷 무시)
        isFirstAlertSnapshot = true;

        String childId = preferenceManager.getUserId();
        dataManager.getConnectedUser(childId, "CHILD", new FirebaseDataManager.GetConnectionCallback() {
            @Override
            public void onSuccess(String parentId) {
                // 부모님 정보 가져오기
                dataManager.getUserData(parentId, new FirebaseDataManager.GetUserCallback() {
                    @Override
                    public void onSuccess(String name, String userType) {
                        ParentInfo parentInfo = new ParentInfo(parentId, name, "normal");
                        parentList.clear();
                        parentList.add(parentInfo);

                        // 위치 정보 로드
                        loadParentLocation(parentInfo);

                        // 알림 상태 실시간 감시
                        monitorParentAlertStatus(parentInfo);

                        binding.swipeRefresh.setRefreshing(false);
                        updateEmptyState();
                    }

                    @Override
                    public void onFailure(String error) {
                        binding.swipeRefresh.setRefreshing(false);
                        parentList.clear();
                        updateEmptyState();
                    }
                });
            }

            @Override
            public void onFailure(String error) {
                binding.swipeRefresh.setRefreshing(false);
                parentList.clear();
                updateEmptyState();
            }
        });
    }

    /**
     * 부모님의 알림 상태 실시간 감시
     */
    private void monitorParentAlertStatus(ParentInfo parentInfo) {
        FirebaseFirestore.getInstance().collection("alerts")
                .whereEqualTo("parentId", parentInfo.userId)
                .whereEqualTo("resolved", false)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.e(TAG, "알림 상태 감시 오류", error);
                        return;
                    }

                    // 첫 번째 스냅샷 플래그 해제
                    if (isFirstAlertSnapshot) {
                        isFirstAlertSnapshot = false;
                        Log.d(TAG, "First alert snapshot - processing existing alerts");
                    }

                    Log.d(TAG, "Alert status updated - unresolved alerts count: " +
                          (snapshots != null ? snapshots.size() : 0));

                    if (snapshots != null && !snapshots.isEmpty()) {
                        // 미해결 알림 있음 - 가장 최근 알림 찾기
                        com.google.firebase.firestore.DocumentSnapshot latestAlert = null;
                        long latestTimestamp = 0;

                        for (com.google.firebase.firestore.DocumentSnapshot doc : snapshots.getDocuments()) {
                            Long timestamp = doc.getLong("timestamp");
                            if (timestamp != null && timestamp > latestTimestamp) {
                                latestTimestamp = timestamp;
                                latestAlert = doc;
                            }
                        }

                        if (latestAlert != null) {
                            String alertType = latestAlert.getString("type");
                            Log.d(TAG, "Latest unresolved alert type: " + alertType);
                            parentInfo.alertType = alertType; // 알림 타입 저장
                            if ("SOS".equals(alertType) || "FALL".equals(alertType)) {
                                parentInfo.status = "danger";
                            } else if ("MEDICATION".equals(alertType)) {
                                parentInfo.status = "warning";
                            } else {
                                parentInfo.status = "warning";
                            }
                        }
                    } else {
                        // 미해결 알림 없음 - 정상 상태로 복귀
                        Log.d(TAG, "No unresolved alerts - status changed to normal");
                        parentInfo.status = "normal";
                        parentInfo.alertType = null; // 알림 타입 초기화
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    /**
     * 부모님의 최신 위치 정보 로드
     */
    private void loadParentLocation(ParentInfo parentInfo) {
        FirebaseFirestore.getInstance().collection("locations")
                .whereEqualTo("userId", parentInfo.userId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        com.google.firebase.firestore.DocumentSnapshot doc = querySnapshot.getDocuments().get(0);
                        Double latitude = doc.getDouble("latitude");
                        Double longitude = doc.getDouble("longitude");

                        if (latitude != null && longitude != null) {
                            // Geocoder로 주소 변환
                            getAddressFromLocation(latitude, longitude, parentInfo);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "위치 정보 로드 실패", e);
                });
    }

    /**
     * 좌표를 주소로 변환
     */
    private void getAddressFromLocation(double latitude, double longitude, ParentInfo parentInfo) {
        new Thread(() -> {
            try {
                List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address address = addresses.get(0);
                    String addressText = address.getAdminArea() + " " + address.getLocality();

                    // UI 스레드에서 업데이트
                    runOnUiThread(() -> {
                        parentInfo.lastLocation = addressText;
                        adapter.notifyDataSetChanged();
                    });
                } else {
                    // 주소를 찾을 수 없는 경우 좌표 표시
                    runOnUiThread(() -> {
                        parentInfo.lastLocation = String.format("%.4f, %.4f", latitude, longitude);
                        adapter.notifyDataSetChanged();
                    });
                }
            } catch (IOException e) {
                Log.e(TAG, "주소 변환 실패", e);
                // 실패 시 좌표 표시
                runOnUiThread(() -> {
                    parentInfo.lastLocation = String.format("%.4f, %.4f", latitude, longitude);
                    adapter.notifyDataSetChanged();
                });
            }
        }).start();
    }

    private void updateEmptyState() {
        if (parentList.isEmpty()) {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.rvParents.setVisibility(View.GONE);
        } else {
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.rvParents.setVisibility(View.VISIBLE);
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadConnectedParents();
    }

    /**
     * Firebase 인증 확인 및 익명 로그인 처리
     */
    private void ensureFirebaseAuthentication() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            // Firebase Auth에 로그인되지 않은 경우 익명 로그인
            setLoading(true);
            auth.signInAnonymously()
                .addOnSuccessListener(result -> {
                    setLoading(false);
                    setupUI();
                    loadConnectedParents();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "인증 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
        } else {
            // 이미 로그인된 경우
            setupUI();
            loadConnectedParents();
        }
    }

    /**
     * 로딩 상태 표시
     */
    private void setLoading(boolean loading) {
        if (binding.swipeRefresh != null) {
            binding.swipeRefresh.setRefreshing(loading);
        }
    }

    /**
     * 부모 정보 데이터 클래스
     */
    static class ParentInfo {
        String userId;
        String name;
        String status; // normal, warning, danger
        String alertType; // SOS, FALL, INACTIVITY, etc.
        String lastLocation;
        long lastActiveTime;

        ParentInfo(String userId, String name, String status) {
            this.userId = userId;
            this.name = name;
            this.status = status;
        }
    }

    /**
     * 부모 목록 어댑터
     */
    private class ParentListAdapter extends RecyclerView.Adapter<ParentListAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_parent, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ParentInfo parent = parentList.get(position);
            holder.tvName.setText(parent.name);
            holder.tvStatus.setText(getStatusText(parent.status, parent.alertType));
            holder.tvLocation.setText(parent.lastLocation != null ? parent.lastLocation : "위치 정보 없음");

            // 상태에 따른 색상 변경
            int statusColor;
            switch (parent.status) {
                case "danger":
                    statusColor = getResources().getColor(R.color.status_danger, null);
                    break;
                case "warning":
                    statusColor = getResources().getColor(R.color.status_warning, null);
                    break;
                default:
                    statusColor = getResources().getColor(R.color.status_normal, null);
                    break;
            }
            holder.statusIndicator.setBackgroundColor(statusColor);

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ParentDetailActivity.class);
                intent.putExtra("parent_id", parent.userId);
                intent.putExtra("parent_name", parent.name);
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return parentList.size();
        }

        private String getStatusText(String status, String alertType) {
            if ("danger".equals(status) && alertType != null) {
                switch (alertType) {
                    case "SOS":
                        return "🚨 긴급 SOS";
                    case "FALL":
                        return "⚠️ 낙상 감지";
                    default:
                        return "긴급";
                }
            }

            if ("warning".equals(status) && alertType != null) {
                switch (alertType) {
                    case "MEDICATION":
                        return "💊 복약 미완료";
                    case "SAFE_ZONE":
                        return "📍 안전구역 이탈";
                    case "INACTIVITY":
                        return "⏰ 무활동 감지";
                    default:
                        return "주의";
                }
            }

            switch (status) {
                case "danger":
                    return "긴급";
                case "warning":
                    return "주의";
                default:
                    return "정상";
            }
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvStatus, tvLocation;
            View statusIndicator;

            ViewHolder(View view) {
                super(view);
                tvName = view.findViewById(R.id.tvParentName);
                tvStatus = view.findViewById(R.id.tvStatus);
                tvLocation = view.findViewById(R.id.tvLocation);
                statusIndicator = view.findViewById(R.id.statusIndicator);
            }
        }
    }
}
