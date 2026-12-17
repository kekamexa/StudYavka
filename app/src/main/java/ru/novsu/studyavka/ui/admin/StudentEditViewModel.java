package ru.novsu.studyavka.ui.admin;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.StudentRepository;
import ru.novsu.studyavka.model.Group;
import ru.novsu.studyavka.model.Student;
import ru.novsu.studyavka.util.Background;

/** Логика карточки студента: загрузка, сохранение, удаление. */
public class StudentEditViewModel extends ViewModel {

    private final StudentRepository repository = new StudentRepository();

    public final MutableLiveData<Result<List<Group>>> groups = new MutableLiveData<>();
    public final MutableLiveData<Result<Student>> student = new MutableLiveData<>();
    /** Результат сохранения или удаления: текст сообщения для пользователя. */
    public final MutableLiveData<Result<String>> done = new MutableLiveData<>();

    public void loadGroups() {
        Background.run(() -> groups.postValue(Result.of(repository::groups)));
    }

    public void load(int id) {
        Background.run(() -> student.postValue(Result.of(() -> repository.get(id))));
    }

    /** id = 0 - новый студент (insert), иначе изменение (update). */
    public void save(Student s) {
        Background.run(() -> done.postValue(Result.of(() -> {
            if (s.id == 0) {
                repository.insert(s);
                return "Студент добавлен";
            }
            repository.update(s);
            return "Изменения сохранены";
        })));
    }

    public void delete(int id) {
        Background.run(() -> done.postValue(Result.of(() -> {
            repository.delete(id);
            return "Студент удалён";
        })));
    }
}
