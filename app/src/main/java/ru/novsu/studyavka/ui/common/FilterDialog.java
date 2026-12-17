package ru.novsu.studyavka.ui.common;

import android.content.Context;
import android.view.LayoutInflater;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.util.Filter;

/**
 * Форма фильтрации: выбираем поле, условие и вводим значение.
 * Результат - объект {@link Filter}, который экран применяет к своему списку.
 */
public final class FilterDialog {

    public interface OnFilter {
        void apply(Filter filter);
    }

    private FilterDialog() {
    }

    public static void show(Context context, String[] columns, Filter current, OnFilter listener) {
        LayoutInflater inflater = LayoutInflater.from(context);
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * context.getResources().getDisplayMetrics().density);
        box.setPadding(pad, 0, pad, 0);

        TextInputLayout tilColumn = (TextInputLayout) inflater.inflate(R.layout.item_field_dropdown, box, false);
        tilColumn.setHint("Поле");
        MaterialAutoCompleteTextView column = tilColumn.findViewById(R.id.input);
        column.setAdapter(new ArrayAdapter<>(context, android.R.layout.simple_list_item_1, columns));

        TextInputLayout tilCondition = (TextInputLayout) inflater.inflate(R.layout.item_field_dropdown, box, false);
        tilCondition.setHint("Условие");
        MaterialAutoCompleteTextView condition = tilCondition.findViewById(R.id.input);
        condition.setAdapter(new ArrayAdapter<>(context, android.R.layout.simple_list_item_1, Filter.CONDITIONS));

        TextInputLayout tilValue = (TextInputLayout) inflater.inflate(R.layout.item_field_text, box, false);
        tilValue.setHint("Значение");
        EditText value = tilValue.findViewById(R.id.input);

        // выбранные номера поля и условия (массив - чтобы менять из обработчиков)
        int[] chosen = {0, 0};
        if (current != null) {
            chosen[0] = current.column;
            chosen[1] = current.condition;
            value.setText(current.value);
        }
        column.setText(columns[chosen[0]], false);
        condition.setText(Filter.CONDITIONS[chosen[1]], false);
        column.setOnItemClickListener((p, v, position, id) -> chosen[0] = position);
        condition.setOnItemClickListener((p, v, position, id) -> chosen[1] = position);

        box.addView(tilColumn);
        box.addView(tilCondition);
        box.addView(tilValue);

        new MaterialAlertDialogBuilder(context)
                .setTitle("Фильтрация")
                .setView(box)
                .setPositiveButton("Применить", (d, w) ->
                        listener.apply(new Filter(chosen[0], chosen[1], value.getText().toString())))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
