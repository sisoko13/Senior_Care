package com.seniorcare.common.network.response;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * 기상청 단기예보 API 응답 모델
 */
public class WeatherResponse {

    @SerializedName("response")
    private Response response;

    public Response getResponse() {
        return response;
    }

    public static class Response {
        @SerializedName("header")
        private Header header;

        @SerializedName("body")
        private Body body;

        public Header getHeader() {
            return header;
        }

        public Body getBody() {
            return body;
        }
    }

    public static class Header {
        @SerializedName("resultCode")
        private String resultCode;

        @SerializedName("resultMsg")
        private String resultMsg;

        public String getResultCode() {
            return resultCode;
        }

        public String getResultMsg() {
            return resultMsg;
        }

        public boolean isSuccess() {
            return "00".equals(resultCode);
        }
    }

    public static class Body {
        @SerializedName("dataType")
        private String dataType;

        @SerializedName("items")
        private Items items;

        @SerializedName("pageNo")
        private int pageNo;

        @SerializedName("numOfRows")
        private int numOfRows;

        @SerializedName("totalCount")
        private int totalCount;

        public String getDataType() {
            return dataType;
        }

        public Items getItems() {
            return items;
        }

        public int getPageNo() {
            return pageNo;
        }

        public int getNumOfRows() {
            return numOfRows;
        }

        public int getTotalCount() {
            return totalCount;
        }
    }

    public static class Items {
        @SerializedName("item")
        private List<WeatherItem> item;

        public List<WeatherItem> getItem() {
            return item;
        }
    }

    /**
     * 기상 예보 데이터 항목
     */
    public static class WeatherItem {
        // 발표일자
        @SerializedName("baseDate")
        private String baseDate;

        // 발표시각
        @SerializedName("baseTime")
        private String baseTime;

        // 자료구분코드 (카테고리)
        @SerializedName("category")
        private String category;

        // 예보일자
        @SerializedName("fcstDate")
        private String fcstDate;

        // 예보시각
        @SerializedName("fcstTime")
        private String fcstTime;

        // 예보값
        @SerializedName("fcstValue")
        private String fcstValue;

        // 예보지점 X 좌표
        @SerializedName("nx")
        private int nx;

        // 예보지점 Y 좌표
        @SerializedName("ny")
        private int ny;

        // Getters
        public String getBaseDate() {
            return baseDate;
        }

        public String getBaseTime() {
            return baseTime;
        }

        public String getCategory() {
            return category;
        }

        public String getFcstDate() {
            return fcstDate;
        }

        public String getFcstTime() {
            return fcstTime;
        }

        public String getFcstValue() {
            return fcstValue;
        }

        public int getNx() {
            return nx;
        }

        public int getNy() {
            return ny;
        }

        /**
         * 카테고리별 데이터 파싱
         */
        public Object getParsedValue() {
            switch (category) {
                // 기온 (℃)
                case "T1H":   // 기온 (초단기실황)
                case "TMP":   // 1시간 기온
                case "TMN":   // 일 최저기온
                case "TMX":   // 일 최고기온
                    return Double.parseDouble(fcstValue);

                // 강수확률 (%)
                case "POP":
                    return Integer.parseInt(fcstValue);

                // 강수량 (mm)
                case "RN1":   // 1시간 강수량
                case "PCP":   // 강수량
                    return fcstValue.equals("강수없음") ? 0.0 : parseRainfall(fcstValue);

                // 습도 (%)
                case "REH":
                    return Integer.parseInt(fcstValue);

                // 풍속 (m/s)
                case "WSD":
                    return Double.parseDouble(fcstValue);

                // 하늘상태 (코드값)
                case "SKY":
                    return Integer.parseInt(fcstValue); // 1:맑음, 3:구름많음, 4:흐림

                // 강수형태 (코드값)
                case "PTY":
                    return Integer.parseInt(fcstValue); // 0:없음, 1:비, 2:비/눈, 3:눈, 4:소나기

                default:
                    return fcstValue;
            }
        }

        private double parseRainfall(String value) {
            if (value.equals("강수없음")) return 0.0;
            if (value.endsWith("mm 미만")) return 0.1;
            if (value.endsWith("mm 이상")) {
                return Double.parseDouble(value.replace("mm 이상", "").trim());
            }
            return Double.parseDouble(value.replace("mm", "").trim());
        }
    }

    /**
     * 카테고리 코드 정의
     */
    public static class Category {
        // 초단기실황
        public static final String T1H = "T1H";  // 기온 (℃)
        public static final String RN1 = "RN1";  // 1시간 강수량 (mm)
        public static final String UUU = "UUU";  // 동서바람성분 (m/s)
        public static final String VVV = "VVV";  // 남북바람성분 (m/s)
        public static final String REH = "REH";  // 습도 (%)
        public static final String PTY = "PTY";  // 강수형태 (코드값)
        public static final String VEC = "VEC";  // 풍향 (deg)
        public static final String WSD = "WSD";  // 풍속 (m/s)

        // 초단기예보 & 단기예보
        public static final String POP = "POP";  // 강수확률 (%)
        public static final String PCP = "PCP";  // 강수량 (mm)
        public static final String SKY = "SKY";  // 하늘상태 (코드값)
        public static final String TMP = "TMP";  // 1시간 기온 (℃)
        public static final String TMN = "TMN";  // 일 최저기온 (℃)
        public static final String TMX = "TMX";  // 일 최고기온 (℃)
        public static final String WAV = "WAV";  // 파고 (M)
    }

    /**
     * 강수형태 코드
     */
    public static class PrecipitationType {
        public static final int NONE = 0;      // 없음
        public static final int RAIN = 1;      // 비
        public static final int RAIN_SNOW = 2; // 비/눈
        public static final int SNOW = 3;      // 눈
        public static final int SHOWER = 4;    // 소나기
    }

    /**
     * 하늘상태 코드
     */
    public static class SkyCondition {
        public static final int CLEAR = 1;      // 맑음
        public static final int PARTLY_CLOUDY = 3; // 구름많음
        public static final int CLOUDY = 4;     // 흐림
    }
}
