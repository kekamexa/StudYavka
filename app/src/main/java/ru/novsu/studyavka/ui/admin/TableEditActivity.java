package ru.novsu.studyavka.ui.admin;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.data.Tables;
import ru.novsu.studyavka.model.Field;
import ru.novsu.studyavka.model.TableSpec;
import ru.novsu.studyavka.ui.common.BaseActivity;
import ru.novsu.studyavka.ui.common.TopBar;

/**
 * Карточка записи любой таблицы: добавление (id = 0), изменение и удаление.
 * Поля формы строятся по описанию таблицы ({@link TableSpec}):
 * текст и числа вводятся с клавиатуры, дата и время выбираются в диалоге, связи - из списка.
 * Кнопки вверху переключают на первую, предыдущую, следующую и последнюю запись списка.
 */
public class TableEditActivity extends BaseActivity {

    public static final String EXTRA_TABLE = "table";
    public static final String EXTRA_ID = "id";
    public static final String EXTRA_IDS = "ids";   // порядок записей в списке - для перехода по ним

    private static final DateTimeFormatter SHOW_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private TableEditViewModel viewModel;
    private TableSpec spec;
    private int id;
    private int[] ids;
    private View progress;

    private TextInputLayout[] boxes;
    private EditText[] inputs;
    /** Значения полей в «базовом» виде: 2026-09-01, 08:30, id из списка. */
    private String[] values;
    private List<List<String[]>> lookups;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noUser()) {
            return;
        }
        setContentView(R.layout.activity_table_edit);
        spec = Tables.byName(getIntent().getStringExtra(EXTRA_TABLE));
        id = getIntent().getIntExtra(EXTRA_ID, 0);
        ids = getIntent().getIntArrayExtra(EXTRA_IDS);
        TopBar.setup(this, id == 0 ? "Добавить " + spec.one : spec.title);
        progress = findViewById(R.id.progress);

        buildForm();

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        View btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setVisibility(id == 0 ? View.GONE : View.VISIBLE);
        btnDelete.setOnClickListener(v -> confirmDelete());

        // переход по записям: первая, предыдущая, следующая, последняя
        findViewById(R.id.btnFirst).setOnClickListener(v -> moveTo(0));
        findViewById(R.id.btnPrev).setOnClickListener(v -> move(-1));
        findViewById(R.id.btnNext).setOnClickListener(v -> move(1));
        findViewById(R.id.btnLast).setOnClickListener(v -> moveTo(ids == null ? -1 : ids.length - 1));

        viewModel = new ViewModelProvider(this).get(TableEditViewModel.class);

        // сначала загружаются выпадающие списки, потом сама запись
        viewModel.lookups.observe(this, result -> {
            if (!result.isOk()) {
                progress.setVisibility(View.INVISIBLE);
                showError(result.error);
                return;
            }
            lookups = result.data;
            fillDropdowns();
            if (id != 0) {
                load();
            } else {
                progress.setVisibility(View.INVISIBLE);
            }
        });

        viewModel.values.observe(this, result -> {
            progress.setVisibility(View.INVISIBLE);
            if (!result.isOk() || result.data == null) {
                toast(result.isOk() ? "Запись не найдена" : result.error);
                return;
            }
            for (int i = 0; i < spec.fields.length; i++) {
                setValue(i, result.data[i]);
            }
        });

        viewModel.done.observe(this, result -> {
            progress.setVisibility(View.INVISIBLE);
            if (result.isOk()) {
                toast(result.data);
                finish();
            } else {
                // например, удалить нельзя: на запись ссылаются другие таблицы
                showError(result.error);
            }
        });

        progress.setVisibility(View.VISIBLE);
        viewModel.loadLookups(spec);
    }

    private void load() {
        progress.setVisibility(View.VISIBLE);
        updatePosition();
        viewModel.load(spec, id);
    }

    private void move(int step) {
        int index = indexOf(id) + step;
        if (index < 0 || ids == null || index >= ids.length) {
            toast(step < 0 ? "Это первая запись" : "Это последняя запись");
            return;
        }
        moveTo(index);
    }

    private void moveTo(int index) {
        if (ids == null || index < 0 || index >= ids.length || ids[index] == id) {
            return;
        }
        id = ids[index];
        for (TextInputLayout box : boxes) {
            box.setError(null);
        }
        load();
    }

    /** Подпись «N из M» и видимость панели перехода (у новой записи её нет). */
    private void updatePosition() {
        View navBox = findViewById(R.id.navBox);
        if (id == 0 || ids == null || ids.length == 0 || indexOf(id) < 0) {
            navBox.setVisibility(View.GONE);
            return;
        }
        navBox.setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.tvPosition)).setText((indexOf(id) + 1) + " из " + ids.length);
    }

    private int indexOf(int value) {
        if (ids == null) {
            return -1;
        }
        for (int i = 0; i < ids.length; i++) {
            if (ids[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /** Создаёт поле формы для каждого столбца таблицы. */
    private void buildForm() {
        LinearLayout container = findViewById(R.id.fields);
        LayoutInflater inflater = LayoutInflater.from(this);
        int n = spec.fields.length;
        boxes = new TextInputLayout[n];
        inputs = new EditText[n];
        values = new String[n];

        for (int i = 0; i < n; i++) {
            Field f = spec.fields[i];
            int layout = f.type == Field.Type.LOOKUP ? R.layout.item_field_dropdown : R.layout.item_field_text;
            TextInputLayout box = (TextInputLayout) inflater.inflate(layout, container, false);
            EditText input = box.findViewById(R.id.input);
            box.setHint(f.title);
            final int index = i;

            switch (f.type) {
                case TEXT:
                    input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
                    input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(f.maxLength)});
                    break;
                case NUMBER:
                    input.setInputType(InputType.TYPE_CLASS_NUMBER);
                    input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(f.maxLength)});
                    break;
                case DATE:
                case TIME:
                    // дату и время выбираем в диалоге - так не будет ошибок формата
                    input.setFocusable(false);
                    input.setOnClickListener(v -> pick(index));
                    box.setEndIconMode(TextInputLayout.END_ICON_CUSTOM);
                    box.setEndIconDrawable(f.type == Field.Type.DATE ? R.drawable.ic_calendar : R.drawable.ic_time);
                    box.setEndIconOnClickListener(v -> pick(index));
                    break;
                case LOOKUP:
                    ((MaterialAutoCompleteTextView) input).setOnItemClickListener((parent, view, position, rowId) -> {
                        // первая строка списка у необязательного поля - «не выбрано»
                        int shift = f.required ? 0 : 1;
                        values[index] = position < shift ? null : lookups.get(index).get(position - shift)[0];
                        box.setError(null);
                    });
                    break;
            }
            container.addView(box);
            boxes[i] = box;
            inputs[i] = input;
        }
    }

    private void fillDropdowns() {
        for (int i = 0; i < spec.fields.length; i++) {
            if (lookups.get(i) == null) {
                continue;
            }
            List<String> names = new ArrayList<>();
            if (!spec.fields[i].required) {
                names.add("- не выбрано -");
            }
            for (String[] option : lookups.get(i)) {
                names.add(option[1]);
            }
            ((MaterialAutoCompleteTextView) inputs[i])
                    .setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
        }
    }

    /** Показывает значение из базы в поле формы. */
    private void setValue(int i, String value) {
        Field f = spec.fields[i];
        values[i] = value;
        if (value == null) {
            if (inputs[i] instanceof MaterialAutoCompleteTextView) {
                ((MaterialAutoCompleteTextView) inputs[i]).setText("", false);
            } else {
                inputs[i].setText("");
            }
            return;
        }
        switch (f.type) {
            case DATE:
                inputs[i].setText(LocalDate.parse(value).format(SHOW_DATE));
                break;
            case LOOKUP:
                ((MaterialAutoCompleteTextView) inputs[i]).setText("", false);
                for (String[] option : lookups.get(i)) {
                    if (option[0].equals(value)) {
                        ((MaterialAutoCompleteTextView) inputs[i]).setText(option[1], false);
                    }
                }
                break;
            default:
                inputs[i].setText(value);
        }
    }

    /** Диалог выбора даты или времени. */
    private void pick(int i) {
        Field f = spec.fields[i];
        if (f.type == Field.Type.DATE) {
            LocalDate d = values[i] != null ? LocalDate.parse(values[i]) : LocalDate.now();
            new DatePickerDialog(this, (view, year, month, day) -> {
                setValue(i, LocalDate.of(year, month + 1, day).toString());
                boxes[i].setError(null);
            }, d.getYear(), d.getMonthValue() - 1, d.getDayOfMonth()).show();
        } else {
            LocalTime t = values[i] != null ? LocalTime.parse(values[i]) : LocalTime.of(8, 30);
            new TimePickerDialog(this, (view, hour, minute) -> {
                setValue(i, String.format("%02d:%02d", hour, minute));
                boxes[i].setError(null);
            }, t.getHour(), t.getMinute(), true).show();
        }
    }

    /** Проверка обязательных полей и сохранение. */
    private void save() {
        boolean ok = true;
        String[] data = new String[spec.fields.length];
        for (int i = 0; i < spec.fields.length; i++) {
            Field f = spec.fields[i];
            String value;
            if (f.type == Field.Type.TEXT || f.type == Field.Type.NUMBER) {
                value = inputs[i].getText().toString().trim();
                if (value.isEmpty()) {
                    value = null;
                }
            } else {
                value = values[i];
            }
            if (value == null && f.required) {
                boxes[i].setError(f.type == Field.Type.LOOKUP ? "Выберите значение" : "Заполните поле");
                ok = false;
            } else {
                boxes[i].setError(null);
            }
            data[i] = value;
        }
        if (!ok) {
            return;
        }
        progress.setVisibility(View.VISIBLE);
        viewModel.save(spec, id, data);
    }

    /** Удаление только после подтверждения - защита от случайного нажатия. */
    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Удалить " + spec.one + "?")
                .setMessage("Запись будет удалена из базы данных. Это действие нельзя отменить.")
                .setPositiveButton(R.string.delete, (d, w) -> {
                    progress.setVisibility(View.VISIBLE);
                    viewModel.delete(spec, id);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showError(String text) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Не получилось")
                .setMessage(text)
                .setPositiveButton("Понятно", null)
                .show();
    }
}
