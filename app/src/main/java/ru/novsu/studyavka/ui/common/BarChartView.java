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

/** Столбчатая диаграмма пропусков по месяцам. Самый высокий столбец выделен тёмным цветом. */
public class BarChartView extends View {

    private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private String[] labels = new String[0];
    private int[] values = new int[0];
    private float progress;   // 0..1, для анимации роста столбцов

    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        label.setTextAlign(Paint.Align.CENTER);
        label.setColor(ContextCompat.getColor(context, R.color.muted));
        label.setTextSize(android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, 12,
                getResources().getDisplayMetrics()));
    }

    public void setData(String[] labels, int[] values) {
        this.labels = labels;
        this.values = values;
        ValueAnimator animator = ValueAnimator.ofFloat(0, 1);
        animator.setDuration(700);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            progress = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (values.length == 0) {
            return;
        }
        int max = 1;
        for (int v : values) {
            max = Math.max(max, v);
        }
        float textHeight = label.getTextSize() * 1.6f;
        float chartHeight = getHeight() - textHeight * 2;
        float slot = getWidth() / (float) values.length;
        float barWidth = slot * 0.55f;
        float radius = barWidth / 4;

        for (int i = 0; i < values.length; i++) {
            float cx = slot * i + slot / 2;
            float height = chartHeight * values[i] / max * progress;
            float bottom = textHeight + chartHeight;
            rect.set(cx - barWidth / 2, bottom - height, cx + barWidth / 2, bottom);
            bar.setColor(ContextCompat.getColor(getContext(),
                    values[i] == max ? R.color.accent : R.color.slate));
            canvas.drawRoundRect(rect, radius, radius, bar);

            label.setColor(ContextCompat.getColor(getContext(), R.color.text));
            canvas.drawText(String.valueOf(values[i]), cx, bottom - height - textHeight * 0.3f, label);
            label.setColor(ContextCompat.getColor(getContext(), R.color.muted));
            canvas.drawText(labels[i], cx, getHeight() - textHeight * 0.3f, label);
        }
    }
}
