package ru.novsu.studyavka.ui.recap;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;
import ru.novsu.studyavka.ui.common.BaseActivity;
import ru.novsu.studyavka.ui.common.StoryProgressView;
import ru.novsu.studyavka.util.Dates;

/**
 * Новогодние «Итоги года»: карточки как в историях соцсетей.
 * Карточки листаются сами, нажатие справа - дальше, слева - назад, удержание - пауза.
 * После последней карточки итоги закрываются сами.
 */
public class RecapActivity extends BaseActivity {

    private static final long SLIDE_TIME = 5500;   // сколько показывается одна карточка, мс

    private RecapViewModel viewModel;
    private List<RecapSlide> slides = new ArrayList<>();
    private int index;
    private ValueAnimator timer;
    private final GradientDrawable background = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0, 0});
    private int[] currentColors = {0, 0};

    private View root;
    private View content;
    private StoryProgressView stories;
    private ImageView ivIcon;
    private TextView tvCaption;
    private TextView tvBig;
    private TextView tvText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (noUser()) {
            return;
        }
        setContentView(R.layout.activity_recap);
        new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);

        root = findViewById(R.id.root);
        content = findViewById(R.id.content);
        stories = findViewById(R.id.stories);
        ivIcon = findViewById(R.id.ivIcon);
        tvCaption = findViewById(R.id.tvCaption);
        tvBig = findViewById(R.id.tvBig);
        tvText = findViewById(R.id.tvText);

        int start = ContextCompat.getColor(this, R.color.winter_1);
        int end = ContextCompat.getColor(this, R.color.winter_2);
        currentColors = new int[]{start, end};
        background.setColors(currentColors);
        root.setBackground(background);
        getWindow().setStatusBarColor(start);

        findViewById(R.id.btnClose).setOnClickListener(v -> finish());
        setupTouches();

        tvCaption.setText("Загружаем итоги " + Dates.recapYear() + " года...");
        viewModel = new ViewModelProvider(this).get(RecapViewModel.class);
        viewModel.slides.observe(this, result -> {
            if (!result.isOk()) {
                tvCaption.setText(result.error);
                return;
            }
            slides = result.data;
            stories.setCount(slides.size());
            show(0);
        });
        viewModel.load(user);
    }

    /** Нажатия: справа - вперёд, слева - назад, удержание - пауза. */
    @SuppressLint("ClickableViewAccessibility")
    private void setupTouches() {
        root.setOnTouchListener((v, event) -> {
            if (slides.isEmpty()) {
                return false;
            }
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (timer != null) {
                        timer.pause();
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    long held = event.getEventTime() - event.getDownTime();
                    if (held > 350) {
                        // было долгое нажатие - просто продолжаем
                        if (timer != null) {
                            timer.resume();
                        }
                    } else if (event.getX() < v.getWidth() / 3f) {
                        show(index - 1);
                    } else {
                        show(index + 1);
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    if (timer != null) {
                        timer.resume();
                    }
                    return true;
                default:
                    return true;
            }
        });
    }

    /** Показывает карточку с номером i. */
    private void show(int i) {
        if (i < 0) {
            i = 0;
        }
        if (i >= slides.size()) {
            finish();   // нажали «дальше» на последней карточке
            return;
        }
        index = i;
        RecapSlide s = slides.get(i);

        ivIcon.setImageResource(s.icon);
        tvCaption.setText(s.caption);
        tvText.setText(s.text);
        if (s.number >= 0) {
            countUp(s.number, s.suffix);
        } else {
            tvBig.setText(s.big);
        }
        changeColors(ContextCompat.getColor(this, s.colorStart), ContextCompat.getColor(this, s.colorEnd));

        // текст плавно появляется снизу
        content.setAlpha(0f);
        content.setTranslationY(40f);
        content.animate().alpha(1f).translationY(0f).setDuration(450)
                .setInterpolator(new DecelerateInterpolator()).start();
        ivIcon.setScaleX(0.6f);
        ivIcon.setScaleY(0.6f);
        ivIcon.animate().scaleX(1f).scaleY(1f).setDuration(500)
                .setInterpolator(new android.view.animation.OvershootInterpolator(3f)).start();

        startTimer();
    }

    /** Полоска сверху заполняется, потом открывается следующая карточка. */
    private void startTimer() {
        if (timer != null) {
            timer.removeAllListeners();
            timer.removeAllUpdateListeners();
            timer.cancel();
        }
        final int current = index;
        timer = ValueAnimator.ofFloat(0f, 1f);
        timer.setDuration(SLIDE_TIME);
        timer.setInterpolator(new LinearInterpolator());
        timer.addUpdateListener(a -> {
            float part = (float) a.getAnimatedValue();
            stories.setProgress(current, part);
            if (part >= 1f && current == index) {
                if (current < slides.size() - 1) {
                    show(current + 1);
                } else {
                    finish();   // последняя карточка показана - итоги закрываются сами
                }
            }
        });
        timer.start();
    }

    /** Число «набегает» от нуля до нужного значения. */
    private void countUp(int target, String suffix) {
        ValueAnimator counter = ValueAnimator.ofInt(0, target);
        counter.setDuration(Math.min(1200, 300 + target * 15L));
        counter.setInterpolator(new DecelerateInterpolator());
        counter.addUpdateListener(a -> tvBig.setText(a.getAnimatedValue() + suffix));
        counter.start();
    }

    /** Плавная смена цветов фона. */
    private void changeColors(int toStart, int toEnd) {
        int fromStart = currentColors[0];
        int fromEnd = currentColors[1];
        ArgbEvaluator evaluator = new ArgbEvaluator();
        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(500);
        anim.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            int s = (int) evaluator.evaluate(f, fromStart, toStart);
            int e = (int) evaluator.evaluate(f, fromEnd, toEnd);
            currentColors = new int[]{s, e};
            background.setColors(currentColors);
            getWindow().setStatusBarColor(s);
        });
        anim.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (timer != null) {
            timer.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (timer != null && timer.isPaused()) {
            timer.resume();
        }
    }

    @Override
    protected void onDestroy() {
        if (timer != null) {
            timer.removeAllUpdateListeners();
            timer.cancel();
        }
        super.onDestroy();
    }
}
