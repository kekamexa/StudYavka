package ru.novsu.studyavka.data.repository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import ru.novsu.studyavka.data.db.Sql;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.model.YearStats;

/** Запросы для новогодних «Итогов года». */
public class RecapRepository {

    /** Процент присутствия, округлённый до целого (часть запросов). */
    private static final String PERCENT =
            "round(count(*) filter (where a.id_status = 1) * 100.0 / count(*)) as p";

    private static final String FROM = "from attendance a "
            + "join students s on s.id_student = a.id_student "
            + "join groups g on g.id_group = s.id_group "
            + "join schedule sc on sc.id_schedule = a.id_schedule ";

    public YearStats load(User user, int year) throws SQLException {
        return user.isStudent() ? student(user.idStudent, year) : staff(user, year);
    }

    // ---------- итоги студента ----------

    private YearStats student(int id, int year) throws SQLException {
        LocalDate from = LocalDate.of(year, 1, 1);
        LocalDate to = LocalDate.of(year, 12, 31);
        YearStats y = new YearStats();
        y.year = year;
        String where = "where a.id_student = ? and sc.lesson_date between ? and ? ";

        Sql.one("select count(*) filter (where a.id_status = 1) as present, count(*) as total, "
                + "count(*) filter (where a.id_status = 4) as illness " + FROM + where, rs -> {
            y.present = rs.getInt("present");
            y.total = rs.getInt("total");
            y.illness = rs.getInt("illness");
            return y;
        }, id, from, to);

        Sql.one("select to_char(sc.lesson_date, 'YYYY-MM') as m, " + PERCENT + " " + FROM + where
                + "group by m order by p desc, m limit 1", rs -> {
            y.bestMonth = rs.getString("m");
            y.bestMonthPercent = rs.getInt("p");
            return y;
        }, id, from, to);

        Sql.one("select sb.name, count(*) as c " + FROM
                + "join subjects sb on sb.id_subject = sc.id_subject "
                + where + "and a.id_status = 1 group by sb.name order by c desc, sb.name limit 1", rs -> {
            y.subject = rs.getString("name");
            y.subjectCount = rs.getInt("c");
            return y;
        }, id, from, to);

        // место в группе: сколько студентов группы ходили лучше, плюс один
        List<int[]> ranking = Sql.list("select s.id_student, " + PERCENT + ", g.name " + FROM
                + "where s.id_group = (select id_group from students where id_student = ?) "
                + "and sc.lesson_date between ? and ? "
                + "group by s.id_student, g.name order by p desc", rs -> {
            y.groupName = rs.getString("name");
            return new int[]{rs.getInt("id_student"), rs.getInt("p")};
        }, id, from, to);
        y.groupSize = ranking.size();
        int mine = -1;
        for (int[] r : ranking) {
            if (r[0] == id) {
                mine = r[1];
            }
        }
        y.place = 1;
        for (int[] r : ranking) {
            if (r[1] > mine) {
                y.place++;
            }
        }
        return y;
    }

    // ---------- итоги преподавателя / заведующего / администратора ----------

    private YearStats staff(User user, int year) throws SQLException {
        LocalDate from = LocalDate.of(year, 1, 1);
        LocalDate to = LocalDate.of(year, 12, 31);
        YearStats y = new YearStats();
        y.year = year;
        // преподаватель видит только свои группы (он их куратор)
        String where = "where sc.lesson_date between ? and ? "
                + (user.isTeacher() ? "and g.id_teacher = " + user.idTeacher + " " : "");

        Sql.one("select count(distinct sc.id_schedule) as lessons, count(*) as total, "
                + "count(*) filter (where a.id_status = 1) as present " + FROM + where, rs -> {
            y.lessons = rs.getInt("lessons");
            y.total = rs.getInt("total");
            y.present = rs.getInt("present");
            return y;
        }, from, to);

        Sql.one("select g.name, " + PERCENT + " " + FROM + where
                + "group by g.name order by p desc, g.name limit 1", rs -> {
            y.bestGroup = rs.getString("name");
            y.bestGroupPercent = rs.getInt("p");
            return y;
        }, from, to);

        Sql.one("select s.last_name || ' ' || s.first_name as student, g.name as grp, " + PERCENT
                + ", count(*) as c " + FROM + where
                + "group by s.id_student, s.last_name, s.first_name, g.name "
                + "order by p desc, c desc, student limit 1", rs -> {
            y.starName = rs.getString("student");
            y.starGroup = rs.getString("grp");
            y.starPercent = rs.getInt("p");
            return y;
        }, from, to);

        Sql.one("select to_char(sc.lesson_date, 'YYYY-MM') as m, " + PERCENT + " " + FROM + where
                + "group by m order by p desc, m limit 1", rs -> {
            y.bestMonth = rs.getString("m");
            y.bestMonthPercent = rs.getInt("p");
            return y;
        }, from, to);

        Sql.one("select to_char(sc.lesson_date, 'YYYY-MM') as m, count(*) as c " + FROM + where
                + "and a.id_status = 4 group by m order by c desc, m limit 1", rs -> {
            y.coldMonth = rs.getString("m");
            y.coldCount = rs.getInt("c");
            return y;
        }, from, to);
        return y;
    }
}
