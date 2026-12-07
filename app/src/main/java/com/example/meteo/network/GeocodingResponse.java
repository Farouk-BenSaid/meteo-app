package com.example.meteo.network;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GeocodingResponse {

    public List<GeoResult> results;   // missing from the JSON when nothing is found

    public static class GeoResult {
        public String name;
        public double latitude;
        public double longitude;
        public String country;
        @SerializedName("admin1") public String region;
    }
}