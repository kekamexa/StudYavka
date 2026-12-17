package ru.novsu.studyavka.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.model.Group;
import ru.novsu.studyavka.model.Student;
import ru.novsu.studyavka.ui.common.BaseActivity;
import ru.novsu.studyavka.ui.common.TopBar;

/**
 * Карточка студента: добавление (id = 0), изменение и удаление записи таблицы students.
 * Кнопки вверху переключают на первую, предыдущую, следующую и последнюю запись списка.
 */
public class StudentEditActivity extends BaseActivity {

    public static final String EXTRA_ID = "id_student";
    public static final String EXTRA_IDS = "ids";

    private StudentEditViewModel viewModel;
    private int id;
    private int[] ids;
    private List<Group> groups = new ArrayList<>();
    private int idGroup;

    private View progress;
    private TextInputLayout tilLast, tilFirst, tilRecord, tilGroup;
    private EditText etLast, etFirst, etMiddle, etRecord;
    private MaterialAutoCompleteTextView etGroup;
    private TextView tvPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noUser()) {
            return;
        }
        setContentView(R.layout.activity_student_edit);
        id = getIntent().getIntExtra(EXTRA_ID, 0);
        ids = getIntent().getIntArrayExtra(EXTRA_IDS);
        TopBar.setup(this, id == 0 ? "Новый студент" : "Карточка студента");

        progress = findViewById(R.id.progress);
        tilLast = findViewById(R.id.tilLast);
        tilFirst = findViewById(R.id.tilFirst);
        tilRecord = findViewById(R.id.tilRecord);
        tilGroup = findViewById(R.id.tilGroup);
        etLast = findViewById(R.id.etLast);
        etFirst = findViewById(R.id.etFirst);
        etMiddle = findViewById(R.id.etMiddle);
        etRecord = findViewById(R.id.etRecord);
        etGroup = findViewById(R.id.etGroup);
        tvPosition = findViewById(R.id.tvPosition);

        etGroup.setOnItemClickListener((parent, view, position, rowId) -> {
            idGroup = groups.get(position).id;
            tilGroup.setError(null);
        });

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        View btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setVisibility(id == 0 ? View.GONE : View.VISIBLE);
        btnDelete.setOnClickListener(v -> confirmDelete());
        findViewById(R.id.btnFirst).setOnClickListener(v -> moveTo(0));
        findViewById(R.id.btnPrev).setOnClickListener(v -> move(-1));
        findViewById(R.id.btnNext).setOnClickListener(v -> move(1));
        findViewById(R.id.btnLast).setOnClickListener(v -> moveTo(ids == null ? -1 : ids.length - 1));

        viewModel = new ViewModelProvider(this).get(StudentEditViewModel.class);

        viewModel.groups.observe(this, result -> {
            if (!result.isOk()) {
                toast(result.error);
                return;
            }
            groups = result.data;
            List<String> names = new ArrayList<>();
            for (Group g : groups) {
                names.add(g.name + " (" + g.course + " курс)");
            }
            etGroup.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
            if (id != 0) {
                load();
            }
        });

        viewModel.student.observe(this, result -> {
            progress.setVisibility(View.INVISIBLE);
            if (!result.isOk() || result.data == null) {
                toast(result.isOk() ? "Студент не найден" : result.error);
                return;
            }
            show(result.data);
        });

        viewModel.done.observe(this, result -> {
            progress.setVisibility(View.INVISIBLE);
            if (result.isOk()) {
                toast(result.data);
                finish();
            } else {
                // например, удалить нельзя: у студента есть отметки посещаемости
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Не получилось")
                        .setMessage(result.error)
                        .setPositiveButton("Понятно", null)
                        .show();
            }
        });

        viewModel.loadGroups();
    }

    private void load() {
        progress.setVisibility(View.VISIBLE);
        updatePosition();
        viewModel.load(id);
    }

    private void show(Student s) {
        etLast.setText(s.lastName);
        etFirst.setText(s.firstName);
        etMiddle.setText(s.middleName);
        etRecord.setText(s.recordBook);
        idGroup = s.idGroup;
        for (int i = 0; i < groups.size(); i++) {
            if (groups.get(i).id == s.idGroup) {
                etGroup.setText(etGroup.getAdapter().getItem(i).toString(), false);
            }
        }
    }

    /** Переход к соседней записи списка. */
    private void move(int step) {
        int index = indexOf(id) + step;
        if (index < 0 || index >= ids.length) {
            toast(step < 0 ? "Это первая запись" : "Это последняя запись");
            return;
        }
        moveTo(index);
    }

    /** Переход к записи с номером index (первая - 0, последняя - ids.length - 1). */
    private void moveTo(int index) {
        if (ids == null || index < 0 || index >= ids.length || ids[index] == id) {
            return;
        }
        id = ids[index];
        load();
    }

    private void updatePosition() {
        View navBox = findViewById(R.id.navBox);
        if (id == 0 || ids == null || ids.length == 0) {
            navBox.setVisibility(View.GONE);
            return;
        }
        navBox.setVisibility(View.VISIBLE);
        tvPosition.setText((indexOf(id) + 1) + " из " + ids.length);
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

    /** Проверка полей и сохранение. */
    private void save() {
        boolean ok = required(tilLast, etLast) & required(tilFirst, etFirst) & required(tilRecord, etRecord);
        if (idGroup == 0) {
            tilGroup.setError("Выберите группу");
            ok = false;
        }
        if (!ok) {
            return;
        }
        Student s = new Student();
        s.id = id;
        s.lastName = etLast.getText().toString().trim();
        s.firstName = etFirst.getText().toString().trim();
        String middle = etMiddle.getText().toString().trim();
        s.middleName = middle.isEmpty() ? null : middle;
        s.recordBook = etRecord.getText().toString().trim();
        s.idGroup = idGroup;
        progress.setVisibility(View.VISIBLE);
        viewModel.save(s);
    }

    private boolean required(TextInputLayout til, EditText et) {
        if (et.getText().toString().trim().isEmpty()) {
            til.setError("Заполните поле");
            return false;
        }
        til.setError(null);
        return true;
    }

    /** Удаление только после подтверждения - защита от случайного нажатия. */
    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Удалить студента?")
                .setMessage(etLast.getText() + " " + etFirst.getText()
                        + " будет удалён из базы данных. Это действие нельзя отменить.")
                .setPositiveButton(R.string.delete, (d, w) -> {
                    progress.setVisibility(View.VISIBLE);
                    viewModel.delete(id);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
