package ru.novsu.studyavka.data;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.model.Field;
import ru.novsu.studyavka.model.TableSpec;

/**
 * Таблицы, которые ведёт администратор (по описанию ролей в пояснительной записке):
 * группы, преподаватели, предметы, расписание и справочники.
 * Студенты редактируются на отдельном экране (там поиск и сортировка).
 * Роли, пользователи, статусы и журнал изменений здесь не меняются -
 * от них зависит работа входа, процедур и триггеров.
 */
public final class Tables {

    private Tables() {
    }

    // выпадающие списки: запрос «id, title»
    private static final String GROUPS = "select id_group as id, name || ' (' || course || ' курс)' as title from groups order by name";
    private static final String TEACHERS = "select id_teacher as id, last_name || ' ' || first_name || coalesce(' ' || middle_name, '') as title from teachers order by last_name";
    private static final String SUBJECTS = "select id_subject as id, name || ' (' || semester || ' сем.)' as title from subjects order by name";
    private static final String TYPES = "select id_type as id, name as title from lesson_types order by name";
    private static final String CLASSROOMS = "select c.id_classroom as id, c.number || ' · ' || b.name as title from classrooms c join buildings b on b.id_building = c.id_building order by b.name, c.number";
    private static final String SPECIALTIES = "select id_specialty as id, code || ' ' || name as title from specialties order by code";
    private static final String FACULTIES = "select id_faculty as id, code || ' ' || name as title from faculties order by code";
    private static final String DEPARTMENTS = "select id_department as id, name as title from departments order by name";
    private static final String POSITIONS = "select id_position as id, name as title from positions order by name";
    private static final String BUILDINGS = "select id_building as id, name as title from buildings order by name";

    public static final TableSpec SCHEDULE = new TableSpec("schedule", "id_schedule",
            "Расписание", "занятие", "Дата, время, группа, предмет, аудитория", R.drawable.ic_calendar,
            "select s.id_schedule as id, "
                    + "to_char(s.lesson_date, 'DD.MM.YYYY') || ' · ' || to_char(s.start_time, 'HH24:MI') || '-' || to_char(s.end_time, 'HH24:MI') || ' · ' || g.name as title, "
                    + "sb.name || ' · ' || lt.name || ' · ауд. ' || c.number as sub "
                    + "from schedule s join groups g on g.id_group = s.id_group "
                    + "join subjects sb on sb.id_subject = s.id_subject "
                    + "join lesson_types lt on lt.id_type = s.id_type "
                    + "join classrooms c on c.id_classroom = s.id_classroom "
                    + "order by s.lesson_date desc, s.start_time, g.name",
            Field.date("lesson_date", "Дата занятия"),
            Field.time("start_time", "Начало"),
            Field.time("end_time", "Окончание"),
            Field.lookup("id_group", "Группа", GROUPS),
            Field.lookup("id_subject", "Предмет", SUBJECTS),
            Field.lookup("id_type", "Вид занятия", TYPES),
            Field.lookup("id_classroom", "Аудитория", CLASSROOMS));

    public static final TableSpec GROUP = new TableSpec("groups", "id_group",
            "Группы", "группу", "Название, курс, специальность, куратор", R.drawable.ic_group,
            "select g.id_group as id, 'Группа ' || g.name as title, "
                    + "g.course || ' курс · ' || sp.code || ' · куратор ' || coalesce(t.last_name, '-') as sub "
                    + "from groups g join specialties sp on sp.id_specialty = g.id_specialty "
                    + "left join teachers t on t.id_teacher = g.id_teacher order by g.name",
            Field.text("name", "Название группы", 20),
            Field.number("course", "Курс (1-6)"),
            Field.lookup("id_specialty", "Специальность", SPECIALTIES),
            Field.lookup("id_teacher", "Куратор (необязательно)", TEACHERS).optional());

    public static final TableSpec TEACHER = new TableSpec("teachers", "id_teacher",
            "Преподаватели", "преподавателя", "ФИО, должность, кафедра", R.drawable.ic_person,
            "select t.id_teacher as id, t.last_name || ' ' || t.first_name || coalesce(' ' || t.middle_name, '') as title, "
                    + "p.name || ' · ' || d.name as sub "
                    + "from teachers t join positions p on p.id_position = t.id_position "
                    + "join departments d on d.id_department = t.id_department order by t.last_name",
            Field.text("last_name", "Фамилия", 50),
            Field.text("first_name", "Имя", 50),
            Field.text("middle_name", "Отчество (необязательно)", 50).optional(),
            Field.lookup("id_position", "Должность", POSITIONS),
            Field.lookup("id_department", "Кафедра", DEPARTMENTS));

