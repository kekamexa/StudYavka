package ru.novsu.studyavka.ui.reports;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.ui.common.RowAdapter;
import ru.novsu.studyavka.ui.common.RowItem;
import ru.novsu.studyavka.util.Session;

/** Раздел «Отчёты»: меню отчётов, набор зависит от роли. */
public class ReportsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reports, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        User user = Session.user();
        if (user == null) {
            return;
        }
        List<RowItem> rows = new ArrayList<>();
        if (user.isStudent()) {
            rows.add(item("Мои пропуски", "Процент посещаемости и список пропусков", R.drawable.ic_person, "me"));
            rows.add(item("Динамика по месяцам", "Мои пропуски за каждый месяц", R.drawable.ic_trending, "dynamics"));
        } else {
            rows.add(item("По группе", "Пропуски и процент посещаемости за семестр", R.drawable.ic_group, ReportActivity.GROUP));
            rows.add(item("Студенты с N пропусками", "За выбранный месяц", R.drawable.ic_list, ReportActivity.ABSENCES));
            rows.add(item("По курсу", "Пропуски групп курса по видам", R.drawable.ic_school, ReportActivity.COURSE));
            rows.add(item("По специальности", "Пропуски групп одной специальности", R.drawable.ic_book, ReportActivity.SPECIALTY));
            rows.add(item("Рейтинг групп", "Больше всего неуважительных пропусков", R.drawable.ic_star, ReportActivity.RATING));
            rows.add(item("Динамика по месяцам", "Пропуски группы за каждый месяц", R.drawable.ic_trending, "dynamics"));
        }

        RecyclerView list = view.findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        RowAdapter adapter = new RowAdapter();
        adapter.setOnRowClick((item, position) -> open((String) item.tag, user));
        adapter.submit(rows);
        list.setAdapter(adapter);
    }

    private RowItem item(String title, String sub, int icon, String key) {
        return new RowItem(title, sub).withIcon(icon).withArrow().withTag(key);
    }

    private void open(String key, User user) {
        Intent intent;
        if (key.equals("me")) {
            intent = new Intent(requireContext(), StudentReportActivity.class);
            intent.putExtra(StudentReportActivity.EXTRA_ID, user.idStudent);
        } else if (key.equals("dynamics")) {
            intent = new Intent(requireContext(), DynamicsActivity.class);
        } else {
            intent = new Intent(requireContext(), ReportActivity.class);
            intent.putExtra(ReportActivity.EXTRA_TYPE, key);
        }
        startActivity(intent);
    }
}
