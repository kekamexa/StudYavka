package ru.novsu.studyavka.data.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ru.novsu.studyavka.data.db.Sql;
import ru.novsu.studyavka.model.Lesson;
import ru.novsu.studyavka.model.User;

/** Расписание занятий. Данные берутся из представления v_raspisanie. */
public class ScheduleRepository {

    /** Занятия, которые видит пользователь: студент - своей группы, преподаватель - групп, где он куратор. */
    public List<Lesson> lessons(User user) throws SQLException {
        String sql = "select * from v_raspisanie";
        if (user.isStudent()) {
            sql += " where gruppa = ?";
            sql += " order by lesson_date desc, start_time";
            return Sql.list(sql, this::read, user.groupName);
        }
        if (user.isTeacher()) {
            sql += " where gruppa in (select name from groups where id_teacher = ?)";
            sql += " order by lesson_date desc, start_time";
            return Sql.list(sql, this::read, user.idTeacher);
        }
        sql += " order by lesson_date desc, start_time";
        return Sql.list(sql, this::read);
    }

    public Lesson lesson(int idSchedule) throws SQLException {
        return Sql.one("select * from v_raspisanie where id_schedule = ?", this::read, idSchedule);
    }

    private Lesson read(ResultSet rs) throws SQLException {
        Lesson l = new Lesson();
        l.id = rs.getInt("id_schedule");
        l.date = Sql.date(rs, "lesson_date");
        l.start = rs.getString("start_time").substring(0, 5);
        l.end = rs.getString("end_time").substring(0, 5);
        l.group = rs.getString("gruppa");
        l.subject = rs.getString("predmet");
        l.type = rs.getString("tip_zanyatiya");
        l.building = rs.getString("korpus");
        l.room = rs.getString("auditoriya");
        return l;
    }
}