    public static final TableSpec SUBJECT = new TableSpec("subjects", "id_subject",
            "Предметы", "предмет", "Название, семестр, часы", R.drawable.ic_book,
            "select id_subject as id, name as title, semester || ' семестр · ' || hours || ' ч.' as sub "
                    + "from subjects order by semester, name",
            Field.text("name", "Название предмета", 100),
            Field.number("semester", "Семестр (1-12)"),
            Field.number("hours", "Часов (1-999)"));

    // ---- справочники ----

    public static final TableSpec CLASSROOM = new TableSpec("classrooms", "id_classroom",
            "Аудитории", "аудиторию", "Номер, корпус, вместимость", R.drawable.ic_school,
            "select c.id_classroom as id, 'Ауд. ' || c.number as title, "
                    + "b.name || ' · ' || c.capacity || ' мест' || coalesce(' · ' || d.name, '') as sub "
                    + "from classrooms c join buildings b on b.id_building = c.id_building "
                    + "left join departments d on d.id_department = c.id_department order by b.name, c.number",
            Field.text("number", "Номер аудитории", 10),
            Field.lookup("id_building", "Корпус", BUILDINGS),
            Field.number("capacity", "Вместимость (1-999)"),
            Field.lookup("id_department", "Кафедра (необязательно)", DEPARTMENTS).optional());

    public static final TableSpec BUILDING = new TableSpec("buildings", "id_building",
            "Корпуса", "корпус", "Название и адрес", R.drawable.ic_home,
            "select id_building as id, name as title, coalesce(address, 'адрес не указан') as sub from buildings order by name",
            Field.text("name", "Название корпуса", 50),
            Field.text("address", "Адрес (необязательно)", 255).optional());

    public static final TableSpec LESSON_TYPE = new TableSpec("lesson_types", "id_type",
            "Виды занятий", "вид занятия", "Лекция, практика, лабораторная...", R.drawable.ic_list,
            "select id_type as id, name as title, '' as sub from lesson_types order by name",
            Field.text("name", "Вид занятия", 50));

    public static final TableSpec POSITION = new TableSpec("positions", "id_position",
            "Должности", "должность", "Должности преподавателей", R.drawable.ic_star,
            "select id_position as id, name as title, '' as sub from positions order by name",
            Field.text("name", "Должность", 50));

    public static final TableSpec DEPARTMENT = new TableSpec("departments", "id_department",
            "Кафедры", "кафедру", "Название и факультет", R.drawable.ic_storage,
            "select d.id_department as id, d.name as title, f.code || ' ' || f.name as sub "
                    + "from departments d join faculties f on f.id_faculty = d.id_faculty order by d.name",
            Field.text("name", "Название кафедры", 100),
            Field.lookup("id_faculty", "Факультет", FACULTIES));

    public static final TableSpec SPECIALTY = new TableSpec("specialties", "id_specialty",
            "Специальности", "специальность", "Код, название, факультет", R.drawable.ic_trending,
            "select s.id_specialty as id, s.code || ' ' || s.name as title, f.name as sub "
                    + "from specialties s join faculties f on f.id_faculty = s.id_faculty order by s.code",
            Field.text("code", "Код специальности", 10),
            Field.text("name", "Название", 100),
            Field.lookup("id_faculty", "Факультет", FACULTIES));

    public static final TableSpec FACULTY = new TableSpec("faculties", "id_faculty",
            "Факультеты", "факультет", "Код и название", R.drawable.ic_shield,
            "select id_faculty as id, code || ' · ' || name as title, '' as sub from faculties order by code",
            Field.text("code", "Код факультета", 10),
            Field.text("name", "Название", 100));

    /** Основные данные (группа «Учебный процесс» на экране «Данные»). */
    public static final TableSpec[] MAIN = {SCHEDULE, GROUP, TEACHER, SUBJECT};

    /** Справочники. */
    public static final TableSpec[] DICTIONARIES = {CLASSROOM, BUILDING, LESSON_TYPE, POSITION, DEPARTMENT, SPECIALTY, FACULTY};

    /** Поиск описания по имени таблицы (имя передаётся между экранами). */
    public static TableSpec byName(String table) {
        for (TableSpec s : MAIN) {
            if (s.table.equals(table)) {
                return s;
            }
        }
        for (TableSpec s : DICTIONARIES) {
            if (s.table.equals(table)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Нет таблицы " + table);
    }
}
