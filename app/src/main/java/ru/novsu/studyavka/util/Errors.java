package ru.novsu.studyavka.util;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;

import java.sql.SQLException;

/** Переводит ошибки базы данных в понятные пользователю сообщения. */
public final class Errors {

    private Errors() {
    }

    public static String toText(Exception e) {
        if (!(e instanceof SQLException)) {
            return e.getMessage() != null ? e.getMessage() : "Неизвестная ошибка";
        }
        String state = ((SQLException) e).getSQLState();
        if (state == null) {
            state = "";
        }
        if (state.startsWith("08")) {
            return "Нет связи с сервером базы данных. Проверьте интернет и настройки в db.properties";
        }
        if (state.startsWith("28")) {
            return "Сервер не принял пользователя или пароль базы данных (db.properties)";
        }
        if (state.equals("23503")) {
            return "Нельзя удалить запись: на неё ссылаются другие таблицы (например, отметки посещаемости)";
        }
        if (state.equals("23505")) {
            return "Такое значение уже есть в базе (повторяется название, код или номер)";
        }
        if (state.equals("23514")) {
            return "Значение не прошло проверку базы данных: проверьте диапазоны (курс 1-6, семестр 1-12, часы и вместимость 1-999, занятия с 01.09.2026 с 8:00 до 20:00, конец позже начала)";
        }
        // сообщение из триггера (raise exception) показываем как есть
        if (e instanceof PSQLException) {
            ServerErrorMessage server = ((PSQLException) e).getServerErrorMessage();
            if (server != null && server.getMessage() != null) {
                return server.getMessage();
            }
        }
        return e.getMessage();
    }
}
