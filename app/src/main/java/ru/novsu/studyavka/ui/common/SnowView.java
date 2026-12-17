package ru.novsu.studyavka.ui.common;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Падающий снег (новогоднее оформление): снежинки - полупрозрачные кружки, плавно качаются.
 * В режиме «звёзды» точки не падают, а мерцают на месте (экран входа и заставка).
 */
public class SnowView extends View {

    /** Одна снежинка. */
    private static class Flake {
        float x;
        float y;
        float radius;
        float speed;   // скорость падения, пикселей в секунду
        float sway;    // насколько раскачивается в стороны
        float phase;
        int alpha;
        int color;
    }

    private final List<Flake> flakes = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private int count = 40;
    private int[] colors = {Color.WHITE};
    private long lastFrame;
    private boolean stars;

    public SnowView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setFlakeColor(int value) {
        colors = new int[]{value};
        createFlakes();
    }

    /** Снежинки нескольких цветов (каждой достаётся случайный). */
    public void setFlakeColors(int... values) {
        colors = values;
        createFlakes();
    }

    /** Режим «звёзды»: точки мерцают на месте. */
    public void setStarMode(boolean value) {
        stars = value;
    }

    public void setCount(int value) {
        count = value;
        createFlakes();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        createFlakes();
    }

    private void createFlakes() {
        flakes.clear();
        if (getWidth() == 0) {
            return;
        }
        float density = getResources().getDisplayMetrics().density;
        for (int i = 0; i < count; i++) {
            Flake f = new Flake();
            f.x = random.nextFloat() * getWidth();
            f.y = random.nextFloat() * getHeight();
            f.radius = (1.5f + random.nextFloat() * 3f) * density;
            f.speed = (18 + random.nextFloat() * 40) * density;
            f.sway = (6 + random.nextFloat() * 14) * density;
            f.phase = random.nextFloat() * 6.28f;
            f.alpha = 110 + random.nextInt(140);
            f.color = colors[random.nextInt(colors.length)];
            flakes.add(f);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        float dt = lastFrame == 0 ? 0 : Math.min(0.05f, (now - lastFrame) / 1000f);
        lastFrame = now;

        if (stars) {
            drawStars(canvas, dt);
            return;
        }
        for (Flake f : flakes) {
            f.y += f.speed * dt;
            f.phase += dt * 1.6f;
            if (f.y - f.radius > getHeight()) {
                f.y = -f.radius;
                f.x = random.nextFloat() * getWidth();
            }
            float x = f.x + (float) Math.sin(f.phase) * f.sway;
            paint.setColor(f.color);
            paint.setAlpha(f.alpha);
            canvas.drawCircle(x, f.y, f.radius, paint);
        }
        // следующий кадр - только пока снег виден на экране (экономим батарею)
        if (isShown()) {
            postInvalidateOnAnimation();
        } else {
            lastFrame = 0;
        }
    }

    private void drawStars(Canvas canvas, float dt) {
        for (Flake f : flakes) {
            f.phase += dt * f.speed / 25f;
            float shine = 0.25f + 0.75f * (0.5f + 0.5f * (float) Math.sin(f.phase));
            paint.setColor(f.color);
            paint.setAlpha((int) (f.alpha * shine));
            canvas.drawCircle(f.x, f.y, f.radius * 0.7f, paint);
        }
        if (isShown()) {
            postInvalidateOnAnimation();
        } else {
            lastFrame = 0;
        }
    }

    @Override
    public void onVisibilityAggregated(boolean isVisible) {
        super.onVisibilityAggregated(isVisible);
        if (isVisible) {
            lastFrame = 0;
            postInvalidateOnAnimation();
        }
    }
}
