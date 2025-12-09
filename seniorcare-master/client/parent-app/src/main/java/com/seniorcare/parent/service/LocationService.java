package com.seniorcare.parent.service;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.seniorcare.common.firebase.FirebaseDataManager;
import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;
import com.seniorcare.parent.ui.activity.MainActivity;

/**
 * 위치 추적 서비스
 * - 백그라운드에서 위치 정보를 주기적으로 수집
 * - 서버로 위치 정보 전송
 */
public class LocationService extends Service {

    private static final String TAG = "LocationService";
    private static final String CHANNEL_ID = "location_service_channel";
    private static final int NOTIFICATION_ID = 1001;

    private static final long UPDATE_INTERVAL = 60000; // 1분
    private static final long FASTEST_INTERVAL = 30000; // 30초

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private PreferenceManager preferenceManager;
    private FirebaseDataManager dataManager;

    @Override
    public void onCreate() {
        super.onCreate();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        preferenceManager = PreferenceManager.getInstance(this);
        dataManager = FirebaseDataManager.getInstance(this);

        createNotificationChannel();
        setupLocationCallback();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "LocationService started");

        // Foreground 서비스 시작
        startForeground(NOTIFICATION_ID, createNotification());

        // 위치 업데이트 시작
        startLocationUpdates();

        return START_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.location_service_channel),
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription(getString(R.string.location_service_desc));

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createNotification() {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(getString(R.string.location_sharing_on))
                .setSmallIcon(R.drawable.ic_location)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
    }

    private void setupLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) return;

                for (Location location : locationResult.getLocations()) {
                    Log.d(TAG, "Location: " + location.getLatitude() + ", " + location.getLongitude());
                    sendLocationToServer(location);
                }
            }
        };
    }

    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "Location permission not granted");
            stopSelf();
            return;
        }

        Log.d(TAG, "Location permission granted, requesting location updates");

        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, UPDATE_INTERVAL)
                .setWaitForAccurateLocation(false)
                .setMinUpdateIntervalMillis(FASTEST_INTERVAL)
                .build();

        fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
        ).addOnSuccessListener(aVoid -> {
            Log.d(TAG, "Location updates requested successfully");
            // Also try to get last known location immediately
            getLastKnownLocation();
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to request location updates: " + e.getMessage());
        });
    }

    private void getLastKnownLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        Log.d(TAG, "Got last known location: " + location.getLatitude() + ", " + location.getLongitude());
                        sendLocationToServer(location);
                    } else {
                        Log.d(TAG, "Last known location is null");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to get last known location: " + e.getMessage());
                });
    }

    private void sendLocationToServer(Location location) {
        String userId = preferenceManager.getUserId();
        if (userId == null) return;

        // Firebase Firestore로 위치 저장
        dataManager.saveLocation(
            userId,
            location.getLatitude(),
            location.getLongitude(),
            location.getAccuracy(),
            "", // 주소는 나중에 Geocoding으로 추가 가능
            new FirebaseDataManager.SaveCallback() {
                @Override
                public void onSuccess() {
                    Log.d(TAG, "Location saved to Firebase: " + location.getLatitude() + ", " + location.getLongitude());
                }

                @Override
                public void onFailure(String error) {
                    Log.e(TAG, "Failed to save location: " + error);
                }
            }
        );
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
        Log.d(TAG, "LocationService destroyed");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
