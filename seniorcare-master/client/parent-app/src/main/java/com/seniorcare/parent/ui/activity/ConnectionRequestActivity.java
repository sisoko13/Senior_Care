package com.seniorcare.parent.ui.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.seniorcare.common.firebase.FirebaseDataManager;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 연결 요청 관리 화면 (부모님이 자녀의 연결 요청 수락)
 */
public class ConnectionRequestActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvConnectionRequests;
    private View layoutEmpty;
    private ProgressBar progressBar;

    private PreferenceManager preferenceManager;
    private FirebaseDataManager dataManager;
    private ConnectionRequestAdapter adapter;
    private List<ConnectionRequest> requestList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connection_request);

        preferenceManager = PreferenceManager.getInstance(this);
        dataManager = FirebaseDataManager.getInstance(this);

        initViews();
        setupRecyclerView();
        loadConnectionRequests();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        swipeRefresh = findViewById(R.id.swipe_refresh);
        rvConnectionRequests = findViewById(R.id.rv_connection_requests);
        layoutEmpty = findViewById(R.id.layout_empty);
        progressBar = findViewById(R.id.progress_bar);

        toolbar.setNavigationOnClickListener(v -> finish());
        swipeRefresh.setOnRefreshListener(this::loadConnectionRequests);
    }

    private void setupRecyclerView() {
        adapter = new ConnectionRequestAdapter();
        rvConnectionRequests.setLayoutManager(new LinearLayoutManager(this));
        rvConnectionRequests.setAdapter(adapter);
    }

    private void loadConnectionRequests() {
        swipeRefresh.setRefreshing(true);
        String parentId = preferenceManager.getUserId();

        dataManager.getPendingConnections(parentId, new FirebaseDataManager.GetPendingConnectionsCallback() {
            @Override
            public void onSuccess(List<Map<String, Object>> connections) {
                swipeRefresh.setRefreshing(false);
                requestList.clear();

                for (Map<String, Object> conn : connections) {
                    String connectionId = (String) conn.get("connectionId");
                    String childId = (String) conn.get("childId");
                    long createdAt = conn.get("createdAt") != null ? (long) conn.get("createdAt") : 0L;

                    // 자녀 정보 가져오기
                    loadChildInfo(connectionId, childId, createdAt);
                }

                updateEmptyState();
            }

            @Override
            public void onFailure(String error) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(ConnectionRequestActivity.this,
                        "연결 요청 조회 실패: " + error,
                        Toast.LENGTH_SHORT).show();
                updateEmptyState();
            }
        });
    }

    private void loadChildInfo(String connectionId, String childId, long createdAt) {
        dataManager.getUserData(childId, new FirebaseDataManager.GetUserCallback() {
            @Override
            public void onSuccess(String name, String userType) {
                requestList.add(new ConnectionRequest(connectionId, childId, name, createdAt));
                adapter.notifyDataSetChanged();
                updateEmptyState();
            }

            @Override
            public void onFailure(String error) {
                // 자녀 정보를 가져오지 못해도 요청은 표시
                requestList.add(new ConnectionRequest(connectionId, childId, "알 수 없음", createdAt));
                adapter.notifyDataSetChanged();
                updateEmptyState();
            }
        });
    }

    private void acceptConnection(String connectionId, int position) {
        progressBar.setVisibility(View.VISIBLE);

        dataManager.acceptConnectionRequest(connectionId, new FirebaseDataManager.SaveCallback() {
            @Override
            public void onSuccess() {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ConnectionRequestActivity.this,
                        "연결 요청을 수락했습니다",
                        Toast.LENGTH_SHORT).show();

                // 목록에서 제거
                if (position >= 0 && position < requestList.size()) {
                    requestList.remove(position);
                    adapter.notifyItemRemoved(position);
                    updateEmptyState();
                }
            }

            @Override
            public void onFailure(String error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ConnectionRequestActivity.this,
                        "수락 실패: " + error,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void rejectConnection(int position) {
        // 간단하게 목록에서만 제거 (실제로는 Firestore에서 삭제하거나 상태 변경 필요)
        if (position >= 0 && position < requestList.size()) {
            requestList.remove(position);
            adapter.notifyItemRemoved(position);
            updateEmptyState();
            Toast.makeText(this, "연결 요청을 거절했습니다", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateEmptyState() {
        if (requestList.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvConnectionRequests.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvConnectionRequests.setVisibility(View.VISIBLE);
        }
    }

    /**
     * 연결 요청 데이터 클래스
     */
    static class ConnectionRequest {
        String connectionId;
        String childId;
        String childName;
        long createdAt;

        ConnectionRequest(String connectionId, String childId, String childName, long createdAt) {
            this.connectionId = connectionId;
            this.childId = childId;
            this.childName = childName;
            this.createdAt = createdAt;
        }
    }

    /**
     * 연결 요청 어댑터
     */
    private class ConnectionRequestAdapter extends RecyclerView.Adapter<ConnectionRequestAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_connection_request, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ConnectionRequest request = requestList.get(position);

            holder.tvChildName.setText(request.childName);
            holder.tvRequestTime.setText(getTimeAgo(request.createdAt));

            holder.btnAccept.setOnClickListener(v -> {
                acceptConnection(request.connectionId, position);
            });

            holder.btnReject.setOnClickListener(v -> {
                rejectConnection(position);
            });
        }

        @Override
        public int getItemCount() {
            return requestList.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvChildName, tvRequestTime;
            Button btnAccept, btnReject;

            ViewHolder(View view) {
                super(view);
                tvChildName = view.findViewById(R.id.tv_child_name);
                tvRequestTime = view.findViewById(R.id.tv_request_time);
                btnAccept = view.findViewById(R.id.btn_accept);
                btnReject = view.findViewById(R.id.btn_reject);
            }
        }
    }

    /**
     * 시간 경과 표시 (예: "5분 전")
     */
    private String getTimeAgo(long timestamp) {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;

        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return days + "일 전";
        } else if (hours > 0) {
            return hours + "시간 전";
        } else if (minutes > 0) {
            return minutes + "분 전";
        } else {
            return "방금 전";
        }
    }
}
