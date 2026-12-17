package ru.novsu.studyavka.ui.reports;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.ReportRepository;
import ru.novsu.studyavka.model.Group;
import ru.novsu.studyavka.model.ReportRow;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.util.Background;

/** Логика экрана «Динамика пропусков». */
public class DynamicsViewModel extends ViewModel {

    private final ReportRepository repository = new ReportRepository();

    public final MutableLiveData<Result<List<Group>>> groups = new MutableLiveData<>();
    public final MutableLiveData<Result<List<ReportRow>>> months = new MutableLiveData<>();

    public void loadGroups(User user) {
        Background.run(() -> groups.postValue(Result.of(() -> repository.groups(user))));
    }

    public void load(User user, String group) {
        Background.run(() -> months.postValue(Result.of(() -> repository.dynamics(user, group))));
    }
}
