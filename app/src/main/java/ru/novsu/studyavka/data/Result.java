package ru.novsu.studyavka.data;

import java.util.concurrent.Callable;

import ru.novsu.studyavka.util.Errors;

/**
 * Результат обращения к базе данных: либо данные, либо понятный текст ошибки.
 * ViewModel передаёт его на экран через LiveData.
 */
public class Result<T> {

    public final T data;
    public final String error;

    private Result(T data, String error) {
        this.data = data;
        this.error = error;
    }

    public boolean isOk() {
        return error == null;
    }

    /** Выполняет действие и ловит ошибку, если она возникла. */
    public static <T> Result<T> of(Callable<T> action) {
        try {
            return new Result<>(action.call(), null);
        } catch (Exception e) {
            return new Result<>(null, Errors.toText(e));
        }
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(null, message);
    }
}
