package com.example.meteo;

import android.app.Application;

import com.example.meteo.utils.PreferencesManager;

public class MeteoApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        PreferencesManager.applyThemeMode(new PreferencesManager(this).getThemeMode());
    }
}