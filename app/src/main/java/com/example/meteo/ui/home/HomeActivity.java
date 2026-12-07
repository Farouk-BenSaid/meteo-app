package com.example.meteo.ui.home;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo.R;
import com.example.meteo.adapters.HourlyForecastAdapter;
import com.example.meteo.models.CurrentWeather;
import com.example.meteo.models.DailyForecast;
import com.example.meteo.models.Resource;
import com.example.meteo.models.WeatherData;
import com.example.meteo.models.WeatherType;
import com.example.meteo.ui.details.DetailsActivity;
import com.example.meteo.ui.forecast.ForecastActivity;
import com.example.meteo.ui.onboarding.OnboardingActivity;
import com.example.meteo.ui.search.SavedLocationsActivity;
import com.example.meteo.ui.search.SearchActivity;
import com.example.meteo.ui.settings.SettingsActivity;
import com.example.meteo.utils.InsetsHelper;
import com.example.meteo.utils.PreferencesManager;
import com.example.meteo.utils.UnitFormatter;
import com.example.meteo.utils.WeatherMapper;
import com.example.meteo.viewmodel.WeatherViewModel;

import java.util.Date;

public class HomeActivity extends AppCompatActivity {

    private WeatherViewModel viewModel;
    private PreferencesManager prefs;
    private HourlyForecastAdapter hourlyAdapter;

    private WeatherBackgroundView weatherBackground;
    private WeatherEffectView weatherEffects;
    private View progress;
    private View errorBlock;
    private View centerBlock;
    private View cardForecast;
    private TextView tvCity;
    private TextView tvTemperature;
    private TextView tvCondition;
    private TextView tvHighLow;
    private TextView tvWind;
    private TextView tvHumidity;
    private TextView tvPrecipitation;
    private TextView tvUpdated;
    private TextView tvError;

    private boolean hasContent = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // The screen is always dark (image + overlay): light status bar icons in every theme
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        super.onCreate(savedInstanceState);

        prefs = new PreferencesManager(this);
        if (prefs.getSelectedLocation() == null) {
            // No city chosen yet: go through onboarding
            startActivity(new Intent(this, OnboardingActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_home);
        InsetsHelper.apply(findViewById(R.id.root), findViewById(R.id.content));

        bindViews();
        setupClicks();

        RecyclerView recyclerView = findViewById(R.id.rvHourly);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        hourlyAdapter = new HourlyForecastAdapter();
        recyclerView.setAdapter(hourlyAdapter);

        viewModel = new ViewModelProvider(this).get(WeatherViewModel.class);
        viewModel.getWeather().observe(this, this::render);
    }

    @Override
    protected void onStart() {
        super.onStart();
        viewModel.load(false, true);   // uses the 10-minute memory cache when possible
    }

    @Override
    protected void onResume() {
        super.onResume();
        weatherEffects.start();
    }

    @Override
    protected void onPause() {
        weatherEffects.stop();
        super.onPause();
    }

    private void bindViews() {
        weatherBackground = findViewById(R.id.weatherBackground);
        weatherEffects = findViewById(R.id.weatherEffects);
        progress = findViewById(R.id.progress);
        errorBlock = findViewById(R.id.errorBlock);
        centerBlock = findViewById(R.id.centerBlock);
        cardForecast = findViewById(R.id.cardForecast);
        tvCity = findViewById(R.id.tvCity);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvCondition = findViewById(R.id.tvCondition);
        tvHighLow = findViewById(R.id.tvHighLow);
        tvWind = findViewById(R.id.tvWind);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvPrecipitation = findViewById(R.id.tvPrecipitation);
        tvUpdated = findViewById(R.id.tvUpdated);
        tvError = findViewById(R.id.tvError);
    }

    private void setupClicks() {
        findViewById(R.id.btnSearch).setOnClickListener(
                v -> startActivity(new Intent(this, SearchActivity.class)));
        findViewById(R.id.btnLocations).setOnClickListener(
                v -> startActivity(new Intent(this, SavedLocationsActivity.class)));
        findViewById(R.id.btnSettings).setOnClickListener(
                v -> startActivity(new Intent(this, SettingsActivity.class)));
        findViewById(R.id.tvSevenDays).setOnClickListener(
                v -> startActivity(new Intent(this, ForecastActivity.class)));
        findViewById(R.id.tvMoreDetails).setOnClickListener(
                v -> startActivity(new Intent(this, DetailsActivity.class)));
        tvUpdated.setOnClickListener(v -> viewModel.load(true, true));
        findViewById(R.id.btnRetry).setOnClickListener(v -> {
            errorBlock.setVisibility(View.GONE);
            viewModel.load(true, true);
        });
    }

    // ---------- Reacting to the ViewModel ----------

    private void render(Resource<WeatherData> resource) {
        if (resource == null) {
            return;
        }
        switch (resource.status) {
            case LOADING:
                if (!hasContent) {
                    progress.setVisibility(View.VISIBLE);
                    errorBlock.setVisibility(View.GONE);
                }
                break;
            case SUCCESS:
                progress.setVisibility(View.GONE);
                errorBlock.setVisibility(View.GONE);
                bind(resource.data);
                showContent();
                break;
            case ERROR:
                progress.setVisibility(View.GONE);
                if (hasContent) {
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                } else {
                    tvError.setText(resource.message);
                    errorBlock.setVisibility(View.VISIBLE);
                }
                break;
        }
    }

    private void bind(WeatherData data) {
        boolean fahrenheit = prefs.isFahrenheit();
        CurrentWeather current = data.current;
        DailyForecast today = data.daily.isEmpty() ? null : data.daily.get(0);

        tvCity.setText(data.location.getName());
        tvTemperature.setText(UnitFormatter.temp(current.temperature, fahrenheit));
        tvCondition.setText(WeatherMapper.getDescriptionRes(current.weatherCode));
        tvHighLow.setText(today == null ? "" : getString(R.string.high_low,
                UnitFormatter.temp(today.temperatureMax, fahrenheit),
                UnitFormatter.temp(today.temperatureMin, fahrenheit)));
        tvWind.setText(UnitFormatter.windSpeed(current.windSpeed));
        tvHumidity.setText(UnitFormatter.percent(current.humidity));
        tvPrecipitation.setText(today == null
                ? "--" : UnitFormatter.percent(today.precipitationProbability));

        hourlyAdapter.submit(data.hourly, fahrenheit);

        String time = DateFormat.getTimeFormat(this).format(new Date(data.fetchedAtMillis));
        tvUpdated.setText(getString(
                data.offline ? R.string.offline_updated_at : R.string.updated_at, time));

        // Background image, overlay and effect follow the real weather
        WeatherType type = WeatherMapper.fromWmoCode(current.weatherCode);
        weatherBackground.setWeatherBackground(
                WeatherMapper.getBackgroundRes(type, current.isDay),
                WeatherMapper.getScrimColor(type, current.isDay));
        weatherEffects.setWeather(type, current.isDay);
    }

    private void showContent() {
        if (hasContent) {
            return;
        }
        hasContent = true;
        playEntranceAnimation(centerBlock, 0);
        playEntranceAnimation(cardForecast, 120);
    }

    // Content slides up and fades in the first time data appears
    private void playEntranceAnimation(View view, long delay) {
        float offset = 16 * getResources().getDisplayMetrics().density;
        view.setAlpha(0f);
        view.setTranslationY(offset);
        view.setVisibility(View.VISIBLE);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(500)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }
}