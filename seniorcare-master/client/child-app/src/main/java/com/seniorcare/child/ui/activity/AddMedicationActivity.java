package com.seniorcare.child.ui.activity;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.seniorcare.child.R;
import com.seniorcare.common.firebase.FirebaseDataManager;
import com.seniorcare.common.util.PreferenceManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 복약 등록 화면 (자녀가 부모님 복약 등록)
 */
public class AddMedicationActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private TextInputEditText etMedicationName;
    private TextInputEditText etDosage;
    private LinearLayout layoutTimes;
    private Button btnAddTime;
    private ChipGroup chipGroupDays;
    private Button btnSelectAllDays;
    private Button btnSave;
    private ProgressBar progressBar;

    private PreferenceManager preferenceManager;
    private FirebaseDataManager dataManager;

    private String parentId;
    private String parentName;
    private List<String> selectedTimes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medication);

        preferenceManager = PreferenceManager.getInstance(this);
        dataManager = FirebaseDataManager.getInstance(this);

        parentId = getIntent().getStringExtra("parent_id");
        parentName = getIntent().getStringExtra("parent_name");

        if (parentId == null) {
            Toast.makeText(this, "부모님 정보가 없습니다", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etMedicationName = findViewById(R.id.et_medication_name);
        etDosage = findViewById(R.id.et_dosage);
        layoutTimes = findViewById(R.id.layout_times);
        btnAddTime = findViewById(R.id.btn_add_time);
        chipGroupDays = findViewById(R.id.chip_group_days);
        btnSelectAllDays = findViewById(R.id.btn_select_all_days);
        btnSave = findViewById(R.id.btn_save);
        progressBar = findViewById(R.id.progress_bar);

        toolbar.setNavigationOnClickListener(v -> finish());

        if (parentName != null) {
            toolbar.setTitle(parentName + "님 복약 등록");
        }
    }

    private void setupListeners() {
        btnAddTime.setOnClickListener(v -> showTimePickerDialog());
        btnSelectAllDays.setOnClickListener(v -> selectAllDays());
        btnSave.setOnClickListener(v -> saveMedication());
    }

    private void showTimePickerDialog() {
        int hour = 9;
        int minute = 0;

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minuteOfDay) -> {
                    String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteOfDay);
                    addTimeChip(time);
                },
                hour,
                minute,
                true
        );
        timePickerDialog.show();
    }

    private void addTimeChip(String time) {
        if (selectedTimes.contains(time)) {
            Toast.makeText(this, "이미 추가된 시간입니다", Toast.LENGTH_SHORT).show();
            return;
        }

        selectedTimes.add(time);

        // 시간 표시 칩 생성
        View chipView = getLayoutInflater().inflate(R.layout.item_time_chip, layoutTimes, false);
        TextView tvTime = chipView.findViewById(R.id.tv_time);
        View btnRemove = chipView.findViewById(R.id.btn_remove);

        tvTime.setText(time);
        btnRemove.setOnClickListener(v -> {
            selectedTimes.remove(time);
            layoutTimes.removeView(chipView);
        });

        layoutTimes.addView(chipView);
    }

    private void selectAllDays() {
        for (int i = 0; i < chipGroupDays.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupDays.getChildAt(i);
            chip.setChecked(true);
        }
    }

    private void saveMedication() {
        String name = etMedicationName.getText().toString().trim();
        String dosage = etDosage.getText().toString().trim();

        // 검증
        if (TextUtils.isEmpty(name)) {
            etMedicationName.setError("약 이름을 입력하세요");
            etMedicationName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(dosage)) {
            etDosage.setError("복용량을 입력하세요");
            etDosage.requestFocus();
            return;
        }

        if (selectedTimes.isEmpty()) {
            Toast.makeText(this, "복약 시간을 추가하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> selectedDays = getSelectedDays();
        if (selectedDays.isEmpty()) {
            Toast.makeText(this, "복약 요일을 선택하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        // childId null 체크
        String childId = preferenceManager.getUserId();
        if (childId == null || childId.isEmpty()) {
            Toast.makeText(this, "로그인 정보가 없습니다. 다시 로그인해주세요.", Toast.LENGTH_SHORT).show();
            return;
        }

        // parentId null 체크 (onCreate에서 이미 체크하지만 안전장치)
        if (parentId == null || parentId.isEmpty()) {
            Toast.makeText(this, "부모님 정보가 없습니다.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Firebase에 저장
        setLoading(true);

        dataManager.saveMedication(
                parentId,
                childId,
                name,
                dosage,
                selectedTimes,
                selectedDays,
                new FirebaseDataManager.SaveCallback() {
                    @Override
                    public void onSuccess() {
                        setLoading(false);
                        Toast.makeText(AddMedicationActivity.this,
                                "복약 정보가 등록되었습니다",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onFailure(String error) {
                        setLoading(false);
                        // 더 명확한 에러 메시지
                        String errorMsg = "등록 실패: " + error;
                        if (error != null && error.contains("PERMISSION_DENIED")) {
                            errorMsg = "권한이 없습니다. Firestore 보안 규칙을 확인하세요.";
                        } else if (error != null && error.contains("UNAVAILABLE")) {
                            errorMsg = "네트워크 연결을 확인하세요.";
                        }
                        Toast.makeText(AddMedicationActivity.this,
                                errorMsg,
                                Toast.LENGTH_LONG).show();
                        android.util.Log.e("AddMedication", "Error saving medication: " + error);
                    }
                }
        );
    }

    private List<String> getSelectedDays() {
        List<String> days = new ArrayList<>();
        String[] dayNames = {"월", "화", "수", "목", "금", "토", "일"};
        int[] chipIds = {
                R.id.chip_monday,
                R.id.chip_tuesday,
                R.id.chip_wednesday,
                R.id.chip_thursday,
                R.id.chip_friday,
                R.id.chip_saturday,
                R.id.chip_sunday
        };

        for (int i = 0; i < chipIds.length; i++) {
            Chip chip = findViewById(chipIds[i]);
            if (chip.isChecked()) {
                days.add(dayNames[i]);
            }
        }

        return days;
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
        etMedicationName.setEnabled(!loading);
        etDosage.setEnabled(!loading);
        btnAddTime.setEnabled(!loading);
        btnSelectAllDays.setEnabled(!loading);
    }
}
