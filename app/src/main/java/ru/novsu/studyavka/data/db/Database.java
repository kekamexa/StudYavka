package ru.novsu.studyavka.data.db;

import android.content.Context;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Подключение к базе данных PostgreSQL.
 * Настройки (адрес сервера, имя базы, пользователь, пароль) берутся из файла assets/db.properties.
 * Соединение создаётся один раз и потом используется повторно.
 */
public final class Database {

    private static final Properties settings = new Properties();
    private static Connection connection;

    private Database() {
    }

    /** Читает файл db.properties. Вызывается один раз при запуске приложения. */
    public static void init(Context context) {
        try (InputStream in = context.getAssets().open("db.properties")) {
            settings.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (Exception e) {
            // если файла нет, ошибка будет показана при первом подключении
        }
    }

    /** Возвращает открытое соединение (при необходимости открывает новое). */
    public static synchronized Connection get() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = open();
        }
        return connection;
    }

    /** Закрывает соединение (при выходе из учётной записи). */
    public static synchronized void close() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException ignored) {
        }
        connection = null;
    }

    private static Connection open() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Драйвер PostgreSQL не подключён к проекту");
        }
        String url = "jdbc:postgresql://"
                + settings.getProperty("host", "") + ":"
                + settings.getProperty("port", "5432") + "/"
                + settings.getProperty("database", "")
                + "?currentSchema=" + settings.getProperty("schema", "project")
                + "&sslmode=" + settings.getProperty("sslmode", "prefer")
                + "&connectTimeout=10";

        Properties login = new Properties();
        login.setProperty("user", settings.getProperty("user", ""));
        login.setProperty("password", settings.getProperty("password", ""));
        return DriverManager.getConnection(url, login);
    }
}
