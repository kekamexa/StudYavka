package ru.novsu.studyavka.ui.reports;

import android.content.Intent;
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
import ru.novsu.studyavka.model.ReportRow;
import ru.novsu.studyavka.model.Summary;
import ru.novsu.studyavka.ui.common.BaseActivity;
import ru.novsu.studyavka.ui.common.Charts;
import ru.novsu.studyavka.ui.common.Chips;
import ru.novsu.studyavka.ui.common.DonutView;
import ru.novsu.studyavka.ui.common.LegendView;
import ru.novsu.studyavka.ui.common.LineChartView;
import ru.novsu.studyavka.ui.common.RingView;
import ru.novsu.studyavka.ui.common.RowAdapter;
import ru.novsu.studyavka.ui.common.RowItem;
import ru.novsu.studyavka.ui.common.StatsView;
import ru.novsu.studyavka.ui.common.TopBar;
import ru.novsu.studyavka.util.Dates;

/**
 * Экран отчёта. Один экран показывает четыре отчёта:
 * по группе, студенты с N пропусками, по курсу, рейтинг групп.
 */
public class ReportActivity extends BaseActivity {

    public static final String EXTRA_TYPE = "type";
    public static final String GROUP = "group";
    public static final String ABSENCES = "absences";
    public static final String COURSE = "course";
    public static final String RATING = "rating";
    public static final String SPECIALTY = "specialty";

    private ReportViewModel viewModel;
    private String type;
    private String option;      // выбранная группа / месяц / курс
    private int n = 3;          // параметр N
    private int maxValue = 1;   // самое большое значение в отчёте (для полосок)
    private List<ReportRow> lastRows = new ArrayList<>();

