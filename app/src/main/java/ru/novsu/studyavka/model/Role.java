package ru.novsu.studyavka.model;

/** Роли пользователей (значения id_role из таблицы roles). */
public final class Role {

    public static final int ADMIN = 1;
    public static final int TEACHER = 2;
    public static final int HEAD = 3;
    public static final int STUDENT = 4;

    private Role() {
    }

    public static String title(int role) {
        switch (role) {
            case ADMIN: return "Администратор";
            case TEACHER: return "Преподаватель";
            case HEAD: return "Заведующий отделением";
            default: return "Студент";
        }
    }

    /** Что может делать роль (показывается в профиле). */
    public static String rights(int role) {
        switch (role) {
            case ADMIN: return "Добавление, изменение и удаление данных, расписание, справочники, уважительные пропуски";
            case TEACHER: return "Свои группы: отметка посещаемости и отчёты";
            case HEAD: return "Всё расписание и все отчёты отделения, только просмотр";
            default: return "Свои пропуски и процент посещаемости";
        }
    }
}
