package ru.novsu.studyavka.model;

/** Пользователь, который вошёл в приложение. */
public class User {

    public int idUser;
    public String login;
    public int idRole;
    public String fullName;
    public int idStudent;     // 0, если пользователь не студент
    public int idTeacher;     // 0, если пользователь не преподаватель
    public String groupName;  // группа студента

    public boolean isAdmin() {
        return idRole == Role.ADMIN;
    }

    public boolean isTeacher() {
        return idRole == Role.TEACHER;
    }

    public boolean isStudent() {
        return idRole == Role.STUDENT;
    }

    /** Отмечать посещаемость могут преподаватель и администратор. */
    public boolean canMark() {
        return idRole == Role.ADMIN || idRole == Role.TEACHER;
    }

    /** Ставить «уважительную причину» может только администратор (по справке). */
    public boolean canExcuse() {
        return isAdmin();
    }

    /** У студента и преподавателя есть ФИО, у администратора и заведующего - только название роли. */
    private boolean hasPersonName() {
        return idStudent > 0 || idTeacher > 0;
    }

    /** Имя для приветствия: «Даниил»; у администратора и заведующего - название роли. */
    public String firstName() {
        String[] parts = fullName.split(" ");
        if (!hasPersonName()) {
            return fullName.toLowerCase();
        }
        return parts.length > 1 ? parts[1] : fullName;
    }

    /** Инициалы для круглой аватарки: «Баранов Даниил» → «ДБ», «Заведующий отделением» → «ЗО». */
    public String initials() {
        String[] parts = fullName.split(" ");
        if (parts.length > 1 && hasPersonName()) {
            return ("" + parts[1].charAt(0) + parts[0].charAt(0)).toUpperCase();
        }
        if (parts.length > 1) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        }
        return fullName.substring(0, 1).toUpperCase();
    }
}
