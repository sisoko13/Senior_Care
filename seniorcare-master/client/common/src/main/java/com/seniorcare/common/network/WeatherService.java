package com.seniorcare.common.network;

import com.seniorcare.common.network.response.WeatherResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * 기상청 단기예보 조회 서비스
 * End Point: https://apis.data.go.kr/1360000/VilageFcstInfoService_2.0
 */
public interface WeatherService {

    /**
     * 초단기실황조회
     * - 실시간 기상 관측 데이터 (기온, 습도, 강수량 등)
     *
     * @param serviceKey 인증키 (Decoding)
     * @param numOfRows 한 페이지 결과 수
     * @param pageNo 페이지 번호
     * @param dataType 응답 자료 형식 (JSON/XML)
     * @param base_date 발표일자 (YYYYMMDD)
     * @param base_time 발표시각 (HHMM) - 매시각 40분에 생성, 10분마다 최신
     * @param nx 예보지점 X 좌표
     * @param ny 예보지점 Y 좌표
     */
    @GET("getUltraSrtNcst")
    Call<WeatherResponse> getUltraShortNowcast(
            @Query("serviceKey") String serviceKey,
            @Query("numOfRows") int numOfRows,
            @Query("pageNo") int pageNo,
            @Query("dataType") String dataType,
            @Query("base_date") String base_date,
            @Query("base_time") String base_time,
            @Query("nx") int nx,
            @Query("ny") int ny
    );

    /**
     * 초단기예보조회
     * - 발표 시각 기준 +6시간까지 예보 (1시간 단위)
     * - 매시각 45분에 생성
     *
     * @param serviceKey 인증키
     * @param numOfRows 한 페이지 결과 수
     * @param pageNo 페이지 번호
     * @param dataType 응답 자료 형식
     * @param base_date 발표일자
     * @param base_time 발표시각 (HHMM) - 매시각 30분에 생성
     * @param nx 예보지점 X 좌표
     * @param ny 예보지점 Y 좌표
     */
    @GET("getUltraSrtFcst")
    Call<WeatherResponse> getUltraShortForecast(
            @Query("serviceKey") String serviceKey,
            @Query("numOfRows") int numOfRows,
            @Query("pageNo") int pageNo,
            @Query("dataType") String dataType,
            @Query("base_date") String base_date,
            @Query("base_time") String base_time,
            @Query("nx") int nx,
            @Query("ny") int ny
    );

    /**
     * 단기예보조회
     * - 발표 시각 기준 +3일까지 예보
     * - 0200, 0500, 0800, 1100, 1400, 1700, 2000, 2300 (1일 8회)
     *
     * @param serviceKey 인증키
     * @param numOfRows 한 페이지 결과 수
     * @param pageNo 페이지 번호
     * @param dataType 응답 자료 형식
     * @param base_date 발표일자
     * @param base_time 발표시각
     * @param nx 예보지점 X 좌표
     * @param ny 예보지점 Y 좌표
     */
    @GET("getVilageFcst")
    Call<WeatherResponse> getShortForecast(
            @Query("serviceKey") String serviceKey,
            @Query("numOfRows") int numOfRows,
            @Query("pageNo") int pageNo,
            @Query("dataType") String dataType,
            @Query("base_date") String base_date,
            @Query("base_time") String base_time,
            @Query("nx") int nx,
            @Query("ny") int ny
    );

    /**
     * 예보버전조회
     * - 수정된 예보 버전 파악
     */
    @GET("getFcstVersion")
    Call<WeatherResponse> getForecastVersion(
            @Query("serviceKey") String serviceKey,
            @Query("numOfRows") int numOfRows,
            @Query("pageNo") int pageNo,
            @Query("dataType") String dataType,
            @Query("ftype") String ftype,
            @Query("basedatetime") String basedatetime
    );
}