    private View progress;
    private TextView tvEmpty;
    private TextView tvN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noUser()) {
            return;
        }
        setContentView(R.layout.activity_report);
        type = getIntent().getStringExtra(EXTRA_TYPE);
        TopBar.setup(this, title());

        progress = findViewById(R.id.progress);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvN = findViewById(R.id.tvN);
        ChipGroup chips = findViewById(R.id.chips);
        View summaryBox = findViewById(R.id.summaryBox);
        RingView ring = findViewById(R.id.ring);
        TextView tvSumTitle = findViewById(R.id.tvSumTitle);
        TextView tvSumValue = findViewById(R.id.tvSumValue);
        TextView tvSumSub = findViewById(R.id.tvSumSub);
        StatsView stats = findViewById(R.id.stats);
        TextView tvListTitle = findViewById(R.id.tvListTitle);
        View donutCard = findViewById(R.id.donutCard);
        DonutView donut = findViewById(R.id.donut);
        LegendView legend = findViewById(R.id.legend);
        View chartCard = findViewById(R.id.chartCard);
        LineChartView lineChart = findViewById(R.id.lineChart);
        TextView tvChartSub = findViewById(R.id.tvChartSub);

        // параметр N есть только у отчёта «Студенты с N пропусками»
        if (ABSENCES.equals(type)) {
            findViewById(R.id.nBox).setVisibility(View.VISIBLE);
            tvN.setText(String.valueOf(n));
            findViewById(R.id.btnMinus).setOnClickListener(v -> changeN(-1));
            findViewById(R.id.btnPlus).setOnClickListener(v -> changeN(1));
        }
        if (RATING.equals(type)) {
            findViewById(R.id.chipsScroll).setVisibility(View.GONE);
        }

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        RowAdapter adapter = new RowAdapter();
        adapter.setOnRowClick((item, position) -> {
            if (item.tag instanceof Integer) {
                Intent intent = new Intent(this, StudentReportActivity.class);
                intent.putExtra(StudentReportActivity.EXTRA_ID, (Integer) item.tag);
                startActivity(intent);
            }
        });
        list.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ReportViewModel.class);

        // 1. загрузили варианты фильтра - показываем чипы и строим отчёт
        viewModel.options.observe(this, result -> {
            if (!result.isOk()) {
                progress.setVisibility(View.INVISIBLE);
                showMessage(result.error);
                return;
            }
            List<String> values = result.data;
            if (values.isEmpty() && !RATING.equals(type)) {
                progress.setVisibility(View.INVISIBLE);
                showMessage("Нет доступных данных для отчёта");
                return;
            }
            List<String> titles = new ArrayList<>();
            for (String v : values) {
                titles.add(ABSENCES.equals(type) ? Dates.monthTitle(v) : v);
            }
            int start = ABSENCES.equals(type) ? Math.max(0, values.size() - 2) : 0;
            if (!values.isEmpty()) {
                option = values.get(start);
            }
            Chips.fill(chips, titles, start, index -> {
                option = values.get(index);
                load();
            });
            load();
        });

        // 2. пришёл отчёт - показываем итог и строки
        viewModel.report.observe(this, result -> {
            progress.setVisibility(View.INVISIBLE);
            if (!result.isOk()) {
                showMessage(result.error);
                return;
            }
            lastRows = result.data.rows;
            // итоги по всем строкам и максимум - для длины полосок-графиков
            Summary all = new Summary();
            int total = 0;
            maxValue = 1;
            for (ReportRow r : lastRows) {
                all.present += r.present;
                all.unexcused += r.unexcused;
                all.excused += r.excused;
                all.illness += r.illness;
                all.total += r.marks;
                total += r.total;
                maxValue = Math.max(maxValue, RATING.equals(type) ? r.unexcused : r.total);
            }
            int unexcused = all.unexcused;
            List<RowItem> rows = new ArrayList<>();
            for (int i = 0; i < lastRows.size(); i++) {
                rows.add(toRow(lastRows.get(i), i));
            }
            adapter.submit(rows);
            if (rows.isEmpty()) {
                showMessage("По выбранным условиям ничего не найдено");
            } else {
                tvEmpty.setVisibility(View.GONE);
            }

            summaryBox.setVisibility(RATING.equals(type) ? View.GONE : View.VISIBLE);
            stats.setVisibility(GROUP.equals(type) ? View.VISIBLE : View.GONE);
            stats.setAbsences(all.unexcused, all.excused, all.illness);
            ring.setVisibility(GROUP.equals(type) ? View.VISIBLE : View.GONE);
            // графики: у отчёта по группе - посещаемость по месяцам, у отчёта по курсу - доли отметок
            if (GROUP.equals(type)) {
                Charts.monthly(chartCard, lineChart, tvChartSub, result.data.monthly);
            } else {
                chartCard.setVisibility(View.GONE);
            }
            if (byGroups()) {
                Charts.statuses(donutCard, donut, legend, all, "посещаемость");
            } else {
                donutCard.setVisibility(View.GONE);
            }

            if (GROUP.equals(type)) {
                Summary s = result.data.summary;
                ring.setPercent(s.percent());
                tvSumTitle.setText("Посещаемость группы " + option);
                tvSumValue.setText(s.percent() + "%");
                tvSumSub.setText(Dates.semesterTitle() + " · " + Dates.plural(total, "пропуск", "пропуска", "пропусков"));
                tvListTitle.setText("Студенты - пропуски за семестр");
            } else if (ABSENCES.equals(type)) {
                tvSumTitle.setText(Dates.monthTitle(option) + ", не меньше " + n + " пропусков");
                tvSumValue.setText(Dates.plural(rows.size(), "студент", "студента", "студентов"));
                tvSumSub.setText("всего у них " + Dates.plural(total, "пропуск", "пропуска", "пропусков"));
                tvListTitle.setText("Найденные студенты");
            } else if (COURSE.equals(type)) {
                tvSumTitle.setText("Неуважительных пропусков, " + option);
                tvSumValue.setText(String.valueOf(unexcused));
                tvSumSub.setText("из " + Dates.plural(total, "пропуска", "пропусков", "пропусков") + " по курсу");
                tvListTitle.setText("Группы курса");
            } else if (SPECIALTY.equals(type)) {
                tvSumTitle.setText(option + " " + (result.data.title == null ? "" : result.data.title));
                tvSumValue.setText(String.valueOf(unexcused));
                tvSumSub.setText("неуважительных из " + Dates.plural(total, "пропуска", "пропусков", "пропусков")
                        + " · " + Dates.plural(rows.size(), "группа", "группы", "групп"));
                tvListTitle.setText("Группы специальности");
            } else {
                tvListTitle.setText("Неуважительные пропуски по группам");
            }
        });

        progress.setVisibility(View.VISIBLE);
        viewModel.loadOptions(type, user);
    }

    /** Строка отчёта. Полоска под подписью - маленький график. */
    private RowItem toRow(ReportRow r, int index) {
        if (RATING.equals(type)) {
            return new RowItem((index + 1) + ". " + r.title, r.subtitle)
                    .withRight(String.valueOf(r.unexcused))
                    .withProgress(r.unexcused * 100 / maxValue, R.color.unexcused);
        }
        RowItem item = new RowItem(r.title, r.subtitle).withCounts(r.unexcused, r.excused, r.illness);
        if (GROUP.equals(type) || byGroups()) {
            // полоска - процент посещаемости
            item.subtitle = r.subtitle + " · посещаемость " + r.percent() + "%";
            item.withProgress(r.percent(), Charts.percentColor(r.percent()));
        } else {
            // полоска - сколько пропусков относительно самого большого
            item.withProgress(r.total * 100 / maxValue, R.color.unexcused);
        }
        if (!byGroups()) {
            item.withArrow().withTag(r.id);   // можно открыть карточку студента
        }
        return item;
    }

    private void changeN(int delta) {
        n = Math.max(1, Math.min(30, n + delta));
        tvN.setText(String.valueOf(n));
        load();
    }

    private void load() {
        if (option == null && !RATING.equals(type)) {
            return;
        }
        progress.setVisibility(View.VISIBLE);
        viewModel.load(type, user, option, n);
    }

    private void showMessage(String text) {
        tvEmpty.setText(text);
        tvEmpty.setVisibility(View.VISIBLE);
    }

    private String title() {
        switch (type) {
            case GROUP: return "Отчёт по группе";
            case ABSENCES: return "Студенты с N пропусками";
            case COURSE: return "Отчёт по курсу";
            case SPECIALTY: return "По специальности";
            default: return "Рейтинг групп";
        }
    }

    /** Отчёты, где строки - группы (по курсу и по специальности). */
    private boolean byGroups() {
        return COURSE.equals(type) || SPECIALTY.equals(type);
    }
}
