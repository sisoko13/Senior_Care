package com.seniorcare.child.ui.activity;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.seniorcare.child.R;
import com.seniorcare.child.databinding.ActivityParentDetailBinding;
import com.seniorcare.common.firebase.FirebaseDataManager;
import com.seniorcare.common.network.ApiClient;
import com.seniorcare.common.network.ApiService;
import com.seniorcare.common.util.WeatherHelper;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 부모님 상세 정보 화면
 * - 현재 상태, 위치, 활동 이력 표시
 */
public class ParentDetailActivity extends AppCompatActivity {

    private static final String TAG = "ParentDetail";

    private ActivityParentDetailBinding binding;
    private ApiService apiService;
    private FirebaseFirestore firestore;
    private FirebaseDataManager dataManager;

    private String parentId;
    private String parentName;
    private String parentPhoneNumber;
    private String currentAlertId; // 현재 활성 알림 ID

    private ListenerRegistration locationListener;
    private ListenerRegistration alertListener;
    private boolean isFirstAlertSnapshot = true; // 첫 번째 알림 스냅샷 플래그

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityParentDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = ApiClient.getInstance().getApiService();
        firestore = FirebaseFirestore.getInstance();
        dataManager = FirebaseDataManager.getInstance(this);

        parentId = getIntent().getStringExtra("parent_id");
        parentName = getIntent().getStringExtra("parent_name");

