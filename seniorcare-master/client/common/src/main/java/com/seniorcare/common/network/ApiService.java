package com.seniorcare.common.network;

import com.seniorcare.common.network.request.LoginRequest;
import com.seniorcare.common.network.request.RegisterRequest;
import com.seniorcare.common.network.request.LocationRequest;
import com.seniorcare.common.network.request.AlertRequest;
import com.seniorcare.common.network.request.LinkParentRequest;
import com.seniorcare.common.network.response.ApiResponse;
import com.seniorcare.common.network.response.AuthResponse;
import com.seniorcare.common.network.response.UserResponse;
import com.seniorcare.common.network.response.LocationResponse;
import com.seniorcare.common.network.response.LinkParentResponse;
import com.seniorcare.common.network.response.SafeZoneResponse;
import com.seniorcare.common.network.response.AlertResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * REST API 인터페이스
 */
public interface ApiService {

    // ============ 인증 API ============

    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("auth/refresh")
    Call<ApiResponse<AuthResponse>> refreshToken(@Body String refreshToken);

    @POST("auth/logout")
    Call<ApiResponse<Void>> logout(@Header("Authorization") String token);

    // ============ 사용자 API ============

    @GET("users/me")
    Call<ApiResponse<UserResponse>> getProfile(@Header("Authorization") String token);

    @PUT("users/me")
    Call<ApiResponse<UserResponse>> updateProfile(
            @Header("Authorization") String token,
            @Body UserResponse request
    );

    // ============ 위치 API ============

    @POST("locations")
    Call<ApiResponse<LocationResponse>> sendLocation(
            @Header("Authorization") String token,
            @Body LocationRequest request
    );

    @GET("locations/{parentId}/current")
    Call<ApiResponse<LocationResponse>> getCurrentLocation(
            @Header("Authorization") String token,
            @Path("parentId") String parentId
    );

    @GET("locations/{parentId}/latest")
    Call<LocationResponse> getLatestLocation(@Path("parentId") long parentId);

    // ============ 안전구역 API ============

    @GET("safe-zones/{parentId}")
    Call<SafeZoneResponse> getSafeZones(@Path("parentId") long parentId);

    // ============ 알림 API ============

    @POST("alerts/emergency")
    Call<ApiResponse<Void>> sendEmergencyAlert(
            @Header("Authorization") String token,
            @Body AlertRequest request
    );

    @GET("alerts/{alertId}")
    Call<AlertResponse> getAlertDetail(@Path("alertId") long alertId);

    @PUT("alerts/{alertId}/resolve")
    Call<Void> resolveAlert(@Path("alertId") long alertId);

    // ============ 부모-자녀 연결 API ============

    @POST("family/link")
    Call<LinkParentResponse> linkParent(@Body LinkParentRequest request);

    // ============ 복약 API ============

    @GET("medications/today")
    Call<ApiResponse<Object>> getTodayMedications(@Header("Authorization") String token);

    @POST("medications/{medicationId}/take")
    Call<ApiResponse<Object>> takeMedication(
            @Header("Authorization") String token,
            @Path("medicationId") String medicationId,
            @Body Object request
    );

    // ============ 체크인 API ============

    @POST("check-ins/respond")
    Call<ApiResponse<Object>> respondCheckIn(
            @Header("Authorization") String token,
            @Body Object request
    );
}
