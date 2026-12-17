package ru.novsu.studyavka.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.Tables;
import ru.novsu.studyavka.model.TableSpec;
import ru.novsu.studyavka.ui.common.BaseActivity;
import ru.novsu.studyavka.ui.common.RowAdapter;
import ru.novsu.studyavka.ui.common.RowItem;
import ru.novsu.studyavka.ui.common.StatsView;
import ru.novsu.studyavka.ui.common.TopBar;

/**
 * Экран «Данные» (только администратор): количество записей и переход к таблицам.
 * В каждой таблице можно добавить, изменить и удалить запись.
 */
public class DataActivity extends BaseActivity {

    private DataViewModel viewModel;
    private RowAdapter adapter;
    private StatsView stats;
    private View progress;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noUser()) {
            return;
        }
        setContentView(R.layout.activity_list);
        TopBar.setup(this, "Данные и справочники");
        progress = findViewById(R.id.progress);
        tvEmpty = findViewById(R.id.tvEmpty);
        stats = findViewById(R.id.stats);
        stats.setVisibility(View.VISIBLE);

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RowAdapter();
        adapter.setOnRowClick((item, position) -> {
            String table = (String) item.tag;
            Intent intent;
            if (table.equals("students")) {
                intent = new Intent(this, StudentsActivity.class);
            } else {
                intent = new Intent(this, TableActivity.class);
                intent.putExtra(TableActivity.EXTRA_TABLE, table);
            }
            startActivity(intent);
        });
        list.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(DataViewModel.class);
        viewModel.counts.observe(this, this::show);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            progress.setVisibility(View.VISIBLE);
            viewModel.loadCounts();   // обновляем после изменений в таблицах
        }
    }

    private void show(Result<int[]> result) {
        progress.setVisibility(View.INVISIBLE);
        if (!result.isOk()) {
            tvEmpty.setText(result.error);
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }
        int[] c = result.data;
        // c[0] - студенты, дальше - таблицы DataViewModel.ALL по порядку
        stats.setItems(new String[]{"Студенты", "Группы", "Занятия"},
                new int[]{c[0], c[1 + index(Tables.GROUP)], c[1 + index(Tables.SCHEDULE)]}, new int[]{0, 0, 0});

        List<RowItem> rows = new ArrayList<>();
        rows.add(RowItem.header("Учебный процесс"));
        rows.add(new RowItem("Студенты", "ФИО, зачётная книжка, группа")
                .withIcon(R.drawable.ic_school).withRight(String.valueOf(c[0])).withArrow().withTag("students"));
        for (TableSpec spec : Tables.MAIN) {
            rows.add(row(spec, c));
        }
        rows.add(RowItem.header("Справочники"));
        for (TableSpec spec : Tables.DICTIONARIES) {
            rows.add(row(spec, c));
        }
        adapter.submit(rows);
    }

    private RowItem row(TableSpec spec, int[] c) {
        return new RowItem(spec.title, spec.hint).withIcon(spec.icon)
                .withRight(String.valueOf(c[1 + index(spec)])).withArrow().withTag(spec.table);
    }

    private int index(TableSpec spec) {
        for (int i = 0; i < DataViewModel.ALL.length; i++) {
            if (DataViewModel.ALL[i] == spec) {
                return i;
            }
        }
        return 0;
    }
}
