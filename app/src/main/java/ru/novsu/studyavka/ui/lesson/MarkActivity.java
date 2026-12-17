package ru.novsu.studyavka.ui.lesson;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.model.Mark;
import ru.novsu.studyavka.model.Status;
import ru.novsu.studyavka.ui.common.BaseActivity;
import ru.novsu.studyavka.ui.common.RowAdapter;
import ru.novsu.studyavka.ui.common.RowItem;
import ru.novsu.studyavka.ui.common.StatsView;
import ru.novsu.studyavka.ui.common.TopBar;

/** Экран «Отметка посещаемости»: список студентов группы, у каждого можно выбрать статус. */
public class MarkActivity extends BaseActivity {

    public static final String EXTRA_ID = "id_schedule";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_SUB = "sub";

    private MarkViewModel viewModel;
    private View btnSave;
    private View progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noUser()) {
            return;
        }
        setContentView(R.layout.activity_mark);
        TopBar.setup(this, "Отметка посещаемости");
        TopBar.action(this, R.drawable.ic_check, "Отметить всех без отметки как присутствующих",
                v -> viewModel.markAllPresent());
        findViewById(R.id.btnBack).setOnClickListener(v -> closeScreen());
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                closeScreen();
            }
        });

        ((TextView) findViewById(R.id.tvSubject)).setText(getIntent().getStringExtra(EXTRA_TITLE));
        ((TextView) findViewById(R.id.tvSub)).setText(getIntent().getStringExtra(EXTRA_SUB));
        StatsView stats = findViewById(R.id.stats);
        TextView tvEmpty = findViewById(R.id.tvEmpty);
        progress = findViewById(R.id.progress);
        btnSave = findViewById(R.id.btnSave);

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        RowAdapter adapter = new RowAdapter();
        adapter.setOnRowClick((item, position) -> chooseStatus((Mark) item.tag));
        list.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(MarkViewModel.class);
        viewModel.marks.observe(this, result -> {
            progress.setVisibility(View.INVISIBLE);
            if (!result.isOk()) {
                tvEmpty.setText(result.error);
                tvEmpty.setVisibility(View.VISIBLE);
                return;
            }
            int present = 0;
            int absent = 0;
            List<RowItem> rows = new ArrayList<>();
            for (Mark m : result.data) {
                if (m.status == Status.PRESENT) {
                    present++;
                } else if (m.status != Status.NONE) {
                    absent++;
                }
                String sub = "зач. " + m.recordBook + (m.changed ? " · изменено" : "");
                rows.add(new RowItem(m.name, sub)
                        .withPill(Status.letter(m.status), Status.color(m.status))
                        .withArrow()
                        .withTag(m));
            }
            adapter.submit(rows);
            stats.setItems(new String[]{"Всего", "Пришли", "Нет"},
                    new int[]{result.data.size(), present, absent},
                    new int[]{0, R.color.present, R.color.unexcused});
            btnSave.setEnabled(viewModel.hasChanges());
        });

        viewModel.saved.observe(this, result -> {
            progress.setVisibility(View.INVISIBLE);
            if (result.isOk()) {
                toast("Отметки сохранены: " + result.data);
                finish();
            } else {
                btnSave.setEnabled(true);
                toast(result.error);
            }
        });

        btnSave.setOnClickListener(v -> {
            btnSave.setEnabled(false);
            progress.setVisibility(View.VISIBLE);
            viewModel.save();
        });

        if (savedInstanceState == null) {
            viewModel.load(getIntent().getIntExtra(EXTRA_ID, 0));
        } else {
            progress.setVisibility(View.INVISIBLE);
        }
    }

    /** Нижняя панель с выбором статуса. */
    private void chooseStatus(Mark mark) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheet = LayoutInflater.from(this).inflate(R.layout.sheet_status, null);
        ((TextView) sheet.findViewById(R.id.tvName)).setText(mark.name);
        LinearLayout options = sheet.findViewById(R.id.options);

        int[] statuses = {Status.PRESENT, Status.UNEXCUSED, Status.ILLNESS, Status.EXCUSED};
        for (int status : statuses) {
            View option = LayoutInflater.from(this).inflate(R.layout.item_status_option, options, false);
            ((TextView) option.findViewById(R.id.tvName)).setText(Status.title(status));
            option.findViewById(R.id.vDot).setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(this, Status.color(status))));
            ImageView mark1 = option.findViewById(R.id.ivMark);

            boolean allowed = status != Status.EXCUSED || user.canExcuse();
            if (!allowed) {
                mark1.setImageResource(R.drawable.ic_lock);
                option.setAlpha(0.5f);
            } else if (status == mark.status) {
                mark1.setImageResource(R.drawable.ic_check);
                option.setBackgroundResource(R.drawable.bg_option_selected);
            }
            option.setOnClickListener(v -> {
                if (!allowed) {
                    toast("Уважительную причину ставит администратор по справке");
                    return;
                }
                viewModel.setStatus(mark, status);
                dialog.dismiss();
            });
            options.addView(option);
        }
        sheet.findViewById(R.id.tvHint).setVisibility(user.canExcuse() ? View.GONE : View.VISIBLE);
        dialog.setContentView(sheet);
        dialog.show();
    }

    /** Если есть несохранённые отметки - спрашиваем перед выходом. */
    private void closeScreen() {
        if (viewModel != null && viewModel.hasChanges()) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Выйти без сохранения?")
                    .setMessage("Изменённые отметки не будут записаны в базу данных.")
                    .setPositiveButton("Выйти", (d, w) -> finish())
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        } else {
            finish();
        }
    }
}
