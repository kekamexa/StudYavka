package ru.novsu.studyavka.model;

/** Сводка по отметкам: сколько было присутствий и пропусков каждого вида. */
public class Summary {
    public int present;
    public int unexcused;
    public int excused;
    public int illness;
    public int total;

    /** Процент посещаемости. */
    public int percent() {
        return total == 0 ? 0 : Math.round(present * 100f / total);
    }
}
