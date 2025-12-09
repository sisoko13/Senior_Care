package com.seniorcare.parent.receiver;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.core.app.ActivityCompat;

import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.service.FallDetectionService;
import com.seniorcare.parent.service.LocationService;

/**
 * 부팅 완료 리시버
 * - 기기 재부팅 후 서비스 자동 시작
 */
public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "BootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (Intent.ACTION_BOOT_COMPLETED.equals(action) ||
                Intent.ACTION_LOCKED_BOOT_COMPLETED.equals(action) ||
                "android.intent.action.QUICKBOOT_POWERON".equals(action)) {

            Log.d(TAG, "Boot completed, starting services...");

            PreferenceManager preferenceManager = PreferenceManager.getInstance(context);

            // 로그인 상태 확인
            if (!preferenceManager.isLoggedIn()) {
                Log.d(TAG, "User not logged in, skipping service start");
                return;
            }

            // 위치 서비스 시작 (권한 체크 추가)
            if (preferenceManager.getBoolean("location_sharing_enabled", true)) {
                if (hasLocationPermissions(context)) {
                    startLocationService(context);
                } else {
                    Log.w(TAG, "Location permissions not granted, skipping LocationService start");
                }
            }

            // 낙상 감지 서비스 시작 (권한 체크 추가)
            if (preferenceManager.getBoolean("fall_detection_enabled", true)) {
                if (hasSensorPermissions(context)) {
                    startFallDetectionService(context);
                } else {
                    Log.w(TAG, "Sensor permissions not granted, skipping FallDetectionService start");
                }
            }

            Log.d(TAG, "Services started successfully");
        }
    }

    /**
     * 위치 권한 체크
     */
    private boolean hasLocationPermissions(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+에서는 BACKGROUND_LOCATION도 필요
            return ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED &&
                   ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
        } else {
            return ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
        }
    }

    /**
     * 센서 권한 체크
     */
    private boolean hasSensorPermissions(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+에서는 ACTIVITY_RECOGNITION 권한 필요
            return ActivityCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true; // Android 10 미만에서는 권한 불필요
    }

    private void startLocationService(Context context) {
        Intent serviceIntent = new Intent(context, LocationService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }
    }

    private void startFallDetectionService(Context context) {
        Intent serviceIntent = new Intent(context, FallDetectionService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }
    }
}
