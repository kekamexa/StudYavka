package ru.novsu.studyavka.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.model.Lesson;
import ru.novsu.studyavka.model.Summary;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.ui.common.Charts;
import ru.novsu.studyavka.ui.common.LineChartView;
import ru.novsu.studyavka.ui.common.RingView;
import ru.novsu.studyavka.ui.common.RowAdapter;
import ru.novsu.studyavka.ui.common.RowItem;
import ru.novsu.studyavka.ui.common.StatsView;
import ru.novsu.studyavka.ui.lesson.LessonActivity;
import ru.novsu.studyavka.ui.recap.RecapActivity;
import ru.novsu.studyavka.ui.schedule.LessonRows;
import ru.novsu.studyavka.util.Dates;
import ru.novsu.studyavka.util.Session;

/** Раздел «Главная». */
public class HomeFragment extends Fragment {

    private HomeViewModel viewModel;
    private User user;
    private View progress;
    private long lastLoad;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        user = Session.user();
        if (user == null) {
            return;
        }
        progress = view.findViewById(R.id.progress);
        TextView tvHello = view.findViewById(R.id.tvHello);
        TextView tvAvatar = view.findViewById(R.id.tvAvatar);
        RingView ring = view.findViewById(R.id.ring);
        TextView tvRingTitle = view.findViewById(R.id.tvRingTitle);
        TextView tvRingSub = view.findViewById(R.id.tvRingSub);
        StatsView stats = view.findViewById(R.id.stats);
        View chartCard = view.findViewById(R.id.chartCard);
        LineChartView lineChart = view.findViewById(R.id.lineChart);
        TextView tvChartSub = view.findViewById(R.id.tvChartSub);
        TextView tvEmpty = view.findViewById(R.id.tvEmpty);

        tvHello.setText(greeting() + ", " + user.firstName());
        tvAvatar.setText(user.initials());
        setupBanner(view);

        RecyclerView list = view.findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        RowAdapter adapter = new RowAdapter();
        adapter.setOnRowClick((item, position) -> openLesson((Lesson) item.tag));
        list.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        viewModel.data.observe(getViewLifecycleOwner(), result -> {
            progress.setVisibility(View.GONE);
            if (!result.isOk()) {
                tvEmpty.setText(result.error);
                tvEmpty.setVisibility(View.VISIBLE);
                return;
            }
            Summary s = result.data.summary;
            ring.setPercent(s.percent());
            tvRingTitle.setText(ringTitle());
            tvRingSub.setText(Dates.semesterTitle() + " · " + Dates.plural(s.total, "отметка", "отметки", "отметок"));
            stats.setAbsences(s.unexcused, s.excused, s.illness);
            Charts.monthly(chartCard, lineChart, tvChartSub, result.data.monthly);

            List<RowItem> rows = new ArrayList<>();
            for (Lesson l : result.data.lessons) {
                rows.add(LessonRows.rowWithDate(l));
            }
            adapter.submit(rows);
            tvEmpty.setText("Занятий пока нет");
            tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        reload();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            reload();
        }
    }

    /** Обновление данных. Если только что обновляли (меньше 2 секунд назад) - не нагружаем сервер повторно. */
    private void reload() {
        long now = android.os.SystemClock.uptimeMillis();
        if (user != null && viewModel != null && now - lastLoad > 2000) {
            lastLoad = now;
            progress.setVisibility(View.VISIBLE);
            viewModel.load(user);
        }
    }

    /** Новогодний баннер «Итоги года»: виден только в декабре и в начале января. */
    private void setupBanner(View view) {
        View banner = view.findViewById(R.id.banner);
        if (!Dates.isNewYearSeason()) {
            banner.setVisibility(View.GONE);
            return;
        }
        banner.setVisibility(View.VISIBLE);
        ((TextView) view.findViewById(R.id.tvBannerTitle)).setText("Итоги " + Dates.recapYear() + " года");
        banner.setClipToOutline(true);   // снег не вылезает за скруглённые углы
        banner.setOnClickListener(v -> startActivity(new Intent(requireContext(), RecapActivity.class)));

    }

    private String ringTitle() {
        if (user.isStudent()) {
            return "Ваша посещаемость";
        }
        if (user.isTeacher()) {
            return "Посещаемость ваших групп";
        }
        return "Посещаемость отделения";
    }

    private String greeting() {
        int hour = LocalTime.now().getHour();
        if (hour < 6) {
            return "Доброй ночи";
        }
        if (hour < 12) {
            return "Доброе утро";
        }
        if (hour < 18) {
            return "Добрый день";
        }
        return "Добрый вечер";
    }

    private void openLesson(Lesson lesson) {
        Intent intent = new Intent(requireContext(), LessonActivity.class);
        intent.putExtra(LessonActivity.EXTRA_ID, lesson.id);
        startActivity(intent);
    }
}
