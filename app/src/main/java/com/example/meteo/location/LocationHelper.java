package com.example.meteo.location;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Handler;
import android.os.Looper;

import androidx.core.content.ContextCompat;

import com.example.meteo.R;
import com.example.meteo.models.SavedLocation;
import com.example.meteo.repository.RepositoryCallback;
import com.google.android.gms.location.CurrentLocationRequest;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Gets the phone's position (Fused Location Provider) and finds the city name. */
public final class LocationHelper {

    private LocationHelper() {
    }

    public static boolean hasPermission(Context context) {
        return ContextCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    public static void fetchCurrentLocation(Context context,
                                            RepositoryCallback<SavedLocation> callback) {
        Context app = context.getApplicationContext();
        if (!hasPermission(app)) {
            callback.onError(app.getString(R.string.error_permission));
            return;
        }

        FusedLocationProviderClient client = LocationServices.getFusedLocationProviderClient(app);
        CancellationTokenSource tokenSource = new CancellationTokenSource();
        CurrentLocationRequest request = new CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
                .setDurationMillis(10_000)
                .setMaxUpdateAgeMillis(60_000)
                .build();

        client.getCurrentLocation(request, tokenSource.getToken())
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        resolveName(app, location, callback);
                    } else {
                        // No fresh position: try the last known one
                        client.getLastLocation()
                                .addOnSuccessListener(last -> {
                                    if (last != null) {
                                        resolveName(app, last, callback);
                                    } else {
                                        callback.onError(app.getString(R.string.error_gps));
                                    }
                                })
                                .addOnFailureListener(e ->
                                        callback.onError(app.getString(R.string.error_gps)));
                    }
                })
                .addOnFailureListener(e -> callback.onError(app.getString(R.string.error_gps)));
    }

    /** Finds the city name on a background thread, then answers on the main thread. */
    @SuppressWarnings("deprecation")
    private static void resolveName(Context app, Location location,
                                    RepositoryCallback<SavedLocation> callback) {
        double latitude = location.getLatitude();
        double longitude = location.getLongitude();
        Handler mainHandler = new Handler(Looper.getMainLooper());
        ExecutorService executor = Executors.newSingleThreadExecutor();

        executor.execute(() -> {
            String name = null;
            String region = null;
            String country = null;
            try {
                if (Geocoder.isPresent()) {
                    Geocoder geocoder = new Geocoder(app, Locale.ENGLISH);
                    List<Address> list = geocoder.getFromLocation(latitude, longitude, 1);
                    if (list != null && !list.isEmpty()) {
                        Address address = list.get(0);
                        name = address.getLocality();
                        if (name == null) {
                            name = address.getSubAdminArea();
                        }
                        if (name == null) {
                            name = address.getAdminArea();
                        }
                        region = address.getAdminArea();
                        country = address.getCountryName();
                    }
                }
            } catch (IOException | RuntimeException ignored) {
                // no name available: we use a generic one below
            }

            final String finalName = name != null ? name : app.getString(R.string.current_location);
            final String finalRegion = region;
            final String finalCountry = country;
            mainHandler.post(() -> callback.onSuccess(new SavedLocation(
                    finalName, finalRegion, finalCountry, latitude, longitude, true)));
        });
        executor.shutdown();
    }
}