package com.sunlightnote.domain.weather;

public interface WeatherService {

    WeatherDto getCurrentWeather(double lat, double lon);

}
