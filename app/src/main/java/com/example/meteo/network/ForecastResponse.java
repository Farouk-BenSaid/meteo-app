package com.example.meteo.network;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ForecastResponse {

    public Current current;
    public Hourly hourly;
    public Daily daily;

    public static class Current {
        public String time;
        @SerializedName("temperature_2m") public double temperature;
        @SerializedName("relative_humidity_2m") public double humidity;
        @SerializedName("apparent_temperature") public double apparentTemperature;
        @SerializedName("is_day") public int isDay;
        public double precipitation;
        @SerializedName("weather_code") public int weatherCode;
        @SerializedName("pressure_msl") public double pressure;
        @SerializedName("wind_speed_10m") public double windSpeed;
        @SerializedName("wind_direction_10m") public double windDirection;
    }

    public static class Hourly {
        public List<String> time;
        @SerializedName("temperature_2m") public List<Double> temperature;
        @SerializedName("weather_code") public List<Integer> weatherCode;
        @SerializedName("precipitation_probability") public List<Integer> precipitationProbability;
        public List<Double> visibility;
        @SerializedName("uv_index") public List<Double> uvIndex;
        @SerializedName("is_day") public List<Integer> isDay;
    }

    public static class Daily {
        public List<String> time;
        @SerializedName("weather_code") public List<Integer> weatherCode;
        @SerializedName("temperature_2m_max") public List<Double> temperatureMax;
        @SerializedName("temperature_2m_min") public List<Double> temperatureMin;
        public List<String> sunrise;
        public List<String> sunset;
        @SerializedName("uv_index_max") public List<Double> uvIndexMax;
        @SerializedName("precipitation_probability_max") public List<Integer> precipitationProbabilityMax;
        @SerializedName("precipitation_sum") public List<Double> precipitationSum;
    }
}