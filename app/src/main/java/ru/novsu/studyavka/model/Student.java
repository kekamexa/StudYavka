package ru.novsu.studyavka.model;

/** Студент (строка таблицы students). */
public class Student {
    public int id;
    public String lastName;
    public String firstName;
    public String middleName;
    public String recordBook;
    public int idGroup;
    public String groupName;

    public String fullName() {
        String name = lastName + " " + firstName;
        if (middleName != null && !middleName.isEmpty()) {
            name += " " + middleName;
        }
        return name;
    }
}
