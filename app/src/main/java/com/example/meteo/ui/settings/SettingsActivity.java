package com.example.meteo.ui.settings;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.meteo.R;
import com.example.meteo.utils.InsetsHelper;
import com.example.meteo.utils.PreferencesManager;
import com.example.meteo.utils.TopBarHelper;
import com.google.android.material.button.MaterialButtonToggleGroup;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        InsetsHelper.apply(findViewById(R.id.root), findViewById(R.id.content));
        TopBarHelper.setup(this, R.string.title_settings);

        PreferencesManager prefs = new PreferencesManager(this);

        // ---- Temperature unit ----
        MaterialButtonToggleGroup unitGroup = findViewById(R.id.unitGroup);
        unitGroup.check(prefs.isFahrenheit() ? R.id.btnFahrenheit : R.id.btnCelsius);
        unitGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                prefs.setTemperatureUnit(checkedId == R.id.btnFahrenheit
                        ? PreferencesManager.UNIT_FAHRENHEIT
                        : PreferencesManager.UNIT_CELSIUS);
            }
        });

        // ---- Theme ----
        MaterialButtonToggleGroup themeGroup = findViewById(R.id.themeGroup);
        String mode = prefs.getThemeMode();
        if (PreferencesManager.THEME_LIGHT.equals(mode)) {
            themeGroup.check(R.id.btnThemeLight);
        } else if (PreferencesManager.THEME_DARK.equals(mode)) {
            themeGroup.check(R.id.btnThemeDark);
        } else {
            themeGroup.check(R.id.btnThemeSystem);
        }
        themeGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            String newMode;
            if (checkedId == R.id.btnThemeLight) {
                newMode = PreferencesManager.THEME_LIGHT;
            } else if (checkedId == R.id.btnThemeDark) {
                newMode = PreferencesManager.THEME_DARK;
            } else {
                newMode = PreferencesManager.THEME_SYSTEM;
            }
            prefs.setThemeMode(newMode);
            PreferencesManager.applyThemeMode(newMode); // the app restyles itself instantly
        });
    }
}