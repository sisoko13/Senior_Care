package com.seniorcare.common.network.response;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * 에어코리아 대기질 API 응답 모델
 */
public class AirQualityResponse {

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
        @SerializedName("totalCount")
        private int totalCount;

        @SerializedName("items")
        private List<AirQualityItem> items;

        @SerializedName("pageNo")
        private int pageNo;

        @SerializedName("numOfRows")
        private int numOfRows;

        public int getTotalCount() {
            return totalCount;
        }

        public List<AirQualityItem> getItems() {
            return items;
        }

        public int getPageNo() {
            return pageNo;
        }

        public int getNumOfRows() {
            return numOfRows;
        }
    }

    /**
     * 대기질 측정 데이터 항목
     */
    public static class AirQualityItem {
        // 측정 일시
        @SerializedName("dataTime")
        private String dataTime;

        // 측정소명
        @SerializedName("stationName")
        private String stationName;

        // 시도명
        @SerializedName("sidoName")
        private String sidoName;

        // 미세먼지(PM10) 농도 (μg/m³)
        @SerializedName("pm10Value")
        private String pm10Value;

        // 초미세먼지(PM2.5) 농도 (μg/m³)
        @SerializedName("pm25Value")
        private String pm25Value;

        // 오존(O3) 농도 (ppm)
        @SerializedName("o3Value")
        private String o3Value;

        // 이산화질소(NO2) 농도 (ppm)
        @SerializedName("no2Value")
        private String no2Value;

        // 일산화탄소(CO) 농도 (ppm)
        @SerializedName("coValue")
        private String coValue;

        // 아황산가스(SO2) 농도 (ppm)
        @SerializedName("so2Value")
        private String so2Value;

        // 통합대기환경지수 (CAI)
        @SerializedName("khaiValue")
        private String khaiValue;

        // 통합대기환경지수 등급 (1:좋음, 2:보통, 3:나쁨, 4:매우나쁨)
        @SerializedName("khaiGrade")
        private String khaiGrade;

        // PM10 등급
        @SerializedName("pm10Grade")
        private String pm10Grade;

        // PM2.5 등급
        @SerializedName("pm25Grade")
        private String pm25Grade;

        // O3 등급
        @SerializedName("o3Grade")
        private String o3Grade;

        // Getters
        public String getDataTime() {
            return dataTime;
        }

        public String getStationName() {
            return stationName;
        }

        public String getSidoName() {
            return sidoName;
        }

        public int getPm10Value() {
            try {
                return Integer.parseInt(pm10Value);
            } catch (Exception e) {
                return -1;
            }
        }

        public int getPm25Value() {
            try {
                return Integer.parseInt(pm25Value);
            } catch (Exception e) {
                return -1;
            }
        }

        public String getO3Value() {
            return o3Value;
        }

        public String getNo2Value() {
            return no2Value;
        }

        public String getCoValue() {
            return coValue;
        }

        public String getSo2Value() {
            return so2Value;
        }

        public int getKhaiValue() {
            try {
                return Integer.parseInt(khaiValue);
            } catch (Exception e) {
                return -1;
            }
        }

        public int getKhaiGrade() {
            try {
                return Integer.parseInt(khaiGrade);
            } catch (Exception e) {
                return 0;
            }
        }

        public int getPm10Grade() {
            try {
                return Integer.parseInt(pm10Grade);
            } catch (Exception e) {
                return 0;
            }
        }

        public int getPm25Grade() {
            try {
                return Integer.parseInt(pm25Grade);
            } catch (Exception e) {
                return 0;
            }
        }

        /**
         * PM10 등급 텍스트 반환
         */
        public String getPm10GradeText() {
            return getGradeText(getPm10Grade());
        }

        /**
         * PM2.5 등급 텍스트 반환
         */
        public String getPm25GradeText() {
            return getGradeText(getPm25Grade());
        }

        /**
         * 통합대기환경지수 등급 텍스트 반환
         */
        public String getKhaiGradeText() {
            return getGradeText(getKhaiGrade());
        }

        private String getGradeText(int grade) {
            switch (grade) {
                case 1:
                    return "좋음";
                case 2:
                    return "보통";
                case 3:
                    return "나쁨";
                case 4:
                    return "매우나쁨";
                default:
                    return "알 수 없음";
            }
        }

        /**
         * 알림이 필요한 수준인지 확인 (나쁨 이상)
         */
        public boolean needsAlert() {
            return getPm10Grade() >= 3 || getPm25Grade() >= 3 || getKhaiGrade() >= 3;
        }

        /**
         * 긴급 알림이 필요한 수준인지 확인 (매우나쁨)
         */
        public boolean needsUrgentAlert() {
            return getPm10Grade() >= 4 || getPm25Grade() >= 4 || getKhaiGrade() >= 4;
        }
    }
}
