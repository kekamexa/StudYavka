package ru.novsu.studyavka.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Работа с датами: текущий семестр и форматы для экрана. */
public final class Dates {

    public static final Locale RU = new Locale("ru");
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE, d MMMM", RU);
    private static final String[] MONTHS = {"Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"};

    private Dates() {
    }

    /** Начало текущего семестра: осенний с 1 сентября, весенний с 1 февраля. */
    public static LocalDate semesterStart() {
        LocalDate now = LocalDate.now();
        if (now.getMonthValue() >= 9) {
            return LocalDate.of(now.getYear(), 9, 1);
        }
        if (now.getMonthValue() == 1) {
            return LocalDate.of(now.getYear() - 1, 9, 1);
        }
        return LocalDate.of(now.getYear(), 2, 1);
    }

    /** Конец текущего семестра. */
    public static LocalDate semesterEnd() {
        LocalDate start = semesterStart();
        if (start.getMonthValue() == 9) {
            return LocalDate.of(start.getYear() + 1, 1, 31);
        }
        return LocalDate.of(start.getYear(), 6, 30);
    }

    public static String semesterTitle() {
        return semesterStart().getMonthValue() == 9 ? "осенний семестр" : "весенний семестр";
    }

    public static String shortDate(LocalDate date) {
        return date.format(SHORT);
    }

    /** «Среда, 10 сентября» */
    public static String dayTitle(LocalDate date) {
        String text = date.format(DAY);
        return text.substring(0, 1).toUpperCase(RU) + text.substring(1);
    }

    /** "2026-10" → "Октябрь 2026" */
    public static String monthTitle(String yearMonth) {
        int month = Integer.parseInt(yearMonth.substring(5, 7));
        return MONTHS[month - 1] + " " + yearMonth.substring(0, 4);
    }

    /** "2026-10" → "Окт" (подпись под столбцом диаграммы) */
    public static String monthShort(String yearMonth) {
        int month = Integer.parseInt(yearMonth.substring(5, 7));
        return MONTHS[month - 1].substring(0, 3);
    }

    /** "2026-10" → "Октябрь" */
    public static String monthName(String yearMonth) {
        return MONTHS[Integer.parseInt(yearMonth.substring(5, 7)) - 1];
    }

    /** Новогодний сезон: весь декабрь и первая половина января. */
    public static boolean isNewYearSeason() {
        LocalDate now = LocalDate.now();
        return now.getMonthValue() == 12 || (now.getMonthValue() == 1 && now.getDayOfMonth() <= 15);
    }

    /** За какой год подводим итоги (в январе - за прошедший). */
    public static int recapYear() {
        LocalDate now = LocalDate.now();
        return now.getMonthValue() == 1 ? now.getYear() - 1 : now.getYear();
    }

    /** Склонение: 1 пропуск, 2 пропуска, 5 пропусков. */
    public static String plural(int n, String one, String few, String many) {
        int n10 = n % 10;
        int n100 = n % 100;
        if (n10 == 1 && n100 != 11) {
            return n + " " + one;
        }
        if (n10 >= 2 && n10 <= 4 && (n100 < 12 || n100 > 14)) {
            return n + " " + few;
        }
        return n + " " + many;
    }
}
