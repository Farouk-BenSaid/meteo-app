package com.example.meteo.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.example.meteo.ui.home.HomeActivity;
import com.example.meteo.ui.onboarding.OnboardingActivity;
import com.example.meteo.utils.PreferencesManager;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DURATION_MS = 1000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean keepSplashVisible = true;

    private final Runnable openNextScreen = () -> {
        keepSplashVisible = false;

        // First launch (or no city yet): onboarding. Otherwise: the weather screen.
        PreferencesManager prefs = new PreferencesManager(SplashActivity.this);
        boolean ready = prefs.isOnboardingDone() && prefs.getSelectedLocation() != null;
        Class<?> next = ready ? HomeActivity.class : OnboardingActivity.class;

        startActivity(new Intent(SplashActivity.this, next));
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        splashScreen.setKeepOnScreenCondition(() -> keepSplashVisible);
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.postDelayed(openNextScreen, SPLASH_DURATION_MS);
    }

    @Override
    protected void onStop() {
        handler.removeCallbacks(openNextScreen);
        super.onStop();
    }
}