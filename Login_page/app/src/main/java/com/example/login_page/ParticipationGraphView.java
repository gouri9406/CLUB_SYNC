package com.example.login_page;


import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import java.util.ArrayList;
import java.util.List;

public class ParticipationGraphView extends View {

    private List<Float> data = new ArrayList<>();
    private String[] labels = new String[]{};

    private Paint linePaint, pointPaint, fillPaint, gridPaint, textPaint, borderPaint;

    private float progress = 1f; // for animation

    public ParticipationGraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {

        // 🔥 Line Paint
        linePaint = new Paint();
        linePaint.setColor(Color.BLACK);
        linePaint.setStrokeWidth(6f);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setAntiAlias(true);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        // 🔥 Point Fill
        pointPaint = new Paint();
        pointPaint.setColor(Color.parseColor("#C8FA4D"));
        pointPaint.setStyle(Paint.Style.FILL);
        pointPaint.setAntiAlias(true);

        // 🔥 Point Border
        borderPaint = new Paint();
        borderPaint.setColor(Color.BLACK);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(4f);
        borderPaint.setAntiAlias(true);

        // 🔥 Fill Paint (gradient later)
        fillPaint = new Paint();
        fillPaint.setStyle(Paint.Style.FILL);

        // 🔥 Grid Lines
        gridPaint = new Paint();
        gridPaint.setColor(Color.GRAY);
        gridPaint.setStrokeWidth(2f);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setPathEffect(new DashPathEffect(new float[]{10, 10}, 0));

        // 🔥 Labels
        textPaint = new Paint();
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(28f);
        textPaint.setTextAlign(Paint.Align.CENTER);

        // Default dummy data
        data.add(4f);
        data.add(6f);
        data.add(3f);
        data.add(5f);
        data.add(7f);
        data.add(9f);

        labels = new String[]{"Oct", "Nov", "Dec", "Jan", "Feb", "Mar"};
    }

    // 🔥 SET DATA (with animation)
    public void setData(List<Float> newData, String[] newLabels) {
        if (newData == null || newData.size() < 2) return;
        if (newLabels == null || newLabels.length != newData.size()) return;

        this.data = newData;
        this.labels = newLabels;

        // Start animation
        progress = 0f;
        startAnimation();
        invalidate();
    }

    // 🔥 ANIMATION
    private void startAnimation() {
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(800);
        animator.setInterpolator(new DecelerateInterpolator());

        animator.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
            invalidate();
        });

        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (data.size() == 1) {
            float x = getWidth() / 2f;
            float y = getHeight() / 2f;

            canvas.drawCircle(x, y, 14f, pointPaint);
            canvas.drawCircle(x, y, 14f, borderPaint);
            return;
        }

        if (data.size() < 2) return;

        float width = getWidth();
        float height = getHeight();

        float padding = getWidth() * 0.1f;
        float usableWidth = width - 2 * padding;
        float usableHeight = height - 2 * padding;

        // 🔥 Dynamic max value
        float max = 0f;
        for (float val : data) {
            if (val > max) max = val;
        }
        if (max == 0f) max = 1f;

        float stepX = usableWidth / (data.size() - 1);

        Path linePath = new Path();
        Path fillPath = new Path();

        // 🔥 Grid Lines
        int gridLines = 4;
        for (int i = 1; i <= gridLines; i++) {
            float y = padding + (usableHeight / (gridLines + 1)) * i;
            canvas.drawLine(padding, y, width - padding, y, gridPaint);
        }

        int visiblePoints = (int) (data.size() * progress);
        if (visiblePoints < 2) return;

        for (int i = 0; i < visiblePoints; i++) {

            float x = padding + i * stepX;
            float y = padding + usableHeight - (data.get(i) / max) * usableHeight;

            if (i == 0) {
                linePath.moveTo(x, y);
                fillPath.moveTo(x, y);
            } else {
                linePath.lineTo(x, y);
                fillPath.lineTo(x, y);
            }

            // 🔥 Points
            canvas.drawCircle(x, y, 14f, borderPaint);
            canvas.drawCircle(x, y, 14f, pointPaint);

            // 🔥 Labels
            if (i < labels.length) {
                canvas.drawText(labels[i], x, height - 20, textPaint);
            }
        }

        // 🔥 Close fill shape
        float lastX = padding + (visiblePoints - 1) * stepX;

        fillPath.lineTo(lastX, height - padding);
        fillPath.lineTo(padding, height - padding);
        fillPath.close();

        // 🔥 Gradient Fill
        LinearGradient gradient = new LinearGradient(
                0, 0,
                0, height,
                Color.parseColor("#D9F99D"),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
        );

        fillPaint.setShader(gradient);

        canvas.drawPath(fillPath, fillPaint);

        // 🔥 Draw Line
        canvas.drawPath(linePath, linePaint);
    }
}