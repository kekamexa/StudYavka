package ru.novsu.studyavka.data.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Помощник для выполнения SQL-запросов.
 * Параметры подставляются вместо знаков «?» (защита от SQL-инъекций).
 */
public final class Sql {

    /** Как превратить одну строку результата запроса в объект. */
    public interface RowReader<T> {
        T read(ResultSet rs) throws SQLException;
    }

    private Sql() {
    }

    /** Запрос select, возвращающий список строк. */
    public static <T> List<T> list(String sql, RowReader<T> reader, Object... params) throws SQLException {
        try (PreparedStatement st = Database.get().prepareStatement(sql)) {
            bind(st, params);
            try (ResultSet rs = st.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(reader.read(rs));
                }
                return result;
            }
        }
    }

    /** Запрос select, возвращающий одну строку (или null). */
    public static <T> T one(String sql, RowReader<T> reader, Object... params) throws SQLException {
        List<T> rows = list(sql, reader, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Команды insert, update, delete, call. */
    public static void execute(String sql, Object... params) throws SQLException {
        try (PreparedStatement st = Database.get().prepareStatement(sql)) {
            bind(st, params);
            st.execute();
        }
    }

    /** Читает дату из результата запроса (на Android у java.sql.Date нет метода toLocalDate). */
    public static LocalDate date(ResultSet rs, String column) throws SQLException {
        return LocalDate.parse(rs.getString(column));
    }

    private static void bind(PreparedStatement st, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p instanceof LocalDate) {
                // на Android дату удобнее передавать строкой вида "2026-09-01"
                st.setDate(i + 1, java.sql.Date.valueOf(p.toString()));
            } else {
                st.setObject(i + 1, p);
            }
        }
    }
}
