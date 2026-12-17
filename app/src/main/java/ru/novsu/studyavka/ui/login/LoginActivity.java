package ru.novsu.studyavka.ui.login;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.ui.common.SnowView;
import ru.novsu.studyavka.ui.common.TicketDrawable;
import ru.novsu.studyavka.ui.main.MainActivity;
import ru.novsu.studyavka.util.Dates;
import ru.novsu.studyavka.util.Session;

/**
 * Экран входа: большие часы на фоне падающих кружков и «студенческий пропуск» с полями.
 * После успешного входа пропуск «улетает» вверх и открывается главное окно.
 */
public class LoginActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private LoginViewModel viewModel;
    private EditText etLogin;
    private EditText etPassword;
    private TextView tvError;
    private TextView tvClock;
    private Button btnLogin;
    private View ticketBox;   // блок входа
    private ObjectAnimator shaking;

    /** Часы обновляются раз в несколько секунд. */
    private final Runnable clock = new Runnable() {
        @Override
        public void run() {
            updateClock();
            handler.postDelayed(this, 5000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etLogin = findViewById(R.id.etLogin);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        tvClock = findViewById(R.id.tvClock);
        btnLogin = findViewById(R.id.btnLogin);
        ticketBox = findViewById(R.id.ticketBox);
        View progress = findViewById(R.id.progress);

        SnowView stars = findViewById(R.id.stars);
        // падающие кружки, как в «Итогах года», - в тёплых оттенках
        stars.setFlakeColors(ContextCompat.getColor(this, R.color.accent),
                ContextCompat.getColor(this, R.color.accent_light),
                ContextCompat.getColor(this, R.color.slate));
        stars.setCount(25);

        updateClock();
        setupTicket();
        playIntro();

        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        btnLogin.setOnClickListener(v -> login());
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                login();
                return true;
            }
            return false;
        });

        viewModel.loading.observe(this, loading -> {
            progress.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
            btnLogin.setEnabled(!loading);
        });

        viewModel.result.observe(this, result -> {
            if (result.isOk()) {
                Session.start(result.data);
                playSuccess();
            } else {
                tvError.setText(result.error);
                tvError.setVisibility(View.VISIBLE);
                shake();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(clock);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(clock);
    }

    private void login() {
        tvError.setVisibility(View.GONE);
        viewModel.login(etLogin.getText().toString().trim(), etPassword.getText().toString());
    }

    private void updateClock() {
        LocalTime now = LocalTime.now();
        tvClock.setText(now.format(DateTimeFormatter.ofPattern("HH:mm")));
        ((TextView) findViewById(R.id.tvDate)).setText(Dates.dayTitle(LocalDate.now()));
        ((TextView) findViewById(R.id.tvPhrase)).setText(phrase(now.getHour()));
    }

    /** Подпись под часами зависит от времени суток. */
    private String phrase(int hour) {
        if (hour >= 5 && hour < 9) {
            return "Доброе утро! Первая пара не ждёт";
        }
        if (hour >= 9 && hour < 18) {
            return "Пары идут - не забудь отметиться";
        }
        if (hour >= 18 && hour < 23) {
            return "Добрый вечер. Загляни в расписание на завтра";
        }
        return "Ночь. Даже староста спит";
    }

    /** Появление: часы проявляются, пропуск плавно выезжает снизу. */
    private void playIntro() {
        tvClock.setAlpha(0f);
        tvClock.setTranslationY(-30f);
        tvClock.animate().alpha(1f).translationY(0f).setDuration(600)
                .setInterpolator(new DecelerateInterpolator()).start();

        ticketBox.setAlpha(0f);
        ticketBox.setTranslationY(140f);
        ticketBox.animate().alpha(1f).translationY(0f)
                .setStartDelay(200).setDuration(800)
                .setInterpolator(new DecelerateInterpolator(2f)).start();
    }

    /**
     * Ошибка входа: пропуск плавно «качает головой» влево-вправо с затуханием.
     */
    private void shake() {
        if (shaking != null) {
            shaking.cancel();
        }
        float d = getResources().getDisplayMetrics().density * 12;
        shaking = ObjectAnimator.ofFloat(ticketBox, View.TRANSLATION_X,
                0f, d, -d, d * 0.6f, -d * 0.6f, d * 0.25f, -d * 0.25f, 0f);
        shaking.setDuration(560);
        shaking.setInterpolator(new DecelerateInterpolator(1.2f));
        shaking.start();
    }

    /**
     * Успешный вход: пропуск плавно уходит вверх и растворяется (без увеличения),
     * часы и подписи в это время гаснут, затем мягко открывается главное окно.
     */
    private void playSuccess() {
        btnLogin.setEnabled(false);
        float lift = ticketBox.getBottom() + ticketBox.getHeight() * 0.3f;

        ObjectAnimator fly = ObjectAnimator.ofPropertyValuesHolder(ticketBox,
                PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, 0f, -lift),
                PropertyValuesHolder.ofFloat(View.ALPHA, 1f, 0f));
        fly.setDuration(600);
        fly.setInterpolator(new AccelerateDecelerateInterpolator());

        // часы, дата и фраза гаснут, пока пропуск поднимается
        AnimatorSet all = new AnimatorSet();
        all.playTogether(fly,
                ObjectAnimator.ofFloat(tvClock, View.ALPHA, 1f, 0f),
                ObjectAnimator.ofFloat(findViewById(R.id.tvDate), View.ALPHA, 1f, 0f),
                ObjectAnimator.ofFloat(findViewById(R.id.tvPhrase), View.ALPHA, 1f, 0f));
        all.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                openMain();
            }
        });
        all.start();
    }

    /**
     * Фон пропуска с полукруглыми вырезами по бокам на уровне пунктирной линии.
     * Положение линии известно только после разметки экрана, поэтому - через post().
     */
    private void setupTicket() {
        View ticket = findViewById(R.id.ticket);
        View dash = findViewById(R.id.dashLine);
        float density = getResources().getDisplayMetrics().density;
        TicketDrawable background = new TicketDrawable(
                ContextCompat.getColor(this, R.color.accent), 20 * density, 12 * density);
        ticket.setBackground(background);
        ticket.post(() -> {
            // центр линии относительно верха пропуска
            int[] t = new int[2];
            int[] d = new int[2];
            ticket.getLocationInWindow(t);
            dash.getLocationInWindow(d);
            background.setNotchY(d[1] - t[1] + dash.getHeight() / 2f);
        });
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
