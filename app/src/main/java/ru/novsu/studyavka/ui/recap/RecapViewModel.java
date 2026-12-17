package ru.novsu.studyavka.ui.recap;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.data.Result;
import ru.novsu.studyavka.data.repository.RecapRepository;
import ru.novsu.studyavka.model.User;
import ru.novsu.studyavka.model.YearStats;
import ru.novsu.studyavka.util.Background;
import ru.novsu.studyavka.util.Dates;

/** Логика «Итогов года»: получает статистику за год и составляет из неё карточки. */
public class RecapViewModel extends ViewModel {

    private final RecapRepository repository = new RecapRepository();

    public final MutableLiveData<Result<List<RecapSlide>>> slides = new MutableLiveData<>();

    public void load(User user) {
        int year = Dates.recapYear();
        Background.run(() -> slides.postValue(Result.of(() -> {
            YearStats y = repository.load(user, year);
            return user.isStudent() ? forStudent(y) : forStaff(user, y);
        })));
    }

    private List<RecapSlide> forStudent(YearStats y) {
        List<RecapSlide> list = new ArrayList<>();
        list.add(new RecapSlide("СтудЯвка · итоги года", "Твой " + y.year,
                "Давай вспомним, каким был твой учебный год", R.drawable.ic_snowflake,
                R.color.winter_1, R.color.winter_2));
        if (y.total == 0) {
            list.add(finalSlide(y.year, "В этом году отметок пока нет - всё впереди!"));
            return list;
        }
        list.add(new RecapSlide("Посещено занятий", null,
                "из " + y.total + ". Это " + y.percent() + "% посещаемости",
                R.drawable.ic_school, R.color.winter_3, R.color.winter_5).number(y.present, ""));
        if (y.bestMonth != null) {
            list.add(new RecapSlide("Самый собранный месяц", Dates.monthName(y.bestMonth),
                    "посещаемость " + y.bestMonthPercent + "%. Так держать!",
                    R.drawable.ic_star, R.color.winter_1, R.color.winter_3));
        }
        if (y.subject != null) {
            list.add(new RecapSlide("Любимый предмет", y.subject,
                    "ты был(а) на " + Dates.plural(y.subjectCount, "занятии", "занятиях", "занятиях"),
                    R.drawable.ic_book, R.color.winter_4, R.color.winter_5));
        }
        if (y.groupSize > 0 && y.place > 0) {
            String phrase;
            if (y.place <= 3) {
                phrase = "Ты в тройке самых посещающих. Легенда!";
            } else if (y.place <= (y.groupSize + 1) / 2) {
                phrase = "Выше середины группы - отличный результат";
            } else {
                phrase = "Новый год - новый шанс подняться выше";
            }
            list.add(new RecapSlide("Место в группе " + y.groupName, null, phrase,
                    R.drawable.ic_trending, R.color.winter_2, R.color.winter_3)
                    .number(y.place, " из " + y.groupSize));
        }
        list.add(new RecapSlide("Здоровье",
                y.illness == 0 ? "Ни одного больничного" : Dates.plural(y.illness, "больничный", "больничных", "больничных"),
                y.illness == 0 ? "Иммунитет на 100%. Береги себя и зимой!" : "Тёплый шарф - лучший друг студента зимой",
                R.drawable.ic_shield, R.color.winter_4, R.color.winter_5));
        list.add(finalSlide(y.year, "Пусть в новом семестре будет 100% посещаемости и все зачёты автоматом"));
        return list;
    }

    private List<RecapSlide> forStaff(User user, YearStats y) {
        List<RecapSlide> list = new ArrayList<>();
        list.add(new RecapSlide("СтудЯвка · итоги года", "Итоги " + y.year,
                user.isTeacher() ? "Как прошёл год у ваших групп" : "Как прошёл год у всего отделения",
                R.drawable.ic_snowflake, R.color.winter_1, R.color.winter_2));
        if (y.total == 0) {
            list.add(finalSlide(y.year, "В этом году отметок пока нет - всё впереди!"));
            return list;
        }
        list.add(new RecapSlide("Проведено занятий", null,
                "отмечено " + y.total + " посещений, студенты были на месте в " + y.percent() + "% случаев",
                R.drawable.ic_calendar, R.color.winter_3, R.color.winter_5).number(y.lessons, ""));
        if (y.bestGroup != null) {
            list.add(new RecapSlide("Самая пунктуальная группа", "Группа " + y.bestGroup,
                    "посещаемость " + y.bestGroupPercent + "% за год",
                    R.drawable.ic_group, R.color.winter_1, R.color.winter_3));
        }
        if (y.starName != null) {
            list.add(new RecapSlide("Звезда посещаемости", y.starName,
                    "группа " + y.starGroup + " · был(а) на " + y.starPercent + "% занятий",
                    R.drawable.ic_star, R.color.winter_4, R.color.winter_5));
        }
        if (y.bestMonth != null) {
            list.add(new RecapSlide("Самый собранный месяц", Dates.monthName(y.bestMonth),
                    "посещаемость " + y.bestMonthPercent + "%",
                    R.drawable.ic_trending, R.color.winter_2, R.color.winter_3));
        }
        if (y.coldMonth != null) {
            list.add(new RecapSlide("Сезон простуд", Dates.monthName(y.coldMonth),
                    Dates.plural(y.coldCount, "пропуск", "пропуска", "пропусков") + " по болезни. Тёплых шарфов всем!",
                    R.drawable.ic_shield, R.color.winter_4, R.color.winter_5));
        }
        list.add(finalSlide(y.year, "Спасибо за работу! Пусть в новом году студенты не пропускают ни одной пары"));
        return list;
    }

    private RecapSlide finalSlide(int year, String wish) {
        return new RecapSlide("СтудЯвка поздравляет", "С Новым " + (year + 1) + " годом!",
                wish, R.drawable.ic_gift, R.color.festive_red, R.color.festive_dark);
    }
}
