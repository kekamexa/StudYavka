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

/** Подписи к диаграмме: «● Присутствовал ...... 14». */
public class LegendView extends LinearLayout {

    public LegendView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setOrientation(VERTICAL);
    }

    public void setItems(String[] labels, int[] values, int[] colorRes) {
        removeAllViews();
        Context c = getContext();
        for (int i = 0; i < labels.length; i++) {
            LinearLayout row = new LinearLayout(c);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(4), 0, dp(4));

            View dot = new View(c);
            dot.setBackgroundResource(R.drawable.dot);
            dot.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(c, colorRes[i])));
            LayoutParams dotLp = new LayoutParams(dp(9), dp(9));
            dotLp.setMarginEnd(dp(8));
            row.addView(dot, dotLp);

            TextView name = new TextView(c);
            name.setText(labels[i]);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            name.setTextColor(ContextCompat.getColor(c, R.color.muted));
            row.addView(name, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));

            TextView value = new TextView(c);
            value.setText(String.valueOf(values[i]));
            value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            value.setTextColor(ContextCompat.getColor(c, R.color.text));
            value.setTypeface(value.getTypeface(), android.graphics.Typeface.BOLD);
            row.addView(value);

            addView(row);
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
