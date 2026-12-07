package com.example.meteo.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {

    private static final String WEATHER_BASE_URL = "https://api.open-meteo.com/";
    private static final String GEOCODING_BASE_URL = "https://geocoding-api.open-meteo.com/";

    private static OkHttpClient httpClient;
    private static WeatherApi weatherApi;
    private static GeocodingApi geocodingApi;

    private RetrofitClient() {
    }

    private static synchronized OkHttpClient getHttpClient() {
        if (httpClient == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BASIC); // logs the URL only
            httpClient = new OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .addInterceptor(logging)
                    .build();
        }
        return httpClient;
    }

    private static Retrofit build(String baseUrl) {
        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(getHttpClient())
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    public static synchronized WeatherApi getWeatherApi() {
        if (weatherApi == null) {
            weatherApi = build(WEATHER_BASE_URL).create(WeatherApi.class);
        }
        return weatherApi;
    }

    public static synchronized GeocodingApi getGeocodingApi() {
        if (geocodingApi == null) {
            geocodingApi = build(GEOCODING_BASE_URL).create(GeocodingApi.class);
        }
        return geocodingApi;
    }
}