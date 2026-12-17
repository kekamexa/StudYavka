package ru.novsu.studyavka.data.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ru.novsu.studyavka.data.db.Sql;
import ru.novsu.studyavka.model.Group;
import ru.novsu.studyavka.model.Student;

/** Работа с таблицей students: просмотр, добавление, изменение и удаление. */
public class StudentRepository {

    private static final String SELECT = "select s.*, g.name as group_name "
            + "from students s join groups g on g.id_group = s.id_group ";

    public List<Student> all() throws SQLException {
        return Sql.list(SELECT + "order by s.last_name, s.first_name", this::read);
    }

    public Student get(int id) throws SQLException {
        return Sql.one(SELECT + "where s.id_student = ?", this::read, id);
    }

    public void insert(Student s) throws SQLException {
        Sql.execute("insert into students (id_group, last_name, first_name, middle_name, record_book) "
                        + "values (?, ?, ?, ?, ?)",
                s.idGroup, s.lastName, s.firstName, s.middleName, s.recordBook);
    }

    public void update(Student s) throws SQLException {
        Sql.execute("update students set id_group = ?, last_name = ?, first_name = ?, middle_name = ?, "
                        + "record_book = ? where id_student = ?",
                s.idGroup, s.lastName, s.firstName, s.middleName, s.recordBook, s.id);
    }

    public void delete(int id) throws SQLException {
        Sql.execute("delete from students where id_student = ?", id);
    }

    public List<Group> groups() throws SQLException {
        return Sql.list("select id_group, name, course from groups order by name", rs -> {
            Group g = new Group();
            g.id = rs.getInt("id_group");
            g.name = rs.getString("name");
            g.course = rs.getInt("course");
            return g;
        });
    }

    private Student read(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.id = rs.getInt("id_student");
        s.lastName = rs.getString("last_name");
        s.firstName = rs.getString("first_name");
        s.middleName = rs.getString("middle_name");
        s.recordBook = rs.getString("record_book");
        s.idGroup = rs.getInt("id_group");
        s.groupName = rs.getString("group_name");
        return s;
    }
}
