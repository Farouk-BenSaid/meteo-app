package com.example.meteo.models;

import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SavedLocation {

    private final String name;
    private final String region;
    private final String country;
    private final double latitude;
    private final double longitude;
    private final boolean gps;

    public SavedLocation(String name, String region, String country,
                         double latitude, double longitude, boolean gps) {
        this.name = name;
        this.region = region;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
        this.gps = gps;
    }

    public String getName() { return name; }
    public String getRegion() { return region; }
    public String getCountry() { return country; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public boolean isGps() { return gps; }

    /** Unique key used for the cache (about 1 km precision). */
    public String getKey() {
        return String.format(Locale.US, "%.2f,%.2f", latitude, longitude);
    }

    /** Example: "Tunis Governorate, Tunisia" */
    public String getSubtitle() {
        List<String> parts = new ArrayList<>();
        if (region != null && !region.isEmpty() && !region.equals(name)) {
            parts.add(region);
        }
        if (country != null && !country.isEmpty()) {
            parts.add(country);
        }
        return TextUtils.join(", ", parts);
    }
}