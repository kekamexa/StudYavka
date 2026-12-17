package ru.novsu.studyavka.ui.common;

import android.app.Activity;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import ru.novsu.studyavka.R;

/** Верхняя панель экрана: кнопка «Назад», заголовок и необязательная кнопка действия. */
public final class TopBar {

    private TopBar() {
    }

    public static void setup(Activity activity, String title) {
        ((TextView) activity.findViewById(R.id.tvBarTitle)).setText(title);
        activity.findViewById(R.id.btnBack).setOnClickListener(v -> activity.finish());
    }

    public static void action(Activity activity, int icon, String hint, View.OnClickListener listener) {
        ImageButton button = activity.findViewById(R.id.btnAction);
        button.setImageResource(icon);
        button.setContentDescription(hint);
        button.setTooltipText(hint);
        button.setVisibility(View.VISIBLE);
        button.setOnClickListener(listener);
    }
}
