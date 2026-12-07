package com.example.meteo.ui.details;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo.R;
import com.example.meteo.adapters.DetailAdapter;
import com.example.meteo.models.CurrentWeather;
import com.example.meteo.models.DailyForecast;
import com.example.meteo.models.DetailItem;
import com.example.meteo.models.Resource;
import com.example.meteo.models.WeatherData;
import com.example.meteo.models.WeatherType;
import com.example.meteo.ui.home.WeatherBackgroundView;
import com.example.meteo.utils.InsetsHelper;
import com.example.meteo.utils.PreferencesManager;
import com.example.meteo.utils.TopBarHelper;
import com.example.meteo.utils.UnitFormatter;
import com.example.meteo.utils.WeatherMapper;
import com.example.meteo.viewmodel.WeatherViewModel;

import java.util.ArrayList;
import java.util.List;

public class DetailsActivity extends AppCompatActivity {

    private DetailAdapter adapter;
    private WeatherBackgroundView weatherBackground;
    private TextView tvCity;
    private TextView tvCondition;
    private View progress;
    private PreferencesManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);
        InsetsHelper.apply(findViewById(R.id.root), findViewById(R.id.content));
        TopBarHelper.setup(this, R.string.title_details);

        prefs = new PreferencesManager(this);
        weatherBackground = findViewById(R.id.weatherBackground);
        tvCity = findViewById(R.id.tvCity);
        tvCondition = findViewById(R.id.tvCondition);
        progress = findViewById(R.id.progress);

        RecyclerView recyclerView = findViewById(R.id.rvDetails);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new DetailAdapter();
        recyclerView.setAdapter(adapter);

        WeatherViewModel viewModel = new ViewModelProvider(this).get(WeatherViewModel.class);
        viewModel.getWeather().observe(this, this::render);
        viewModel.load(false, false);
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
        CurrentWeather c = data.current;
        DailyForecast today = data.daily.isEmpty() ? null : data.daily.get(0);

        tvCity.setText(data.location.getName());
        tvCondition.setText(WeatherMapper.getDescriptionRes(c.weatherCode));

        List<DetailItem> items = new ArrayList<>();
        items.add(new DetailItem(getString(R.string.detail_feels_like),
                UnitFormatter.temp(c.apparentTemperature, fahrenheit), ""));
        items.add(new DetailItem(getString(R.string.detail_uv),
                UnitFormatter.uv(c.uvIndex), UnitFormatter.uvCategory(this, c.uvIndex)));
        items.add(new DetailItem(getString(R.string.detail_sunrise),
                UnitFormatter.timeOfDay(today == null ? null : today.sunrise), ""));
        items.add(new DetailItem(getString(R.string.detail_sunset),
                UnitFormatter.timeOfDay(today == null ? null : today.sunset), ""));
        items.add(new DetailItem(getString(R.string.detail_wind),
                UnitFormatter.windSpeed(c.windSpeed),
                getString(R.string.detail_wind_from,
                        UnitFormatter.windDirection(c.windDirection))));
        items.add(new DetailItem(getString(R.string.detail_humidity),
                UnitFormatter.percent(c.humidity), ""));
        items.add(new DetailItem(getString(R.string.detail_pressure),
                UnitFormatter.pressure(c.pressure), ""));
        items.add(new DetailItem(getString(R.string.detail_visibility),
                UnitFormatter.visibility(c.visibilityMeters), ""));
        items.add(new DetailItem(getString(R.string.detail_precipitation),
                UnitFormatter.millimeters(today == null ? 0 : today.precipitationSum),
                getString(R.string.detail_rain_chance, UnitFormatter.percent(
                        today == null ? 0 : today.precipitationProbability))));
        adapter.submit(items);

        WeatherType type = WeatherMapper.fromWmoCode(c.weatherCode);
        weatherBackground.setWeatherBackground(
                WeatherMapper.getBackgroundRes(type, c.isDay),
                WeatherMapper.getScrimColor(type, c.isDay));
    }
}