package ru.novsu.studyavka.ui.common;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import ru.novsu.studyavka.R;

/**
 * Кольцо с процентом посещаемости. Цвет зависит от процента:
 * зелёный - хорошо (85% и выше), жёлтый - средне (70-84%), красный - плохо (ниже 70%).
 * При показе кольцо плавно заполняется.
 */
public class RingView extends View {

    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private float shown;   // сколько процентов нарисовано сейчас (для анимации)

    public RingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        track.setStyle(Paint.Style.STROKE);
        track.setColor(ContextCompat.getColor(context, R.color.card));
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeCap(Paint.Cap.ROUND);
        arc.setColor(ContextCompat.getColor(context, R.color.present));
        text.setColor(ContextCompat.getColor(context, R.color.text));
        text.setTextAlign(Paint.Align.CENTER);
        Typeface font = ResourcesCompat.getFont(context, R.font.inter);
        text.setTypeface(Typeface.create(font, Typeface.BOLD));
    }

    public void setPercent(float percent) {
        arc.setColor(ContextCompat.getColor(getContext(), Charts.percentColor(Math.round(percent))));
        ValueAnimator animator = ValueAnimator.ofFloat(0, percent);
        animator.setDuration(700);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            shown = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight());
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float stroke = size * 0.1f;
        float radius = size / 2 - stroke / 2;
        track.setStrokeWidth(stroke);
        arc.setStrokeWidth(stroke);
        box.set(cx - radius, cy - radius, cx + radius, cy + radius);

        canvas.drawCircle(cx, cy, radius, track);
        float sweep = 360 * Math.min(shown, 100f) / 100f;
        if (sweep > 0) {
            canvas.drawArc(box, -90, sweep, false, arc);
        }

        text.setTextSize(size * 0.22f);
        float y = cy - (text.descent() + text.ascent()) / 2;
        canvas.drawText(Math.round(shown) + "%", cx, y, text);
    }
}
