package ru.novsu.studyavka.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Выполняет задачи в фоновом потоке.
 * Запросы к базе данных нельзя выполнять в главном потоке, иначе экран "зависнет".
 */
public final class Background {

    private static final ExecutorService POOL = Executors.newFixedThreadPool(3);

    private Background() {
    }

    public static void run(Runnable task) {
        POOL.execute(task);
    }
}
