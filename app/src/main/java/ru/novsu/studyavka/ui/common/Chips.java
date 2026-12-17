package ru.novsu.studyavka.ui.common;

import android.view.View;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

/** Заполняет ряд фильтр-чипов (например, выбор группы). */
public final class Chips {

    public interface OnSelect {
        void onSelect(int index);
    }

    private Chips() {
    }

    public static void fill(ChipGroup group, List<String> titles, int checked, OnSelect onSelect) {
        group.removeAllViews();
        group.setSingleSelection(true);
        group.setSelectionRequired(true);
        for (int i = 0; i < titles.size(); i++) {
            Chip chip = new Chip(group.getContext());
            chip.setId(View.generateViewId());
            chip.setText(titles.get(i));
            chip.setCheckable(true);
            group.addView(chip);
            if (i == checked) {
                chip.setChecked(true);
            }
            final int index = i;
            chip.setOnClickListener(v -> onSelect.onSelect(index));
        }
    }
}
