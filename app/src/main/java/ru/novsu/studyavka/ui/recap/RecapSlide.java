package ru.novsu.studyavka.ui.recap;

/** Одна карточка «Итогов года». */
public class RecapSlide {
    public String caption;      // подпись сверху
    public String big;          // крупный текст (если number < 0)
    public int number = -1;     // крупное число, которое «набегает» от нуля
    public String suffix = "";  // текст после числа, например "%"
    public String text;         // пояснение снизу
    public int icon;            // иконка в кружке
    public int colorStart;      // цвета градиента фона (ресурсы R.color...)
    public int colorEnd;

    RecapSlide(String caption, String big, String text, int icon, int colorStart, int colorEnd) {
        this.caption = caption;
        this.big = big;
        this.text = text;
        this.icon = icon;
        this.colorStart = colorStart;
        this.colorEnd = colorEnd;
    }

    RecapSlide number(int value, String after) {
        number = value;
        suffix = after;
        return this;
    }
}
