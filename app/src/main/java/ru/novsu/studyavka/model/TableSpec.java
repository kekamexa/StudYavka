package ru.novsu.studyavka.model;

/**
 * Описание таблицы, которую администратор может редактировать:
 * имя таблицы, ключ, поля формы и запрос для списка записей.
 */
public class TableSpec {

    public final String table;     // имя таблицы в базе
    public final String idColumn;  // первичный ключ
    public final String title;     // заголовок экрана со списком
    public final String one;       // как назвать одну запись («группу», «предмет»...)
    public final String hint;      // подпись в разделе «Данные»
    public final int icon;
    /** Запрос списка: должен вернуть столбцы id, title, sub. */
    public final String listSql;
    public final Field[] fields;

    public TableSpec(String table, String idColumn, String title, String one, String hint, int icon,
                     String listSql, Field... fields) {
        this.table = table;
        this.idColumn = idColumn;
        this.title = title;
        this.one = one;
        this.hint = hint;
        this.icon = icon;
        this.listSql = listSql;
        this.fields = fields;
    }
}
