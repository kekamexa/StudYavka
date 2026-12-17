package ru.novsu.studyavka.model;

import ru.novsu.studyavka.R;

/** Статусы посещаемости (значения id_status из таблицы attendance_statuses). */
public final class Status {

    public static final int NONE = 0;      // отметки ещё нет
    public static final int PRESENT = 1;   // присутствовал
    public static final int UNEXCUSED = 2; // отсутствовал по неуважительной причине
    public static final int EXCUSED = 3;   // отсутствовал по уважительной причине
    public static final int ILLNESS = 4;   // болезнь

    private Status() {
    }

    public static String title(int status) {
        switch (status) {
            case PRESENT: return "Присутствовал";
            case UNEXCUSED: return "Неуважительная";
            case EXCUSED: return "Уважительная";
            case ILLNESS: return "Болезнь";
            default: return "Не отмечен";
        }
    }

    /** Одна буква для значка в списке. */
    public static String letter(int status) {
        switch (status) {
            case PRESENT: return "П";
            case UNEXCUSED: return "Н";
            case EXCUSED: return "У";
            case ILLNESS: return "Б";
            default: return "-";
        }
    }

    public static int color(int status) {
        switch (status) {
            case PRESENT: return R.color.present;
            case UNEXCUSED: return R.color.unexcused;
            case EXCUSED: return R.color.excused;
            case ILLNESS: return R.color.illness;
            default: return R.color.muted;
        }
    }

    /** Короткое название по полному названию из базы ("отсутствовал по уважительной причине" → "Уважительная"). */
    public static String titleByName(String name) {
        if (name == null) {
            return "";
        }
        if (name.contains("неуважит")) {
            return title(UNEXCUSED);
        }
        if (name.contains("уважит")) {
            return title(EXCUSED);
        }
        if (name.contains("болезнь")) {
            return title(ILLNESS);
        }
        return title(PRESENT);
    }

    /** Цвет по названию статуса из базы (его возвращает функция f_propuski_studenta). */
    public static int colorByName(String name) {
        if (name == null) {
            return R.color.muted;
        }
        if (name.contains("неуважит")) {
            return R.color.unexcused;
        }
        if (name.contains("уважит")) {
            return R.color.excused;
        }
        if (name.contains("болезнь")) {
            return R.color.illness;
        }
        return R.color.present;
    }
}
