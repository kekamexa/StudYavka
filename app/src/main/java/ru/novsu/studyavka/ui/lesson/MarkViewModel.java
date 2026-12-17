package ru.novsu.studyavka.ui.lesson;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.AttendanceRepository;
import ru.novsu.studyavka.model.Mark;
import ru.novsu.studyavka.model.Status;
import ru.novsu.studyavka.util.Background;

/** Логика экрана «Отметка посещаемости». */
public class MarkViewModel extends ViewModel {

    private final AttendanceRepository repository = new AttendanceRepository();

    /** Список студентов с отметками (меняется на экране до сохранения). */
    public final MutableLiveData<Result<List<Mark>>> marks = new MutableLiveData<>();
    /** Сколько отметок сохранено. */
    public final MutableLiveData<Result<Integer>> saved = new MutableLiveData<>();

    private int idSchedule;

    public void load(int idSchedule) {
        this.idSchedule = idSchedule;
        Background.run(() -> marks.postValue(Result.of(() -> repository.marks(idSchedule))));
    }

    /** Меняет статус студента на экране (в базу пока не записывает). */
    public void setStatus(Mark mark, int status) {
        if (mark.status != status) {
            mark.status = status;
            mark.changed = true;
            marks.setValue(marks.getValue());
        }
    }

    /** Всем, у кого нет отметки, ставит «присутствовал». */
    public void markAllPresent() {
        Result<List<Mark>> current = marks.getValue();
        if (current == null || !current.isOk()) {
            return;
        }
        for (Mark m : current.data) {
            if (m.status == Status.NONE) {
                m.status = Status.PRESENT;
                m.changed = true;
            }
        }
        marks.setValue(current);
    }

    public boolean hasChanges() {
        Result<List<Mark>> current = marks.getValue();
        if (current == null || !current.isOk()) {
            return false;
        }
        for (Mark m : current.data) {
            if (m.changed) {
                return true;
            }
        }
        return false;
    }

    /** Записывает изменённые отметки в базу через процедуру p_otmetit_poseshchaemost. */
    public void save() {
        Result<List<Mark>> current = marks.getValue();
        if (current == null || !current.isOk()) {
            return;
        }
        List<Mark> changed = new ArrayList<>();
        for (Mark m : current.data) {
            if (m.changed && m.status != Status.NONE) {
                changed.add(m);
            }
        }
        Background.run(() -> saved.postValue(Result.of(() -> {
            for (Mark m : changed) {
                repository.save(m.idStudent, idSchedule, m.status);
                m.changed = false;
            }
            return changed.size();
        })));
    }
}
