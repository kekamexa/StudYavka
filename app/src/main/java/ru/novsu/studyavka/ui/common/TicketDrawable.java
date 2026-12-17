package ru.novsu.studyavka.ui.common;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/**
 * Фон «студенческого пропуска»: скруглённая карточка с двумя полукруглыми вырезами
 * по бокам - как у настоящего билета. Вырезы прозрачные: сквозь них видно фон экрана.
 */
public class TicketDrawable extends Drawable {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path card = new Path();
    private final Path notches = new Path();
    private final float corner;
    private final float notchRadius;
    private float notchY;   // высота вырезов от верхнего края карточки

    public TicketDrawable(int color, float corner, float notchRadius) {
        paint.setColor(color);
        this.corner = corner;
        this.notchRadius = notchRadius;
    }

    /** Где делать вырезы (обычно - на уровне пунктирной линии). */
    public void setNotchY(float y) {
        notchY = y;
        updatePath(getBounds());
        invalidateSelf();
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        updatePath(bounds);
    }

    private void updatePath(Rect b) {
        card.reset();
        card.addRoundRect(b.left, b.top, b.right, b.bottom, corner, corner, Path.Direction.CW);
        if (notchY > 0) {
            notches.reset();
            notches.addCircle(b.left, b.top + notchY, notchRadius, Path.Direction.CW);
            notches.addCircle(b.right, b.top + notchY, notchRadius, Path.Direction.CW);
            card.op(notches, Path.Op.DIFFERENCE);   // вырезаем полукруги из карточки
        }
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.drawPath(card, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
