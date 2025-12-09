package com.seniorcare.common.network;

import com.seniorcare.common.network.response.AirQualityResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * 에어코리아 대기오염정보 API 서비스
 * End Point: https://apis.data.go.kr/B552584/ArpltnInforInqireSvc
 */
public interface AirKoreaService {

    /**
     * 측정소별 실시간 측정정보 조회
     *
     * @param serviceKey 인증키 (Decoding)
     * @param stationName 측정소명 (예: 종로구)
     * @param dataTerm 데이터 기간 (DAILY, MONTH, 3MONTH)
     * @param returnType 응답 타입 (json/xml)
     * @param numOfRows 한 페이지 결과 수
     * @param pageNo 페이지 번호
     * @param ver 버전 (1.0 권장)
     */
    @GET("getMsrstnAcctoRltmMesureDnsty")
    Call<AirQualityResponse> getRealtimeAirQuality(
            @Query("serviceKey") String serviceKey,
            @Query("stationName") String stationName,
            @Query("dataTerm") String dataTerm,
            @Query("returnType") String returnType,
            @Query("numOfRows") int numOfRows,
            @Query("pageNo") int pageNo,
            @Query("ver") String ver
    );

    /**
     * 시도별 실시간 측정정보 조회
     *
     * @param serviceKey 인증키
     * @param sidoName 시도명 (서울, 부산, 대구 등)
     * @param returnType 응답 타입
     * @param numOfRows 한 페이지 결과 수
     * @param pageNo 페이지 번호
     * @param ver 버전
     */
    @GET("getCtprvnRltmMesureDnsty")
    Call<AirQualityResponse> getSidoAirQuality(
            @Query("serviceKey") String serviceKey,
            @Query("sidoName") String sidoName,
            @Query("returnType") String returnType,
            @Query("numOfRows") int numOfRows,
            @Query("pageNo") int pageNo,
            @Query("ver") String ver
    );

    /**
     * 통합대기환경지수 나쁨 이상 측정소 목록 조회
     */
    @GET("getUnityAirEnvrnIdexSnstiveAboveMsrstnList")
    Call<AirQualityResponse> getBadAirQualityStations(
            @Query("serviceKey") String serviceKey,
            @Query("returnType") String returnType
    );

    /**
     * 대기질 예보통보 조회 (미세먼지/오존 예보)
     *
     * @param searchDate 조회날짜 (YYYY-MM-DD)
     * @param informCode 통보코드 (PM10, PM25, O3)
     */
    @GET("getMinuDustFrcstDspth")
    Call<AirQualityResponse> getAirForecast(
            @Query("serviceKey") String serviceKey,
            @Query("searchDate") String searchDate,
            @Query("informCode") String informCode,
            @Query("returnType") String returnType,
            @Query("numOfRows") int numOfRows,
            @Query("pageNo") int pageNo
    );
}
