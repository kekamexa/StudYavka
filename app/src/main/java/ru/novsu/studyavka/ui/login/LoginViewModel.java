package ru.novsu.studyavka.ui.login;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.AuthRepository;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.util.Background;

/** Логика экрана входа: проверяет логин и пароль в базе данных. */
public class LoginViewModel extends ViewModel {

    private final AuthRepository repository = new AuthRepository();

    public final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    public final MutableLiveData<Result<User>> result = new MutableLiveData<>();

    public void login(String login, String password) {
        if (login.isEmpty() || password.isEmpty()) {
            result.setValue(Result.error("Введите логин и пароль"));
            return;
        }
        loading.setValue(true);
        Background.run(() -> {
            Result<User> r = Result.of(() -> {
                User user = repository.login(login, password);
                if (user == null) {
                    throw new Exception("Неверный логин или пароль");
                }
                return user;
            });
            loading.postValue(false);
            result.postValue(r);
        });
    }
}
