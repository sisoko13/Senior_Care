package com.seniorcare.child.ui.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.seniorcare.child.R;
import com.seniorcare.child.databinding.ActivityMedicationHistoryBinding;
import com.seniorcare.child.ui.adapter.MedicationRecordAdapter;
import com.seniorcare.common.model.MedicationRecord;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * 복약 현황 화면
 * - 복약 통계 및 기록 표시
 */
public class MedicationHistoryActivity extends AppCompatActivity {

    private static final String TAG = "MedicationHistory";

    private ActivityMedicationHistoryBinding binding;
    private FirebaseFirestore firestore;
    private MedicationRecordAdapter adapter;

    private String parentId;
    private String parentName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMedicationHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestore = FirebaseFirestore.getInstance();

        parentId = getIntent().getStringExtra("parent_id");
        parentName = getIntent().getStringExtra("parent_name");

        setupUI();
        loadMedicationHistory();
    }

    private void setupUI() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        if (parentName != null) {
            binding.toolbar.setTitle(parentName + "님 복약 현황");
        }

        // RecyclerView 설정
        adapter = new MedicationRecordAdapter();
        binding.rvMedicationHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMedicationHistory.setAdapter(adapter);
    }

    private void loadMedicationHistory() {
        setLoading(true);

        if (parentId == null || parentId.isEmpty()) {
            Log.w(TAG, "parentId is null or empty");
            setLoading(false);
            showNoData(true);
            return;
        }

        Log.d(TAG, "Loading medication history for parentId: " + parentId);

        // 먼저 등록된 약 목록을 가져와서 총 복용 횟수 계산
        firestore.collection("medications")
                .whereEqualTo("userId", parentId)
                .whereEqualTo("isActive", true)
                .get()
                .addOnSuccessListener(medicationsSnapshot -> {
                    // 오늘 요일 확인
                    Calendar today = Calendar.getInstance();
                    String todayDayOfWeek = getDayOfWeekString(today.get(Calendar.DAY_OF_WEEK));

                    int totalDosesPerWeek = 0;
                    int totalDosesToday = 0;

                    for (DocumentSnapshot doc : medicationsSnapshot.getDocuments()) {
                        List<String> times = (List<String>) doc.get("times");
                        List<String> days = (List<String>) doc.get("days");

                        if (times != null && days != null) {
                            int dosesPerDay = times.size();
                            int daysPerWeek = days.size();

                            // 주간 총 복용 횟수
                            totalDosesPerWeek += dosesPerDay * daysPerWeek;

                            // 오늘 복용해야 하는지 확인
                            if (days.contains(todayDayOfWeek)) {
                                totalDosesToday += dosesPerDay;
                            }
                        }
                    }

                    Log.d(TAG, "Total doses per week: " + totalDosesPerWeek + ", Today: " + totalDosesToday);

                    // 복약 기록 조회
                    loadRecordsAndCalculate(totalDosesPerWeek, totalDosesToday);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load medications", e);
                    // 약 목록이 없어도 기록은 조회
                    loadRecordsAndCalculate(0, 0);
                });
    }

    /**
     * Calendar 요일을 Medication의 days 형식으로 변환
     */
    private String getDayOfWeekString(int dayOfWeek) {
        switch (dayOfWeek) {
            case Calendar.SUNDAY: return "SUN";
            case Calendar.MONDAY: return "MON";
            case Calendar.TUESDAY: return "TUE";
            case Calendar.WEDNESDAY: return "WED";
            case Calendar.THURSDAY: return "THU";
            case Calendar.FRIDAY: return "FRI";
            case Calendar.SATURDAY: return "SAT";
            default: return "";
        }
    }

    private void loadRecordsAndCalculate(int totalDosesPerWeek, int totalDosesToday) {
        // 이번 주 시작 시간 계산 (월요일 00:00)
        Calendar weekCal = Calendar.getInstance();
        weekCal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        weekCal.set(Calendar.HOUR_OF_DAY, 0);
        weekCal.set(Calendar.MINUTE, 0);
        weekCal.set(Calendar.SECOND, 0);
        weekCal.set(Calendar.MILLISECOND, 0);
        long weekStart = weekCal.getTimeInMillis();

        // 오늘 시작 시간 계산 (00:00)
        Calendar todayCal = Calendar.getInstance();
        todayCal.set(Calendar.HOUR_OF_DAY, 0);
        todayCal.set(Calendar.MINUTE, 0);
        todayCal.set(Calendar.SECOND, 0);
        todayCal.set(Calendar.MILLISECOND, 0);
        long todayStart = todayCal.getTimeInMillis();

        // Firestore에서 복약 기록 조회
        firestore.collection("medication_records")
                .whereEqualTo("userId", parentId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    setLoading(false);

                    Log.d(TAG, "Query successful. Total documents: " + querySnapshot.size());

                    List<MedicationRecord> records = new ArrayList<>();
                    int weekTakenCount = 0;
                    int todayTakenCount = 0;

                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        MedicationRecord record = doc.toObject(MedicationRecord.class);
                        if (record != null) {
                            record.setRecordId(doc.getId());

                            // 이번 주 기록만 필터링
                            if (record.getTimestamp() >= weekStart && record.isTaken()) {
                                records.add(record);
                                weekTakenCount++;

                                // 오늘 기록인지 확인
                                if (record.getTimestamp() >= todayStart) {
                                    todayTakenCount++;
                                }
                            }
                        }
                    }

                    Log.d(TAG, "Week taken: " + weekTakenCount + ", Today taken: " + todayTakenCount);

                    // UI 업데이트
                    updateStatistics(weekTakenCount, todayTakenCount, totalDosesPerWeek, totalDosesToday);
                    adapter.setRecords(records);

                    showNoData(records.isEmpty());
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showNoData(true);
                    Log.e(TAG, "Failed to load medication history", e);
                });
    }

    private void updateStatistics(int weekTakenCount, int todayTakenCount, int totalDosesPerWeek, int totalDosesToday) {
        // 주간 복약률 계산
        int weekAdherenceRate = totalDosesPerWeek > 0 ? (weekTakenCount * 100 / totalDosesPerWeek) : 0;

        // 오늘 복약률 계산 (실제 오늘 복용해야 할 횟수 사용)
        int todayAdherenceRate = totalDosesToday > 0 ? (todayTakenCount * 100 / totalDosesToday) : 0;

        // 오늘 복약 현황 업데이트
        binding.tvTodayTaken.setText(todayTakenCount + " / " + totalDosesToday);
        binding.tvTodayRate.setText(todayAdherenceRate + "%");

        // 이번 주 복약 현황 업데이트
        binding.tvTakenCount.setText(weekTakenCount + " / " + totalDosesPerWeek);
        binding.tvMissedCount.setText(String.valueOf(totalDosesPerWeek - weekTakenCount));
        binding.tvAdherenceRate.setText(weekAdherenceRate + "%");

        Log.d(TAG, "Week: " + weekTakenCount + "/" + totalDosesPerWeek + " (" + weekAdherenceRate + "%), Today: " + todayTakenCount + "/" + totalDosesToday + " (" + todayAdherenceRate + "%)");
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void showNoData(boolean show) {
        binding.tvNoData.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.rvMedicationHistory.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}
