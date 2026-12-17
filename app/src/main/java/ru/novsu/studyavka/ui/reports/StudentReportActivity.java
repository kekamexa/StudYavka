package ru.novsu.studyavka.ui.reports;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.core.util.Pair;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.datepicker.MaterialDatePicker;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.model.Absence;
import ru.novsu.studyavka.model.Status;
import ru.novsu.studyavka.model.Student;
import ru.novsu.studyavka.model.Summary;
import ru.novsu.studyavka.ui.common.BaseActivity;
import ru.novsu.studyavka.ui.common.RingView;
import ru.novsu.studyavka.ui.common.RowAdapter;
import ru.novsu.studyavka.ui.common.RowItem;
import ru.novsu.studyavka.ui.common.Charts;
import ru.novsu.studyavka.ui.common.DonutView;
import ru.novsu.studyavka.ui.common.LegendView;
import ru.novsu.studyavka.ui.common.LineChartView;
import ru.novsu.studyavka.ui.common.TopBar;
import ru.novsu.studyavka.util.Dates;

/** Экран «Студент»: процент посещаемости за семестр и все пропуски. */
public class StudentReportActivity extends BaseActivity {

    public static final String EXTRA_ID = "id_student";

    private StudentReportViewModel viewModel;
    private int idStudent;
    private View progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noUser()) {
            return;
        }
        setContentView(R.layout.activity_student_report);
        TopBar.setup(this, user.isStudent() ? "Мои пропуски" : "Студент");
        idStudent = getIntent().getIntExtra(EXTRA_ID, 0);

        progress = findViewById(R.id.progress);
        TextView tvAvatar = findViewById(R.id.tvAvatar);
        TextView tvName = findViewById(R.id.tvName);
        TextView tvInfo = findViewById(R.id.tvInfo);
        RingView ring = findViewById(R.id.ring);
        TextView tvRingSub = findViewById(R.id.tvRingSub);
        View donutCard = findViewById(R.id.donutCard);
        DonutView donut = findViewById(R.id.donut);
        LegendView legend = findViewById(R.id.legend);
        View chartCard = findViewById(R.id.chartCard);
        LineChartView lineChart = findViewById(R.id.lineChart);
        TextView tvChartSub = findViewById(R.id.tvChartSub);
        TextView tvEmpty = findViewById(R.id.tvEmpty);
        View btnExcuse = findViewById(R.id.btnExcuse);

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        RowAdapter adapter = new RowAdapter();
        list.setAdapter(adapter);

        // справку о болезни оформляет только администратор
        btnExcuse.setVisibility(user.canExcuse() ? View.VISIBLE : View.GONE);
        btnExcuse.setOnClickListener(v -> pickPeriod());

        viewModel = new ViewModelProvider(this).get(StudentReportViewModel.class);
        viewModel.data.observe(this, result -> {
            progress.setVisibility(View.INVISIBLE);
            if (!result.isOk()) {
                tvEmpty.setText(result.error);
                tvEmpty.setVisibility(View.VISIBLE);
                return;
            }
            Student s = result.data.student;
            Summary sum = result.data.summary;
            tvAvatar.setText(("" + s.firstName.charAt(0) + s.lastName.charAt(0)).toUpperCase());
            tvName.setText(s.fullName());
            tvInfo.setText("зач. " + s.recordBook + " · группа " + s.groupName);
            ring.setPercent((float) result.data.percent);
            tvRingSub.setText(Dates.semesterTitle() + " · был на " + sum.present + " из "
                    + Dates.plural(sum.total, "занятия", "занятий", "занятий"));
            Charts.statuses(donutCard, donut, legend, sum, "за семестр");
            Charts.monthly(chartCard, lineChart, tvChartSub, result.data.monthly);

            List<RowItem> rows = new ArrayList<>();
            for (Absence a : result.data.absences) {
                rows.add(new RowItem(a.subject, a.date)
                        .withPill(Status.titleByName(a.status), Status.colorByName(a.status)));
            }
            adapter.submit(rows);
            tvEmpty.setText("Пропусков нет");
            tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.excused.observe(this, result -> {
            if (result.isOk()) {
                toast("Пропуски за период справки переведены в уважительные");
                reload();
            } else {
                progress.setVisibility(View.INVISIBLE);
                toast(result.error);
            }
        });

        reload();
    }

    private void reload() {
        progress.setVisibility(View.VISIBLE);
        viewModel.load(idStudent);
    }

    /** Выбор периода справки в календаре. */
    private void pickPeriod() {
        MaterialDatePicker<Pair<Long, Long>> picker = MaterialDatePicker.Builder.dateRangePicker()
                .setTitleText("Период справки")
                .build();
        picker.addOnPositiveButtonClickListener(range -> {
            LocalDate from = Instant.ofEpochMilli(range.first).atZone(ZoneOffset.UTC).toLocalDate();
            LocalDate to = Instant.ofEpochMilli(range.second).atZone(ZoneOffset.UTC).toLocalDate();
            progress.setVisibility(View.VISIBLE);
            viewModel.excuse(idStudent, from, to);
        });
        picker.show(getSupportFragmentManager(), "period");
    }
}
