package ru.novsu.studyavka.model;

/** Отметка студента на занятии. */
public class Mark {
    public int idStudent;
    public String name;
    public String recordBook;
    public int status;          // см. класс Status
    public boolean changed;     // отметку изменили, но ещё не сохранили
}
