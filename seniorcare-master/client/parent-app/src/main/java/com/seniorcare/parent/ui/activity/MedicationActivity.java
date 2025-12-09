package com.seniorcare.parent.ui.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.seniorcare.common.firebase.FirebaseDataManager;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;
import com.seniorcare.parent.databinding.ActivityMedicationBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 복약 관리 화면
 */
public class MedicationActivity extends AppCompatActivity {

    private static final String TAG = "MedicationActivity";

    private ActivityMedicationBinding binding;
    private PreferenceManager preferenceManager;
    private FirebaseDataManager dataManager;
    private FirebaseFirestore firestore;
    private MedicationAdapter adapter;
    private List<MedicationItem> medicationList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMedicationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        preferenceManager = PreferenceManager.getInstance(this);
        dataManager = FirebaseDataManager.getInstance(this);
        firestore = FirebaseFirestore.getInstance();

        setupUI();
        loadMedications();
    }

    private void setupUI() {
        // 뒤로가기
        binding.btnBack.setOnClickListener(v -> finish());

        // RecyclerView 설정
        adapter = new MedicationAdapter();
        binding.rvMedications.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMedications.setAdapter(adapter);

        // 추가 버튼 숨기기 (자녀가 등록하므로)
        binding.fabAdd.setVisibility(View.GONE);
    }

    private void loadMedications() {
        String parentId = preferenceManager.getUserId();

        dataManager.getParentMedications(parentId, new FirebaseDataManager.GetMedicationsCallback() {
            @Override
            public void onSuccess(List<Map<String, Object>> medications) {
                medicationList.clear();

                for (Map<String, Object> med : medications) {
                    String medicationId = (String) med.get("medicationId");
                    String name = (String) med.get("name");
                    String dosage = (String) med.get("dosage");
                    List<String> times = (List<String>) med.get("times");
                    List<String> days = (List<String>) med.get("days");

                    medicationList.add(new MedicationItem(medicationId, name, dosage, times, days));
                }

                updateEmptyState();
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(MedicationActivity.this,
                        "복약 정보 조회 실패: " + error,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateEmptyState() {
        if (medicationList.isEmpty()) {
            binding.tvEmpty.setVisibility(View.VISIBLE);
            binding.rvMedications.setVisibility(View.GONE);
        } else {
            binding.tvEmpty.setVisibility(View.GONE);
            binding.rvMedications.setVisibility(View.VISIBLE);
        }
        adapter.notifyDataSetChanged();
    }

    /**
     * 복약 목록 어댑터
     */
    private class MedicationAdapter extends RecyclerView.Adapter<MedicationAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_medication, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            MedicationItem medication = medicationList.get(position);
            holder.tvName.setText(medication.name);
            holder.tvDosage.setText(medication.dosage);

            if (medication.times != null && !medication.times.isEmpty()) {
                holder.tvTime.setText(String.join(", ", medication.times));
            }

            if (medication.days != null && !medication.days.isEmpty()) {
                holder.tvTime.append(" (" + String.join(", ", medication.days) + ")");
            }

            holder.btnTakeMedication.setOnClickListener(v -> {
                recordMedicationTaken(medication.medicationId, position);
            });
        }

        @Override
        public int getItemCount() {
            return medicationList.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvDosage, tvTime;
            android.widget.Button btnTakeMedication;

            ViewHolder(View view) {
                super(view);
                tvName = view.findViewById(R.id.tvMedicationName);
                tvDosage = view.findViewById(R.id.tvDosage);
                tvTime = view.findViewById(R.id.tvTime);
                btnTakeMedication = view.findViewById(R.id.btn_take_medication);
            }
        }
    }

    private void recordMedicationTaken(String medicationId, int position) {
        String parentId = preferenceManager.getUserId();
        MedicationItem medication = medicationList.get(position);

        // 타임아웃 알람 취소
        cancelTimeoutAlarm(medicationId);

        // 복약 기록 저장
        dataManager.recordMedicationTaken(medicationId, parentId, new FirebaseDataManager.SaveCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(MedicationActivity.this,
                        "복용 기록이 저장되었습니다",
                        Toast.LENGTH_SHORT).show();

                // 자식 앱에 알림 전송 (활동 이력용)
                sendMedicationTakenAlert(medication.name);
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(MedicationActivity.this,
                        "기록 저장 실패: " + error,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 타임아웃 알람 취소
     * - 복약을 완료했으므로 5분 타임아웃 알람을 취소
     */
    private void cancelTimeoutAlarm(String medicationId) {
         Intent timeoutIntent = new Intent(this, com.seniorcare.parent.receiver.MedicationAlarmReceiver.class);
        timeoutIntent.setAction("com.seniorcare.parent.MEDICATION_TIMEOUT");

        int requestCode = 5000 + (medicationId != null ? medicationId.hashCode() : 0);

        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getBroadcast(
                this,
                requestCode,
                timeoutIntent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
        );

        android.app.AlarmManager alarmManager = (android.app.AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
            Log.d(TAG, "Timeout alarm cancelled for medicationId: " + medicationId);
        }
    }

    /**
     * 복약 완료 알림 전송
     * - 자식 앱의 활동 이력에 표시됨
     * - 메인 화면 상태는 변경하지 않음
     */
    private void sendMedicationTakenAlert(String medicationName) {
        String parentId = preferenceManager.getUserId();
        if (parentId == null || parentId.isEmpty()) {
            return;
        }

        Map<String, Object> alertData = new HashMap<>();
        alertData.put("parentId", parentId);
        alertData.put("type", "MEDICATION_TAKEN");
        alertData.put("message", medicationName + " 복용 완료");
        alertData.put("timestamp", System.currentTimeMillis());
        alertData.put("resolved", true); // 복약 완료는 자동 해결 (활동 이력에만 표시)

        firestore.collection("alerts")
                .add(alertData)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Medication taken alert saved: " + documentReference.getId());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save medication taken alert", e);
                });
    }

    /**
     * 복약 정보 데이터 클래스
     */
    static class MedicationItem {
        String medicationId;
        String name;
        String dosage;
        List<String> times;
        List<String> days;

        MedicationItem(String medicationId, String name, String dosage, List<String> times, List<String> days) {
            this.medicationId = medicationId;
            this.name = name;
            this.dosage = dosage;
            this.times = times;
            this.days = days;
        }
    }
}
