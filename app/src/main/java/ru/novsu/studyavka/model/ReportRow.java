package ru.novsu.studyavka.model;

/** Одна строка отчёта: студент, группа или месяц с количеством отметок. */
public class ReportRow {
    public int id;           // номер студента или группы (если нужен переход)
    public String title;
    public String subtitle;
    public int present;      // присутствовал
    public int unexcused;    // неуважительные пропуски
    public int excused;      // уважительные
    public int illness;      // болезнь
    public int total;        // всего пропусков
    public int marks;        // всего отметок

    /** Процент посещаемости. */
    public int percent() {
        return marks == 0 ? 0 : Math.round(present * 100f / marks);
    }
}
