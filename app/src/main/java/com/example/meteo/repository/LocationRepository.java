package com.example.meteo.repository;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.meteo.R;
import com.example.meteo.models.SavedLocation;
import com.example.meteo.network.GeocodingApi;
import com.example.meteo.network.GeocodingResponse;
import com.example.meteo.network.RetrofitClient;
import com.example.meteo.utils.PreferencesManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LocationRepository {

    private final Context appContext;
    private final GeocodingApi api = RetrofitClient.getGeocodingApi();
    private final PreferencesManager prefs;

    public LocationRepository(Context context) {
        appContext = context.getApplicationContext();
        prefs = new PreferencesManager(appContext);
    }

    // ---- City search (Open-Meteo Geocoding API) ----
    public void searchCities(String query, RepositoryCallback<List<SavedLocation>> callback) {
        api.search(query, 10, "en", "json").enqueue(new Callback<GeocodingResponse>() {
            @Override
            public void onResponse(@NonNull Call<GeocodingResponse> call,
                                   @NonNull Response<GeocodingResponse> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    callback.onError(appContext.getString(R.string.error_search));
                    return;
                }
                List<SavedLocation> list = new ArrayList<>();
                if (response.body().results != null) {
                    for (GeocodingResponse.GeoResult r : response.body().results) {
                        list.add(new SavedLocation(r.name, r.region, r.country,
                                r.latitude, r.longitude, false));
                    }
                }
                callback.onSuccess(list);
            }

            @Override
            public void onFailure(@NonNull Call<GeocodingResponse> call, @NonNull Throwable t) {
                callback.onError(appContext.getString(R.string.error_no_internet));
            }
        });
    }

    // ---- Saved locations ----
    public List<SavedLocation> getSavedLocations() {
        return prefs.getSavedLocations();
    }

    public void saveLocation(SavedLocation location) {
        List<SavedLocation> list = prefs.getSavedLocations();
        for (SavedLocation saved : list) {
            if (saved.getKey().equals(location.getKey())) {
                return; // already saved
            }
        }
        list.add(0, location);
        prefs.setSavedLocations(list);
    }

    public void removeLocation(SavedLocation location) {
        List<SavedLocation> list = prefs.getSavedLocations();
        Iterator<SavedLocation> iterator = list.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getKey().equals(location.getKey())) {
                iterator.remove();
            }
        }
        prefs.setSavedLocations(list);
    }

    // ---- Selected location ----
    public SavedLocation getSelected() {
        return prefs.getSelectedLocation();
    }

    public void select(SavedLocation location) {
        prefs.setSelectedLocation(location);
    }
}