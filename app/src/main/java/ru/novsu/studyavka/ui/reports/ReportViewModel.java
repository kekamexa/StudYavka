package ru.novsu.studyavka.ui.reports;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.ReportRepository;
import ru.novsu.studyavka.model.Group;
import ru.novsu.studyavka.model.ReportRow;
import ru.novsu.studyavka.model.Summary;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.util.Background;

/** Логика экрана отчёта. Какой отчёт строить, задаёт тип (ReportActivity.GROUP и т.д.). */
public class ReportViewModel extends ViewModel {

    /** Результат отчёта: строки и (для отчёта по группе) общая сводка. */
    public static class ReportData {
        public List<ReportRow> rows;
        public Summary summary;
        public List<ReportRow> monthly;   // процент посещаемости по месяцам (для графика)
        public String title;              // название специальности (для отчёта по специальности)
    }

    private final ReportRepository repository = new ReportRepository();

    /** Варианты для фильтра: группы, месяцы, курсы или специальности. */
    public final MutableLiveData<Result<List<String>>> options = new MutableLiveData<>();
    public final MutableLiveData<Result<ReportData>> report = new MutableLiveData<>();

    public void loadOptions(String type, User user) {
        Background.run(() -> options.postValue(Result.of(() -> {
            List<String> list = new ArrayList<>();
            switch (type) {
                case ReportActivity.GROUP:
                    for (Group g : repository.groups(user)) {
                        list.add(g.name);
                    }
                    break;
                case ReportActivity.ABSENCES:
                    list.addAll(repository.months());
                    break;
                case ReportActivity.COURSE:
                    for (Group g : repository.groups(user)) {
                        String course = g.course + " курс";
                        if (!list.contains(course)) {
                            list.add(course);
                        }
                    }
                    break;
                case ReportActivity.SPECIALTY:
                    list.addAll(repository.specialties(user));
                    break;
                default:
                    break; // у рейтинга групп фильтра нет
            }
            return list;
        })));
    }

    /** Строит отчёт. option - выбранная группа, месяц или курс; n - для отчёта с N пропусками. */
    public void load(String type, User user, String option, int n) {
        Background.run(() -> report.postValue(Result.of(() -> {
            ReportData d = new ReportData();
            switch (type) {
                case ReportActivity.GROUP:
                    d.rows = repository.group(user, option);
                    d.summary = repository.groupSummary(user, option);
                    d.monthly = repository.groupMonthly(user, option);
                    break;
                case ReportActivity.ABSENCES:
                    d.rows = repository.studentsWithAbsences(user, option, n);
                    break;
                case ReportActivity.COURSE:
                    d.rows = repository.course(user, Integer.parseInt(option.split(" ")[0]));
                    break;
                case ReportActivity.SPECIALTY:
                    d.rows = repository.specialty(user, option);
                    d.title = repository.specialtyName(option);
                    break;
                default:
                    d.rows = repository.rating(user);
            }
            return d;
        })));
    }
}
