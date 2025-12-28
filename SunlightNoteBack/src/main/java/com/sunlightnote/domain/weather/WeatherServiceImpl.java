package com.sunlightnote.domain.weather;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WeatherServiceImpl implements WeatherService {

    private final RestTemplate restTemplate;

    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.url}")
    private String apiUrl;

    public WeatherServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public WeatherDto getCurrentWeather(double lat, double lon) {
        String url = String.format(
                "%s?lat=%f&lon=%f&appid=%s&units=metric&lang=kr",
                apiUrl, lat, lon, apiKey);

        Map<String, Object> response;
        try {
            response = restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("날씨 정보를 가져올 수 없습니다. 위도/경도 값을 확인해주세요.", e);
        }

        if (response == null) {
            throw new IllegalArgumentException("날씨 정보를 가져올 수 없습니다.");
        }

        WeatherDto dto = new WeatherDto();

        // 기온
        Object mainObj = response.get("main");
        if (mainObj instanceof Map) {
            Map<String, Object> main = (Map<String, Object>) mainObj;

            Object tempObj = main.get("temp");

            if (tempObj instanceof Number) {
                dto.setTemp(((Number) tempObj).doubleValue());
            }
        }

        // main, icon
        Object weatherObj = response.get("weather");
        if (weatherObj instanceof List) {
            List<?> weathers = (List<?>) weatherObj;
            if (!weathers.isEmpty() && weathers.get(0) instanceof Map) {
                Map<String, Object> w = (Map<String, Object>) weathers.get(0);

                Object mainStr = w.get("main");
                Object iconStr = w.get("icon");

                if (mainStr instanceof String) {
                    dto.setMain((String) mainStr);
                }
                if (iconStr instanceof String) {
                    dto.setIcon((String) iconStr);
                }
            }
        }

        return dto;
    }
}
