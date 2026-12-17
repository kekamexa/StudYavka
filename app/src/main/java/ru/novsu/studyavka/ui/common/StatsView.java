package ru.novsu.studyavka.ui.common;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import ru.novsu.studyavka.R;

/** Ряд карточек со счётчиками: «● Неуваж. 12», «● Уваж. 3», «● Болезнь 5». */
public class StatsView extends LinearLayout {

    public StatsView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setOrientation(HORIZONTAL);
    }

    /** colors - ресурсы цветов точек (0 - без точки). */
    public void setItems(String[] labels, int[] values, int[] colors) {
        removeAllViews();
        for (int i = 0; i < labels.length; i++) {
            addView(box(labels[i], values[i], colors[i], i));
        }
    }

    /** Стандартный набор: три вида пропусков. */
    public void setAbsences(int unexcused, int excused, int illness) {
        setItems(new String[]{"Неуваж.", "Уваж.", "Болезнь"},
                new int[]{unexcused, excused, illness},
                new int[]{R.color.unexcused, R.color.excused, R.color.illness});
    }

    private View box(String label, int value, int color, int index) {
        Context c = getContext();
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(VERTICAL);
        box.setBackgroundResource(R.drawable.bg_card);
        int pad = dp(12);
        box.setPadding(pad, pad, pad, pad);
        LayoutParams lp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1);
        if (index > 0) {
            lp.setMarginStart(dp(8));
        }
        box.setLayoutParams(lp);

        LinearLayout top = new LinearLayout(c);
        top.setGravity(Gravity.CENTER_VERTICAL);
        if (color != 0) {
            View dot = new View(c);
            dot.setBackgroundResource(R.drawable.dot);
            dot.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(c, color)));
            LayoutParams dotLp = new LayoutParams(dp(7), dp(7));
            dotLp.setMarginEnd(dp(6));
            top.addView(dot, dotLp);
        }
        TextView tvLabel = new TextView(c);
        tvLabel.setText(label);
        tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvLabel.setTextColor(ContextCompat.getColor(c, R.color.muted));
        top.addView(tvLabel);
        box.addView(top);

        TextView tvValue = new TextView(c);
        tvValue.setText(String.valueOf(value));
        tvValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        tvValue.setTextColor(ContextCompat.getColor(c, R.color.text));
        tvValue.setTypeface(tvValue.getTypeface(), android.graphics.Typeface.BOLD);
        tvValue.setPadding(0, dp(4), 0, 0);
        box.addView(tvValue);
        return box;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
