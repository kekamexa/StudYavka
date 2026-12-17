package ru.novsu.studyavka.data.repository;

import java.sql.SQLException;

import ru.novsu.studyavka.data.db.Sql;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.util.Hash;

/** Вход в приложение: проверка логина и пароля по таблице users. */
public class AuthRepository {

    /** Возвращает пользователя или null, если логин или пароль неверный. */
    public User login(String login, String password) throws SQLException {
        String sql = "select u.id_user, u.login, u.id_role, "
                + "coalesce(s.id_student, 0) as id_student, "
                + "coalesce(t.id_teacher, 0) as id_teacher, "
                + "g.name as group_name, "
                + "coalesce(s.last_name || ' ' || s.first_name || ' ' || coalesce(s.middle_name, ''), "
                + "         t.last_name || ' ' || t.first_name || ' ' || coalesce(t.middle_name, ''), "
                + "         r.name) as full_name "
                + "from users u "
                + "join roles r on r.id_role = u.id_role "
                + "left join students s on s.id_user = u.id_user "
                + "left join groups g on g.id_group = s.id_group "
                + "left join teachers t on t.id_user = u.id_user "
                + "where u.login = ? and u.password = ?";

        // в базе хранится не сам пароль, а его хеш SHA-256
        return Sql.one(sql, rs -> {
            User u = new User();
            u.idUser = rs.getInt("id_user");
            u.login = rs.getString("login");
            u.idRole = rs.getInt("id_role");
            u.idStudent = rs.getInt("id_student");
            u.idTeacher = rs.getInt("id_teacher");
            u.groupName = rs.getString("group_name");
            String name = rs.getString("full_name").trim();
            u.fullName = name.substring(0, 1).toUpperCase() + name.substring(1);
            return u;
        }, login, Hash.sha256(password));
    }
}
