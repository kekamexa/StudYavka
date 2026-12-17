package ru.novsu.studyavka.ui.home;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.ReportRepository;
import ru.novsu.studyavka.data.repository.ScheduleRepository;
import ru.novsu.studyavka.model.Lesson;
import ru.novsu.studyavka.model.ReportRow;
import ru.novsu.studyavka.model.Summary;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.util.Background;

/** Логика раздела «Главная». */
public class HomeViewModel extends ViewModel {

    /** Данные для главного экрана. */
    public static class HomeData {
        public Summary summary;
        public List<Lesson> lessons;
        public List<ReportRow> monthly;
    }

    private final ReportRepository reports = new ReportRepository();
    private final ScheduleRepository schedule = new ScheduleRepository();

    public final MutableLiveData<Result<HomeData>> data = new MutableLiveData<>();

    public void load(User user) {
        Background.run(() -> data.postValue(Result.of(() -> {
            HomeData d = new HomeData();
            d.summary = reports.summary(user);
            d.monthly = reports.monthly(user);
            List<Lesson> all = schedule.lessons(user);
            d.lessons = all.subList(0, Math.min(4, all.size()));
            return d;
        })));
    }
}
