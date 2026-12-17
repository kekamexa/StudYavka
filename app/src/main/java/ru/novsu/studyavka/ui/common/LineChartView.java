package ru.novsu.studyavka.ui.common;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import ru.novsu.studyavka.R;

/**
 * График процента посещаемости по месяцам с заливкой под линией.
 * Месяц, который ещё идёт и в котором пока нет отметок (например, декабрь), рисуется
 * продолжением линии (значение предыдущего месяца) - точка без подписи процента.
 * При показе график «прорисовывается» слева направо.
 */
public class LineChartView extends View {

    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint empty = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path linePath = new Path();
    private final Path fillPath = new Path();
    private final Path emptyPath = new Path();
    private String[] labels = new String[0];
    private int[] values = new int[0];
    private boolean[] estimated = new boolean[0];   // true - в месяце нет отметок, точка продолжает линию
    private float progress;

    public LineChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        int accent = ContextCompat.getColor(context, R.color.accent);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(dp(3));
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setColor(accent);
        dot.setColor(ContextCompat.getColor(context, R.color.surface));
        dotStroke.setStyle(Paint.Style.STROKE);
        dotStroke.setStrokeWidth(dp(2.5f));
        dotStroke.setColor(accent);
        empty.setStyle(Paint.Style.STROKE);
        empty.setStrokeWidth(dp(1.5f));
        empty.setColor(ContextCompat.getColor(context, R.color.line));
        empty.setPathEffect(new android.graphics.DashPathEffect(new float[]{dp(4), dp(4)}, 0));
        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(dp(11));
        text.setColor(ContextCompat.getColor(context, R.color.text));
        text.setFakeBoldText(true);
        label.setTextAlign(Paint.Align.CENTER);
        label.setTextSize(dp(11));
        label.setColor(ContextCompat.getColor(context, R.color.muted));
    }

    /**
     * labels - подписи (месяцы), values - проценты 0..100,
     * estimated - месяцы без отметок (линия проходит через них, но процент не подписывается).
     */
    public void setData(String[] labels, int[] values, boolean[] estimated) {
        this.labels = labels;
        this.values = values;
        this.estimated = estimated;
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
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        int accent = ContextCompat.getColor(getContext(), R.color.accent);
        fill.setShader(new LinearGradient(0, 0, 0, h,
                ColorUtils.setAlphaComponent(accent, 110), ColorUtils.setAlphaComponent(accent, 0),
                Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int n = values.length;
        if (n == 0) {
            return;
        }
        float top = dp(24);
        float bottom = getHeight() - dp(24);
        float left = dp(16);
        float right = getWidth() - dp(16);

        // шкала: от (минимум - 10) до 100, чтобы разница между месяцами была заметна
        int min = 100;
        for (int v : values) {
            if (v >= 0) {
                min = Math.min(min, v);
            }
        }
        float low = Math.max(0, (min / 10) * 10 - 10);

        float[] xs = new float[n];
        float[] ys = new float[n];
        for (int i = 0; i < n; i++) {
            xs[i] = n == 1 ? (left + right) / 2 : left + (right - left) * i / (n - 1);
            ys[i] = values[i] < 0 ? bottom : bottom - (bottom - top) * (values[i] - low) / (100 - low);
        }

        // плавная линия через месяцы, в которых есть отметки (значение -1 - отметок нет)
        linePath.reset();
        int firstValid = -1;
        int lastValid = -1;
        for (int i = 0; i < n; i++) {
            if (values[i] < 0) {
                continue;
            }
            if (firstValid < 0) {
                linePath.moveTo(xs[i], ys[i]);
                firstValid = i;
            } else {
                float midX = (xs[lastValid] + xs[i]) / 2;
                linePath.cubicTo(midX, ys[lastValid], midX, ys[i], xs[i], ys[i]);
            }
            lastValid = i;
        }

        canvas.save();
        canvas.clipRect(0, 0, getWidth() * progress, getHeight());
        if (firstValid >= 0) {
            fillPath.set(linePath);
            fillPath.lineTo(xs[lastValid], bottom);
            fillPath.lineTo(xs[firstValid], bottom);
            fillPath.close();
            canvas.drawPath(fillPath, fill);
            canvas.drawPath(linePath, line);
        }
        for (int i = 0; i < n; i++) {
            if (values[i] < 0) {
                // месяц без отметок: только тонкая пунктирная линия-«место» под будущие данные
                emptyPath.reset();
                emptyPath.moveTo(xs[i], top);
                emptyPath.lineTo(xs[i], bottom);
                canvas.drawPath(emptyPath, empty);
                continue;
            }
            float r = i == lastValid ? dp(5.5f) : dp(4);
            canvas.drawCircle(xs[i], ys[i], r, dot);
            canvas.drawCircle(xs[i], ys[i], r, dotStroke);
            if (!isEstimated(i)) {
                canvas.drawText(values[i] + "%", xs[i], ys[i] - dp(10), text);
            }
        }
        canvas.restore();

        for (int i = 0; i < n; i++) {
            label.setAlpha(values[i] < 0 ? 110 : 255);   // месяц без отметок - бледнее
            canvas.drawText(labels[i], xs[i], getHeight() - dp(6), label);
        }
        label.setAlpha(255);
    }

    private boolean isEstimated(int i) {
        return estimated != null && i < estimated.length && estimated[i];
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }
}
