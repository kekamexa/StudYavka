package ru.novsu.studyavka.ui.common;

/**
 * Одна строка в списке. Один класс для всех списков приложения:
 * занятия, студенты, отчёты, меню. Ненужные части просто не заполняются.
 */
public class RowItem {

    public boolean isHeader;
    public String title;
    public String subtitle;
    public String right;      // текст справа (например, число)
    public int[] counts;      // три счётчика: неуважительные, уважительные, болезнь
    public String pill;       // значок со статусом
    public int pillColor;     // цвет значка (ресурс R.color...)
    public int icon;          // иконка слева (ресурс R.drawable...)
    public String lead;       // текст в плашке слева (например, время занятия "10:45\n12:15")
    public boolean arrow;     // стрелка «›» - строка открывает другой экран
    public Object tag;        // связанный объект (занятие, студент и т.д.)
    public int progress = -1; // полоска-график под подписью, 0..100 (-1 - нет)
    public int progressColor; // цвет полоски (ресурс R.color...)

    public RowItem(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
    }

    public static RowItem header(String text) {
        RowItem item = new RowItem(text, null);
        item.isHeader = true;
        return item;
    }

    public RowItem withRight(String text) {
        right = text;
        return this;
    }

    public RowItem withCounts(int unexcused, int excused, int illness) {
        counts = new int[]{unexcused, excused, illness};
        return this;
    }

    public RowItem withPill(String text, int color) {
        pill = text;
        pillColor = color;
        return this;
    }

    public RowItem withLead(String text) {
        lead = text;
        return this;
    }

    public RowItem withIcon(int drawable) {
        icon = drawable;
        return this;
    }

    public RowItem withArrow() {
        arrow = true;
        return this;
    }

    public RowItem withProgress(int value, int color) {
        progress = value;
        progressColor = color;
        return this;
    }

    public RowItem withTag(Object object) {
        tag = object;
        return this;
    }
}
