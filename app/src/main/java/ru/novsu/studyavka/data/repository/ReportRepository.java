package ru.novsu.studyavka.data.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ru.novsu.studyavka.data.db.Sql;
import ru.novsu.studyavka.model.Absence;
import ru.novsu.studyavka.model.Group;
import ru.novsu.studyavka.model.ReportRow;
import ru.novsu.studyavka.model.Summary;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.util.Dates;

/**
 * Отчёты по посещаемости (запросы из таблицы 18 пояснительной записки).
 * Что видит пользователь:
 * - студент - только себя;
 * - преподаватель - только группы, куратором которых он является (поле id_teacher в таблице groups);
 * - заведующий отделением и администратор - всё.
 */
public class ReportRepository {

    /** Количество отметок каждого вида (часть запроса, общая для многих отчётов). */
    private static final String COUNTS =
            "count(a.id_attendance) filter (where a.id_status = 1) as present, "
            + "count(a.id_attendance) filter (where a.id_status = 2) as unexcused, "
            + "count(a.id_attendance) filter (where a.id_status = 3) as excused, "
            + "count(a.id_attendance) filter (where a.id_status = 4) as illness, "
            + "count(a.id_attendance) filter (where a.id_status <> 1) as total, "
            + "count(a.id_attendance) as marks ";

    /** Соединение отметок со студентами, группами и занятиями. */
    private static final String FROM = "from attendance a "
            + "join students s on s.id_student = a.id_student "
            + "join groups g on g.id_group = s.id_group "
            + "join schedule sc on sc.id_schedule = a.id_schedule ";

    /** Ограничение по роли пользователя (номера берутся из базы, поэтому их можно подставить в текст). */
    private String scope(User user) {
        if (user.isTeacher()) {
            return " and g.id_teacher = " + user.idTeacher;
        }
        if (user.isStudent()) {
            return " and s.id_student = " + user.idStudent;
        }
        return "";
    }

    // ---------- сводки ----------

    /** Сводка за текущий семестр в пределах прав пользователя. */
    public Summary summary(User user) throws SQLException {
        return summary("1 = 1" + scope(user));
    }

    public Summary groupSummary(User user, String group) throws SQLException {
        return summary("g.name = '" + group.replace("'", "") + "'" + scope(user));
    }

    public Summary studentSummary(int idStudent) throws SQLException {
        return summary("s.id_student = " + idStudent);
    }

    private Summary summary(String condition) throws SQLException {
        String sql = "select " + COUNTS + FROM
                + "where sc.lesson_date between ? and ? and " + condition;
        return Sql.one(sql, rs -> {
            Summary s = new Summary();
            s.present = rs.getInt("present");
            s.unexcused = rs.getInt("unexcused");
            s.excused = rs.getInt("excused");
            s.illness = rs.getInt("illness");
            s.total = rs.getInt("marks");
            return s;
        }, Dates.semesterStart(), Dates.semesterEnd());
    }

    // ---------- процент посещаемости по месяцам (для графиков) ----------

    public List<ReportRow> monthly(User user) throws SQLException {
        return monthly("1 = 1" + scope(user));
    }

    public List<ReportRow> groupMonthly(User user, String group) throws SQLException {
        return monthly("g.name = '" + group.replace("'", "") + "'" + scope(user));
    }

    public List<ReportRow> studentMonthly(int idStudent) throws SQLException {
        return monthly("s.id_student = " + idStudent);
    }

    /** В title - месяц "2026-10", процент посещаемости - через present и marks. */
    private List<ReportRow> monthly(String condition) throws SQLException {
        String sql = "select 0 as id, to_char(sc.lesson_date, 'YYYY-MM') as title, '' as subtitle, " + COUNTS
                + FROM + "where " + condition + " group by title order by title";
        return Sql.list(sql, this::readRow);
    }

    // ---------- отчёты ----------

    /** Отчёт по группе: отметки каждого студента за семестр (запрос 2). */
    public List<ReportRow> group(User user, String group) throws SQLException {
        String sql = "select s.id_student as id, s.last_name || ' ' || s.first_name as title, "
                + "'зач. ' || s.record_book as subtitle, " + COUNTS
                + "from students s "
                + "join groups g on g.id_group = s.id_group "
                + "left join attendance a on a.id_student = s.id_student "
                + "  and a.id_schedule in (select id_schedule from schedule where lesson_date between ? and ?) "
                + "where g.name = ? "
                + "group by s.id_student, s.last_name, s.first_name, s.record_book "
                + "order by total desc, title";
        return Sql.list(sql, this::readRow, Dates.semesterStart(), Dates.semesterEnd(), group);
    }

    /** Студенты, пропустившие не меньше N занятий за месяц (запрос 1). Месяц в виде "2026-10". */
    public List<ReportRow> studentsWithAbsences(User user, String month, int n) throws SQLException {
        String sql = "select s.id_student as id, s.last_name || ' ' || s.first_name as title, "
                + "'группа ' || g.name as subtitle, " + COUNTS + FROM
                + "where a.id_status <> 1 and to_char(sc.lesson_date, 'YYYY-MM') = ? " + scope(user)
                + " group by s.id_student, s.last_name, s.first_name, g.name "
                + "having count(*) >= ? "
                + "order by total desc, title";
        return Sql.list(sql, this::readRow, month, n);
    }

