package ru.novsu.studyavka.ui.common;

import android.view.View;
import android.widget.TextView;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.model.ReportRow;
import ru.novsu.studyavka.model.Summary;
import ru.novsu.studyavka.util.Dates;

/** Заполнение графиков данными: чтобы не повторять один и тот же код на разных экранах. */
public final class Charts {

    private Charts() {
    }

    /**
     * Дополняет список месяцами без отметок - от первого месяца до текущего,
     * чтобы на графике был виден и текущий месяц (например, декабрь, даже если пар ещё не было).
     */
    public static List<ReportRow> fillMonths(List<ReportRow> months) {
        List<ReportRow> result = new ArrayList<>();
        if (months == null || months.isEmpty()) {
            return result;
        }
        YearMonth first = YearMonth.parse(months.get(0).title);
        YearMonth last = YearMonth.parse(months.get(months.size() - 1).title);
        YearMonth now = YearMonth.now();
        if (now.isAfter(last) && !now.isAfter(first.plusMonths(11))) {
            last = now;
        }
        for (YearMonth m = first; !m.isAfter(last); m = m.plusMonths(1)) {
            ReportRow found = null;
            for (ReportRow r : months) {
                if (r.title.equals(m.toString())) {
                    found = r;
                }
            }
            if (found == null) {
                found = new ReportRow();   // месяц без отметок
                found.title = m.toString();
                found.subtitle = "";
            }
            result.add(found);
        }
        return result;
    }

    /** График процента посещаемости по месяцам. Карточка скрывается, если месяцев нет. */
    public static void monthly(View card, LineChartView chart, TextView sub, List<ReportRow> source) {
        List<ReportRow> months = fillMonths(source);
        if (months.isEmpty()) {
            card.setVisibility(View.GONE);
            return;
        }
        String[] labels = new String[months.size()];
        int[] values = new int[months.size()];
        boolean[] estimated = new boolean[months.size()];
        ReportRow best = null;
        int previous = -1;
        for (int i = 0; i < months.size(); i++) {
            ReportRow r = months.get(i);
            labels[i] = Dates.monthShort(r.title);
            if (r.marks > 0) {
                values[i] = r.percent();
                previous = values[i];
                if (best == null || r.percent() > best.percent()) {
                    best = r;
                }
            } else {
                // в месяце отметок нет (например, декабрь только начался) - линия продолжается
                values[i] = previous;
                estimated[i] = true;
            }
        }
        String text = best == null ? "" : "лучший месяц - " + Dates.monthName(best.title).toLowerCase() + ", " + best.percent() + "%";
        ReportRow current = months.get(months.size() - 1);
        if (current.marks == 0) {
            text += " · " + Dates.monthName(current.title).toLowerCase() + " идёт, отметок пока нет";
        }
        sub.setText(text);
        card.setVisibility(View.VISIBLE);
        chart.setData(labels, values, estimated);
    }

    /** Кольцевая диаграмма «из чего состоят отметки» с подписями. */
    public static void statuses(View card, DonutView donut, LegendView legend, Summary s, String centerText) {
        if (s.total == 0) {
            card.setVisibility(View.GONE);
            return;
        }
        int[] values = {s.present, s.unexcused, s.excused, s.illness};
        // цвета - оттенки оранжевого из палитры приложения
        int[] colors = {R.color.chart_present, R.color.chart_unexcused, R.color.chart_excused, R.color.chart_illness};
        card.setVisibility(View.VISIBLE);
        donut.setData(values, colors, s.percent() + "%", centerText);
        legend.setItems(new String[]{"Присутствовал", "Неуважительная", "Уважительная", "Болезнь"}, values, colors);
    }

    /** Цвет полоски по проценту посещаемости: зелёная - хорошо, жёлтая - средне, красная - плохо. */
    public static int percentColor(int percent) {
        if (percent >= 85) {
            return R.color.present;
        }
        if (percent >= 70) {
            return R.color.excused;
        }
        return R.color.unexcused;
    }
}
