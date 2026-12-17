package ru.novsu.studyavka.ui.schedule;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.ScheduleRepository;
import ru.novsu.studyavka.model.Lesson;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.util.Background;

/** Логика раздела «Расписание». */
public class ScheduleViewModel extends ViewModel {

    private final ScheduleRepository repository = new ScheduleRepository();

    public final MutableLiveData<Result<List<Lesson>>> lessons = new MutableLiveData<>();

    public void load(User user) {
        Background.run(() -> lessons.postValue(Result.of(() -> repository.lessons(user))));
    }
}
