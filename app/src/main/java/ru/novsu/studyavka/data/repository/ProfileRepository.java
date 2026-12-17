package ru.novsu.studyavka.data.repository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.data.db.Sql;
import ru.novsu.studyavka.model.User;

/**
 * Сведения для профиля. Собираются по связям таблиц:
 * студент → группа → специальность → институт и куратор группы;
 * преподаватель → должность, кафедра → институт и группы, где он куратор;
 * остальные → описание роли.
 * Каждая строка результата: { название, значение }.
 */
public class ProfileRepository {

    public List<String[]> details(User user) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        if (user.isStudent()) {
            Sql.one("select g.name, g.course, sp.code || ' ' || sp.name as spec, f.name as faculty, "
                    + "coalesce(t.last_name || ' ' || left(t.first_name, 1) || '. ' || left(t.middle_name, 1) || '.', '-') as curator, "
                    + "s.record_book "
                    + "from students s "
                    + "join groups g on g.id_group = s.id_group "
                    + "join specialties sp on sp.id_specialty = g.id_specialty "
                    + "join faculties f on f.id_faculty = sp.id_faculty "
                    + "left join teachers t on t.id_teacher = g.id_teacher "
                    + "where s.id_student = ?", rs -> {
                rows.add(new String[]{"Группа", rs.getString("name") + ", " + rs.getInt("course") + " курс"});
                rows.add(new String[]{"Специальность", rs.getString("spec")});
                rows.add(new String[]{"Институт", rs.getString("faculty")});
                rows.add(new String[]{"Куратор", rs.getString("curator")});
                rows.add(new String[]{"Номер зачётки", rs.getString("record_book")});
                return rows;
            }, user.idStudent);
        } else if (user.isTeacher()) {
            Sql.one("select p.name as pos, d.name as dep, f.name as faculty "
                    + "from teachers t "
                    + "join positions p on p.id_position = t.id_position "
                    + "join departments d on d.id_department = t.id_department "
                    + "join faculties f on f.id_faculty = d.id_faculty "
                    + "where t.id_teacher = ?", rs -> {
                rows.add(new String[]{"Должность", rs.getString("pos")});
                rows.add(new String[]{"Кафедра", rs.getString("dep")});
                rows.add(new String[]{"Институт", rs.getString("faculty")});
                return rows;
            }, user.idTeacher);
            List<String> groups = Sql.list("select name from groups where id_teacher = ? order by name",
                    rs -> rs.getString("name"), user.idTeacher);
            rows.add(new String[]{"Куратор групп", groups.isEmpty() ? "-" : String.join(", ", groups)});
        } else {
            String description = Sql.one("select description from roles where id_role = ?",
                    rs -> rs.getString("description"), user.idRole);
            rows.add(new String[]{"Доступ", description == null ? "-" : description});
        }
        rows.add(new String[]{"Логин", user.login});
        return rows;
    }
}
