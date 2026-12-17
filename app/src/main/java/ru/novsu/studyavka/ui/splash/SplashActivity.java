package ru.novsu.studyavka.ui.splash;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import java.util.concurrent.atomic.AtomicBoolean;

import ru.novsu.studyavka.data.db.Database;
import ru.novsu.studyavka.ui.login.LoginActivity;
import ru.novsu.studyavka.util.Background;
import ru.novsu.studyavka.util.Session;

/**
 * Заставка при запуске. Появляется сразу (без белого экрана): значок приложения,
 * вокруг которого крутится кольцо. Пока заставка на экране, приложение заранее
 * подключается к базе данных - поэтому потом вход проходит быстрее.
 */
@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private static final long MIN_TIME = 1300;   // заставка видна хотя бы столько, мс (вместе с исчезновением - около 1,5 с)
    private static final long MAX_TIME = 5000;   // и не дольше этого, даже если сервер не отвечает

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final AtomicBoolean opened = new AtomicBoolean(false);
    private volatile boolean ready;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // заставку нужно включить до super.onCreate
        SplashScreen splash = SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        // заставка появляется только при новом запуске - значит, приложение до этого закрыли: выходим
        Session.finish();

        // заставка держится на экране, пока ready = false
        splash.setKeepOnScreenCondition(() -> !ready);

        // когда всё готово: заставка плавно тает (значок слегка увеличивается), потом открывается вход
        splash.setOnExitAnimationListener(provider -> {
            View view = provider.getView();
            view.animate().alpha(0f).scaleX(1.12f).scaleY(1.12f).setDuration(400)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator())
                    .withEndAction(() -> {
                        provider.remove();
                        openLogin();
                    }).start();
        });

        long start = SystemClock.uptimeMillis();
        Background.run(() -> {
            try {
                Database.get();   // подключение к серверу базы данных
            } catch (Exception ignored) {
                // если сервер недоступен - сообщение об ошибке покажет экран входа
            }
            long left = MIN_TIME - (SystemClock.uptimeMillis() - start);
            if (left > 0) {
                SystemClock.sleep(left);
            }
            finishSplash();
        });
        // если сервер долго не отвечает - не держим заставку дольше MAX_TIME
        handler.postDelayed(this::finishSplash, MAX_TIME);
    }

    /** Разрешает заставке исчезнуть. Если система не покажет анимацию исчезновения - вход откроется сам. */
    private void finishSplash() {
        ready = true;
        handler.postDelayed(this::openLogin, 1000);
    }

    private void openLogin() {
        if (!opened.compareAndSet(false, true)) {
            return;   // уже открыли
        }
        startActivity(new Intent(this, LoginActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
