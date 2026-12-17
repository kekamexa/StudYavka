package ru.novsu.studyavka.data.repository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.data.db.Sql;
import ru.novsu.studyavka.model.Field;
import ru.novsu.studyavka.model.TableSpec;

/**
 * Добавление, изменение и удаление записей любой таблицы из {@link ru.novsu.studyavka.data.Tables}.
 * SQL собирается из описания таблицы; все значения передаются параметрами «?».
 * Значения хранятся строками: «2026-09-01», «08:30», «5» - а в запросе приводятся к нужному типу.
 */
public class EditRepository {

    /** Строка списка: { id, заголовок, подпись }. */
    public List<String[]> list(TableSpec spec) throws SQLException {
        return Sql.list(spec.listSql, rs -> new String[]{
                rs.getString("id"), rs.getString("title"), rs.getString("sub")});
    }

    /** Количество записей в каждой таблице (для раздела «Данные»). */
    public int[] counts(TableSpec[] specs) throws SQLException {
        StringBuilder sql = new StringBuilder("select (select count(*) from students) as c0");
        for (int i = 0; i < specs.length; i++) {
            sql.append(", (select count(*) from ").append(specs[i].table).append(") as c").append(i + 1);
        }
        return Sql.one(sql.toString(), rs -> {
            int[] result = new int[specs.length + 1];
            for (int i = 0; i < result.length; i++) {
                result[i] = rs.getInt("c" + i);
            }
            return result;
        });
    }

    /** Значения полей одной записи (в порядке spec.fields), пустые - null. */
    public String[] load(TableSpec spec, int id) throws SQLException {
        StringBuilder sql = new StringBuilder("select ");
        for (int i = 0; i < spec.fields.length; i++) {
            Field f = spec.fields[i];
            if (i > 0) {
                sql.append(", ");
            }
            // время показываем без секунд: 08:30
            if (f.type == Field.Type.TIME) {
                sql.append("to_char(").append(f.column).append(", 'HH24:MI')");
            } else {
                sql.append(f.column).append("::text");
            }
            sql.append(" as v").append(i);
        }
        sql.append(" from ").append(spec.table).append(" where ").append(spec.idColumn).append(" = ?");
        return Sql.one(sql.toString(), rs -> {
            String[] values = new String[spec.fields.length];
            for (int i = 0; i < values.length; i++) {
                values[i] = rs.getString("v" + i);
            }
            return values;
        }, id);
    }

    /** Варианты выпадающего списка: { id, название }. */
    public List<String[]> lookup(String sql) throws SQLException {
        return Sql.list(sql, rs -> new String[]{rs.getString("id"), rs.getString("title")});
    }

    /** Все выпадающие списки формы сразу (для полей другого типа - null). */
    public List<List<String[]>> lookups(TableSpec spec) throws SQLException {
        List<List<String[]>> result = new ArrayList<>();
        for (Field f : spec.fields) {
            result.add(f.type == Field.Type.LOOKUP ? lookup(f.lookupSql) : null);
        }
        return result;
    }

    /** insert into таблица (поля) values (?, ?, ...) */
    public void insert(TableSpec spec, String[] values) throws SQLException {
        StringBuilder columns = new StringBuilder();
        StringBuilder marks = new StringBuilder();
        for (int i = 0; i < spec.fields.length; i++) {
            if (i > 0) {
                columns.append(", ");
                marks.append(", ");
            }
            columns.append(spec.fields[i].column);
            marks.append(spec.fields[i].cast());
        }
        Sql.execute("insert into " + spec.table + " (" + columns + ") values (" + marks + ")", (Object[]) values);
    }

    /** update таблица set поле = ?, ... where ключ = ? */
    public void update(TableSpec spec, int id, String[] values) throws SQLException {
        StringBuilder sets = new StringBuilder();
        Object[] params = new Object[values.length + 1];
        for (int i = 0; i < spec.fields.length; i++) {
            if (i > 0) {
                sets.append(", ");
            }
            sets.append(spec.fields[i].column).append(" = ").append(spec.fields[i].cast());
            params[i] = values[i];
        }
        params[values.length] = id;
        Sql.execute("update " + spec.table + " set " + sets + " where " + spec.idColumn + " = ?", params);
    }

    /** Если на запись ссылаются другие таблицы, база вернёт ошибку - она покажется пользователю. */
    public void delete(TableSpec spec, int id) throws SQLException {
        Sql.execute("delete from " + spec.table + " where " + spec.idColumn + " = ?", id);
    }
}
