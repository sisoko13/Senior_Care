package com.seniorcare.common.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * 에어코리아 API 클라이언트
 */
public class AirKoreaClient {

    private static final String BASE_URL = "https://apis.data.go.kr/B552584/ArpltnInforInqireSvc/";

    // API 키 (Decoding)
    public static final String API_KEY = "xHGx4P15GgATiOVRGyyytCwIyrAlPUrOh292IXsZYerAtM8a7a4Zq4eCqy1seWU5mswewCeoAMw/A5W+9xATIQ==";

    private static AirKoreaClient instance;
    private final AirKoreaService airKoreaService;

    private AirKoreaClient() {
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(loggingInterceptor)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        airKoreaService = retrofit.create(AirKoreaService.class);
    }

    public static synchronized AirKoreaClient getInstance() {
        if (instance == null) {
            instance = new AirKoreaClient();
        }
        return instance;
    }

    public AirKoreaService getService() {
        return airKoreaService;
    }
}
