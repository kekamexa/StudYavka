package ru.novsu.studyavka.data.repository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import ru.novsu.studyavka.data.db.Sql;
import ru.novsu.studyavka.model.Mark;

/** Отметки посещаемости (таблица attendance). */
public class AttendanceRepository {

    /** Все студенты группы, для которой проводится занятие, и их отметки (0 - отметки нет). */
    public List<Mark> marks(int idSchedule) throws SQLException {
        String sql = "select s.id_student, s.last_name || ' ' || s.first_name as name, s.record_book, "
                + "coalesce(a.id_status, 0) as id_status "
                + "from schedule sc "
                + "join students s on s.id_group = sc.id_group "
                + "left join attendance a on a.id_student = s.id_student and a.id_schedule = sc.id_schedule "
                + "where sc.id_schedule = ? "
                + "order by s.last_name, s.first_name";
        return Sql.list(sql, rs -> {
            Mark m = new Mark();
            m.idStudent = rs.getInt("id_student");
            m.name = rs.getString("name");
            m.recordBook = rs.getString("record_book");
            m.status = rs.getInt("id_status");
            return m;
        }, idSchedule);
    }

    /** Студенты, отсутствовавшие на занятии (запрос 4 из таблицы 18). */
    public List<Mark> absent(int idSchedule) throws SQLException {
        String sql = "select s.id_student, s.last_name || ' ' || s.first_name as name, s.record_book, a.id_status "
                + "from attendance a "
                + "join students s on s.id_student = a.id_student "
                + "where a.id_schedule = ? and a.id_status <> 1 "
                + "order by s.last_name";
        return Sql.list(sql, rs -> {
            Mark m = new Mark();
            m.idStudent = rs.getInt("id_student");
            m.name = rs.getString("name");
            m.recordBook = rs.getString("record_book");
            m.status = rs.getInt("id_status");
            return m;
        }, idSchedule);
    }

    /** Сохраняет отметку через хранимую процедуру p_otmetit_poseshchaemost. */
    public void save(int idStudent, int idSchedule, int status) throws SQLException {
        Sql.execute("call p_otmetit_poseshchaemost(?, ?, ?)", idStudent, idSchedule, status);
    }

    /** Переводит пропуски за период в уважительные (процедура p_uvazhitelnaya_prichina). */
    public void excuse(int idStudent, LocalDate from, LocalDate to) throws SQLException {
        Sql.execute("call p_uvazhitelnaya_prichina(?, ?, ?)", idStudent, from, to);
    }
}
