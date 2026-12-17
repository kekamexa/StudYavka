package ru.novsu.studyavka;

import android.app.Application;

import ru.novsu.studyavka.data.db.Database;

/** Класс приложения: запускается первым и читает настройки подключения к БД. */
public class App extends Application {

    private static App instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        Database.init(this);
    }

    /** Доступ к приложению из классов, у которых нет своего Context (например, Session). */
    public static App get() {
        return instance;
    }
}
