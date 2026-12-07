package com.example.meteo.ui.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.meteo.models.WeatherType;

import java.util.Random;

/**
 * Draws lightweight weather effects (rain, snow, stars, lightning) over the background.
 * Everything is drawn with simple solid shapes: no gradients, no extra libraries.
 */
public class WeatherEffectView extends View {

    private static final float RAIN_SLANT = 0.12f;           // how slanted the rain is
    private static final float LIGHTNING_PEAK_ALPHA = 0.28f; // flash brightness (soft)
    private static final long LIGHTNING_DURATION_MS = 400;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private final float density;

    private WeatherType type = WeatherType.CLOUDY;
    private boolean isDay = true;

    // One entry per particle (raindrop, snowflake or star)
    private int count = 0;
    private float[] px = new float[0];     // x position
    private float[] py = new float[0];     // y position
    private float[] size = new float[0];   // radius (snow, stars) or length (rain)
    private float[] speed = new float[0];  // fall speed, or twinkle speed for stars
    private float[] phase = new float[0];  // random offset so particles don't move in sync

    private boolean running = false;
    private boolean motionEnabled = true;
    private long lastFrameNanos = 0;
    private float elapsedSeconds = 0f;

    // Lightning timing
    private long nextFlashAtMs = 0;
    private long flashStartMs = -1;

    public WeatherEffectView(@NonNull Context context) {
        this(context, null);
    }

