package ru.novsu.studyavka.ui.common;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.core.content.ContextCompat;

import ru.novsu.studyavka.R;

/** Кольцевая диаграмма: доли отметок каждого вида. В центре - число и подпись. */
public class DonutView extends View {

    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint big = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private int[] values = new int[0];
    private int[] colors = new int[0];
    private String centerValue = "";
    private String centerText = "";
    private float progress;

    public DonutView(Context context, AttributeSet attrs) {
        super(context, attrs);
        arc.setStyle(Paint.Style.STROKE);
        track.setStyle(Paint.Style.STROKE);
        track.setColor(ContextCompat.getColor(context, R.color.card));
        big.setTextAlign(Paint.Align.CENTER);
        big.setFakeBoldText(true);
        big.setColor(ContextCompat.getColor(context, R.color.text));
        small.setTextAlign(Paint.Align.CENTER);
        small.setColor(ContextCompat.getColor(context, R.color.muted));
    }

    /** colorRes - цвета частей (R.color...). */
    public void setData(int[] values, int[] colorRes, String centerValue, String centerText) {
        this.values = values;
        this.colors = new int[colorRes.length];
        for (int i = 0; i < colorRes.length; i++) {
            colors[i] = ContextCompat.getColor(getContext(), colorRes[i]);
        }
        this.centerValue = centerValue;
        this.centerText = centerText;
        ValueAnimator animator = ValueAnimator.ofFloat(0, 1);
        animator.setDuration(900);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            progress = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight());
        float stroke = size * 0.12f;
        arc.setStrokeWidth(stroke);
        track.setStrokeWidth(stroke);
        box.set(stroke / 2, stroke / 2, size - stroke / 2, size - stroke / 2);
        canvas.drawArc(box, 0, 360, false, track);

        int sum = 0;
        for (int v : values) {
            sum += v;
        }
        if (sum > 0) {
            float start = -90;
            float gap = 2f;   // небольшой зазор между частями
            for (int i = 0; i < values.length; i++) {
                float sweep = 360f * values[i] / sum * progress;
                if (sweep <= 0) {
                    continue;
                }
                arc.setColor(colors[i]);
                canvas.drawArc(box, start + gap / 2, Math.max(0.5f, sweep - gap), false, arc);
                start += sweep;
            }
        }

        big.setTextSize(size * 0.2f);
        small.setTextSize(size * 0.09f);
        canvas.drawText(centerValue, size / 2, size / 2 + size * 0.04f, big);
        canvas.drawText(centerText, size / 2, size / 2 + size * 0.17f, small);
    }
}
