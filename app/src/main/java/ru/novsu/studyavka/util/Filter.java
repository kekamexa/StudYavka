package ru.novsu.studyavka.util;

import java.util.Locale;

/**
 * Условие фильтрации списка: «поле - условие - значение».
 * Например: «Группа» «равно» «4092» или «Фамилия» «начинается с» «Ба».
 */
public class Filter {

    /** Условия - в том же порядке, что и в выпадающем списке формы фильтрации. */
    public static final String[] CONDITIONS = {
            "содержит", "не содержит", "равно", "не равно",
            "начинается с", "заканчивается на", "больше или равно", "меньше или равно"};

    public final int column;      // номер поля
    public final int condition;   // номер условия из CONDITIONS
    public final String value;

    public Filter(int column, int condition, String value) {
        this.column = column;
        this.condition = condition;
        this.value = value.trim().toLowerCase(Locale.ROOT);
    }

    /** Подходит ли строка списка (значения её полей) под условие. */
    public boolean matches(String[] fields) {
        String text = fields[column] == null ? "" : fields[column].toLowerCase(Locale.ROOT);
        switch (condition) {
            case 0: return text.contains(value);
            case 1: return !text.contains(value);
            case 2: return text.equals(value);
            case 3: return !text.equals(value);
            case 4: return text.startsWith(value);
            case 5: return text.endsWith(value);
            case 6: return compare(text, value) >= 0;
            default: return compare(text, value) <= 0;
        }
    }

    /** Числа сравниваются как числа, остальное - по алфавиту. */
    private static int compare(String a, String b) {
        try {
            return Double.compare(Double.parseDouble(a), Double.parseDouble(b));
        } catch (NumberFormatException e) {
            return a.compareTo(b);
        }
    }

    /** Текст для подписи над списком: «Фильтр: Группа равно 4092». */
    public String describe(String[] columns) {
        return "Фильтр: " + columns[column] + " " + CONDITIONS[condition] + " «" + value + "»";
    }
}
