package ru.novsu.studyavka.model;

/** Учебная группа. */
public class Group {
    public int id;
    public String name;
    public int course;

    @Override
    public String toString() {
        return name;
    }
}
