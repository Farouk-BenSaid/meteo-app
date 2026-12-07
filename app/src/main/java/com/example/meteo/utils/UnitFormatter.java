package com.example.meteo.utils;

import android.content.Context;

import com.example.meteo.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Turns raw numbers into text for the screen. */
public final class UnitFormatter {

    private UnitFormatter() {
    }

    public static String temp(double celsius, boolean fahrenheit) {
        double value = fahrenheit ? celsius * 9.0 / 5.0 + 32.0 : celsius;
        return Math.round(value) + "°";
    }

    public static String windSpeed(double kmh) {
        return Math.round(kmh) + " km/h";
    }

    public static String windDirection(double degrees) {
        String[] names = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        int index = (int) Math.round((((degrees % 360) + 360) % 360) / 45.0) % 8;
        return names[index];
    }

    public static String visibility(double meters) {
        double km = meters / 1000.0;
        if (km >= 10) {
            return Math.round(km) + " km";
        }
        return String.format(Locale.US, "%.1f km", km);
    }

    public static String pressure(double hpa) {
        return Math.round(hpa) + " hPa";
    }

    public static String percent(double value) {
        return Math.round(value) + "%";
    }

    public static String millimeters(double mm) {
        return String.format(Locale.US, "%.1f mm", mm);
    }

    public static String uv(double index) {
        return String.valueOf(Math.round(index));
    }

    public static String uvCategory(Context context, double index) {
        if (index < 3) {
            return context.getString(R.string.uv_low);
        } else if (index < 6) {
            return context.getString(R.string.uv_moderate);
        } else if (index < 8) {
            return context.getString(R.string.uv_high);
        } else if (index < 11) {
            return context.getString(R.string.uv_very_high);
        }
        return context.getString(R.string.uv_extreme);
    }

    /** "2026-12-07T15:00" gives "15:00". */
    public static String timeOfDay(String iso) {
        if (iso != null && iso.length() >= 16) {
            return iso.substring(11, 16);
        }
        return "--:--";
    }

    /** "2026-12-07" gives "Mon" (in the phone's language). */
    public static String weekday(String isoDate) {
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(isoDate);
            return new SimpleDateFormat("EEE", Locale.getDefault()).format(date);
        } catch (ParseException | NullPointerException e) {
            return isoDate;
        }
    }
}