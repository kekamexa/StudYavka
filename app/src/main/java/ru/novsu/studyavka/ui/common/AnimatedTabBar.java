package ru.novsu.studyavka.ui.common;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;

/**
 * Нижнее меню - «плавающая» панель со скруглёнными углами.
 *
 * 1. «Матовое стекло» как в Telegram: содержимое экрана прокручивается под меню
 *    и просвечивает сквозь него размытым.
 * 2. Выбранная вкладка - в песочном кружке, который выступает над панелью вместе с плавным «холмиком».
 *    При переключении кружок опускается в панель, холмик переезжает к новой вкладке,
 *    и кружок поднимается уже с новой иконкой.
 */
public class AnimatedTabBar extends View {

    public interface Listener {
        void onTabSelected(int index);
    }

    /** «Пружинка» для подъёма кружка (создаётся один раз, а не при каждой отрисовке). */
    private static final OvershootInterpolator SPRING = new OvershootInterpolator(2.5f);

    private final List<Drawable> icons = new ArrayList<>();
    private final List<String> titles = new ArrayList<>();

    private final Paint glassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint circleShadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path barPath = new Path();
    private final Path humpPath = new Path();
    private final Path limitPath = new Path();
    private final RectF barRect = new RectF();
    private final Matrix shaderMatrix = new Matrix();

    private final int colorIcon;
    private final int colorIconSelected;
    private final int colorLabel;
    private final int colorLabelSelected;
    private final float side;          // отступ панели от краёв экрана
    private final float bottom;        // отступ панели снизу
    private final float barHeight;
    private final float corner;
    private final float circleRadius;
    private final float humpHeight;    // высота «холмика» над панелью
    private final float iconSize;

    private Listener listener;
    private int selected = -1;
    private int previous = -1;
    private float centerX;             // где сейчас кружок и холмик (по горизонтали)
    private float progress = 1f;       // ход анимации переключения: 0..1
    private ValueAnimator animator;

    private final GlassEffect glass = new GlassEffect(this);   // «матовое стекло»

    public AnimatedTabBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        side = dp(14);
        bottom = dp(12);
        barHeight = dp(66);
        corner = dp(26);
        circleRadius = dp(26);
        humpHeight = dp(14);
        iconSize = dp(22);

        glassPaint.setColor(ContextCompat.getColor(context, R.color.glass));
        shadowPaint.setColor(ContextCompat.getColor(context, R.color.bg));
        shadowPaint.setShadowLayer(dp(14), 0, dp(4), 0x40A44812);   // тёплая тень

        circlePaint.setShader(new LinearGradient(-circleRadius, -circleRadius, circleRadius, circleRadius,
                ContextCompat.getColor(context, R.color.accent),
                ContextCompat.getColor(context, R.color.accent_dark), Shader.TileMode.CLAMP));
        circleShadow.setColor(ContextCompat.getColor(context, R.color.accent_dark));
        circleShadow.setShadowLayer(dp(10), 0, dp(4), 0x55C55F25);
        setLayerType(LAYER_TYPE_SOFTWARE, null); // нужно для мягких теней

        Typeface font = ResourcesCompat.getFont(context, R.font.inter);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(dp(10.5f));
        labelPaint.setTypeface(Typeface.create(font, Typeface.BOLD));

