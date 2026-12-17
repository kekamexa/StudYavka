package ru.novsu.studyavka.ui.admin;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.EditRepository;
import ru.novsu.studyavka.model.TableSpec;
import ru.novsu.studyavka.util.Background;

/** Логика карточки записи: загрузка, выпадающие списки, сохранение и удаление. */
public class TableEditViewModel extends ViewModel {

    private final EditRepository repository = new EditRepository();

    /** Варианты для каждого поля (для полей без выпадающего списка - null). */
    public final MutableLiveData<Result<List<List<String[]>>>> lookups = new MutableLiveData<>();
    /** Значения полей записи. */
    public final MutableLiveData<Result<String[]>> values = new MutableLiveData<>();
    /** Результат сохранения или удаления: текст сообщения. */
    public final MutableLiveData<Result<String>> done = new MutableLiveData<>();

    public void loadLookups(TableSpec spec) {
        Background.run(() -> lookups.postValue(Result.of(() -> repository.lookups(spec))));
    }

    public void load(TableSpec spec, int id) {
        Background.run(() -> values.postValue(Result.of(() -> repository.load(spec, id))));
    }

    /** id = 0 - новая запись (insert), иначе изменение (update). */
    public void save(TableSpec spec, int id, String[] data) {
        Background.run(() -> done.postValue(Result.of(() -> {
            if (id == 0) {
                repository.insert(spec, data);
                return "Запись добавлена";
            }
            repository.update(spec, id, data);
            return "Изменения сохранены";
        })));
    }

    public void delete(TableSpec spec, int id) {
        Background.run(() -> done.postValue(Result.of(() -> {
            repository.delete(spec, id);
            return "Запись удалена";
        })));
    }
}
