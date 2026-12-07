package com.example.meteo.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.meteo.R;
import com.example.meteo.location.LocationHelper;
import com.example.meteo.models.Resource;
import com.example.meteo.models.SavedLocation;
import com.example.meteo.models.WeatherData;
import com.example.meteo.repository.LocationRepository;
import com.example.meteo.repository.RepositoryCallback;
import com.example.meteo.repository.WeatherRepository;

public class WeatherViewModel extends AndroidViewModel {

    private final MutableLiveData<Resource<WeatherData>> weather = new MutableLiveData<>();
    private final WeatherRepository weatherRepository;
    private final LocationRepository locationRepository;

    public WeatherViewModel(@NonNull Application application) {
        super(application);
        weatherRepository = WeatherRepository.getInstance(application);
        locationRepository = new LocationRepository(application);
    }

    public LiveData<Resource<WeatherData>> getWeather() {
        return weather;
    }

    /**
     * @param force      ignore the 10-minute memory cache and ask the internet
     * @param refreshGps if the selected place is "my location", read the GPS again first
     */
    public void load(boolean force, boolean refreshGps) {
        SavedLocation selected = locationRepository.getSelected();
        if (selected == null) {
            weather.setValue(Resource.error(
                    getApplication().getString(R.string.error_no_location)));
            return;
        }

        weather.setValue(Resource.loading());

        if (selected.isGps() && refreshGps && LocationHelper.hasPermission(getApplication())) {
            LocationHelper.fetchCurrentLocation(getApplication(),
                    new RepositoryCallback<SavedLocation>() {
                        @Override
                        public void onSuccess(SavedLocation data) {
                            locationRepository.select(data);
                            fetchWeather(data, force);
                        }

                        @Override
                        public void onError(String message) {
                            fetchWeather(selected, force); // use the last known position
                        }
                    });
        } else {
            fetchWeather(selected, force);
        }
    }

    private void fetchWeather(SavedLocation location, boolean force) {
        weatherRepository.getWeather(location, force, new RepositoryCallback<WeatherData>() {
            @Override
            public void onSuccess(WeatherData data) {
                weather.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                weather.setValue(Resource.error(message));
            }
        });
    }
}