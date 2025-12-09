package com.seniorcare.common.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences 관리 유틸리티
 */
public class PreferenceManager {

    private static PreferenceManager instance;
    private final SharedPreferences prefs;

    private PreferenceManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized PreferenceManager getInstance(Context context) {
        if (instance == null) {
            instance = new PreferenceManager(context);
        }
        return instance;
    }

    // ============ Token Management ============

    public void saveTokens(String accessToken, String refreshToken) {
        prefs.edit()
                .putString(Constants.PREF_ACCESS_TOKEN, accessToken)
                .putString(Constants.PREF_REFRESH_TOKEN, refreshToken)
                .apply();
    }

    public String getAccessToken() {
        return prefs.getString(Constants.PREF_ACCESS_TOKEN, null);
    }

    public String getRefreshToken() {
        return prefs.getString(Constants.PREF_REFRESH_TOKEN, null);
    }

    public String getAuthHeader() {
        String token = getAccessToken();
        return token != null ? "Bearer " + token : null;
    }

    public boolean isLoggedIn() {
        return getAccessToken() != null;
    }

    // ============ User Info ============

    public void saveUserInfo(String userId, String userType, String userName) {
        prefs.edit()
                .putString(Constants.PREF_USER_ID, userId)
                .putString(Constants.PREF_USER_TYPE, userType)
                .putString(Constants.PREF_USER_NAME, userName)
                .apply();
    }

    public String getUserId() {
        return prefs.getString(Constants.PREF_USER_ID, null);
    }

    public String getUserType() {
        return prefs.getString(Constants.PREF_USER_TYPE, null);
    }

    public String getUserName() {
        return prefs.getString(Constants.PREF_USER_NAME, null);
    }

    public boolean isParentUser() {
        return Constants.USER_TYPE_PARENT.equals(getUserType());
    }

    public boolean isChildUser() {
        return Constants.USER_TYPE_CHILD.equals(getUserType());
    }

    // ============ FCM Token ============

    public void saveFcmToken(String token) {
        prefs.edit()
                .putString(Constants.PREF_FCM_TOKEN, token)
                .apply();
    }

    public String getFcmToken() {
        return prefs.getString(Constants.PREF_FCM_TOKEN, null);
    }

    // ============ Generic Methods ============

    public void putString(String key, String value) {
        prefs.edit().putString(key, value).apply();
    }

    public String getString(String key, String defaultValue) {
        return prefs.getString(key, defaultValue);
    }

    public void putInt(String key, int value) {
        prefs.edit().putInt(key, value).apply();
    }

    public int getInt(String key, int defaultValue) {
        return prefs.getInt(key, defaultValue);
    }

    public void putBoolean(String key, boolean value) {
        prefs.edit().putBoolean(key, value).apply();
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return prefs.getBoolean(key, defaultValue);
    }

    public void putLong(String key, long value) {
        prefs.edit().putLong(key, value).apply();
    }

    public long getLong(String key, long defaultValue) {
        return prefs.getLong(key, defaultValue);
    }

    // Aliases for compatibility
    public void setString(String key, String value) {
        putString(key, value);
    }

    public void setBoolean(String key, boolean value) {
        putBoolean(key, value);
    }

    public void setLong(String key, long value) {
        putLong(key, value);
    }

    public void remove(String key) {
        prefs.edit().remove(key).apply();
    }

    // ============ Clear ============

    public void logout() {
        prefs.edit()
                .remove(Constants.PREF_ACCESS_TOKEN)
                .remove(Constants.PREF_REFRESH_TOKEN)
                .remove(Constants.PREF_USER_ID)
                .remove(Constants.PREF_USER_TYPE)
                .remove(Constants.PREF_USER_NAME)
                .apply();
    }

    public void clearAll() {
        prefs.edit().clear().apply();
    }
}
