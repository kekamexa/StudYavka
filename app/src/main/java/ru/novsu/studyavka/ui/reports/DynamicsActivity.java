package ru.novsu.studyavka.ui.reports;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.model.Group;
import ru.novsu.studyavka.model.ReportRow;
import ru.novsu.studyavka.ui.common.BarChartView;
import ru.novsu.studyavka.ui.common.BaseActivity;
import ru.novsu.studyavka.ui.common.Charts;
import ru.novsu.studyavka.ui.common.Chips;
import ru.novsu.studyavka.ui.common.RowAdapter;
import ru.novsu.studyavka.ui.common.RowItem;
import ru.novsu.studyavka.ui.common.TopBar;
import ru.novsu.studyavka.util.Dates;

/** Экран «Динамика пропусков»: столбчатая диаграмма пропусков группы по месяцам. */
public class DynamicsActivity extends BaseActivity {

    private DynamicsViewModel viewModel;
    private String group;
    private List<ReportRow> lastRows = new ArrayList<>();
    private View progress;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noUser()) {
            return;
        }
        setContentView(R.layout.activity_dynamics);
        TopBar.setup(this, "Динамика пропусков");

        progress = findViewById(R.id.progress);
        tvEmpty = findViewById(R.id.tvEmpty);
        ChipGroup chips = findViewById(R.id.chips);
        BarChartView chart = findViewById(R.id.chart);
        TextView tvChartSub = findViewById(R.id.tvChartSub);

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        RowAdapter adapter = new RowAdapter();
        list.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(DynamicsViewModel.class);

        viewModel.groups.observe(this, result -> {
            if (!result.isOk() || result.data.isEmpty()) {
                progress.setVisibility(View.INVISIBLE);
                showMessage(result.isOk() ? "Нет доступных групп" : result.error);
                return;
            }
            List<String> names = new ArrayList<>();
            for (Group g : result.data) {
                names.add(g.name);
            }
            group = names.get(0);
            Chips.fill(chips, names, 0, index -> {
                group = names.get(index);
                load();
            });
            // у студента одна группа - выбор не нужен
            findViewById(R.id.chipsScroll).setVisibility(names.size() > 1 ? View.VISIBLE : View.GONE);
            load();
        });

        viewModel.months.observe(this, result -> {
            progress.setVisibility(View.INVISIBLE);
            if (!result.isOk()) {
                showMessage(result.error);
                return;
            }
            lastRows = Charts.fillMonths(result.data);   // вместе с текущим месяцем
            String[] labels = new String[lastRows.size()];
            int[] values = new int[lastRows.size()];
            List<RowItem> rows = new ArrayList<>();
            ReportRow worst = null;
            int max = 1;
            for (ReportRow r : lastRows) {
                max = Math.max(max, r.total);
            }
            for (int i = 0; i < lastRows.size(); i++) {
                ReportRow r = lastRows.get(i);
                labels[i] = Dates.monthShort(r.title);
                values[i] = r.total;
                if (r.total > 0 && (worst == null || r.total > worst.total)) {
                    worst = r;
                }
                String sub = r.marks == 0 ? "отметок пока нет"
                        : Dates.plural(r.total, "пропуск", "пропуска", "пропусков") + " · посещаемость " + r.percent() + "%";
                rows.add(new RowItem(Dates.monthTitle(r.title), sub)
                        .withCounts(r.unexcused, r.excused, r.illness)
                        .withProgress(r.total * 100 / max, R.color.accent));
            }
            chart.setData(labels, values);
            adapter.submit(rows);
            if (worst == null) {
                tvChartSub.setText(owner() + " · пропусков нет");
                showMessage(user.isStudent() ? "У вас нет пропусков" : "У группы нет пропусков");
            } else {
                tvChartSub.setText(owner() + " · больше всего - " + Dates.monthTitle(worst.title).toLowerCase());
                tvEmpty.setVisibility(View.GONE);
            }
        });

        progress.setVisibility(View.VISIBLE);
        viewModel.loadGroups(user);
    }

    private void load() {
        progress.setVisibility(View.VISIBLE);
        viewModel.load(user, group);
    }

    /** Чьи пропуски на графике: у студента - только свои (по ПЗ), у остальных - группы. */
    private String owner() {
        return user.isStudent() ? "Мои пропуски" : "Группа " + group;
    }

    private void showMessage(String text) {
        tvEmpty.setText(text);
        tvEmpty.setVisibility(View.VISIBLE);
    }
}
