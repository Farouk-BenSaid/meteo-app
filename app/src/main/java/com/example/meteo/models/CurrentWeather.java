package com.example.meteo.models;

public class CurrentWeather {

    public final String time;
    public final double temperature;
    public final double apparentTemperature;
    public final double humidity;
    public final double precipitation;
    public final int weatherCode;
    public final boolean isDay;
    public final double pressure;
    public final double windSpeed;
    public final double windDirection;
    public final double uvIndex;
    public final double visibilityMeters;

    public CurrentWeather(String time, double temperature, double apparentTemperature,
                          double humidity, double precipitation, int weatherCode,
                          boolean isDay, double pressure, double windSpeed,
                          double windDirection, double uvIndex, double visibilityMeters) {
        this.time = time;
        this.temperature = temperature;
        this.apparentTemperature = apparentTemperature;
        this.humidity = humidity;
        this.precipitation = precipitation;
        this.weatherCode = weatherCode;
        this.isDay = isDay;
        this.pressure = pressure;
        this.windSpeed = windSpeed;
        this.windDirection = windDirection;
        this.uvIndex = uvIndex;
        this.visibilityMeters = visibilityMeters;
    }
}