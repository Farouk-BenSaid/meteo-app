package com.example.meteo.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.meteo.location.LocationHelper;
import com.example.meteo.models.Resource;
import com.example.meteo.models.SavedLocation;
import com.example.meteo.repository.LocationRepository;
import com.example.meteo.repository.RepositoryCallback;

import java.util.List;

public class LocationsViewModel extends AndroidViewModel {

    private final LocationRepository repository;
    private final MutableLiveData<List<SavedLocation>> saved = new MutableLiveData<>();
    private final MutableLiveData<Resource<SavedLocation>> gpsResult = new MutableLiveData<>();

    public LocationsViewModel(@NonNull Application application) {
        super(application);
        repository = new LocationRepository(application);
    }

    public LiveData<List<SavedLocation>> getSaved() {
        return saved;
    }

    public LiveData<Resource<SavedLocation>> getGpsResult() {
        return gpsResult;
    }

    public void refresh() {
        saved.setValue(repository.getSavedLocations());
    }

    public void remove(SavedLocation location) {
        repository.removeLocation(location);
        refresh();
    }

    public void select(SavedLocation location) {
        repository.select(location);
    }

    public void useCurrentLocation() {
        gpsResult.setValue(Resource.loading());
        LocationHelper.fetchCurrentLocation(getApplication(),
                new RepositoryCallback<SavedLocation>() {
                    @Override
                    public void onSuccess(SavedLocation data) {
                        repository.select(data);
                        gpsResult.setValue(Resource.success(data));
                    }

                    @Override
                    public void onError(String message) {
                        gpsResult.setValue(Resource.error(message));
                    }
                });
    }

    /** Call once the result was handled, so it is not handled again on rotation. */
    public void clearGpsResult() {
        gpsResult.setValue(null);
    }
}