        loadParentInfo();
        setupUI();
        startRealtimeUpdates();
    }

    /**
     * 부모님 정보 로드 (전화번호 포함)
     */
    private void loadParentInfo() {
        if (parentId == null || parentId.isEmpty()) {
            return;
        }

        dataManager.getUserDetail(parentId, new FirebaseDataManager.GetUserDetailCallback() {
            @Override
            public void onSuccess(String name, String phoneNumber, String userType) {
                parentName = name;
                parentPhoneNumber = phoneNumber;

                if (binding != null && binding.tvParentName != null) {
                    binding.tvParentName.setText(parentName);
                }
            }

            @Override
            public void onFailure(String error) {
                Log.e(TAG, "부모님 정보 로드 실패: " + error);
            }
        });
    }

    private void setupUI() {
        binding.btnBack.setOnClickListener(v -> finish());

        if (parentName != null) {
            binding.tvParentName.setText(parentName);
        }

        // 위치 확인 버튼
        binding.cardLocation.setOnClickListener(v -> {
            Intent intent = new Intent(this, LocationMapActivity.class);
            intent.putExtra("parent_id", parentId);
            intent.putExtra("parent_name", parentName);
            startActivity(intent);
        });

        // 안전구역 설정 버튼
        binding.cardSafeZone.setOnClickListener(v -> {
            Intent intent = new Intent(this, SafeZoneSetupActivity.class);
            intent.putExtra("parent_id", parentId);
            intent.putExtra("parent_name", parentName);
            startActivity(intent);
        });

        // 전화 걸기 버튼
        binding.btnCall.setOnClickListener(v -> {
            if (parentPhoneNumber != null && !parentPhoneNumber.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + parentPhoneNumber));
                startActivity(intent);
            } else {
                Toast.makeText(this, "전화번호 정보가 없습니다", Toast.LENGTH_SHORT).show();
            }
        });

        // 체크인 요청 버튼
        binding.btnRequestCheckin.setOnClickListener(v -> {
            requestCheckin();
        });

        // 복약 등록
        binding.cardAddMedication.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddMedicationActivity.class);
            intent.putExtra("parent_id", parentId);
            intent.putExtra("parent_name", parentName);
            startActivity(intent);
        });

        // 복약 현황 보기
        binding.cardMedication.setOnClickListener(v -> {
            Intent intent = new Intent(this, MedicationHistoryActivity.class);
            intent.putExtra("parent_id", parentId);
            intent.putExtra("parent_name", parentName);
            startActivity(intent);
        });

        // 활동 이력 보기
        binding.cardActivityHistory.setOnClickListener(v -> {
            Intent intent = new Intent(this, ActivityHistoryActivity.class);
            intent.putExtra("parent_id", parentId);
            intent.putExtra("parent_name", parentName);
            startActivity(intent);
        });
    }

    /**
     * 실시간 업데이트 시작
     */
    private void startRealtimeUpdates() {
        if (parentId == null || parentId.isEmpty()) {
            Log.w(TAG, "parentId is null or empty");
            return;
        }

        // 위치 정보 실시간 리스너
        locationListener = firestore.collection("locations")
                .whereEqualTo("userId", parentId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(1)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.e(TAG, "위치 정보 리스너 오류", error);
                        return;
                    }

                    if (snapshots != null && !snapshots.isEmpty()) {
                        DocumentSnapshot doc = snapshots.getDocuments().get(0);
                        updateLocationInfo(doc);
                    } else {
                        binding.tvLastLocation.setText("위치 정보 없음");
                        binding.tvLastActive.setText("-");
                    }
                });

        // 알림 상태 실시간 리스너 (미해결 알림 확인)
        // Note: orderBy 제거 (복합 인덱스 불필요)
        alertListener = firestore.collection("alerts")
                .whereEqualTo("parentId", parentId)
                .whereEqualTo("resolved", false)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.e(TAG, "알림 정보 리스너 오류", error);
                        return;
                    }

                    // 첫 번째 스냅샷 플래그 해제
                    if (isFirstAlertSnapshot) {
                        isFirstAlertSnapshot = false;
                        Log.d(TAG, "First alert snapshot - processing existing alerts in ParentDetailActivity");
                    }

                    if (snapshots != null && !snapshots.isEmpty()) {
                        // 가장 최근 알림 찾기 (timestamp 기준)
                        DocumentSnapshot latestDoc = null;
                        long latestTimestamp = 0;
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Long timestamp = doc.getLong("timestamp");
                            if (timestamp != null && timestamp > latestTimestamp) {
                                latestTimestamp = timestamp;
                                latestDoc = doc;
                            }
                        }
                        if (latestDoc != null) {
                            updateAlertStatus(latestDoc);
                        }
                    } else {
                        // 미해결 알림 없음 = 정상
                        binding.tvStatus.setText(R.string.status_normal);
                        binding.tvStatus.setTextColor(getColor(R.color.status_normal));
                        binding.tvStatus.setOnClickListener(null);
                    }
                });

        // 복약 현황 로드
        loadMedicationStatus();
    }

    /**
     * 위치 정보 업데이트
     */
    private void updateLocationInfo(DocumentSnapshot doc) {
        Double latitude = doc.getDouble("latitude");
        Double longitude = doc.getDouble("longitude");
        Long timestamp = doc.getLong("timestamp");

        if (latitude != null && longitude != null) {
            // 위도/경도를 주소로 변환 (Geocoding)
            getAddressFromLocation(latitude, longitude);

            // 현재 위치의 날씨 정보 조회
            loadWeatherInfo(latitude, longitude);
        }

        if (timestamp != null) {
            String timeAgo = getTimeAgo(timestamp);
            binding.tvLastActive.setText(timeAgo);
        }
    }

    /**
     * 위도/경도를 주소로 변환
     */
    private void getAddressFromLocation(double latitude, double longitude) {
        new Thread(() -> {
            try {
                Geocoder geocoder = new Geocoder(this, Locale.KOREA);
                List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);

                if (addresses != null && !addresses.isEmpty()) {
                    Address address = addresses.get(0);
                    String addressText = address.getLocality(); // 시/군/구
                    if (addressText == null) {
                        addressText = address.getAdminArea(); // 시/도
                    }
                    if (address.getThoroughfare() != null) {
                        addressText += " " + address.getThoroughfare(); // 도로명
                    }

                    String finalAddressText = addressText;
                    runOnUiThread(() -> binding.tvLastLocation.setText(finalAddressText));
                } else {
                    runOnUiThread(() -> binding.tvLastLocation.setText(
                            String.format(Locale.getDefault(), "%.4f, %.4f", latitude, longitude)));
                }
            } catch (IOException e) {
                Log.e(TAG, "Geocoding 실패", e);
                runOnUiThread(() -> binding.tvLastLocation.setText(
                        String.format(Locale.getDefault(), "%.4f, %.4f", latitude, longitude)));
            }
        }).start();
    }

    /**
     * 알림 상태 업데이트
     */
    private void updateAlertStatus(DocumentSnapshot doc) {
        String type = doc.getString("type");
        String message = doc.getString("message");
        currentAlertId = doc.getId(); // 알림 ID 저장

        if (type != null) {
            switch (type) {
                case "SOS":
                    binding.tvStatus.setText("🚨 긴급 SOS");
                    binding.tvStatus.setTextColor(getColor(R.color.error));
                    binding.tvStatus.setOnClickListener(null);
                    break;
                case "FALL":
                    binding.tvStatus.setText("⚠️ 낙상 감지");
                    binding.tvStatus.setTextColor(getColor(R.color.error));
                    binding.tvStatus.setOnClickListener(null);
                    break;
                case "INACTIVITY":
                    binding.tvStatus.setText("😴 장시간 무활동");
                    binding.tvStatus.setTextColor(getColor(android.R.color.holo_orange_dark));
                    binding.tvStatus.setOnClickListener(null);
                    break;
                case "MEDICATION":
                    binding.tvStatus.setText("💊 복약 미완료");
                    binding.tvStatus.setTextColor(getColor(android.R.color.holo_orange_dark));
                    binding.tvStatus.setOnClickListener(null);
                    break;
                case "SAFE_ZONE":
                    binding.tvStatus.setText("📍 안전구역 이탈");
                    binding.tvStatus.setTextColor(getColor(android.R.color.holo_orange_dark));
                    binding.tvStatus.setOnClickListener(null);
                    break;
                default:
                    binding.tvStatus.setText(R.string.status_normal);
                    binding.tvStatus.setTextColor(getColor(R.color.status_normal));
                    binding.tvStatus.setOnClickListener(null);
                    break;
            }
        }
    }

    /**
     * 복약 현황 로드
     */
    private void loadMedicationStatus() {
        // 오늘 시작 시간
        Calendar todayCal = Calendar.getInstance();
        todayCal.set(Calendar.HOUR_OF_DAY, 0);
        todayCal.set(Calendar.MINUTE, 0);
        todayCal.set(Calendar.SECOND, 0);
        todayCal.set(Calendar.MILLISECOND, 0);
        long todayStart = todayCal.getTimeInMillis();

        // 오늘의 복약 기록 조회
        firestore.collection("medication_records")
                .whereEqualTo("userId", parentId)
                .whereGreaterThanOrEqualTo("timestamp", todayStart)
                .whereEqualTo("taken", true)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    int takenCount = querySnapshot.size();

                    // 등록된 약 총 개수 조회
                    firestore.collection("medications")
                            .whereEqualTo("userId", parentId)
                            .whereEqualTo("isActive", true)
                            .get()
                            .addOnSuccessListener(medicationsSnapshot -> {
                                // 오늘 요일 확인
                                Calendar today = Calendar.getInstance();
                                String todayDayOfWeek = getDayOfWeekString(today.get(Calendar.DAY_OF_WEEK));

                                int totalDosesToday = 0;
                                for (DocumentSnapshot doc : medicationsSnapshot.getDocuments()) {
                                    List<String> times = (List<String>) doc.get("times");
                                    List<String> days = (List<String>) doc.get("days");

                                    if (times != null && days != null && days.contains(todayDayOfWeek)) {
                                        totalDosesToday += times.size();
                                    }
                                }

                                String statusText = String.format(Locale.getDefault(),
                                        "오늘 %d/%d 복용 완료", takenCount, totalDosesToday);
                                binding.tvMedicationStatus.setText(statusText);
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "약 목록 조회 실패", e);
                                binding.tvMedicationStatus.setText("복약 정보 로드 실패");
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "복약 기록 조회 실패", e);
                    binding.tvMedicationStatus.setText("복약 정보 로드 실패");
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

    /**
     * 날씨 정보 로드
     */
    private void loadWeatherInfo(double latitude, double longitude) {
        WeatherHelper.getWeather(latitude, longitude, new WeatherHelper.WeatherCallback() {
            @Override
            public void onSuccess(WeatherHelper.WeatherInfo weatherInfo) {
                runOnUiThread(() -> {
                    binding.tvTemperature.setText(weatherInfo.getTemperatureText());
                    binding.tvWeatherDesc.setText(weatherInfo.description);
                    binding.tvHumidity.setText(weatherInfo.getHumidityText());
                    binding.tvWeatherAdvice.setText(weatherInfo.getHealthAdvice());
                    binding.cardWeather.setVisibility(View.VISIBLE);
                });
            }

            @Override
            public void onFailure(String error) {
                Log.e(TAG, "날씨 정보 로드 실패: " + error);
                runOnUiThread(() -> {
                    binding.tvWeatherDesc.setText("날씨 정보를 불러올 수 없습니다");
                    binding.cardWeather.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    /**
     * 시간 경과 표시 (예: "5분 전", "2시간 전")
     */
    private String getTimeAgo(long timestamp) {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;

        long minutes = diff / (60 * 1000);
        long hours = diff / (60 * 60 * 1000);
        long days = diff / (24 * 60 * 60 * 1000);

        if (minutes < 1) {
            return "방금 전";
        } else if (minutes < 60) {
            return minutes + "분 전";
        } else if (hours < 24) {
            return hours + "시간 전";
        } else {
            return days + "일 전";
        }
    }

    private void requestCheckin() {
        Toast.makeText(this, "체크인 요청을 보냈습니다", Toast.LENGTH_SHORT).show();
        // TODO: 실제 체크인 요청 API 호출
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 리스너 해제
        if (locationListener != null) {
            locationListener.remove();
        }
        if (alertListener != null) {
            alertListener.remove();
        }
    }
}
