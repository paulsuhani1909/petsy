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

/** Simple horizontal bar chart with a label on the left and the value at the end of each bar. */
public class HBarChartView extends View {

    private final List<String> labels = new ArrayList<>();
    private final List<Double> values = new ArrayList<>();
    private boolean money = true;
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public HBarChartView(Context context) {
        this(context, null);
    }

    public HBarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        barPaint.setColor(ContextCompat.getColor(context, R.color.teal));
        labelPaint.setColor(ContextCompat.getColor(context, R.color.ink));
        labelPaint.setTextSize(sp(14));
        valuePaint.setColor(ContextCompat.getColor(context, R.color.muted));
        valuePaint.setTextSize(sp(12));
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }

    /** money=true shows values like ₹18.5k, money=false shows plain counts. */
    public void setData(List<String> newLabels, List<Double> newValues, boolean isMoney) {
        labels.clear();
        labels.addAll(newLabels);
        values.clear();
        values.addAll(newValues);
        money = isMoney;
        requestLayout();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int rows = Math.max(labels.size(), 1);
        int h = (int) (rows * dp(38) + dp(12));
        setMeasuredDimension(getDefaultSize(getSuggestedMinimumWidth(), widthMeasureSpec), h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        if (labels.isEmpty()) {
            labelPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("No data yet", w / 2, getHeight() / 2f + dp(5), labelPaint);
            labelPaint.setTextAlign(Paint.Align.LEFT);
            return;
        }

        double max = 0;
        for (double v : values) max = Math.max(max, v);

        float labelW = dp(84);
        float valueW = dp(64);
        float barMax = w - labelW - valueW;

        for (int i = 0; i < labels.size(); i++) {
            float rowTop = dp(6) + i * dp(38);
            float cy = rowTop + dp(15);
            canvas.drawText(labels.get(i), 0, cy + dp(5), labelPaint);

            float barW = max <= 0 ? 0 : (float) (values.get(i) / max * barMax);
            barW = Math.max(barW, dp(3));
            rect.set(labelW, cy - dp(9), labelW + barW, cy + dp(9));
            canvas.drawRoundRect(rect, dp(5), dp(5), barPaint);

            String text = money ? Fmt.compact(values.get(i)) : String.valueOf((long) (double) values.get(i));
            canvas.drawText(text, labelW + barW + dp(6), cy + dp(4), valuePaint);
        }
    }
}
