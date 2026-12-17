package ru.novsu.studyavka.ui.profile;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.ProfileRepository;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.util.Background;

/** Логика раздела «Профиль»: сведения о пользователе по связям таблиц. */
public class ProfileViewModel extends ViewModel {

    private final ProfileRepository repository = new ProfileRepository();

    public final MutableLiveData<Result<List<String[]>>> details = new MutableLiveData<>();

    public void load(User user) {
        Background.run(() -> details.postValue(Result.of(() -> repository.details(user))));
    }
}
