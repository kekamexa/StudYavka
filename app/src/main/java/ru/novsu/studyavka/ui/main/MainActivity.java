package ru.novsu.studyavka.ui.main;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.ui.common.AnimatedTabBar;
import ru.novsu.studyavka.ui.common.BaseActivity;
import ru.novsu.studyavka.ui.home.HomeFragment;
import ru.novsu.studyavka.ui.profile.ProfileFragment;
import ru.novsu.studyavka.ui.reports.ReportsFragment;
import ru.novsu.studyavka.ui.schedule.ScheduleFragment;
import ru.novsu.studyavka.util.Session;

/** Главное окно с нижним меню: Главная, Расписание, Отчёты, Профиль. */
public class MainActivity extends BaseActivity {

    private static final String KEY_TAB = "tab";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noUser()) {
            return;
        }
        setContentView(R.layout.activity_main);

        AnimatedTabBar tabBar = findViewById(R.id.tabBar);
        tabBar.addTab(R.drawable.ic_home, "Главная");
        tabBar.addTab(R.drawable.ic_calendar, "Расписание");
        tabBar.addTab(R.drawable.ic_chart, "Отчёты");
        tabBar.addTab(R.drawable.ic_person, "Профиль");
        tabBar.setListener(index -> {
            showTab(index);
            // после смены раздела обновляем «стекло» меню, когда закончится анимация
            tabBar.postDelayed(tabBar::refreshBlur, 260);
        });
        tabBar.setBlurTarget(findViewById(R.id.container));

        int tab = savedInstanceState == null ? 0 : savedInstanceState.getInt(KEY_TAB, 0);
        tabBar.select(tab);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        AnimatedTabBar tabBar = findViewById(R.id.tabBar);
        if (tabBar != null) {
            outState.putInt(KEY_TAB, tabBar.getSelected());
        }
    }

    /**
     * Главное окно закрывается кнопкой «Назад» - это закрытие приложения: выходим из учётной записи.
     * (При повороте экрана или выгрузке системой isFinishing() = false - вход сохраняется.)
     */
    @Override
    protected void onDestroy() {
        if (isFinishing() && isTaskRoot()) {
            Session.finish();
        }
        super.onDestroy();
    }

    /** Показывает раздел: созданные разделы не пересоздаются, а просто скрываются и показываются. */
    private void showTab(int index) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction t = fm.beginTransaction();
        t.setCustomAnimations(R.anim.tab_in, R.anim.tab_out);
        for (int i = 0; i < 4; i++) {
            Fragment f = fm.findFragmentByTag("tab" + i);
            if (f != null && i != index) {
                t.hide(f);
            }
        }
        Fragment fragment = fm.findFragmentByTag("tab" + index);
        if (fragment == null) {
            t.add(R.id.container, createTab(index), "tab" + index);
        } else {
            t.show(fragment);
        }
        t.commit();
    }

    private Fragment createTab(int index) {
        switch (index) {
            case 1: return new ScheduleFragment();
            case 2: return new ReportsFragment();
            case 3: return new ProfileFragment();
            default: return new HomeFragment();
        }
    }
}
