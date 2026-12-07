package com.example.meteo.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.meteo.models.Resource;
import com.example.meteo.models.SavedLocation;
import com.example.meteo.repository.LocationRepository;
import com.example.meteo.repository.RepositoryCallback;

import java.util.List;

public class SearchViewModel extends AndroidViewModel {

    private final LocationRepository repository;
    private final MutableLiveData<Resource<List<SavedLocation>>> results = new MutableLiveData<>();
    private String latestQuery = "";

    public SearchViewModel(@NonNull Application application) {
        super(application);
        repository = new LocationRepository(application);
    }

    /** SUCCESS with null data means "nothing typed yet". */
    public LiveData<Resource<List<SavedLocation>>> getResults() {
        return results;
    }

    public void search(String query) {
        String q = query == null ? "" : query.trim();
        latestQuery = q;

        if (q.length() < 2) {
            results.setValue(Resource.success(null));
            return;
        }

        results.setValue(Resource.loading());
        repository.searchCities(q, new RepositoryCallback<List<SavedLocation>>() {
            @Override
            public void onSuccess(List<SavedLocation> data) {
                if (q.equals(latestQuery)) {       // ignore answers to old queries
                    results.setValue(Resource.success(data));
                }
            }

            @Override
            public void onError(String message) {
                if (q.equals(latestQuery)) {
                    results.setValue(Resource.error(message));
                }
            }
        });
    }

    /** Saves the city and makes it the selected one. */
    public void select(SavedLocation location) {
        repository.saveLocation(location);
        repository.select(location);
    }
}