package com.seniorcare.parent.ui.activity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.firestore.FirebaseFirestore;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;

import java.util.HashMap;
import java.util.Map;

/**
 * 안전구역 설정 화면
 */
public class SafeZoneSetupActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private LatLng selectedLocation;
    private int radiusMeters = 100;
    private Marker marker;
    private Circle circle;

    private android.widget.EditText etZoneName;
    private android.widget.TextView tvRadius;
    private SeekBar seekbarRadius;

    private PreferenceManager preferenceManager;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_safe_zone_setup);

        preferenceManager = PreferenceManager.getInstance(this);
        firestore = FirebaseFirestore.getInstance();

        etZoneName = findViewById(R.id.et_zone_name);
        tvRadius = findViewById(R.id.tv_radius);
        seekbarRadius = findViewById(R.id.seekbar_radius);

        setupUI();
        initMap();
    }

    private void setupUI() {
        // 뒤로가기 버튼
        findViewById(R.id.fab_back).setOnClickListener(v -> finish());

        // 현재 위치로 설정 버튼
        findViewById(R.id.btn_current_location).setOnClickListener(v -> setCurrentLocation());

        // 반경 조절
        seekbarRadius.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                radiusMeters = Math.max(50, progress); // 최소 50m
                tvRadius.setText(radiusMeters + "m");
                updateCircle();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // 저장 버튼
        findViewById(R.id.btn_save).setOnClickListener(v -> saveSafeZone());

        // 취소 버튼
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());
    }

    /**
     * 현재 위치로 안전구역 설정
     */
    private void setCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "위치 권한이 필요합니다", Toast.LENGTH_SHORT).show();
            return;
        }

        FusedLocationProviderClient fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                        selectedLocation = currentLatLng;
                        updateMarkerAndCircle(currentLatLng);
                        Toast.makeText(this, "현재 위치로 설정되었습니다", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "현재 위치를 가져올 수 없습니다", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "위치 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void initMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map_fragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;

        // 지도 설정
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setCompassEnabled(true);

        // 기본 위치 (서울)
        LatLng defaultLocation = new LatLng(37.5665, 126.9780);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 15));

        // 지도 클릭 리스너 (길게 누르기)
        googleMap.setOnMapLongClickListener(latLng -> {
            selectedLocation = latLng;
            updateMarkerAndCircle(latLng);
        });
    }

    private void updateMarkerAndCircle(LatLng location) {
        // 기존 마커 제거
        if (marker != null) {
            marker.remove();
        }

        // 새 마커 추가
        marker = googleMap.addMarker(new MarkerOptions()
                .position(location)
                .title("안전구역 중심"));

        // 원 업데이트
        updateCircle();

        // 카메라 이동
        googleMap.animateCamera(CameraUpdateFactory.newLatLng(location));
    }

    private void updateCircle() {
        if (selectedLocation == null) return;

        // 기존 원 제거
        if (circle != null) {
            circle.remove();
        }

        // 새 원 추가
        circle = googleMap.addCircle(new CircleOptions()
                .center(selectedLocation)
                .radius(radiusMeters)
                .strokeColor(Color.parseColor("#4CAF50"))
                .strokeWidth(3f)
                .fillColor(Color.parseColor("#404CAF50")));
    }

    private void saveSafeZone() {
        String zoneName = etZoneName.getText().toString().trim();

        if (zoneName.isEmpty()) {
            Toast.makeText(this, "안전구역 이름을 입력해주세요", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedLocation == null) {
            Toast.makeText(this, "지도를 길게 눌러서 위치를 선택해주세요", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = preferenceManager.getUserId();
        if (userId == null) {
            Toast.makeText(this, "사용자 정보를 찾을 수 없습니다", Toast.LENGTH_SHORT).show();
            return;
        }

        // Firestore에 안전구역 저장
        Map<String, Object> safeZone = new HashMap<>();
        safeZone.put("userId", userId);
        safeZone.put("name", zoneName);
        safeZone.put("latitude", selectedLocation.latitude);
        safeZone.put("longitude", selectedLocation.longitude);
        safeZone.put("radius", radiusMeters);
        safeZone.put("isActive", true);
        safeZone.put("createdAt", System.currentTimeMillis());

        firestore.collection("safe_zones")
                .add(safeZone)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(SafeZoneSetupActivity.this,
                            "안전구역이 저장되었습니다", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(SafeZoneSetupActivity.this,
                            "저장 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
