package com.seniorcare.child.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.seniorcare.common.util.PreferenceManager;

/**
 * 부팅 완료 리시버
 * - 기기 재부팅 후 필요한 초기화 수행
 */
public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "BootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (Intent.ACTION_BOOT_COMPLETED.equals(action) ||
                Intent.ACTION_LOCKED_BOOT_COMPLETED.equals(action) ||
                "android.intent.action.QUICKBOOT_POWERON".equals(action)) {

            Log.d(TAG, "Boot completed");

            PreferenceManager preferenceManager = PreferenceManager.getInstance(context);

            // 로그인 상태 확인
            if (!preferenceManager.isLoggedIn()) {
                Log.d(TAG, "User not logged in, no initialization needed");
                return;
            }

            // Child 앱은 별도 백그라운드 서비스가 없으므로
            // FCM 수신 대기만 하면 됨 (자동으로 시작됨)
            Log.d(TAG, "Child app initialized after boot");
        }
    }
}
