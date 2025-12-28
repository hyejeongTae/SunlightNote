package com.sunlightnote.domain.weather;

public class WeatherDto {
    private String main;
    private String icon;
    private double temp;

    public WeatherDto() {
    }

    public WeatherDto(String main, String icon, double temp) {
        this.main = main;
        this.icon = icon;
        this.temp = temp;
    }

    public String getMain() {
        return main;
    }

    public void setMain(String main) {
        this.main = main;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public double getTemp() {
        return temp;
    }

    public void setTemp(double temp) {
        this.temp = temp;
    }
}
