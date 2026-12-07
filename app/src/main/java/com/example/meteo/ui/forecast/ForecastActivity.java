package com.example.meteo.ui.forecast;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo.R;
import com.example.meteo.adapters.DailyForecastAdapter;
import com.example.meteo.adapters.HourlyForecastAdapter;
import com.example.meteo.models.Resource;
import com.example.meteo.models.WeatherData;
import com.example.meteo.models.WeatherType;
import com.example.meteo.ui.home.WeatherBackgroundView;
import com.example.meteo.utils.InsetsHelper;
import com.example.meteo.utils.PreferencesManager;
import com.example.meteo.utils.TopBarHelper;
import com.example.meteo.utils.WeatherMapper;
import com.example.meteo.viewmodel.WeatherViewModel;

public class ForecastActivity extends AppCompatActivity {

    private HourlyForecastAdapter hourlyAdapter;
    private DailyForecastAdapter dailyAdapter;
    private WeatherBackgroundView weatherBackground;
    private View progress;
    private PreferencesManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forecast);
        InsetsHelper.apply(findViewById(R.id.root), findViewById(R.id.content));
        TopBarHelper.setup(this, R.string.title_forecast);

        prefs = new PreferencesManager(this);
        weatherBackground = findViewById(R.id.weatherBackground);
        progress = findViewById(R.id.progress);

        RecyclerView rvHourly = findViewById(R.id.rvHourly);
        rvHourly.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        hourlyAdapter = new HourlyForecastAdapter();
        rvHourly.setAdapter(hourlyAdapter);

        RecyclerView rvDaily = findViewById(R.id.rvDaily);
        rvDaily.setLayoutManager(new LinearLayoutManager(this));
        dailyAdapter = new DailyForecastAdapter();
        rvDaily.setAdapter(dailyAdapter);

        WeatherViewModel viewModel = new ViewModelProvider(this).get(WeatherViewModel.class);
        viewModel.getWeather().observe(this, this::render);
        viewModel.load(false, false);   // data is normally already in memory
    }

    private void render(Resource<WeatherData> resource) {
        if (resource == null) {
            return;
        }
        switch (resource.status) {
            case LOADING:
                progress.setVisibility(View.VISIBLE);
                break;
            case SUCCESS:
                progress.setVisibility(View.GONE);
                bind(resource.data);
                break;
            case ERROR:
                progress.setVisibility(View.GONE);
                Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show();
                break;
        }
    }

    private void bind(WeatherData data) {
        boolean fahrenheit = prefs.isFahrenheit();
        hourlyAdapter.submit(data.hourly, fahrenheit);
        dailyAdapter.submit(data.daily, fahrenheit);

        WeatherType type = WeatherMapper.fromWmoCode(data.current.weatherCode);
        weatherBackground.setWeatherBackground(
                WeatherMapper.getBackgroundRes(type, data.current.isDay),
                WeatherMapper.getScrimColor(type, data.current.isDay));
    }
}