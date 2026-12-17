package ru.novsu.studyavka.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputLayout;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.data.Tables;
import ru.novsu.studyavka.model.TableSpec;
import ru.novsu.studyavka.ui.common.BaseActivity;
import ru.novsu.studyavka.ui.common.FilterDialog;
import ru.novsu.studyavka.ui.common.RowAdapter;
import ru.novsu.studyavka.ui.common.RowItem;
import ru.novsu.studyavka.ui.common.TopBar;
import ru.novsu.studyavka.util.Filter;

/**
 * Список записей одной таблицы (группы, преподаватели, расписание, справочники...).
 * Поиск по тексту, меню сортировки и фильтрации, нажатие на запись - карточка
 * для изменения и удаления, кнопка «Добавить».
 */
public class TableActivity extends BaseActivity {

    public static final String EXTRA_TABLE = "table";

    /** Поля строки списка для формы фильтрации. */
    private static final String[] COLUMNS = {"Запись", "Подробности"};
    private static final int SORT_ASC = 0;
    private static final int SORT_DESC = 1;
    private static final int SORT_SUB = 2;
    private static final int SORT_BASE = 3;   // как в базе (порядок запроса)
    private static final int MENU_FILTER = 100;
    private static final int MENU_NO_FILTER = 101;

    private DataViewModel viewModel;
    private TableSpec spec;
    private RowAdapter adapter;
    private View progress;
    private TextView tvCount;
    private TextView tvEmpty;
    private List<String[]> all = new ArrayList<>();
    private String search = "";
    private int sort = SORT_BASE;
    private Filter filter;            // null - фильтр не задан
    private final List<String[]> shown = new ArrayList<>();   // записи на экране (после поиска, фильтра, сортировки)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noUser()) {
            return;
        }
        setContentView(R.layout.activity_students);
        spec = Tables.byName(getIntent().getStringExtra(EXTRA_TABLE));
        TopBar.setup(this, spec.title);
        TopBar.action(this, R.drawable.ic_sort, "Сортировка и фильтрация", this::showMenu);

        progress = findViewById(R.id.progress);
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        EditText etSearch = findViewById(R.id.etSearch);
        ((TextInputLayout) findViewById(R.id.tilSearch)).setHint("Поиск по записям");

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RowAdapter();
        adapter.setOnRowClick((item, position) -> openCard(Integer.parseInt((String) item.tag)));
        list.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(DataViewModel.class);
        viewModel.rows.observe(this, result -> {
            progress.setVisibility(View.INVISIBLE);
            if (!result.isOk()) {
                tvEmpty.setText(result.error);
                tvEmpty.setVisibility(View.VISIBLE);
                return;
            }
            all = result.data;
            show();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                search = s.toString().trim().toLowerCase(Locale.ROOT);
                show();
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
            viewModel.loadTable(spec);   // обновляем после добавления, изменения или удаления
        }
    }

    /** Показывает записи, подходящие под строку поиска и фильтр, в выбранном порядке. */
    private void show() {
        shown.clear();
        for (String[] r : all) {
            String text = (r[1] + " " + r[2]).toLowerCase(Locale.ROOT);
            boolean found = search.isEmpty() || text.contains(search);
            if (found && filter != null) {
                found = filter.matches(new String[]{r[1], r[2]});
            }
            if (found) {
                shown.add(r);
            }
        }
        if (sort == SORT_ASC) {
            shown.sort(Comparator.comparing((String[] r) -> r[1]));
        } else if (sort == SORT_DESC) {
            shown.sort(Comparator.comparing((String[] r) -> r[1]).reversed());
        } else if (sort == SORT_SUB) {
            shown.sort(Comparator.comparing((String[] r) -> r[2] == null ? "" : r[2]));
        }

        List<RowItem> rows = new ArrayList<>();
        for (String[] r : shown) {
            rows.add(new RowItem(r[1], r[2] == null || r[2].isEmpty() ? null : r[2])
                    .withArrow().withTag(r[0]));
        }
        adapter.submit(rows);
        String count = "Записей: " + rows.size();
        tvCount.setText(filter == null ? count : count + "\n" + filter.describe(COLUMNS));
        tvEmpty.setText(all.isEmpty() ? "Записей пока нет" : "Ничего не нашли - измените запрос или фильтр");
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Контекстное меню: сортировка и фильтрация списка. */
    private void showMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, SORT_ASC, 0, "По возрастанию (А-Я)");
        menu.getMenu().add(0, SORT_DESC, 1, "По убыванию (Я-А)");
        menu.getMenu().add(0, SORT_SUB, 2, "По подробностям");
        menu.getMenu().add(0, SORT_BASE, 3, "Как в базе данных");
        menu.getMenu().add(1, MENU_FILTER, 4, "Фильтрация...");
        if (filter != null) {
            menu.getMenu().add(1, MENU_NO_FILTER, 5, "Отменить фильтрацию");
        }
        menu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == MENU_FILTER) {
                FilterDialog.show(this, COLUMNS, filter, value -> {
                    filter = value;
                    show();
                });
            } else if (id == MENU_NO_FILTER) {
                filter = null;
                show();
            } else {
                sort = id;
                show();
            }
            return true;
        });
        menu.show();
    }

    /** Карточка записи (0 - новая запись). В карточку передаётся порядок записей - для перехода по ним. */
    private void openCard(int id) {
        int[] ids = new int[shown.size()];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = Integer.parseInt(shown.get(i)[0]);
        }
        Intent intent = new Intent(this, TableEditActivity.class);
        intent.putExtra(TableEditActivity.EXTRA_TABLE, spec.table);
        intent.putExtra(TableEditActivity.EXTRA_ID, id);
        intent.putExtra(TableEditActivity.EXTRA_IDS, ids);
        startActivity(intent);
    }
}
