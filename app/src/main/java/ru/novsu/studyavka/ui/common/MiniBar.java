package ru.novsu.studyavka.ui.common;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import ru.novsu.studyavka.R;

/** Тонкая полоска-график в строке списка (например, процент посещаемости студента). */
public class MiniBar extends View {

    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float value;   // 0..100

    public MiniBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        track.setColor(ContextCompat.getColor(context, R.color.card));
    }

    /** value - 0..100, colorRes - цвет полоски (R.color...). */
    public void setValue(int value, int colorRes) {
        this.value = Math.max(0, Math.min(100, value));
        fill.setColor(ContextCompat.getColor(getContext(), colorRes));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float h = getHeight();
        float r = h / 2f;
        rect.set(0, 0, getWidth(), h);
        canvas.drawRoundRect(rect, r, r, track);
        if (value <= 0) {
            return;
        }
        rect.set(0, 0, Math.max(h, getWidth() * value / 100f), h);
        canvas.drawRoundRect(rect, r, r, fill);
    }
}
