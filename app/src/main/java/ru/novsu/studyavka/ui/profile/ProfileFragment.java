package ru.novsu.studyavka.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.data.db.Database;
import ru.novsu.studyavka.model.Role;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.ui.admin.DataActivity;
import ru.novsu.studyavka.ui.common.RowAdapter;
import ru.novsu.studyavka.ui.common.RowItem;
import ru.novsu.studyavka.ui.login.LoginActivity;
import ru.novsu.studyavka.util.Background;
import ru.novsu.studyavka.util.Session;

/** Раздел «Профиль»: кто вошёл, права ролей, справочники (для администратора), выход. */
public class ProfileFragment extends Fragment {

    private static final int[] ROLE_ICONS = {R.drawable.ic_storage, R.drawable.ic_book,
            R.drawable.ic_visibility, R.drawable.ic_school};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        User user = Session.user();
        if (user == null) {
            return;
        }
        ((TextView) view.findViewById(R.id.tvAvatar)).setText(user.initials());
        ((TextView) view.findViewById(R.id.tvName)).setText(user.fullName);
        ((TextView) view.findViewById(R.id.tvRole)).setText(user.login + " · " + Role.title(user.idRole).toLowerCase());

        // сведения о пользователе по связям таблиц
        LinearLayout infoBox = view.findViewById(R.id.infoBox);
        ProfileViewModel viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        viewModel.details.observe(getViewLifecycleOwner(), result -> {
            if (!result.isOk()) {
                return;
            }
            infoBox.removeAllViews();
            for (String[] row : result.data) {
                View item = LayoutInflater.from(requireContext()).inflate(R.layout.item_info, infoBox, false);
                ((TextView) item.findViewById(R.id.tvLabel)).setText(row[0]);
                ((TextView) item.findViewById(R.id.tvValue)).setText(row[1]);
                infoBox.addView(item);
            }
            infoBox.setVisibility(View.VISIBLE);
            infoBox.setAlpha(0f);
            infoBox.animate().alpha(1f).setDuration(300).start();
        });
        viewModel.load(user);

        List<RowItem> rows = new ArrayList<>();
        for (int role = Role.ADMIN; role <= Role.STUDENT; role++) {
            RowItem item = new RowItem(Role.title(role), Role.rights(role)).withIcon(ROLE_ICONS[role - 1]);
            if (role == user.idRole) {
                item.withPill("Вы", R.color.accent);
            }
            rows.add(item);
        }
        // таблицы и справочники доступны только администратору
        if (user.isAdmin()) {
            rows.add(RowItem.header("Администрирование"));
            rows.add(new RowItem("Данные и справочники", "Добавить, изменить, удалить: студенты, расписание, группы, преподаватели, предметы, справочники")
                    .withIcon(R.drawable.ic_storage).withArrow().withTag("data"));
        }

        RecyclerView list = view.findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        RowAdapter adapter = new RowAdapter();
        adapter.setOnRowClick((item, position) -> {
            if ("data".equals(item.tag)) {
                startActivity(new Intent(requireContext(), DataActivity.class));
            }
        });
        adapter.submit(rows);
        list.setAdapter(adapter);

        view.findViewById(R.id.btnLogout).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Выйти из учётной записи?")
                        .setPositiveButton(R.string.logout, (d, w) -> logout())
                        .setNegativeButton(R.string.cancel, null)
                        .show());
    }

    private void logout() {
        Session.finish();
        Background.run(Database::close);
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
