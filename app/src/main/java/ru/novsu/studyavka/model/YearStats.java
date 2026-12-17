package ru.novsu.studyavka.model;

/**
 * Статистика за год для новогодних «Итогов года».
 * Часть полей заполняется для студента, часть - для преподавателя и администрации.
 */
public class YearStats {
    public int year;

    // общие
    public int present;          // сколько раз присутствовали
    public int total;            // сколько всего отметок
    public String bestMonth;     // лучший месяц ("2026-10")
    public int bestMonthPercent;

    // для студента
    public int illness;          // сколько пропусков по болезни
    public String subject;       // самый посещаемый предмет
    public int subjectCount;
    public String groupName;
    public int place;            // место в группе по посещаемости
    public int groupSize;

    // для преподавателя и администрации
    public int lessons;          // сколько занятий проведено
    public String bestGroup;     // самая пунктуальная группа
    public int bestGroupPercent;
    public String starName;      // студент с лучшей посещаемостью
    public String starGroup;
    public int starPercent;
    public String coldMonth;     // месяц, когда больше всего болели
    public int coldCount;

    public int percent() {
        return total == 0 ? 0 : Math.round(present * 100f / total);
    }
}