    /** Отчёт по курсу: отметки по группам (запрос 3). */
    public List<ReportRow> course(User user, int course) throws SQLException {
        String sql = "select g.id_group as id, 'Группа ' || g.name as title, "
                + "g.course || ' курс' as subtitle, " + COUNTS + FROM
                + "where g.course = ? " + scope(user)
                + " group by g.id_group, g.name, g.course "
                + "order by g.name";
        return Sql.list(sql, this::readRow, course);
    }

    /** Отчёт по специальности: отметки групп этой специальности (код вида "09.02.07"). */
    public List<ReportRow> specialty(User user, String code) throws SQLException {
        String sql = "select g.id_group as id, 'Группа ' || g.name as title, "
                + "g.course || ' курс' as subtitle, " + COUNTS + FROM
                + "join specialties sp on sp.id_specialty = g.id_specialty "
                + "where sp.code = ? " + scope(user)
                + " group by g.id_group, g.name, g.course "
                + "order by g.course, g.name";
        return Sql.list(sql, this::readRow, code);
    }

    /** Коды специальностей групп, доступных пользователю. */
    public List<String> specialties(User user) throws SQLException {
        String sql = "select distinct sp.code from groups g "
                + "join specialties sp on sp.id_specialty = g.id_specialty where 1 = 1";
        if (user.isTeacher()) {
            sql += " and g.id_teacher = " + user.idTeacher;
        }
        return Sql.list(sql + " order by sp.code", rs -> rs.getString("code"));
    }

    /** Название специальности по коду (для подписи в отчёте). */
    public String specialtyName(String code) throws SQLException {
        return Sql.one("select name from specialties where code = ?", rs -> rs.getString("name"), code);
    }

    /**
     * Рейтинг групп по неуважительным пропускам (запрос 7).
     * Заведующий и администратор - через представление v_propuski_po_gruppam,
     * преподаватель - отдельным запросом только по своим группам.
     */
    public List<ReportRow> rating(User user) throws SQLException {
        if (user.isTeacher()) {
            String sql = "select g.id_group as id, 'Группа ' || g.name as title, '' as subtitle, " + COUNTS + FROM
                    + "where 1 = 1 " + scope(user)
                    + " group by g.id_group, g.name order by unexcused desc, g.name";
            List<ReportRow> rows = Sql.list(sql, this::readRow);
            for (ReportRow r : rows) {
                r.subtitle = "всего " + Dates.plural(r.total, "пропуск", "пропуска", "пропусков");
            }
            return rows;
        }
        return Sql.list("select gruppa, vsego_propuskov, neuvazhitelnye from v_propuski_po_gruppam "
                + "order by neuvazhitelnye desc", rs -> {
            ReportRow r = new ReportRow();
            r.title = "Группа " + rs.getString("gruppa");
            r.unexcused = rs.getInt("neuvazhitelnye");
            r.total = rs.getInt("vsego_propuskov");
            r.subtitle = "всего " + Dates.plural(r.total, "пропуск", "пропуска", "пропусков");
            return r;
        });
    }

    /** Динамика пропусков группы по месяцам (запрос 8). В title - месяц "2026-10". */
    public List<ReportRow> dynamics(User user, String group) throws SQLException {
        return groupMonthly(user, group);
    }

    // ---------- отчёт по студенту ----------

    /** Процент посещаемости за семестр (функция f_procent_poseshchaemosti, запрос 5). */
    public double studentPercent(int idStudent) throws SQLException {
        Double value = Sql.one("select f_procent_poseshchaemosti(?, ?, ?) as procent",
                rs -> rs.getDouble("procent"), idStudent, Dates.semesterStart(), Dates.semesterEnd());
        return value == null ? 0 : value;
    }

    /** Все пропуски студента (функция f_propuski_studenta, запрос 6). */
    public List<Absence> studentAbsences(int idStudent) throws SQLException {
        return Sql.list("select * from f_propuski_studenta(?)", rs -> {
            Absence a = new Absence();
            a.date = Dates.shortDate(Sql.date(rs, "data_zanyatiya"));
            a.subject = rs.getString("predmet");
            a.status = rs.getString("status");
            return a;
        }, idStudent);
    }

    // ---------- значения для фильтров ----------

    /** Группы, доступные пользователю: преподавателю - те, куратором которых он является. */
    public List<Group> groups(User user) throws SQLException {
        String sql = "select id_group, name, course from groups g where 1 = 1";
        if (user.isTeacher()) {
            sql += " and g.id_teacher = " + user.idTeacher;
        }
        if (user.isStudent()) {
            sql += " and g.id_group = (select id_group from students where id_student = " + user.idStudent + ")";
        }
        sql += " order by name";
        return Sql.list(sql, rs -> {
            Group g = new Group();
            g.id = rs.getInt("id_group");
            g.name = rs.getString("name");
            g.course = rs.getInt("course");
            return g;
        });
    }

    /** Месяцы, в которые были занятия, в виде "2026-10". */
    public List<String> months() throws SQLException {
        return Sql.list("select distinct to_char(lesson_date, 'YYYY-MM') as m from schedule order by m",
                rs -> rs.getString("m"));
    }

    private ReportRow readRow(ResultSet rs) throws SQLException {
        ReportRow r = new ReportRow();
        r.id = rs.getInt("id");
        r.title = rs.getString("title");
        r.subtitle = rs.getString("subtitle");
        r.present = rs.getInt("present");
        r.unexcused = rs.getInt("unexcused");
        r.excused = rs.getInt("excused");
        r.illness = rs.getInt("illness");
        r.total = rs.getInt("total");
        r.marks = rs.getInt("marks");
        return r;
    }
}
