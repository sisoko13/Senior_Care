package com.seniorcare.common.util;

/**
 * 앱 전역 상수
 */
public final class Constants {

    private Constants() {
        // 인스턴스화 방지
    }

    // ============ SharedPreferences Keys ============
    public static final String PREF_NAME = "senior_care_prefs";
    public static final String PREF_ACCESS_TOKEN = "access_token";
    public static final String PREF_REFRESH_TOKEN = "refresh_token";
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_USER_TYPE = "user_type";
    public static final String PREF_USER_NAME = "user_name";
    public static final String PREF_FCM_TOKEN = "fcm_token";

    // ============ User Types ============
    public static final String USER_TYPE_PARENT = "PARENT";
    public static final String USER_TYPE_CHILD = "CHILD";

    // ============ Alert Types ============
    public static final String ALERT_TYPE_SOS = "SOS";
    public static final String ALERT_TYPE_FALL = "FALL";
    public static final String ALERT_TYPE_INACTIVITY = "INACTIVITY";
    public static final String ALERT_TYPE_ZONE_EXIT = "ZONE_EXIT";
    public static final String ALERT_TYPE_ZONE_ENTER = "ZONE_ENTER";
    public static final String ALERT_TYPE_SMISHING = "SMISHING";
    public static final String ALERT_TYPE_MEDICATION = "MEDICATION_MISSED";
    public static final String ALERT_TYPE_WEATHER = "WEATHER";

    // ============ Notification Channels ============
    public static final String CHANNEL_EMERGENCY = "emergency_channel";
    public static final String CHANNEL_NORMAL = "normal_channel";
    public static final String CHANNEL_MEDICATION = "medication_channel";
    public static final String CHANNEL_LOCATION = "location_channel";

    // ============ Notification IDs ============
    public static final int NOTIFICATION_ID_EMERGENCY = 1001;
    public static final int NOTIFICATION_ID_MEDICATION = 1002;
    public static final int NOTIFICATION_ID_CHECK_IN = 1003;
    public static final int NOTIFICATION_ID_WEATHER = 1004;
    public static final int NOTIFICATION_ID_LOCATION_SERVICE = 2001;
    public static final int NOTIFICATION_ID_SENSOR_SERVICE = 2002;

    // ============ Request Codes ============
    public static final int REQUEST_LOCATION_PERMISSION = 100;
    public static final int REQUEST_SMS_PERMISSION = 101;
    public static final int REQUEST_AUDIO_PERMISSION = 102;
    public static final int REQUEST_NOTIFICATION_PERMISSION = 103;

    // ============ Time Intervals (milliseconds) ============
    public static final long LOCATION_UPDATE_INTERVAL = 30000;  // 30초
    public static final long LOCATION_UPDATE_FASTEST = 10000;   // 10초
    public static final long INACTIVITY_CHECK_INTERVAL = 900000; // 15분
    public static final long WEATHER_CHECK_INTERVAL = 3600000;   // 1시간

    // ============ Sensor Thresholds ============
    public static final float FALL_DETECTION_THRESHOLD = 3.0f;  // 3G
    public static final int FALL_CONFIRMATION_DELAY = 3000;     // 3초
    public static final int SOS_COUNTDOWN_SECONDS = 30;

    // ============ Safe Zone ============
    public static final int MIN_SAFE_ZONE_RADIUS = 50;   // 50m
    public static final int MAX_SAFE_ZONE_RADIUS = 1000; // 1km
    public static final int DEFAULT_SAFE_ZONE_RADIUS = 100;

    // ============ Weather Thresholds ============
    public static final int PM25_BAD_THRESHOLD = 75;     // 미세먼지 나쁨
    public static final int PM10_BAD_THRESHOLD = 150;    // 초미세먼지 매우나쁨
    public static final int COLD_TEMPERATURE_THRESHOLD = -12;  // 한파
    public static final int HEAT_TEMPERATURE_THRESHOLD = 33;   // 폭염
}
