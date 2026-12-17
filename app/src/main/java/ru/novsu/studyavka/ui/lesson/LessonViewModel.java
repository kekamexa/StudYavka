package ru.novsu.studyavka.ui.lesson;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.AttendanceRepository;
import ru.novsu.studyavka.data.repository.ScheduleRepository;
import ru.novsu.studyavka.model.Lesson;
import ru.novsu.studyavka.model.Mark;
import ru.novsu.studyavka.util.Background;

/** Логика экрана «Занятие». */
public class LessonViewModel extends ViewModel {

    /** Занятие и список отсутствовавших. */
    public static class LessonData {
        public Lesson lesson;
        public List<Mark> absent;
    }

    private final ScheduleRepository schedule = new ScheduleRepository();
    private final AttendanceRepository attendance = new AttendanceRepository();

    public final MutableLiveData<Result<LessonData>> data = new MutableLiveData<>();

    public void load(int idSchedule) {
        Background.run(() -> data.postValue(Result.of(() -> {
            LessonData d = new LessonData();
            d.lesson = schedule.lesson(idSchedule);
            if (d.lesson == null) {
                throw new Exception("Занятие не найдено");
            }
            d.absent = attendance.absent(idSchedule);
            return d;
        })));
    }
}
