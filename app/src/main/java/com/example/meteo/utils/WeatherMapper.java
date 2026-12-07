package com.example.meteo.utils;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.example.meteo.R;
import com.example.meteo.models.WeatherType;

/**
 * Turns weather information into what the screen needs:
 * category, background image, overlay, icon and description.
 */
public final class WeatherMapper {

    private WeatherMapper() {
    }

    /** Converts an Open-Meteo "weather_code" (WMO code) into a category. */
    public static WeatherType fromWmoCode(int code) {
        if (code == 0 || code == 1) {
            return WeatherType.CLEAR;
        } else if (code == 2 || code == 3) {
            return WeatherType.CLOUDY;
        } else if (code == 45 || code == 48) {
            return WeatherType.FOG;
        } else if (code >= 51 && code <= 67) {
            return WeatherType.RAIN;
        } else if (code >= 71 && code <= 77) {
            return WeatherType.SNOW;
        } else if (code >= 80 && code <= 82) {
            return WeatherType.RAIN;
        } else if (code == 85 || code == 86) {
            return WeatherType.SNOW;
        } else if (code >= 95 && code <= 99) {
            return WeatherType.STORM;
        }
        return WeatherType.CLOUDY;
    }

    @DrawableRes
    public static int getBackgroundRes(WeatherType type, boolean isDay) {
        switch (type) {
            case CLEAR:
                return isDay ? R.drawable.sunny : R.drawable.night;
            case RAIN:
                return R.drawable.rain;
            case STORM:
                return R.drawable.storm;
            case SNOW:
                return R.drawable.snow;
            case FOG:
                return R.drawable.fog;
            case CLOUDY:
            default:
                return R.drawable.cloudy;
        }
    }

    /** Solid black overlay (AARRGGBB) that keeps the white text readable. */
    public static int getScrimColor(WeatherType type, boolean isDay) {
        if (!isDay) {
            return type == WeatherType.CLEAR ? 0x33000000 : 0x66000000;
        }
        return 0x4D000000;
    }

    @DrawableRes
    public static int getIconRes(int code, boolean isDay) {
        switch (fromWmoCode(code)) {
            case CLEAR:
                return isDay ? R.drawable.ic_weather_sun : R.drawable.ic_weather_moon;
            case RAIN:
                return R.drawable.ic_precipitation;
            case STORM:
                return R.drawable.ic_weather_storm;
            case SNOW:
                return R.drawable.ic_weather_snow;
            case FOG:
                return R.drawable.ic_weather_fog;
            case CLOUDY:
            default:
                return R.drawable.ic_weather_cloud;
        }
    }

    @StringRes
    public static int getDescriptionRes(int code) {
        switch (code) {
            case 0:
                return R.string.weather_clear;
            case 1:
                return R.string.weather_mainly_clear;
            case 2:
                return R.string.weather_partly_cloudy;
            case 3:
                return R.string.weather_overcast;
            case 45:
            case 48:
                return R.string.weather_fog;
            case 51:
            case 53:
            case 55:
            case 56:
            case 57:
                return R.string.weather_drizzle;
            case 61:
            case 63:
            case 65:
                return R.string.weather_rain;
            case 66:
            case 67:
                return R.string.weather_freezing_rain;
            case 71:
            case 73:
            case 75:
                return R.string.weather_snow;
            case 77:
                return R.string.weather_snow_grains;
            case 80:
            case 81:
            case 82:
                return R.string.weather_rain_showers;
            case 85:
            case 86:
                return R.string.weather_snow_showers;
            case 95:
                return R.string.weather_thunderstorm;
            case 96:
            case 99:
                return R.string.weather_thunderstorm_hail;
            default:
                return R.string.weather_unknown;
        }
    }
}