package com.seniorcare.parent.ui.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.seniorcare.common.firebase.FirebaseDataManager;
import com.seniorcare.common.util.Constants;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.common.util.WeatherHelper;
import com.seniorcare.parent.R;
import com.seniorcare.parent.databinding.ActivityMainBinding;
import com.seniorcare.parent.service.FallDetectionService;
import com.seniorcare.parent.service.LocationService;
import com.seniorcare.parent.service.SafeZoneMonitorService;
import com.seniorcare.parent.service.WeatherNotificationService;

/**
 * 메인 화면 - SOS 버튼 중심
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private PreferenceManager preferenceManager;
    private FirebaseDataManager dataManager;

    private Handler sosHandler = new Handler(Looper.getMainLooper());
    private boolean isSOSPressed = false;
    private long sosPressDuration = 2000; // 2초간 누르면 SOS 발동

    private static final int PERMISSION_REQUEST_CODE = 100;
    private boolean isConnectedToChild = false;
    private String connectedChildId = null;
    private String connectedChildName = null;

    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        preferenceManager = PreferenceManager.getInstance(this);
        dataManager = FirebaseDataManager.getInstance(this);
        firestore = FirebaseFirestore.getInstance();

        // 로그인 체크
        if (!preferenceManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setupUI();
        checkInitialConnectionStatus();
        loadWeatherAdvice();
    }

    /**
     * 초기 연결 상태 확인 - 연결되지 않았으면 연결 요청 화면으로 이동
     */
    private void checkInitialConnectionStatus() {
        String parentId = preferenceManager.getUserId();
        dataManager.getConnectedUser(parentId, "PARENT", new FirebaseDataManager.GetConnectionCallback() {
            @Override
            public void onSuccess(String childId) {
                // 연결되어 있음 - 자녀 정보 가져오기
                connectedChildId = childId;
                loadChildInfo(childId);
                isConnectedToChild = true;
                updateConnectionUI();
                checkPermissions();
            }

            @Override
            public void onFailure(String error) {
                // 연결되지 않음 - 연결 요청 화면으로 이동
                isConnectedToChild = false;
                connectedChildId = null;
                connectedChildName = null;
                updateConnectionUI();
                showConnectionRequiredDialog();
            }
        });
    }

    /**
     * 자녀 정보 로드
     */
    private void loadChildInfo(String childId) {
        dataManager.getUserData(childId, new FirebaseDataManager.GetUserCallback() {
            @Override
            public void onSuccess(String name, String userType) {
                connectedChildName = name;
                updateChildInfoDisplay();
            }

            @Override
            public void onFailure(String error) {
                connectedChildName = "자녀";
                updateChildInfoDisplay();
            }
        });
    }

    /**
     * 자녀 정보 표시 업데이트
     */
    private void updateChildInfoDisplay() {
        if (connectedChildName != null) {
            binding.layoutChildInfo.setVisibility(View.VISIBLE);
            binding.tvChildName.setText(connectedChildName + "님과 연결됨");
        } else {
            binding.layoutChildInfo.setVisibility(View.GONE);
        }
    }

    /**
     * 연결 필요 안내 다이얼로그
     */
    private void showConnectionRequiredDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("자녀 연결 필요")
                .setMessage("자녀가 이 앱을 설치하고\n부모님의 전화번호로 연결 요청을 보내면\n'연결 요청' 버튼에서 수락할 수 있습니다.")
                .setPositiveButton("연결 요청 확인", (dialog, which) -> {
                    startActivity(new Intent(MainActivity.this, ConnectionRequestActivity.class));
                })
                .setNegativeButton("나중에", (dialog, which) -> {
                    checkPermissions();
                })
                .setCancelable(false)
                .show();
    }

    private void setupUI() {
        // 사용자 이름 표시
        String userName = preferenceManager.getUserName();
        if (userName != null) {
            binding.tvUserName.setText(userName + "님");
        }

        // SOS 버튼 롱프레스 처리
        binding.btnSOS.setOnTouchListener(this::handleSOSTouch);

        // 연결 요청 버튼
        binding.btnConnectionRequests.setOnClickListener(v -> {
            startActivity(new Intent(this, ConnectionRequestActivity.class));
        });

        // 설정 버튼
        binding.btnSettings.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
        });

        // 복약 관리
        binding.cardMedication.setOnClickListener(v -> {
            if (!isConnectedToChild) {
                Toast.makeText(this, "자녀와 연결 후 사용할 수 있습니다", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(this, MedicationActivity.class));
        });

        // 날씨 알림 설정
        binding.cardWeather.setOnClickListener(v -> {
            showWeatherSettings();
        });

        // 낙상 감지 테스트 버튼 (디버그용) - 길게 누르기
        binding.cardWeather.setOnLongClickListener(v -> {
            testFallDetection();
            return true;
        });

        // 모든 알림 해결 (디버그용) - 날씨 카드 더블클릭
        binding.cardWeather.setOnClickListener(new View.OnClickListener() {
            private long lastClickTime = 0;
            @Override
            public void onClick(View v) {
                long clickTime = System.currentTimeMillis();
                if (clickTime - lastClickTime < 500) { // 500ms 이내 더블클릭
                    resolveAllAlerts();
                } else {
                    showWeatherSettings();
                }
                lastClickTime = clickTime;
            }
        });
    }

    /**
     * 낙상 감지 테스트 (디버그용)
     */
    private void testFallDetection() {
        Toast.makeText(this, "낙상 감지 테스트 시작", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, FallDetectedActivity.class);
        startActivity(intent);
    }

    /**
     * 모든 미해결 알림 해결 (디버그용)
     */
    private void resolveAllAlerts() {
        String parentId = preferenceManager.getUserId();
        if (parentId == null || parentId.isEmpty()) {
            Toast.makeText(this, "사용자 ID를 찾을 수 없습니다", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "모든 알림 해결 중...", Toast.LENGTH_SHORT).show();

        firestore.collection("alerts")
                .whereEqualTo("parentId", parentId)
                .whereEqualTo("resolved", false)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    int count = querySnapshot.size();
                    if (count == 0) {
                        Toast.makeText(this, "미해결 알림이 없습니다", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // 모든 문서를 resolved: true로 업데이트
                    for (com.google.firebase.firestore.DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        firestore.collection("alerts")
                                .document(doc.getId())
                                .update("resolved", true);
                    }

                    Toast.makeText(this, count + "개의 알림을 해결했습니다", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "알림 해결 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * 날씨 알림 설정 다이얼로그
     */
    private void showWeatherSettings() {
        android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isWeatherServiceEnabled = prefs.getBoolean("weather_service_enabled", false);

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("날씨 알림 설정")
                .setMessage("현재 위치의 날씨를 2시간마다 확인하여\n극한 날씨(한파/폭염) 시 알림을 받습니다.\n\n" +
                        "• 한파 주의 (0도 이하)\n" +
                        "• 추운 날씨 (10도 이하)\n" +
                        "• 더운 날씨 (30도 이상)\n" +
                        "• 폭염 주의 (35도 이상)")
                .setPositiveButton(isWeatherServiceEnabled ? "알림 끄기" : "알림 켜기", (dialog, which) -> {
                    toggleWeatherService(!isWeatherServiceEnabled);
                })
                .setNegativeButton("취소", null)
                .show();
    }

    /**
     * 날씨 알림 서비스 토글
     */
    private void toggleWeatherService(boolean enable) {
        android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        prefs.edit().putBoolean("weather_service_enabled", enable).apply();

        Intent weatherIntent = new Intent(this, com.seniorcare.parent.service.WeatherNotificationService.class);

        if (enable) {
            // 서비스 시작
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(weatherIntent);
            } else {
                startService(weatherIntent);
            }
            Toast.makeText(this, "날씨 알림이 켜졌습니다", Toast.LENGTH_SHORT).show();
        } else {
            // 서비스 중지
            stopService(weatherIntent);
            Toast.makeText(this, "날씨 알림이 꺼졌습니다", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * SOS 버튼 터치 처리 (2초 롱프레스)
     */
    private boolean handleSOSTouch(View v, MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                isSOSPressed = true;
                sosHandler.postDelayed(this::triggerSOS, sosPressDuration);
                binding.btnSOS.setAlpha(0.7f);
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isSOSPressed = false;
                sosHandler.removeCallbacksAndMessages(null);
                binding.btnSOS.setAlpha(1.0f);
                return true;
        }
        return false;
    }

    /**
     * SOS 발동
     */
    private void triggerSOS() {
        if (isSOSPressed) {
            // SOS 액티비티로 이동
            Intent intent = new Intent(this, SOSActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        }
    }

    /**
     * 권한 확인 및 요청
     */
    private void checkPermissions() {
        String[] permissions;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions = new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.POST_NOTIFICATIONS,
                    Manifest.permission.ACTIVITY_RECOGNITION
            };
        } else {
            permissions = new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            };
        }

        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }

        if (!allGranted) {
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
        } else {
            startServices();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                startServices();
            } else {
                Toast.makeText(this, R.string.permission_required, Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * 백그라운드 서비스 시작
     */
    private void startServices() {
        // 위치 서비스 시작
        Intent locationIntent = new Intent(this, LocationService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(locationIntent);
        } else {
            startService(locationIntent);
        }

        // 낙상 감지 서비스 시작
        Intent fallIntent = new Intent(this, FallDetectionService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(fallIntent);
        } else {
            startService(fallIntent);
        }

        // 안전구역 모니터링 서비스 시작 (자녀와 연결되었을 때만)
        if (isConnectedToChild) {
            Intent safeZoneIntent = new Intent(this, SafeZoneMonitorService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(safeZoneIntent);
            } else {
                startService(safeZoneIntent);
            }
        }

        // 날씨 알림 서비스 시작 (사용자 설정에 따라)
        android.content.SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isWeatherServiceEnabled = prefs.getBoolean("weather_service_enabled", false);
        if (isWeatherServiceEnabled) {
            Intent weatherIntent = new Intent(this, WeatherNotificationService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(weatherIntent);
            } else {
                startService(weatherIntent);
            }
        }

        // 상태 업데이트
        binding.tvLocationStatus.setText(R.string.location_sharing_on);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
        checkPendingRequests();
        checkConnectionStatus();
        loadWeatherAdvice();
    }

    /**
     * 연결 상태 확인 (onResume에서 호출)
     */
    private void checkConnectionStatus() {
        String parentId = preferenceManager.getUserId();
        dataManager.getConnectedUser(parentId, "PARENT", new FirebaseDataManager.GetConnectionCallback() {
            @Override
            public void onSuccess(String childId) {
                // 자녀 ID가 변경되었거나 처음 연결된 경우
                if (connectedChildId == null || !connectedChildId.equals(childId)) {
                    connectedChildId = childId;
                    loadChildInfo(childId);
                }
                isConnectedToChild = true;
                updateConnectionUI();
            }

            @Override
            public void onFailure(String error) {
                isConnectedToChild = false;
                connectedChildId = null;
                connectedChildName = null;
                updateConnectionUI();
                updateChildInfoDisplay();
            }
        });
    }

    /**
     * 연결 상태에 따른 UI 업데이트
     */
    private void updateConnectionUI() {
        if (!isConnectedToChild) {
            // 연결되지 않았을 때
            binding.cardMedication.setAlpha(0.5f);

            // 상태를 "연결 필요"로 변경
            binding.tvStatus.setText("자녀 연결 필요");
            binding.statusIndicator.setBackgroundColor(
                    ContextCompat.getColor(this, android.R.color.holo_orange_light)
            );

            // 위치 공유 상태 숨김
            binding.tvLocationStatus.setVisibility(View.GONE);
        } else {
            // 연결되었을 때
            binding.cardMedication.setAlpha(1.0f);

            // 상태를 "정상"으로 변경
            binding.tvStatus.setText(R.string.status_normal);
            binding.statusIndicator.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.status_normal)
            );

            // 위치 공유 상태 표시
            binding.tvLocationStatus.setVisibility(View.VISIBLE);

            // 안전구역 모니터링 서비스 시작
            Intent safeZoneIntent = new Intent(this, SafeZoneMonitorService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(safeZoneIntent);
            } else {
                startService(safeZoneIntent);
            }
        }
    }

    /**
     * 대기 중인 연결 요청 확인 (배지 표시)
     */
    private void checkPendingRequests() {
        String parentId = preferenceManager.getUserId();
        dataManager.getPendingConnections(parentId, new FirebaseDataManager.GetPendingConnectionsCallback() {
            @Override
            public void onSuccess(java.util.List<java.util.Map<String, Object>> connections) {
                int count = connections.size();
                if (count > 0) {
                    binding.tvNotificationBadge.setVisibility(View.VISIBLE);
                    binding.tvNotificationBadge.setText(String.valueOf(count));
                } else {
                    binding.tvNotificationBadge.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(String error) {
                binding.tvNotificationBadge.setVisibility(View.GONE);
            }
        });
    }

    /**
     * 상태 업데이트
     */
    private void updateStatus() {
        binding.tvStatus.setText(R.string.status_normal);
        binding.statusIndicator.setBackgroundColor(
                ContextCompat.getColor(this, R.color.status_normal)
        );
    }

    /**
     * 날씨 조언 로드 및 표시
     */
    private void loadWeatherAdvice() {
        String userId = preferenceManager.getUserId();
        if (userId == null) return;

        // 최신 위치 정보 가져오기
        FirebaseFirestore.getInstance().collection("locations")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        com.google.firebase.firestore.DocumentSnapshot doc = querySnapshot.getDocuments().get(0);
                        Double latitude = doc.getDouble("latitude");
                        Double longitude = doc.getDouble("longitude");

                        if (latitude != null && longitude != null) {
                            getWeatherAdvice(latitude, longitude);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // 위치 정보 없으면 날씨 조언 카드 숨김
                    binding.cardWeatherAdvice.setVisibility(View.GONE);
                });
    }

    /**
     * 날씨 정보 가져와서 조언 표시
     */
    private void getWeatherAdvice(double latitude, double longitude) {
        WeatherHelper.getWeather(latitude, longitude, new WeatherHelper.WeatherCallback() {
            @Override
            public void onSuccess(WeatherHelper.WeatherInfo weatherInfo) {
                showWeatherAdvice(weatherInfo);
            }

            @Override
            public void onFailure(String error) {
                // 날씨 정보 가져오기 실패하면 카드 숨김
                binding.cardWeatherAdvice.setVisibility(View.GONE);
            }
        });
    }

    /**
     * 날씨 조언 표시
     */
    private void showWeatherAdvice(WeatherHelper.WeatherInfo weatherInfo) {
        String advice;
        int iconRes;

        if (weatherInfo.temperature < 0) {
            advice = "⚠️ 오늘은 매우 추워요. 외출 시 두꺼운 외투를 꼭 챙기세요!";
            iconRes = android.R.drawable.ic_dialog_alert;
        } else if (weatherInfo.temperature < 10) {
            advice = "🧥 추운 날씨입니다. 따뜻하게 입고 외출하세요.";
            iconRes = android.R.drawable.ic_lock_idle_low_battery;
        } else if (weatherInfo.temperature > 35) {
            advice = "⚠️ 폭염주의! 외출을 자제하고 시원하게 지내세요.";
            iconRes = android.R.drawable.ic_dialog_alert;
        } else if (weatherInfo.temperature > 30) {
            advice = "🌡️ 더운 날씨입니다. 물을 자주 마시고 햇볕을 피하세요.";
            iconRes = android.R.drawable.ic_menu_day;
        } else if (weatherInfo.temperature > 25) {
            advice = "☀️ 쾌적한 날씨입니다. 가벼운 외출 좋은 날이에요!";
            iconRes = android.R.drawable.ic_menu_day;
        } else if (weatherInfo.temperature > 15) {
            advice = "🌤️ 선선한 날씨입니다. 가벼운 겉옷을 챙기세요.";
            iconRes = android.R.drawable.btn_star_big_on;
        } else {
            advice = "🧥 쌀쌀한 날씨입니다. 따뜻하게 입으세요.";
            iconRes = android.R.drawable.ic_lock_idle_low_battery;
        }

        // 비가 오는 경우 추가 조언
        if (weatherInfo.description != null &&
            (weatherInfo.description.contains("rain") || weatherInfo.description.contains("비"))) {
            advice = "☔ 비가 올 수 있습니다. 우산을 꼭 챙기세요! " + advice;
        }

        binding.tvWeatherAdvice.setText(advice);
        binding.ivWeatherAdviceIcon.setImageResource(iconRes);
        binding.cardWeatherAdvice.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        sosHandler.removeCallbacksAndMessages(null);
    }
}
