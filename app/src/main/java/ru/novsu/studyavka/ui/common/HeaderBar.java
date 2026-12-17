package ru.novsu.studyavka.ui.common;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.core.content.ContextCompat;

import ru.novsu.studyavka.R;

/**
 * Верхняя панель экрана: заголовок, кнопка «Назад», поиск и т.д.
 * Лежит поверх содержимого и закрашена цветом фона, снизу - тонкая линия.
 *
 * Чтобы первая строка не пряталась под панелью, прокручиваемый блок помечается android:tag="under_bar" -
 * панель сама добавит ему отступ сверху, равный своей высоте.
 */
public class HeaderBar extends LinearLayout {

    private static final String UNDER_BAR = "under_bar";

    private final Paint divider = new Paint();
    private final int background;
    private int appliedHeight;

    public HeaderBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        setOrientation(VERTICAL);
        setWillNotDraw(false);
        background = ContextCompat.getColor(context, R.color.bg);
        divider.setColor(ContextCompat.getColor(context, R.color.line));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        // отступ сверху у прокручиваемого содержимого = высота панели
        if (h != appliedHeight) {
            int delta = h - appliedHeight;
            appliedHeight = h;
            View root = getRootView();
            post(() -> addTopPadding(root, delta));
        }
    }

    private void addTopPadding(View view, int delta) {
        if (UNDER_BAR.equals(view.getTag())) {
            view.setPadding(view.getPaddingLeft(), view.getPaddingTop() + delta,
                    view.getPaddingRight(), view.getPaddingBottom());
            return;
        }
        if (view instanceof ViewGroup && view != this) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                addTopPadding(group.getChildAt(i), delta);
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawColor(background);
        float density = getResources().getDisplayMetrics().density;
        canvas.drawRect(0, getHeight() - density, getWidth(), getHeight(), divider);
    }
}
