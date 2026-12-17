package ru.novsu.studyavka.util;

import android.content.Context;
import android.content.SharedPreferences;

import ru.novsu.studyavka.App;
import ru.novsu.studyavka.model.User;

/**
 * Хранит пользователя, который вошёл в приложение.
 *
 * Как работает вход:
 * - пользователь свернул приложение - вход сохраняется. Даже если система выгрузит приложение
 *   из памяти, данные пользователя лежат в настройках телефона и восстановятся при возврате;
 * - пользователь закрыл приложение (кнопкой «Назад» с главного окна или смахнул из списка
 *   недавних) - при следующем запуске открывается заставка, она вызывает {@link #finish()},
 *   и нужно войти заново.
 * Пароль не сохраняется - только номер, логин, роль и ФИО.
 */
public final class Session {

    private static final String PREFS = "session";
    private static User user;

    private Session() {
    }

    public static User user() {
        if (user == null) {
            user = restore();   // приложение было выгружено системой, пока было свёрнуто
        }
        return user;
    }

    public static void start(User u) {
        user = u;
        prefs().edit()
                .putInt("idUser", u.idUser)
                .putString("login", u.login)
                .putInt("idRole", u.idRole)
                .putString("fullName", u.fullName)
                .putInt("idStudent", u.idStudent)
                .putInt("idTeacher", u.idTeacher)
                .putString("groupName", u.groupName)
                .apply();
    }

    /** Выход из учётной записи. */
    public static void finish() {
        user = null;
        prefs().edit().clear().apply();
    }

    private static User restore() {
        SharedPreferences p = prefs();
        if (!p.contains("idUser")) {
            return null;
        }
        User u = new User();
        u.idUser = p.getInt("idUser", 0);
        u.login = p.getString("login", "");
        u.idRole = p.getInt("idRole", 0);
        u.fullName = p.getString("fullName", "");
        u.idStudent = p.getInt("idStudent", 0);
        u.idTeacher = p.getInt("idTeacher", 0);
        u.groupName = p.getString("groupName", null);
        return u;
    }

    private static SharedPreferences prefs() {
        return App.get().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
