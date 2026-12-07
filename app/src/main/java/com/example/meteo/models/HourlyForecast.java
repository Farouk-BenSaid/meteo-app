package com.example.meteo.models;

public class HourlyForecast {

    public final String time;               // example: 2026-12-07T15:00
    public final double temperature;        // always in Celsius
    public final int weatherCode;
    public final boolean isDay;
    public final int precipitationProbability;

    public HourlyForecast(String time, double temperature, int weatherCode,
                          boolean isDay, int precipitationProbability) {
        this.time = time;
        this.temperature = temperature;
        this.weatherCode = weatherCode;
        this.isDay = isDay;
        this.precipitationProbability = precipitationProbability;
    }
}