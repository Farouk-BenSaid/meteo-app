package com.example.meteo.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.meteo.models.SavedLocation;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class PreferencesManager {

    public static final String UNIT_CELSIUS = "celsius";
    public static final String UNIT_FAHRENHEIT = "fahrenheit";
    public static final String THEME_SYSTEM = "system";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";

    private static final String FILE_NAME = "meteo_prefs";
    private static final String KEY_UNIT = "temperature_unit";
    private static final String KEY_THEME = "theme_mode";
    private static final String KEY_ONBOARDING = "onboarding_done";
    private static final String KEY_SELECTED = "selected_location";
    private static final String KEY_SAVED = "saved_locations";
    private static final String KEY_CACHE_JSON = "cache_json_";
    private static final String KEY_CACHE_TIME = "cache_time_";
    private static final Type LIST_TYPE = new TypeToken<List<SavedLocation>>() { }.getType();

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public PreferencesManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    // ---- Temperature unit ----
    public boolean isFahrenheit() {
        return UNIT_FAHRENHEIT.equals(prefs.getString(KEY_UNIT, UNIT_CELSIUS));
    }

    public void setTemperatureUnit(String unit) {
        prefs.edit().putString(KEY_UNIT, unit).apply();
    }

    // ---- Theme ----
    public String getThemeMode() {
        return prefs.getString(KEY_THEME, THEME_SYSTEM);
    }

    public void setThemeMode(String mode) {
        prefs.edit().putString(KEY_THEME, mode).apply();
    }

    /** Applies the theme to the whole app (light, dark or follow the system). */
    public static void applyThemeMode(String mode) {
        switch (mode) {
            case THEME_LIGHT:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case THEME_DARK:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
    }

    // ---- Onboarding ----
    public boolean isOnboardingDone() {
        return prefs.getBoolean(KEY_ONBOARDING, false);
    }

    public void setOnboardingDone(boolean done) {
        prefs.edit().putBoolean(KEY_ONBOARDING, done).apply();
    }

    // ---- Selected location ----
    public SavedLocation getSelectedLocation() {
        String json = prefs.getString(KEY_SELECTED, null);
        if (json == null) {
            return null;
        }
        try {
            return gson.fromJson(json, SavedLocation.class);
        } catch (RuntimeException e) {
            return null;
        }
    }

    public void setSelectedLocation(SavedLocation location) {
        prefs.edit().putString(KEY_SELECTED, gson.toJson(location)).apply();
    }

    // ---- Saved locations ----
    public List<SavedLocation> getSavedLocations() {
        String json = prefs.getString(KEY_SAVED, null);
        if (json == null) {
            return new ArrayList<>();
        }
        try {
            List<SavedLocation> list = gson.fromJson(json, LIST_TYPE);
            return list != null ? list : new ArrayList<>();
        } catch (RuntimeException e) {
            return new ArrayList<>();
        }
    }

    public void setSavedLocations(List<SavedLocation> list) {
        prefs.edit().putString(KEY_SAVED, gson.toJson(list)).apply();
    }

    // ---- Weather cache ----
    public void saveCache(String key, String json, long timeMillis) {
        prefs.edit()
                .putString(KEY_CACHE_JSON + key, json)
                .putLong(KEY_CACHE_TIME + key, timeMillis)
                .apply();
    }

    public String getCacheJson(String key) {
        return prefs.getString(KEY_CACHE_JSON + key, null);
    }

    public long getCacheTime(String key) {
        return prefs.getLong(KEY_CACHE_TIME + key, 0L);
    }
}