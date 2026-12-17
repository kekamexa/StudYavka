package ru.novsu.studyavka.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.model.Student;
import ru.novsu.studyavka.ui.common.BaseActivity;
import ru.novsu.studyavka.ui.common.FilterDialog;
import ru.novsu.studyavka.ui.common.RowAdapter;
import ru.novsu.studyavka.ui.common.RowItem;
import ru.novsu.studyavka.ui.common.TopBar;
import ru.novsu.studyavka.util.Dates;
import ru.novsu.studyavka.util.Filter;

/** Экран «Студенты» (администратор): поиск, сортировка и фильтрация (меню), переход к карточке, добавление. */
public class StudentsActivity extends BaseActivity {

    private static final int MENU_FILTER = 100;
    private static final int MENU_NO_FILTER = 101;

    private StudentsViewModel viewModel;
    private View progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noUser()) {
            return;
        }
        setContentView(R.layout.activity_students);
        TopBar.setup(this, "Студенты");
        TopBar.action(this, R.drawable.ic_sort, "Сортировка и фильтрация", this::showSortMenu);

        progress = findViewById(R.id.progress);
        TextView tvCount = findViewById(R.id.tvCount);
        TextView tvEmpty = findViewById(R.id.tvEmpty);
        EditText etSearch = findViewById(R.id.etSearch);

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        RowAdapter adapter = new RowAdapter();
        adapter.setOnRowClick((item, position) -> openCard(((Student) item.tag).id));
        list.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(StudentsViewModel.class);
        viewModel.students.observe(this, result -> {
            progress.setVisibility(View.INVISIBLE);
            if (!result.isOk()) {
                tvEmpty.setText(result.error);
                tvEmpty.setVisibility(View.VISIBLE);
                return;
            }
            List<RowItem> rows = new ArrayList<>();
            for (Student s : result.data) {
                rows.add(new RowItem(s.fullName(), "зач. " + s.recordBook + " · группа " + s.groupName)
                        .withArrow().withTag(s));
            }
            adapter.submit(rows);
            String count = "Найдено: " + Dates.plural(rows.size(), "студент", "студента", "студентов");
            Filter filter = viewModel.getFilter();
            tvCount.setText(filter == null ? count : count + "\n" + filter.describe(StudentsViewModel.COLUMNS));
            tvEmpty.setText("Никого не нашли - измените запрос");
            tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
        });

        // поиск срабатывает при каждом изменении текста
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearch(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        findViewById(R.id.btnAdd).setOnClickListener(v -> openCard(0));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            progress.setVisibility(View.VISIBLE);
            viewModel.load();   // обновляем после добавления, изменения или удаления
        }
    }

    /** Контекстное меню: сортировка и фильтрация списка. */
    private void showSortMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, StudentsViewModel.SORT_NAME, 0, "По фамилии (А-Я)");
        menu.getMenu().add(0, StudentsViewModel.SORT_NAME_DESC, 1, "По фамилии (Я-А)");
        menu.getMenu().add(0, StudentsViewModel.SORT_GROUP, 2, "По группе");
        menu.getMenu().add(0, StudentsViewModel.SORT_RECORD, 3, "По номеру зачётки");
        menu.getMenu().add(1, MENU_FILTER, 4, "Фильтрация...");
        if (viewModel.getFilter() != null) {
            menu.getMenu().add(1, MENU_NO_FILTER, 5, "Отменить фильтрацию");
        }
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == MENU_FILTER) {
                FilterDialog.show(this, StudentsViewModel.COLUMNS, viewModel.getFilter(), viewModel::setFilter);
            } else if (item.getItemId() == MENU_NO_FILTER) {
                viewModel.setFilter(null);
            } else {
                viewModel.setSort(item.getItemId());
            }
            return true;
        });
        menu.show();
    }

    /** Открывает карточку студента (0 - новый студент). */
    private void openCard(int id) {
        Intent intent = new Intent(this, StudentEditActivity.class);
        intent.putExtra(StudentEditActivity.EXTRA_ID, id);
        intent.putExtra(StudentEditActivity.EXTRA_IDS, viewModel.ids());
        startActivity(intent);
    }
}
