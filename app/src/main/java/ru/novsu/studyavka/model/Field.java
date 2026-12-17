package ru.novsu.studyavka.model;

/**
 * Описание одного поля таблицы для формы редактирования.
 * По типу поля экран сам решает, что показать: текст, число, дату, время или выпадающий список.
 */
public class Field {

    public enum Type { TEXT, NUMBER, DATE, TIME, LOOKUP }

    public final String column;   // имя столбца в базе
    public final String title;    // подпись поля на экране
    public final Type type;
    public boolean required = true;
    public int maxLength = 100;
    /** Для выпадающего списка: запрос вида «select id, title from ...». */
    public String lookupSql;

    private Field(String column, String title, Type type) {
        this.column = column;
        this.title = title;
        this.type = type;
    }

    public static Field text(String column, String title, int maxLength) {
        Field f = new Field(column, title, Type.TEXT);
        f.maxLength = maxLength;
        return f;
    }

    public static Field number(String column, String title) {
        Field f = new Field(column, title, Type.NUMBER);
        f.maxLength = 4;
        return f;
    }

    public static Field date(String column, String title) {
        return new Field(column, title, Type.DATE);
    }

    public static Field time(String column, String title) {
        return new Field(column, title, Type.TIME);
    }

    public static Field lookup(String column, String title, String sql) {
        Field f = new Field(column, title, Type.LOOKUP);
        f.lookupSql = sql;
        return f;
    }

    /** Поле можно оставить пустым (в базу запишется null). */
    public Field optional() {
        required = false;
        return this;
    }

    /** Как значение приводится к типу столбца в SQL: «?::date», «?::int» и т.д. */
    public String cast() {
        switch (type) {
            case NUMBER:
            case LOOKUP:
                return "?::int";
            case DATE:
                return "?::date";
            case TIME:
                return "?::time";
            default:
                return "?";
        }
    }
}
