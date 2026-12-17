package ru.novsu.studyavka.model;

import java.time.LocalDate;

/** Занятие из расписания (строка представления v_raspisanie). */
public class Lesson {
    public int id;
    public LocalDate date;
    public String start;
    public String end;
    public String group;
    public String subject;
    public String type;
    public String building;
    public String room;
}
