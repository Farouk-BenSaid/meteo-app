package com.example.meteo.models;

import java.util.List;

/** Everything the screens need, already cleaned up. */
public class WeatherData {

    public final SavedLocation location;
    public final CurrentWeather current;
    public final List<HourlyForecast> hourly;
    public final List<DailyForecast> daily;
    public final long fetchedAtMillis;
    public boolean offline = false;         // true when this came from the saved cache

    public WeatherData(SavedLocation location, CurrentWeather current,
                       List<HourlyForecast> hourly, List<DailyForecast> daily,
                       long fetchedAtMillis) {
        this.location = location;
        this.current = current;
        this.hourly = hourly;
        this.daily = daily;
        this.fetchedAtMillis = fetchedAtMillis;
    }
}