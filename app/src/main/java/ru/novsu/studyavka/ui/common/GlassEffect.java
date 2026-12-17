package ru.novsu.studyavka.ui.common;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.core.content.ContextCompat;

import ru.novsu.studyavka.R;

/**
 * «Матовое стекло» как в Telegram: делает размытую копию того, что лежит под панелью.
 * Используется нижним меню (AnimatedTabBar) и верхней панелью (HeaderBar).
 *
 * Как работает: часть экрана под панелью рисуется в маленькую картинку (в 8 раз меньше),
 * картинка размывается и растягивается на всю панель. Копия обновляется при прокрутке и изменении экрана.
 */
public class GlassEffect {

    private static final float SCALE = 8f;
    private static final int RADIUS = 7;

    private final View host;          // панель, на которой рисуется стекло
    private View target;              // то, что лежит под панелью
    private Bitmap bitmap;
    private Canvas bitmapCanvas;
    private boolean dirty = true;
    private boolean capturing;
    private final int background;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect src = new Rect();
    private final RectF dst = new RectF();
    private final int[] targetLocation = new int[2];
    private final int[] hostLocation = new int[2];

    private long lastCapture;

    /**
     * Перед каждой отрисовкой экрана: если что-то изменилось - делаем новую копию.
     * Чтобы не тормозить при прокрутке, копия делается не чаще одного раза в 30 мс.
     */
    private final ViewTreeObserver.OnPreDrawListener preDraw = () -> {
        if (dirty && !capturing) {
            long now = android.os.SystemClock.uptimeMillis();
            if (now - lastCapture >= 30) {
                dirty = false;
                lastCapture = now;
                capture();
            } else {
                retryLater();   // догоним через пару кадров
            }
        }
        return true;
    };
    private final ViewTreeObserver.OnScrollChangedListener scrolled = this::refresh;
    private final ViewTreeObserver.OnGlobalLayoutListener layoutChanged = this::refresh;

    /** Повторить снимок чуть позже (отдельный метод: в лямбде поля host ещё нельзя использовать напрямую). */
    private void retryLater() {
        host.postInvalidateDelayed(30);
    }

    public GlassEffect(View host) {
        this.host = host;
        background = ContextCompat.getColor(host.getContext(), R.color.bg);
    }

    public void setTarget(View view) {
        target = view;
        refresh();
    }

    /** Просит заново сделать размытую копию. */
    public void refresh() {
        dirty = true;
        host.invalidate();
    }

    /** true - сейчас идёт снимок экрана (панель в это время себя не рисует). */
    public boolean isCapturing() {
        return capturing;
    }

    /** Вызывается из onAttachedToWindow панели. */
    public void attach() {
        ViewTreeObserver vto = host.getViewTreeObserver();
        vto.addOnPreDrawListener(preDraw);
        vto.addOnScrollChangedListener(scrolled);
        vto.addOnGlobalLayoutListener(layoutChanged);
    }

    /** Вызывается из onDetachedFromWindow панели. */
    public void detach() {
        ViewTreeObserver vto = host.getViewTreeObserver();
        vto.removeOnPreDrawListener(preDraw);
        vto.removeOnScrollChangedListener(scrolled);
        vto.removeOnGlobalLayoutListener(layoutChanged);
    }

    /** Рисует размытую копию на всю панель (обрезку по форме делает сама панель). */
    public void draw(Canvas canvas) {
        if (bitmap == null) {
            return;
        }
        src.set(0, 0, bitmap.getWidth(), bitmap.getHeight());
        dst.set(0, 0, host.getWidth(), host.getHeight());
        canvas.drawBitmap(bitmap, src, dst, paint);
    }

    private void capture() {
        if (target == null || host.getWidth() == 0 || host.getHeight() == 0) {
            return;
        }
        int w = Math.max(1, Math.round(host.getWidth() / SCALE));
        int h = Math.max(1, Math.round(host.getHeight() / SCALE));
        if (bitmap == null || bitmap.getWidth() != w || bitmap.getHeight() != h) {
            bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            bitmapCanvas = new Canvas(bitmap);
        }
        target.getLocationInWindow(targetLocation);
        host.getLocationInWindow(hostLocation);

        bitmap.eraseColor(background);
        bitmapCanvas.save();
        bitmapCanvas.scale(1f / SCALE, 1f / SCALE);
        bitmapCanvas.translate(targetLocation[0] - hostLocation[0], targetLocation[1] - hostLocation[1]);
        capturing = true;
        try {
            target.draw(bitmapCanvas);
        } catch (RuntimeException ignored) {
            // если что-то не удалось нарисовать - панель просто будет без размытия
        } finally {
            capturing = false;
        }
        bitmapCanvas.restore();
        StackBlur.blur(bitmap, RADIUS);
        host.invalidate();
    }
}
