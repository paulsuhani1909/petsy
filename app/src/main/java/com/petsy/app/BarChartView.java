package com.petsy.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

/** Simple vertical bar chart. The tallest bar is drawn in the accent colour. */
public class BarChartView extends View {

    private final List<String> labels = new ArrayList<>();
    private final List<Double> values = new ArrayList<>();
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final int teal;
    private final int accent;

    public BarChartView(Context context) {
        this(context, null);
    }

    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        teal = ContextCompat.getColor(context, R.color.teal);
        accent = ContextCompat.getColor(context, R.color.accent);
        textPaint.setColor(ContextCompat.getColor(context, R.color.muted));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(sp(11));
        axisPaint.setColor(0xFFC7DCE3);
        axisPaint.setStrokeWidth(dp(1));
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }

    public void setData(List<String> newLabels, List<Double> newValues) {
        labels.clear();
        labels.addAll(newLabels);
        values.clear();
        values.addAll(newValues);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float top = dp(24);
        float bottom = dp(28);
        float side = dp(4);

        double max = 0;
        int maxIndex = -1;
        for (int i = 0; i < values.size(); i++) {
            if (values.get(i) > max) {
                max = values.get(i);
                maxIndex = i;
            }
        }

        if (max <= 0) {
            textPaint.setTextSize(sp(14));
            canvas.drawText("No sales in this period yet", w / 2, h / 2, textPaint);
            textPaint.setTextSize(sp(11));
            return;
        }

        float chartH = h - top - bottom;
        float slot = (w - 2 * side) / values.size();
        float barW = slot * 0.6f;
        canvas.drawLine(side, h - bottom, w - side, h - bottom, axisPaint);

        for (int i = 0; i < values.size(); i++) {
            float cx = side + slot * i + slot / 2;
            float barH = (float) (values.get(i) / max * chartH);
            rect.set(cx - barW / 2, h - bottom - barH, cx + barW / 2, h - bottom);
            barPaint.setColor(i == maxIndex ? accent : teal);
            if (barH > 0) {
                canvas.drawRoundRect(rect, dp(5), dp(5), barPaint);
                canvas.drawText(Fmt.compact(values.get(i)), cx, h - bottom - barH - dp(5), textPaint);
            }
            canvas.drawText(labels.get(i), cx, h - dp(8), textPaint);
        }
    }
}
