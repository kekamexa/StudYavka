package ru.novsu.studyavka.ui.schedule;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.model.Lesson;
import ru.novsu.studyavka.ui.common.RowItem;
import ru.novsu.studyavka.util.Dates;

/** Превращает занятия в строки списка: слева время, справа цветной значок типа занятия. */
public final class LessonRows {

    private LessonRows() {
    }

    /** Строка расписания: плашка со временем, предмет, вид занятия, группа и аудитория. */
    public static RowItem row(Lesson l) {
        return new RowItem(l.subject, l.type + " · гр. " + l.group + " · ауд. " + l.room + " · " + l.building)
                .withLead(l.start + "\n" + l.end)
                .withArrow()
                .withTag(l);
    }

    /** Строка для главного экрана: в плашке - дата, в подписи - время. */
    public static RowItem rowWithDate(Lesson l) {
        return new RowItem(l.subject, l.type + " · " + l.start + "-" + l.end + " · гр. " + l.group + " · ауд. " + l.room)
                .withLead(Dates.shortDate(l.date).substring(0, 5))
                .withArrow()
                .withTag(l);
    }

    /** Список занятий с заголовками по дням: «Сегодня», «Вчера» или «Среда, 10 сентября». */
    public static List<RowItem> withDays(List<Lesson> lessons) {
        List<RowItem> rows = new ArrayList<>();
        LocalDate day = null;
        for (Lesson l : lessons) {
            if (!l.date.equals(day)) {
                day = l.date;
                rows.add(RowItem.header(dayName(day)));
            }
            rows.add(row(l));
        }
        return rows;
    }

    private static String dayName(LocalDate day) {
        LocalDate today = LocalDate.now();
        if (day.equals(today)) {
            return "Сегодня · " + Dates.dayTitle(day);
        }
        if (day.equals(today.plusDays(1))) {
            return "Завтра · " + Dates.dayTitle(day);
        }
        if (day.equals(today.minusDays(1))) {
            return "Вчера · " + Dates.dayTitle(day);
        }
        return Dates.dayTitle(day);
    }
}
