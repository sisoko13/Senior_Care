package com.seniorcare.child.ui.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.seniorcare.child.R;
import com.seniorcare.common.model.SafeZone;
import com.seniorcare.common.network.ApiClient;
import com.seniorcare.common.network.response.LocationResponse;
import com.seniorcare.common.network.response.LocationResponse.LocationData;
import com.seniorcare.common.network.response.SafeZoneResponse;
import com.seniorcare.common.util.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 부모 위치 지도 화면
 * - Google Maps를 이용한 실시간 위치 표시
 * - 안전구역 표시
 */
public class LocationMapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "LocationMapActivity";
    private static final int DEFAULT_ZOOM = 15;

    private GoogleMap googleMap;
    private ProgressBar progressBar;
    private TextView tvLastUpdate;
    private TextView tvAddress;

    private String parentId;
    private Marker parentMarker;
    private List<Circle> safeZoneCircles = new ArrayList<>();
    private FirebaseFirestore firestore;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_map);

        parentId = getIntent().getStringExtra("parent_id");
        firestore = FirebaseFirestore.getInstance();
        preferenceManager = PreferenceManager.getInstance(this);

        initViews();
        initMap();
    }

    private void initViews() {
        progressBar = findViewById(R.id.progress_bar);
        tvLastUpdate = findViewById(R.id.tv_last_update);
        tvAddress = findViewById(R.id.tv_address);

        // 뒤로가기 버튼
        FloatingActionButton fabBack = findViewById(R.id.fab_back);
        fabBack.setOnClickListener(v -> finish());

        // 새로고침 버튼
        FloatingActionButton fabRefresh = findViewById(R.id.fab_refresh);
        fabRefresh.setOnClickListener(v -> {
            loadParentLocation();
            loadSafeZones();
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
        googleMap.getUiSettings().setMyLocationButtonEnabled(true);
        googleMap.getUiSettings().setCompassEnabled(true);

        // 데이터 로드
        loadParentLocation();
        loadSafeZones();
    }

    /**
     * 부모 위치 조회 (Firestore)
     */
    private void loadParentLocation() {
        setLoading(true);

        if (parentId == null || parentId.isEmpty()) {
            setLoading(false);
            Toast.makeText(this, "부모님 정보를 찾을 수 없습니다", Toast.LENGTH_SHORT).show();
            return;
        }

        firestore.collection("locations")
                .whereEqualTo("userId", parentId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    setLoading(false);

                    if (!querySnapshot.isEmpty()) {
                        DocumentSnapshot doc = querySnapshot.getDocuments().get(0);

                        double latitude = doc.getDouble("latitude") != null ? doc.getDouble("latitude") : 0.0;
                        double longitude = doc.getDouble("longitude") != null ? doc.getDouble("longitude") : 0.0;
                        long timestampLong = doc.getLong("timestamp") != null ? doc.getLong("timestamp") : 0L;
                        String address = doc.getString("address");

                        // LocationData 객체 생성
                        LocationData location = new LocationData();
                        location.setLatitude(latitude);
                        location.setLongitude(longitude);
                        location.setTimestamp(String.valueOf(timestampLong));
                        location.setAddress(address);

                        updateParentLocation(location);
                    } else {
                        Toast.makeText(LocationMapActivity.this,
                                "위치 정보가 없습니다", Toast.LENGTH_SHORT).show();

                        // 기본 위치 표시 (서울)
                        if (googleMap != null) {
                            LatLng defaultLocation = new LatLng(37.5665, 126.9780);
                            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 11));
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Log.e(TAG, "Failed to load location from Firestore", e);
                    Toast.makeText(LocationMapActivity.this,
                            "위치 정보를 불러올 수 없습니다: " + e.getMessage(), Toast.LENGTH_LONG).show();

                    // 기본 위치 표시 (서울)
                    if (googleMap != null) {
                        LatLng defaultLocation = new LatLng(37.5665, 126.9780);
                        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 11));
                    }
                });
    }

    /**
     * 안전구역 목록 조회 (Firestore)
     */
    private void loadSafeZones() {
        if (parentId == null || parentId.isEmpty()) {
            return;
        }

        firestore.collection("safe_zones")
                .whereEqualTo("userId", parentId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<SafeZone> safeZones = new ArrayList<>();

                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        SafeZone zone = new SafeZone();
                        zone.setZoneId(doc.getId());
                        zone.setName(doc.getString("name"));
                        zone.setLatitude(doc.getDouble("latitude") != null ? doc.getDouble("latitude") : 0.0);
                        zone.setLongitude(doc.getDouble("longitude") != null ? doc.getDouble("longitude") : 0.0);

                        Double radiusDouble = doc.getDouble("radius");
                        int radius = radiusDouble != null ? radiusDouble.intValue() : 100;
                        zone.setRadius(radius);

                        safeZones.add(zone);
                    }

                    displaySafeZones(safeZones);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load safe zones from Firestore", e);
                });
    }

    /**
     * 부모 위치를 지도에 표시
     */
    private void updateParentLocation(LocationData location) {
        if (googleMap == null) return;

        LatLng position = new LatLng(location.getLatitude(), location.getLongitude());

        // 기존 마커 제거
        if (parentMarker != null) {
            parentMarker.remove();
        }

        // 새 마커 추가
        String timestampStr = formatTimestamp(location.getTimestamp());
        parentMarker = googleMap.addMarker(new MarkerOptions()
                .position(position)
                .title(getString(R.string.parent_location))
                .snippet(timestampStr)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)));

        // 카메라 이동
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(position, DEFAULT_ZOOM));

        // UI 업데이트
        tvLastUpdate.setText(getString(R.string.last_update, timestampStr));

        if (location.getAddress() != null && !location.getAddress().isEmpty()) {
            tvAddress.setText(location.getAddress());
            tvAddress.setVisibility(View.VISIBLE);
        } else {
            tvAddress.setVisibility(View.GONE);
        }
    }

    /**
     * 안전구역을 지도에 표시
     */
    private void displaySafeZones(List<SafeZone> safeZones) {
        if (googleMap == null) return;

        // 기존 안전구역 제거
        for (Circle circle : safeZoneCircles) {
            circle.remove();
        }
        safeZoneCircles.clear();

        // 새 안전구역 추가
        for (SafeZone zone : safeZones) {
            LatLng center = new LatLng(zone.getLatitude(), zone.getLongitude());

            // 안전구역 원 그리기
            Circle circle = googleMap.addCircle(new CircleOptions()
                    .center(center)
                    .radius(zone.getRadius())
                    .strokeColor(Color.parseColor("#4CAF50"))
                    .strokeWidth(3f)
                    .fillColor(Color.parseColor("#404CAF50")));

            safeZoneCircles.add(circle);

            // 안전구역 마커
            googleMap.addMarker(new MarkerOptions()
                    .position(center)
                    .title(zone.getName())
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));
        }
    }

    /**
     * 타임스탬프 포맷팅
     */
    private String formatTimestamp(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM월 dd일 HH:mm", Locale.KOREA);
        return sdf.format(new Date(timestamp));
    }

    /**
     * 타임스탬프 포맷팅 (String 버전)
     */
    private String formatTimestamp(String timestamp) {
        if (timestamp == null || timestamp.isEmpty()) {
            return "";
        }
        try {
            // ISO 8601 형식 파싱 시도
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            Date date = inputFormat.parse(timestamp);
            SimpleDateFormat outputFormat = new SimpleDateFormat("MM월 dd일 HH:mm", Locale.KOREA);
            return outputFormat.format(date);
        } catch (Exception e) {
            // 파싱 실패 시 원본 반환
            return timestamp;
        }
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
