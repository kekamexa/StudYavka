package ru.novsu.studyavka.ui.admin;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.StudentRepository;
import ru.novsu.studyavka.model.Student;
import ru.novsu.studyavka.util.Background;
import ru.novsu.studyavka.util.Filter;

/** Логика экрана «Студенты»: загрузка, поиск, фильтрация по условию и сортировка. */
public class StudentsViewModel extends ViewModel {

    public static final int SORT_NAME = 0;
    public static final int SORT_NAME_DESC = 1;
    public static final int SORT_GROUP = 2;
    public static final int SORT_RECORD = 3;

    /** Поля, по которым можно фильтровать (форма фильтрации). */
    public static final String[] COLUMNS = {"Фамилия", "Имя", "Отчество", "Зачётная книжка", "Группа"};

    private final StudentRepository repository = new StudentRepository();
    private List<Student> all = new ArrayList<>();
    private String search = "";
    private int sort = SORT_NAME;
    private Filter filter;   // null - фильтр не задан

    /** Список, который сейчас показан (после поиска и сортировки). */
    public final MutableLiveData<Result<List<Student>>> students = new MutableLiveData<>();

    public void load() {
        Background.run(() -> {
            Result<List<Student>> result = Result.of(repository::all);
            if (result.isOk()) {
                all = result.data;
                students.postValue(Result.of(this::filtered));
            } else {
                students.postValue(result);
            }
        });
    }

    public void setSearch(String text) {
        search = text.trim().toLowerCase();
        students.setValue(Result.of(this::filtered));
    }

    public void setSort(int value) {
        sort = value;
        students.setValue(Result.of(this::filtered));
    }

    public void setFilter(Filter value) {
        filter = value;
        students.setValue(Result.of(this::filtered));
    }

    public Filter getFilter() {
        return filter;
    }

    /** Номера студентов в текущем порядке (для перехода между записями в карточке). */
    public int[] ids() {
        List<Student> list = filtered();
        int[] ids = new int[list.size()];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = list.get(i).id;
        }
        return ids;
    }

    private List<Student> filtered() {
        List<Student> result = new ArrayList<>();
        for (Student s : all) {
            String text = (s.fullName() + " " + s.recordBook + " " + s.groupName).toLowerCase();
            boolean found = search.isEmpty() || text.contains(search);
            if (found && filter != null) {
                found = filter.matches(new String[]{s.lastName, s.firstName, s.middleName, s.recordBook, s.groupName});
            }
            if (found) {
                result.add(s);
            }
        }
        Comparator<Student> byName = Comparator.comparing(Student::fullName);
        if (sort == SORT_NAME) {
            result.sort(byName);
        } else if (sort == SORT_NAME_DESC) {
            result.sort(byName.reversed());
        } else if (sort == SORT_RECORD) {
            result.sort(Comparator.comparing((Student s) -> s.recordBook));
        } else {
            result.sort(Comparator.comparing((Student s) -> s.groupName).thenComparing(byName));
        }
        return result;
    }
}
