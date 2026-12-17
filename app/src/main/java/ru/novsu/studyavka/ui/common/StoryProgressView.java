package ru.novsu.studyavka.ui.common;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Полоски сверху экрана «Итогов года» (как в историях): сколько карточек просмотрено. */
public class StoryProgressView extends View {

    private final Paint back = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private int count = 1;
    private int current;
    private float fraction;

    public StoryProgressView(Context context, AttributeSet attrs) {
        super(context, attrs);
        back.setColor(0x55FFFFFF);
        fill.setColor(0xFFFFFFFF);
    }

    public void setCount(int value) {
        count = Math.max(1, value);
        invalidate();
    }

    /** index - текущая карточка, part - сколько её показано (0..1). */
    public void setProgress(int index, float part) {
        current = index;
        fraction = part;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float gap = getResources().getDisplayMetrics().density * 4;
        float width = (getWidth() - gap * (count - 1)) / count;
        float radius = getHeight() / 2f;
        for (int i = 0; i < count; i++) {
            float left = i * (width + gap);
            rect.set(left, 0, left + width, getHeight());
            canvas.drawRoundRect(rect, radius, radius, back);
            float part = i < current ? 1f : (i == current ? fraction : 0f);
            if (part > 0) {
                rect.set(left, 0, left + width * part, getHeight());
                canvas.drawRoundRect(rect, radius, radius, fill);
            }
        }
    }
}
