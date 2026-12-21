package com.example.calculator;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class WaveView extends View {

    private final Paint paint1 = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paint2 = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paint3 = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path path1 = new Path();
    private final Path path2 = new Path();
    private final Path path3 = new Path();

    private float phase = 0f;
    private float amplitude = 10f; // Shant (idle) astana khup smooth & soft wave
    private ValueAnimator waveAnimator;

    public WaveView(Context context, AttributeSet attrs) {
        super(context, attrs);
        applyThemeColors(false);
    }

    public void applyThemeColors(boolean dark) {
        if (dark) {
            paint1.setColor(Color.parseColor("#445D478B"));
            paint2.setColor(Color.parseColor("#774C3A75"));
            paint3.setColor(Color.parseColor("#FF2E2346"));
        } else {
            paint1.setColor(Color.parseColor("#44C4B5FD"));
            paint2.setColor(Color.parseColor("#88A78BFA"));
            paint3.setColor(Color.parseColor("#FF7C5CBF"));
        }
        invalidate();
    }

    // Fkt "=" dabla ki slow-mo panyachi lat ekdach chalel ani shant hoil
    public void playResultWave() {
        if (waveAnimator != null && waveAnimator.isRunning()) {
            waveAnimator.cancel();
        }
        waveAnimator = ValueAnimator.ofFloat(0f, 1f);
        waveAnimator.setDuration(1800); // Ekdam slow-motion (1.8 seconds)
        waveAnimator.setInterpolator(new DecelerateInterpolator(1.6f));
        waveAnimator.addUpdateListener(animation -> {
            float progress = (float) animation.getAnimatedValue();
            // Smooth forward wave shift
            phase = progress * (float) (2 * Math.PI);
            // Smoothly rise and settle back to calm
            amplitude = 10f + (float) Math.sin(progress * Math.PI) * 26f;
            invalidate();
        });
        waveAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                amplitude = 10f;
                phase = 0f;
                invalidate();
            }
        });
        waveAnimator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width == 0 || height == 0) return;

        float baseHeight = 52f;
        drawWave(canvas, path1, paint1, width, height, baseHeight - 14f, amplitude + 6f, phase + 1.6f, 1.1f);
        drawWave(canvas, path2, paint2, width, height, baseHeight - 4f, amplitude + 2f, phase + 0.8f, 1.0f);
        drawWave(canvas, path3, paint3, width, height, baseHeight + 8f, amplitude, phase, 0.9f);
    }

    private void drawWave(Canvas canvas, Path path, Paint paint, int w, int h,
                          float yOffset, float amp, float shift, float freq) {
        path.reset();
        path.moveTo(0, h);
        for (int x = 0; x <= w; x += 10) {
            float y = yOffset + (float) Math.sin((x / (float) w) * freq * 2 * Math.PI + shift) * amp;
            path.lineTo(x, y);
        }
        path.lineTo(w, h);
        path.close();
        canvas.drawPath(path, paint);
    }
}
