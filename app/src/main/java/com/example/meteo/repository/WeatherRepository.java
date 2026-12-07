package com.example.meteo.repository;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.meteo.R;
import com.example.meteo.models.CurrentWeather;
import com.example.meteo.models.DailyForecast;
import com.example.meteo.models.HourlyForecast;
import com.example.meteo.models.SavedLocation;
import com.example.meteo.models.WeatherData;
import com.example.meteo.network.ForecastResponse;
import com.example.meteo.network.RetrofitClient;
import com.example.meteo.network.WeatherApi;
import com.example.meteo.utils.PreferencesManager;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Single source of weather data:
 * memory (fresh for 10 min) -> internet -> saved cache if the internet fails.
 */
public class WeatherRepository {

    private static final long FRESH_MS = 10 * 60 * 1000L;

    private static final String CURRENT_VARS =
            "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,"
                    + "precipitation,weather_code,pressure_msl,wind_speed_10m,wind_direction_10m";
    private static final String HOURLY_VARS =
            "temperature_2m,weather_code,precipitation_probability,visibility,uv_index,is_day";
    private static final String DAILY_VARS =
            "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,"
                    + "uv_index_max,precipitation_probability_max,precipitation_sum";

    private static WeatherRepository instance;

    private final Context appContext;
    private final WeatherApi api = RetrofitClient.getWeatherApi();
    private final PreferencesManager prefs;
    private final Gson gson = new Gson();

    private WeatherData memoryData;
    private String memoryKey;

    private WeatherRepository(Context context) {
        appContext = context.getApplicationContext();
        prefs = new PreferencesManager(appContext);
    }

    public static synchronized WeatherRepository getInstance(Context context) {
        if (instance == null) {
            instance = new WeatherRepository(context);
        }
        return instance;
    }

    public void getWeather(SavedLocation location, boolean force,
                           RepositoryCallback<WeatherData> callback) {
        String key = location.getKey();
        long now = System.currentTimeMillis();

        // 1. Fresh data already in memory
        if (!force && memoryData != null && key.equals(memoryKey)
                && now - memoryData.fetchedAtMillis < FRESH_MS) {
            callback.onSuccess(memoryData);
            return;
        }

        // 2. Ask the internet
        api.getForecast(location.getLatitude(), location.getLongitude(),
                        CURRENT_VARS, HOURLY_VARS, DAILY_VARS, "auto", 7)
                .enqueue(new Callback<ForecastResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<ForecastResponse> call,
                                           @NonNull Response<ForecastResponse> response) {
                        ForecastResponse body = response.body();
                        if (response.isSuccessful() && body != null && body.current != null) {
                            long time = System.currentTimeMillis();
                            WeatherData data = map(body, location, time);
                            prefs.saveCache(key, gson.toJson(body), time);
                            memoryData = data;
                            memoryKey = key;
                            callback.onSuccess(data);
                        } else {
                            useCacheOrFail(key, location, callback,
                                    appContext.getString(R.string.error_server, response.code()));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ForecastResponse> call,
                                          @NonNull Throwable t) {
                        useCacheOrFail(key, location, callback,
                                appContext.getString(R.string.error_no_internet));
                    }
                });
    }

    /** If the internet failed, show the last saved weather (marked "offline"). */
    private void useCacheOrFail(String key, SavedLocation location,
                                RepositoryCallback<WeatherData> callback, String errorMessage) {
        String json = prefs.getCacheJson(key);
        if (json != null) {
            try {
                ForecastResponse cached = gson.fromJson(json, ForecastResponse.class);
                if (cached != null && cached.current != null) {
                    WeatherData data = map(cached, location, prefs.getCacheTime(key));
                    data.offline = true;
                    callback.onSuccess(data);
                    return;
                }
            } catch (RuntimeException ignored) {
                // corrupted cache: fall through to the error
            }
        }
        callback.onError(errorMessage);
    }

    // ---------- Conversion from the JSON model to our clean models ----------

    private WeatherData map(ForecastResponse r, SavedLocation location, long fetchedAt) {
        ForecastResponse.Current c = r.current;
        ForecastResponse.Hourly h = r.hourly;
        ForecastResponse.Daily d = r.daily;

        int hourIndex = (h != null && h.time != null) ? findHourIndex(c.time, h.time) : 0;

        CurrentWeather current = new CurrentWeather(
                c.time, c.temperature, c.apparentTemperature, c.humidity, c.precipitation,
                c.weatherCode, c.isDay == 1, c.pressure, c.windSpeed, c.windDirection,
                h == null ? 0 : doubleAt(h.uvIndex, hourIndex, 0),
                h == null ? 10000 : doubleAt(h.visibility, hourIndex, 10000));

        List<HourlyForecast> hourly = new ArrayList<>();
        if (h != null && h.time != null) {
            int end = Math.min(h.time.size(), hourIndex + 24);
            for (int i = hourIndex; i < end; i++) {
                hourly.add(new HourlyForecast(
                        h.time.get(i),
                        doubleAt(h.temperature, i, 0),
                        intAt(h.weatherCode, i, 0),
                        intAt(h.isDay, i, 1) == 1,
                        intAt(h.precipitationProbability, i, 0)));
            }
        }

        List<DailyForecast> daily = new ArrayList<>();
        if (d != null && d.time != null) {
            for (int i = 0; i < d.time.size(); i++) {
                daily.add(new DailyForecast(
                        d.time.get(i),
                        intAt(d.weatherCode, i, 0),
                        doubleAt(d.temperatureMax, i, 0),
                        doubleAt(d.temperatureMin, i, 0),
                        intAt(d.precipitationProbabilityMax, i, 0),
                        doubleAt(d.uvIndexMax, i, 0),
                        doubleAt(d.precipitationSum, i, 0),
                        stringAt(d.sunrise, i),
                        stringAt(d.sunset, i)));
            }
        }

        return new WeatherData(location, current, hourly, daily, fetchedAt);
    }

    /** Finds the hourly entry that matches the current hour. */
    private int findHourIndex(String currentTime, List<String> times) {
        if (currentTime == null || currentTime.length() < 13) {
            return 0;
        }
        String prefix = currentTime.substring(0, 13); // "2026-12-07T15"
        for (int i = 0; i < times.size(); i++) {
            if (times.get(i) != null && times.get(i).startsWith(prefix)) {
                return i;
            }
        }
        return 0;
    }

    private static double doubleAt(List<Double> list, int index, double fallback) {
        if (list == null || index < 0 || index >= list.size() || list.get(index) == null) {
            return fallback;
        }
        return list.get(index);
    }

    private static int intAt(List<Integer> list, int index, int fallback) {
        if (list == null || index < 0 || index >= list.size() || list.get(index) == null) {
            return fallback;
        }
        return list.get(index);
    }

    private static String stringAt(List<String> list, int index) {
        if (list == null || index < 0 || index >= list.size()) {
            return null;
        }
        return list.get(index);
    }
}