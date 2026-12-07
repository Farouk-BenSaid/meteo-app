package com.example.meteo.utils;

import android.app.Activity;
import android.widget.TextView;

import androidx.annotation.StringRes;

import com.example.meteo.R;

public final class TopBarHelper {

    private TopBarHelper() {
    }

    /** Sets the title and makes the back arrow close the screen. */
    public static void setup(Activity activity, @StringRes int titleRes) {
        TextView title = activity.findViewById(R.id.tvTopTitle);
        title.setText(titleRes);
        activity.findViewById(R.id.btnBack).setOnClickListener(v -> activity.finish());
    }
}