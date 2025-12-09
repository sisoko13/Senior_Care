package com.seniorcare.child.ui.activity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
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
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.seniorcare.child.R;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 안전구역 설정 화면 (자식 앱)
 * - 부모님의 안전구역 설정
 * - 주소 검색 기능 포함
 */
public class SafeZoneSetupActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "SafeZoneSetup";

    private GoogleMap googleMap;
    private LatLng selectedLocation;
    private int radiusMeters = 100;
    private Marker marker;
    private Circle circle;

    private android.widget.EditText etZoneName;
    private android.widget.EditText etAddressSearch;
    private android.widget.TextView tvRadius;
    private SeekBar seekbarRadius;
    private ListView listSearchResults;
    private View layoutSearchResults;

    private FirebaseFirestore firestore;
    private String parentId;
    private String parentName;

    private ArrayAdapter<String> searchAdapter;
    private List<Address> searchResults = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_safe_zone_setup);

        firestore = FirebaseFirestore.getInstance();

        parentId = getIntent().getStringExtra("parent_id");
        parentName = getIntent().getStringExtra("parent_name");

        etZoneName = findViewById(R.id.et_zone_name);
        etAddressSearch = findViewById(R.id.et_address_search);
        tvRadius = findViewById(R.id.tv_radius);
        seekbarRadius = findViewById(R.id.seekbar_radius);
        listSearchResults = findViewById(R.id.list_search_results);
        layoutSearchResults = findViewById(R.id.layout_search_results);

        setupUI();
        initMap();
    }

    private void setupUI() {
        // 뒤로가기 버튼
        findViewById(R.id.fab_back).setOnClickListener(v -> finish());

        // 현재 위치로 설정 버튼
        findViewById(R.id.btn_current_location).setOnClickListener(v -> setParentCurrentLocation());

        // 주소 검색
        searchAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        listSearchResults.setAdapter(searchAdapter);

        etAddressSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 2) {
                    searchAddress(s.toString());
                } else {
                    layoutSearchResults.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        listSearchResults.setOnItemClickListener((parent, view, position, id) -> {
            if (position < searchResults.size()) {
                Address address = searchResults.get(position);
                if (address.hasLatitude() && address.hasLongitude()) {
                    LatLng location = new LatLng(address.getLatitude(), address.getLongitude());
                    selectedLocation = location;
                    updateMarkerAndCircle(location);

                    // 주소 표시
                    String addressText = getAddressText(address);
                    etAddressSearch.setText(addressText);
                    layoutSearchResults.setVisibility(View.GONE);
                }
            }
        });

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
     * 부모님 현재 위치로 안전구역 설정
     * - Firestore에서 부모님의 최신 위치 정보를 가져옴
     */
    private void setParentCurrentLocation() {
        if (parentId == null) {
            Toast.makeText(this, "부모님 정보를 찾을 수 없습니다", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "부모님의 현재 위치를 가져오는 중...", Toast.LENGTH_SHORT).show();

        // Firestore에서 부모님의 최신 위치 정보 조회
        firestore.collection("locations")
                .whereEqualTo("userId", parentId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        DocumentSnapshot document = querySnapshot.getDocuments().get(0);
                        Double latitude = document.getDouble("latitude");
                        Double longitude = document.getDouble("longitude");

                        if (latitude != null && longitude != null) {
                            LatLng parentLocation = new LatLng(latitude, longitude);
                            selectedLocation = parentLocation;
                            updateMarkerAndCircle(parentLocation);

                            // 역 Geocoding으로 주소 표시
                            reverseGeocode(parentLocation);

                            Toast.makeText(this, "부모님의 현재 위치로 설정되었습니다", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "위치 정보가 올바르지 않습니다", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "부모님의 위치 정보를 찾을 수 없습니다", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "위치 조회 실패", e);
                    Toast.makeText(this, "위치 조회 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * 주소 검색
     */
    private void searchAddress(String query) {
        new Thread(() -> {
            try {
                Geocoder geocoder = new Geocoder(this, Locale.KOREA);
                List<Address> addresses = geocoder.getFromLocationName(query, 5);

                if (addresses != null && !addresses.isEmpty()) {
                    searchResults.clear();
                    searchResults.addAll(addresses);

                    List<String> displayList = new ArrayList<>();
                    for (Address address : addresses) {
                        displayList.add(getAddressText(address));
                    }

                    runOnUiThread(() -> {
                        searchAdapter.clear();
                        searchAdapter.addAll(displayList);
                        searchAdapter.notifyDataSetChanged();
                        layoutSearchResults.setVisibility(View.VISIBLE);
                    });
                } else {
                    runOnUiThread(() -> layoutSearchResults.setVisibility(View.GONE));
                }
            } catch (IOException e) {
                Log.e(TAG, "주소 검색 실패", e);
                runOnUiThread(() -> {
                    layoutSearchResults.setVisibility(View.GONE);
                    Toast.makeText(SafeZoneSetupActivity.this,
                        "주소 검색 실패", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    /**
     * Address 객체에서 텍스트 추출
     */
    private String getAddressText(Address address) {
        StringBuilder sb = new StringBuilder();

        if (address.getAdminArea() != null) {
            sb.append(address.getAdminArea()).append(" ");
        }
        if (address.getLocality() != null) {
            sb.append(address.getLocality()).append(" ");
        }
        if (address.getThoroughfare() != null) {
            sb.append(address.getThoroughfare());
        }
        if (address.getFeatureName() != null && !address.getFeatureName().equals(address.getThoroughfare())) {
            sb.append(" ").append(address.getFeatureName());
        }

        return sb.toString().trim();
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

            // 역 Geocoding으로 주소 표시
            reverseGeocode(latLng);
        });
    }

    /**
     * 역 Geocoding (위도/경도 -> 주소)
     */
    private void reverseGeocode(LatLng latLng) {
        new Thread(() -> {
            try {
                Geocoder geocoder = new Geocoder(this, Locale.KOREA);
                List<Address> addresses = geocoder.getFromLocation(
                    latLng.latitude, latLng.longitude, 1);

                if (addresses != null && !addresses.isEmpty()) {
                    Address address = addresses.get(0);
                    String addressText = getAddressText(address);

                    runOnUiThread(() -> etAddressSearch.setText(addressText));
                }
            } catch (IOException e) {
                Log.e(TAG, "역 Geocoding 실패", e);
            }
        }).start();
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
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 16));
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
            Toast.makeText(this, "지도를 길게 눌러서 위치를 선택하거나 주소를 검색해주세요",
                Toast.LENGTH_SHORT).show();
            return;
        }

        if (parentId == null) {
            Toast.makeText(this, "부모님 정보를 찾을 수 없습니다", Toast.LENGTH_SHORT).show();
            return;
        }

        String addressText = etAddressSearch.getText().toString().trim();

        // Firestore에 안전구역 저장
        Map<String, Object> safeZone = new HashMap<>();
        safeZone.put("userId", parentId);
        safeZone.put("name", zoneName);
        safeZone.put("latitude", selectedLocation.latitude);
        safeZone.put("longitude", selectedLocation.longitude);
        safeZone.put("radius", radiusMeters);
        safeZone.put("address", addressText);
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
                    Log.e(TAG, "안전구역 저장 실패", e);
                    Toast.makeText(SafeZoneSetupActivity.this,
                            "저장 실패: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
