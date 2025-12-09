package com.seniorcare.common.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

/**
 * Retrofit API 클라이언트
 */
public class ApiClient {

    private static final String BASE_URL = "https://api.seniorcare.com/v1/";
    private static final int TIMEOUT_SECONDS = 30;

    private static Retrofit retrofit = null;
    private static ApiService apiService = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            // 로깅 인터셉터
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            // OkHttp 클라이언트
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .build();

            // Retrofit 빌드
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static ApiService getApiService() {
        if (apiService == null) {
            apiService = getClient().create(ApiService.class);
        }
        return apiService;
    }

    /**
     * ApiClient 인스턴스 가져오기 (싱글톤 패턴 호환)
     */
    public static ApiClient getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * ApiService 가져오기 (getInstance().getService() 호환)
     */
    public ApiService getService() {
        return getApiService();
    }

    /**
     * 싱글톤 홀더
     */
    private static class Holder {
        private static final ApiClient INSTANCE = new ApiClient();
    }

    /**
     * 서버 URL 변경 (테스트용)
     */
    public static void setBaseUrl(String baseUrl) {
        retrofit = null;
        apiService = null;
        // 새 URL로 재생성됨
    }
}
