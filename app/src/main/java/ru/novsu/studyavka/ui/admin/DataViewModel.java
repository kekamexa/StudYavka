package ru.novsu.studyavka.ui.admin;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.Tables;
import ru.novsu.studyavka.data.repository.EditRepository;
import ru.novsu.studyavka.model.TableSpec;
import ru.novsu.studyavka.util.Background;

/** Логика экранов «Данные» и списка записей таблицы. */
public class DataViewModel extends ViewModel {

    private final EditRepository repository = new EditRepository();

    /** Количество записей: [0] - студенты, дальше - таблицы из {@link #ALL} по порядку. */
    public final MutableLiveData<Result<int[]>> counts = new MutableLiveData<>();
    /** Записи таблицы: { id, заголовок, подпись }. */
    public final MutableLiveData<Result<List<String[]>>> rows = new MutableLiveData<>();

    /** Все таблицы раздела «Данные»: сначала основные, потом справочники. */
    public static final TableSpec[] ALL = join(Tables.MAIN, Tables.DICTIONARIES);

    public void loadCounts() {
        Background.run(() -> counts.postValue(Result.of(() -> repository.counts(ALL))));
    }

    public void loadTable(TableSpec spec) {
        Background.run(() -> rows.postValue(Result.of(() -> repository.list(spec))));
    }

    private static TableSpec[] join(TableSpec[] a, TableSpec[] b) {
        TableSpec[] result = new TableSpec[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }
}
