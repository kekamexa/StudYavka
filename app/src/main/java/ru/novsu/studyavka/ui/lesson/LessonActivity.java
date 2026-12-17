package ru.novsu.studyavka.ui.lesson;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.model.Lesson;
import ru.novsu.studyavka.model.Mark;
import ru.novsu.studyavka.model.Status;
import ru.novsu.studyavka.ui.common.BaseActivity;
import ru.novsu.studyavka.ui.common.RowAdapter;
import ru.novsu.studyavka.ui.common.RowItem;
import ru.novsu.studyavka.ui.common.TopBar;
import ru.novsu.studyavka.util.Dates;

/** Экран «Занятие»: дата, время, аудитория и кто отсутствовал. */
public class LessonActivity extends BaseActivity {

    public static final String EXTRA_ID = "id_schedule";

    private LessonViewModel viewModel;
    private int idSchedule;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noUser()) {
            return;
        }
        setContentView(R.layout.activity_lesson);
        TopBar.setup(this, "Занятие");
        idSchedule = getIntent().getIntExtra(EXTRA_ID, 0);

        View progress = findViewById(R.id.progress);
        TextView tvSubject = findViewById(R.id.tvSubject);
        TextView tvSub = findViewById(R.id.tvSub);
        LinearLayout infoBox = findViewById(R.id.infoBox);
        TextView tvEmpty = findViewById(R.id.tvEmpty);
        View btnMark = findViewById(R.id.btnMark);

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        RowAdapter adapter = new RowAdapter();
        list.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(LessonViewModel.class);
        viewModel.data.observe(this, result -> {
            progress.setVisibility(View.INVISIBLE);
            if (!result.isOk()) {
                tvEmpty.setText(result.error);
                tvEmpty.setVisibility(View.VISIBLE);
                return;
            }
            Lesson l = result.data.lesson;
            tvSubject.setText(l.subject);
            tvSub.setText(l.type + " · группа " + l.group);

            infoBox.removeAllViews();
            addInfo(infoBox, "Дата", Dates.shortDate(l.date));
            addInfo(infoBox, "Время", l.start + "-" + l.end);
            addInfo(infoBox, "Тип занятия", l.type);
            addInfo(infoBox, "Группа", l.group);
            addInfo(infoBox, "Аудитория", l.room);
            addInfo(infoBox, "Корпус", l.building);

            // студент видит только свою отметку (по ПЗ - только свою посещаемость),
            // остальные роли - всех отсутствовавших
            List<RowItem> rows = new ArrayList<>();
            for (Mark m : result.data.absent) {
                if (user.isStudent() && m.idStudent != user.idStudent) {
                    continue;
                }
                rows.add(new RowItem(m.name, "зач. " + m.recordBook)
                        .withPill(Status.title(m.status), Status.color(m.status)));
            }
            adapter.submit(rows);
            ((TextView) findViewById(R.id.tvListTitle)).setText(user.isStudent() ? "Ваша отметка" : "Отсутствовали на занятии");
            tvEmpty.setText(user.isStudent() ? "Пропуска нет (или отметка ещё не поставлена)"
                    : "Отсутствующих нет (или отметки ещё не поставлены)");
            tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);

            // отмечать могут только преподаватель и администратор
            btnMark.setVisibility(user.canMark() ? View.VISIBLE : View.GONE);
            btnMark.setOnClickListener(v -> {
                Intent intent = new Intent(this, MarkActivity.class);
                intent.putExtra(MarkActivity.EXTRA_ID, l.id);
                intent.putExtra(MarkActivity.EXTRA_TITLE, l.subject);
                intent.putExtra(MarkActivity.EXTRA_SUB, l.type + " · гр. " + l.group + " · " + Dates.shortDate(l.date));
                startActivity(intent);
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.load(idSchedule);   // обновляем после отметки посещаемости
        }
    }

    private void addInfo(LinearLayout box, String label, String value) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_info, box, false);
        ((TextView) row.findViewById(R.id.tvLabel)).setText(label);
        ((TextView) row.findViewById(R.id.tvValue)).setText(value);
        box.addView(row);
    }
}
