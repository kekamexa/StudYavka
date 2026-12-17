package ru.novsu.studyavka.ui.schedule;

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

import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.model.Lesson;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.ui.common.Chips;
import ru.novsu.studyavka.ui.common.RowAdapter;
import ru.novsu.studyavka.ui.lesson.LessonActivity;
import ru.novsu.studyavka.util.Session;

/** Раздел «Расписание»: занятия по дням, фильтр по группе. */
public class ScheduleFragment extends Fragment {

    private static final String ALL = "Все группы";

    private ScheduleViewModel viewModel;
    private User user;
    private RowAdapter adapter;
    private ChipGroup chips;
    private TextView tvEmpty;
    private View progress;
    private List<Lesson> all = new ArrayList<>();
    private String group = ALL;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_schedule, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        user = Session.user();
        if (user == null) {
            return;
        }
        progress = view.findViewById(R.id.progress);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        chips = view.findViewById(R.id.chips);
        TextView tvScope = view.findViewById(R.id.tvScope);
        tvScope.setText(user.isStudent() ? "Группа " + user.groupName
                : user.isTeacher() ? "Ваши группы" : "Все группы отделения");
        // студенту фильтр не нужен - у него одна группа
        view.findViewById(R.id.chipsScroll).setVisibility(user.isStudent() ? View.GONE : View.VISIBLE);

        RecyclerView list = view.findViewById(R.id.list);
        // снизу оставляем место под нижнее меню
        list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(),
                getResources().getDimensionPixelSize(R.dimen.tabbar_space));
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setHasFixedSize(true);          // размер списка не зависит от содержимого - быстрее прокрутка
        list.setItemViewCacheSize(16);       // запас готовых строк для плавной прокрутки
        adapter = new RowAdapter();
        adapter.setOnRowClick((item, position) -> {
            Intent intent = new Intent(requireContext(), LessonActivity.class);
            intent.putExtra(LessonActivity.EXTRA_ID, ((Lesson) item.tag).id);
            startActivity(intent);
        });
        list.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ScheduleViewModel.class);
        viewModel.lessons.observe(getViewLifecycleOwner(), result -> {
            progress.setVisibility(View.INVISIBLE);
            if (!result.isOk()) {
                showMessage(result.error);
                return;
            }
            all = result.data;
            fillChips();
            showLessons();
        });
        progress.setVisibility(View.VISIBLE);
        viewModel.load(user);
    }

    /** Чипы с группами, которые есть в расписании. */
    private void fillChips() {
        List<String> groups = new ArrayList<>();
        groups.add(ALL);
        for (Lesson l : all) {
            if (!groups.contains(l.group)) {
                groups.add(l.group);
            }
        }
        int checked = Math.max(0, groups.indexOf(group));
        Chips.fill(chips, groups, checked, index -> {
            group = groups.get(index);
            showLessons();
        });
    }

    private void showLessons() {
        List<Lesson> shown = new ArrayList<>();
        for (Lesson l : all) {
            if (group.equals(ALL) || l.group.equals(group)) {
                shown.add(l);
            }
        }
        adapter.submit(LessonRows.withDays(shown));
        if (shown.isEmpty()) {
            showMessage("Занятий нет");
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void showMessage(String text) {
        tvEmpty.setText(text);
        tvEmpty.setVisibility(View.VISIBLE);
    }
}