    public WeatherEffectView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = context.getResources().getDisplayMetrics().density;
    }

    // ---------------- Public API ----------------

    /** Chooses which effect to show. Call this whenever the weather changes. */
    public void setWeather(WeatherType type, boolean isDay) {
        this.type = type;
        this.isDay = isDay;
        nextFlashAtMs = 0;
        flashStartMs = -1;
        createParticles();
        if (running) {
            lastFrameNanos = 0;
            invalidate(); // makes sure the animation loop is running
        }
    }

    /** Starts the animation. Call from the Activity's onResume(). */
    public void start() {
        updateMotionState();
        running = motionEnabled;
        lastFrameNanos = 0;
        invalidate();
    }

    /** Stops the animation. Call from the Activity's onPause(). */
    public void stop() {
        running = false;
    }

    // ---------------- Lifecycle of the view ----------------

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        createParticles();
    }

    @Override
    protected void onDetachedFromWindow() {
        running = false;
        super.onDetachedFromWindow();
    }

    // ---------------- Particles ----------------

    private void createParticles() {
        if (getWidth() == 0 || getHeight() == 0) {
            count = 0; // we will be called again once the size is known
            return;
        }

        switch (type) {
            case RAIN:
                count = 90;
                break;
            case STORM:
                count = 140;
                break;
            case SNOW:
                count = 70;
                break;
            case CLEAR:
                count = isDay ? 0 : 45;   // stars only at night
                break;
            default:
                count = 0;                // cloudy and fog: no particles
                break;
        }

        px = new float[count];
        py = new float[count];
        size = new float[count];
        speed = new float[count];
        phase = new float[count];

        for (int i = 0; i < count; i++) {
            initParticle(i, true);
        }
    }

    /** Gives one particle a new random starting state. */
    private void initParticle(int i, boolean anywhereOnScreen) {
        int w = getWidth();
        int h = getHeight();

        switch (type) {
            case RAIN:
            case STORM:
                size[i] = dp(14 + random.nextFloat() * 16);
                speed[i] = dp(900 + random.nextFloat() * 600);
                px[i] = random.nextFloat() * (w + RAIN_SLANT * h) - RAIN_SLANT * h;
                py[i] = anywhereOnScreen ? random.nextFloat() * h : -size[i];
                break;
            case SNOW:
                size[i] = dp(1.5f + random.nextFloat() * 2.5f);
                speed[i] = dp(30 + random.nextFloat() * 50);
                px[i] = random.nextFloat() * w;
                py[i] = anywhereOnScreen ? random.nextFloat() * h : -size[i];
                phase[i] = random.nextFloat() * 6.2832f;
                break;
            default: // stars
                size[i] = dp(0.8f + random.nextFloat() * 1.4f);
                speed[i] = 1f + random.nextFloat() * 2f;
                px[i] = random.nextFloat() * w;
                py[i] = random.nextFloat() * h * 0.6f; // upper part of the screen
                phase[i] = random.nextFloat() * 6.2832f;
                break;
        }
    }

    private float dp(float value) {
        return value * density;
    }

    // ---------------- Drawing ----------------

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        if (!motionEnabled) {
            return;
        }

        // Time since the previous frame (so speed does not depend on the phone's FPS)
        long now = System.nanoTime();
        float dt = (lastFrameNanos == 0) ? 0f : (now - lastFrameNanos) / 1_000_000_000f;
        lastFrameNanos = now;
        if (dt > 0.05f) {
            dt = 0.05f; // avoid big jumps after a pause
        }
        elapsedSeconds += dt;

        switch (type) {
            case RAIN:
                drawRain(canvas, dt);
                break;
            case STORM:
                drawRain(canvas, dt);
                drawLightning(canvas);
                break;
            case SNOW:
                drawSnow(canvas, dt);
                break;
            case CLEAR:
                if (!isDay) {
                    drawStars(canvas);
                }
                break;
            default:
                break;
        }

        // Keep animating only if there is something to animate
        if (running && count > 0) {
            postInvalidateOnAnimation();
        }
    }

    private void drawRain(Canvas canvas, float dt) {
        int w = getWidth();
        int h = getHeight();

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(dp(1.2f));
        paint.setColor(0x66FFFFFF);

        for (int i = 0; i < count; i++) {
            py[i] += speed[i] * dt;
            px[i] += speed[i] * RAIN_SLANT * dt;

            if (py[i] - size[i] > h || px[i] > w + dp(20)) {
                initParticle(i, false); // drop left the screen: restart at the top
            }

            canvas.drawLine(px[i], py[i],
                    px[i] - size[i] * RAIN_SLANT, py[i] - size[i], paint);
        }
    }

    private void drawSnow(Canvas canvas, float dt) {
        int h = getHeight();

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);

        for (int i = 0; i < count; i++) {
            py[i] += speed[i] * dt;

            if (py[i] - size[i] > h) {
                initParticle(i, false);
            }

            float sway = (float) Math.sin(elapsedSeconds * 0.8f + phase[i]) * dp(14);
            // Bigger flakes are brighter
            paint.setAlpha((int) (110 + 100 * Math.min(1f, size[i] / dp(4f))));
            canvas.drawCircle(px[i] + sway, py[i], size[i], paint);
        }
    }

    private void drawStars(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);

        for (int i = 0; i < count; i++) {
            float twinkle = 0.5f + 0.5f * (float) Math.sin(elapsedSeconds * speed[i] + phase[i]);
            paint.setAlpha((int) (40 + 180 * twinkle));
            canvas.drawCircle(px[i], py[i], size[i], paint);
        }
    }

    /** One soft flash every 6 to 15 seconds. Never strobes. */
    private void drawLightning(Canvas canvas) {
        long nowMs = SystemClock.uptimeMillis();

        if (nextFlashAtMs == 0) {
            nextFlashAtMs = nowMs + 4000 + random.nextInt(7000);
        }
        if (flashStartMs < 0 && nowMs >= nextFlashAtMs) {
            flashStartMs = nowMs;
        }

        if (flashStartMs >= 0) {
            float t = (nowMs - flashStartMs) / (float) LIGHTNING_DURATION_MS;
            if (t >= 1f) {
                flashStartMs = -1;
                nextFlashAtMs = nowMs + 6000 + random.nextInt(9000);
            } else {
                float strength = (1f - t) * (1f - t); // bright at first, then fades out
                int alpha = (int) (255 * LIGHTNING_PEAK_ALPHA * strength);
                canvas.drawColor(Color.argb(alpha, 255, 255, 255));
            }
        }
    }

    // ---------------- Battery and accessibility ----------------

    /** Effects are off if animations are disabled in Android or Battery Saver is on. */
    private void updateMotionState() {
        float animationScale = Settings.Global.getFloat(
                getContext().getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f);

        PowerManager powerManager =
                (PowerManager) getContext().getSystemService(Context.POWER_SERVICE);
        boolean batterySaver = powerManager != null && powerManager.isPowerSaveMode();

        motionEnabled = animationScale != 0f && !batterySaver;
    }
}