        colorIcon = ContextCompat.getColor(context, R.color.muted);
        colorLabel = ContextCompat.getColor(context, R.color.muted);
        colorLabelSelected = ContextCompat.getColor(context, R.color.accent);
        colorIconSelected = ContextCompat.getColor(context, R.color.on_accent);
    }

    public void setListener(Listener l) {
        listener = l;
    }

    /** Указывает, что находится под меню: его размытая копия будет видна сквозь меню. */
    public void setBlurTarget(View target) {
        glass.setTarget(target);
    }

    /** Просит заново сделать размытую копию (после прокрутки или смены раздела). */
    public void refreshBlur() {
        glass.refresh();
    }

    public void addTab(int icon, String title) {
        Drawable d = ContextCompat.getDrawable(getContext(), icon).mutate();
        icons.add(d);
        titles.add(title);
        invalidate();
    }

    public int getSelected() {
        return selected;
    }

    /** Выбор вкладки (с анимацией, если меню уже показано). */
    public void select(int index) {
        if (index == selected) {
            return;
        }
        previous = selected;
        selected = index;
        setContentDescription("Открыт раздел " + titles.get(index));

        if (previous == -1 || getWidth() == 0) {
            progress = 1f;
            centerX = centerOf(index);
            invalidate();
        } else {
            startAnimation(centerOf(previous), centerOf(index));
        }
        if (listener != null) {
            listener.onTabSelected(index);
        }
    }

    private void startAnimation(float fromX, float toX) {
        if (animator != null) {
            animator.cancel();
        }
        OvershootInterpolator overshoot = new OvershootInterpolator(1.4f);
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(520);
        animator.addUpdateListener(a -> {
            progress = (float) a.getAnimatedValue();
            centerX = fromX + (toX - fromX) * overshoot.getInterpolation(progress);
            invalidate();
        });
        animator.start();
    }

    /** Центр вкладки с номером index (вкладки делят панель поровну). */
    private float centerOf(int index) {
        float slot = (getWidth() - side * 2) / Math.max(1, icons.size());
        return side + slot * index + slot / 2f;
    }

    private float barTop() {
        return getHeight() - bottom - barHeight;
    }

    // ---------- размытие ----------

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        glass.attach();
    }

    @Override
    protected void onDetachedFromWindow() {
        glass.detach();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (selected != -1) {
            centerX = centerOf(selected);
        }
        refreshBlur();
    }

    // ---------- рисование ----------

    /**
     * Насколько кружок поднят: в первой половине анимации он опускается в панель,
     * во второй - поднимается обратно с пружинкой.
     */
    private float lift() {
        if (progress < 0.5f) {
            return 1f - progress * 2f;
        }
        return SPRING.getInterpolation((progress - 0.5f) * 2f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (icons.isEmpty() || selected == -1 || glass.isCapturing()) {
            return;
        }
        float w = getWidth();
        float top = barTop();
        float lift = lift();
        float liftClamped = Math.max(0f, Math.min(1f, lift));

        // 1. Форма: скруглённая панель + плавный холмик под кружком
        barRect.set(side, top, w - side, top + barHeight);
        barPath.reset();
        barPath.addRoundRect(barRect, corner, corner, Path.Direction.CW);
        float hump = humpHeight * liftClamped;
        float r = circleRadius * 1.9f;
        humpPath.reset();
        humpPath.moveTo(centerX - r, top + 1);
        humpPath.cubicTo(centerX - r * 0.55f, top + 1, centerX - r * 0.55f, top - hump, centerX, top - hump);
        humpPath.cubicTo(centerX + r * 0.55f, top - hump, centerX + r * 0.55f, top + 1, centerX + r, top + 1);
        humpPath.close();
        // холмик не должен вылезать за края панели
        limitPath.reset();
        limitPath.addRect(side + corner / 2, 0, w - side - corner / 2, top + barHeight, Path.Direction.CW);
        humpPath.op(limitPath, Path.Op.INTERSECT);
        barPath.op(humpPath, Path.Op.UNION);

        // 2. Тень только снаружи панели (внутри панель полупрозрачная)
        canvas.save();
        canvas.clipOutPath(barPath);
        canvas.drawPath(barPath, shadowPaint);
        canvas.restore();

        // 3. «Матовое стекло»: размытый фон + полупрозрачная заливка
        canvas.save();
        canvas.clipPath(barPath);
        glass.draw(canvas);
        canvas.drawPath(barPath, glassPaint);
        canvas.restore();

        // 4. Иконки и подписи невыбранных вкладок
        float iconY = top + dp(24);
        float labelY = top + dp(52);
        int shownIcon = progress < 0.5f && previous != -1 ? previous : selected;
        labelPaint.setColor(colorLabel);
        for (int i = 0; i < icons.size(); i++) {
            if (i == shownIcon) {
                continue;
            }
            drawIcon(canvas, icons.get(i), centerOf(i), iconY, colorIcon, 255);
            labelPaint.setAlpha(255);
            canvas.drawText(titles.get(i), centerOf(i), labelY, labelPaint);
        }

        // 5. Кружок с выбранной иконкой: выступает над панелью, при переключении «ныряет»
        float upY = top + dp(1);
        float downY = iconY;
        float cy = downY + (upY - downY) * lift;
        int alpha = (int) (255 * Math.max(0f, Math.min(1f, lift * 1.5f)));
        circleShadow.setAlpha(alpha);
        canvas.drawCircle(centerX, cy, circleRadius, circleShadow);
        shaderMatrix.setTranslate(centerX, cy);
        circlePaint.getShader().setLocalMatrix(shaderMatrix);
        circlePaint.setAlpha(alpha);
        canvas.drawCircle(centerX, cy, circleRadius, circlePaint);
        drawIcon(canvas, icons.get(shownIcon), centerX, cy, colorIconSelected, alpha);

        // 6. Подпись выбранной вкладки
        labelPaint.setColor(colorLabelSelected);
        labelPaint.setAlpha(progress < 0.5f ? 0 : (int) (255 * Math.min(1f, (progress - 0.5f) * 2f)));
        canvas.drawText(titles.get(selected), centerX, labelY, labelPaint);
    }

    private void drawIcon(Canvas canvas, Drawable icon, float cx, float cy, int color, int alpha) {
        int half = (int) (iconSize / 2);
        icon.setBounds((int) cx - half, (int) cy - half, (int) cx + half, (int) cy + half);
        icon.setTint(color);
        icon.setAlpha(alpha);
        icon.draw(canvas);
    }

    // ---------- нажатия ----------

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float top = barTop();
        // нажатия выше панели и в отступе под ней пропускаем к содержимому экрана
        boolean onBar = event.getY() >= top - humpHeight - circleRadius / 2
                && event.getY() <= top + barHeight;
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            return onBar;
        }
        if (event.getAction() == MotionEvent.ACTION_UP && onBar) {
            float slot = (getWidth() - side * 2) / icons.size();
            int index = (int) ((event.getX() - side) / slot);
            index = Math.max(0, Math.min(icons.size() - 1, index));
            performClick();
            select(index);
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
