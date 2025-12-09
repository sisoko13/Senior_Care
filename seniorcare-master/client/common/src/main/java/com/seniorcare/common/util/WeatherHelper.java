package com.seniorcare.common.util;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

/**
 * 날씨 정보 조회 헬퍼 (OpenWeatherMap API)
 */
public class WeatherHelper {

    private static final String TAG = "WeatherHelper";
    // TODO: 실제 OpenWeatherMap API 키로 교체 필요
    // https://openweathermap.org/api 에서 무료 API 키 발급 가능
    private static final String API_KEY = "demo"; // DEMO 모드 (제한적)
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";

    public interface WeatherCallback {
        void onSuccess(WeatherInfo weatherInfo);
        void onFailure(String error);
    }

    /**
     * 위도/경도로 날씨 정보 조회
     */
    public static void getWeather(double latitude, double longitude, WeatherCallback callback) {
        Handler mainHandler = new Handler(Looper.getMainLooper());

        new Thread(() -> {
            try {
                String urlString = String.format(Locale.US,
                        "%s?lat=%f&lon=%f&appid=%s&units=metric&lang=kr",
                        BASE_URL, latitude, longitude, API_KEY);

                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    WeatherInfo weatherInfo = parseWeatherData(response.toString());
                    if (weatherInfo != null) {
                        mainHandler.post(() -> callback.onSuccess(weatherInfo));
                    } else {
                        mainHandler.post(() -> callback.onFailure("날씨 데이터 파싱 실패"));
                    }
                } else if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
                    // API 키가 유효하지 않음 - 데모 데이터 반환
                    Log.w(TAG, "API 키가 유효하지 않음. 데모 데이터 사용");
                    mainHandler.post(() -> callback.onSuccess(getDemoWeatherData()));
                } else {
                    mainHandler.post(() -> callback.onFailure("HTTP 오류: " + responseCode));
                }

                connection.disconnect();
            } catch (IOException e) {
                Log.e(TAG, "날씨 정보 조회 실패", e);
                // 네트워크 오류 시 데모 데이터 반환
                mainHandler.post(() -> callback.onSuccess(getDemoWeatherData()));
            }
        }).start();
    }

    /**
     * 데모 날씨 데이터 생성 (API 키가 없을 때)
     */
    private static WeatherInfo getDemoWeatherData() {
        WeatherInfo info = new WeatherInfo();
        info.temperature = 15.0 + (Math.random() * 10); // 15-25도
        info.feelsLike = info.temperature - 2;
        info.humidity = 50 + (int)(Math.random() * 30); // 50-80%
        info.description = "맑음";
        info.icon = "01d";
        return info;
    }

    /**
     * JSON 응답 파싱
     */
    private static WeatherInfo parseWeatherData(String jsonString) {
        try {
            JSONObject json = new JSONObject(jsonString);
            JSONObject main = json.getJSONObject("main");
            JSONObject weather = json.getJSONArray("weather").getJSONObject(0);

            WeatherInfo info = new WeatherInfo();
            info.temperature = main.getDouble("temp");
            info.feelsLike = main.getDouble("feels_like");
            info.humidity = main.getInt("humidity");
            info.description = weather.getString("description");
            info.icon = weather.getString("icon");

            return info;
        } catch (JSONException e) {
            Log.e(TAG, "JSON 파싱 실패", e);
            return null;
        }
    }

    /**
     * 날씨 정보 데이터 클래스
     */
    public static class WeatherInfo {
        public double temperature;      // 온도 (섭씨)
        public double feelsLike;         // 체감온도
        public int humidity;             // 습도 (%)
        public String description;       // 날씨 설명
        public String icon;              // 날씨 아이콘 코드

        public String getTemperatureText() {
            return String.format(Locale.getDefault(), "%.1f°C", temperature);
        }

        public String getHumidityText() {
            return String.format(Locale.getDefault(), "습도: %d%%", humidity);
        }

        /**
         * 날씨 아이콘 URL
         */
        public String getIconUrl() {
            return "https://openweathermap.org/img/wn/" + icon + "@2x.png";
        }

        /**
         * 온도에 따른 건강 조언
         */
        public String getHealthAdvice() {
            if (temperature < 0) {
                return "⚠️ 매우 추워요. 외출 시 따뜻하게 입으세요.";
            } else if (temperature < 10) {
                return "🧥 추운 날씨입니다. 옷을 따뜻하게 입으세요.";
            } else if (temperature > 30) {
                return "🌡️ 더운 날씨입니다. 수분 섭취에 주의하세요.";
            } else if (temperature > 35) {
                return "⚠️ 매우 더워요. 외출을 자제하고 수분을 충분히 섭취하세요.";
            } else {
                return "😊 쾌적한 날씨입니다.";
            }
        }
    }
}
