package com.example.meteo.ui.home;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.meteo.R;

/**
 * Full-screen weather background:
 * a solid fallback color, two stacked images (for the cross-fade)
 * and a dark overlay for text readability.
 */
public class WeatherBackgroundView extends FrameLayout {

    private static final long FADE_DURATION_MS = 600;

    private final ImageView imageBottom;
    private final ImageView imageTop;
    private final View scrim;

    private int currentRes = 0;

    public WeatherBackgroundView(@NonNull Context context) {
        this(context, null);
    }

    public WeatherBackgroundView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        // Fallback: if no image can be shown, this solid color stays visible
        setBackgroundColor(ContextCompat.getColor(context, R.color.meteo_background));

        imageBottom = createImageView(context);
        imageTop = createImageView(context);
        imageTop.setAlpha(0f);

        scrim = new View(context);

        addView(imageBottom);
        addView(imageTop);
        addView(scrim, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
    }

    private ImageView createImageView(Context context) {
        ImageView imageView = new ImageView(context);
        imageView.setLayoutParams(
                new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        return imageView;
    }

    /**
     * Shows a new background image with a smooth cross-fade.
     *
     * @param drawableRes the image to show, e.g. R.drawable.bg_rain
     * @param scrimColor  the overlay color (see WeatherMapper.getScrimColor)
     */
    public void setWeatherBackground(@DrawableRes int drawableRes, int scrimColor) {
        scrim.setBackgroundColor(scrimColor);

        if (drawableRes == currentRes) {
            return; // already showing this image
        }

        Drawable drawable = loadDrawableSafely(drawableRes);
        if (drawable == null) {
            // Loading failed: clear the images so the solid fallback color shows
            imageTop.animate().cancel();
            imageTop.setAlpha(0f);
            imageTop.setImageDrawable(null);
            imageBottom.setImageDrawable(null);
            currentRes = 0;
            return;
        }

        boolean isFirstImage = (currentRes == 0);
        currentRes = drawableRes;

        if (isFirstImage) {
            // First image: show it directly, no animation
            imageBottom.setImageDrawable(drawable);
            return;
        }

        // If a fade is still running, lock in what is currently visible
        imageTop.animate().cancel();
        if (imageTop.getAlpha() > 0f) {
            imageBottom.setImageDrawable(imageTop.getDrawable());
        }

        // Fade the new image in over the old one
        imageTop.setImageDrawable(drawable);
        imageTop.setAlpha(0f);
        imageTop.animate()
                .alpha(1f)
                .setDuration(FADE_DURATION_MS)
                .withEndAction(() -> {
                    imageBottom.setImageDrawable(imageTop.getDrawable());
                    imageTop.setAlpha(0f);
                })
                .start();
    }

    @Nullable
    private Drawable loadDrawableSafely(@DrawableRes int drawableRes) {
        try {
            return ContextCompat.getDrawable(getContext(), drawableRes);
        } catch (Resources.NotFoundException | OutOfMemoryError e) {
            return null;
        }
    }
}