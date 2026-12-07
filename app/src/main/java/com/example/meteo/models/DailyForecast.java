package com.example.meteo.models;

public class DailyForecast {

    public final String date;               // example: 2026-12-07
    public final int weatherCode;
    public final double temperatureMax;
    public final double temperatureMin;
    public final int precipitationProbability;
    public final double uvIndexMax;
    public final double precipitationSum;
    public final String sunrise;
    public final String sunset;

    public DailyForecast(String date, int weatherCode, double temperatureMax,
                         double temperatureMin, int precipitationProbability,
                         double uvIndexMax, double precipitationSum,
                         String sunrise, String sunset) {
        this.date = date;
        this.weatherCode = weatherCode;
        this.temperatureMax = temperatureMax;
        this.temperatureMin = temperatureMin;
        this.precipitationProbability = precipitationProbability;
        this.uvIndexMax = uvIndexMax;
        this.precipitationSum = precipitationSum;
        this.sunrise = sunrise;
        this.sunset = sunset;
    }
}