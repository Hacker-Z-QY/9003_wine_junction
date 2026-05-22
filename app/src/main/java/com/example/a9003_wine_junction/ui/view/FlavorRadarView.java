package com.example.a9003_wine_junction.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.a9003_wine_junction.model.FlavorProfile;

/**
 * Hexagon radar (spider) chart for a wine's six flavour dimensions.
 *
 * <p>Custom {@link View} drawn entirely on a {@link Canvas} (no chart library).
 * Bind data with {@link #setProfile(FlavorProfile)} or {@link #setValues(float[])}.
 * The scale's lower bound is fixed at 0; its upper bound is not hard-coded -- it
 * defaults to 10 but expands automatically if a value exceeds it (see
 * {@link RadarScale}), so a future score above 10 is still drawn correctly.
 */
public class FlavorRadarView extends View {

    /** Default dimension labels, in the same order as {@link #setProfile}. */
    private static final String[] DEFAULT_LABELS =
            {"Fruit", "Tannin", "Acidity", "Body", "Sweetness", "Oak"};

    // Wine palette (see colors.xml). Kept as constants so the view is self-contained.
    private static final int COLOR_FILL = 0x478E245D;   // burgundy, ~28% alpha
    private static final int COLOR_STROKE = 0xFF8E245D;  // burgundy
    private static final int COLOR_GRID = 0xFFE3D7D2;    // soft warm grey
    private static final int COLOR_AXIS = 0xFFD2C2BC;
    private static final int COLOR_LABEL = 0xFF3A1F1F;   // dark brown ink
    private static final int COLOR_VERTEX = 0xFF8E245D;

    private static final int RING_COUNT = 4;

    private String[] labels = DEFAULT_LABELS;
    private float[] values = new float[0];
    private float configuredMax = RadarScale.DEFAULT_MAX;

    private Paint gridPaint;
    private Paint axisPaint;
    private Paint fillPaint;
    private Paint strokePaint;
    private Paint vertexPaint;
    private Paint labelPaint;
    private final Path path = new Path();

    public FlavorRadarView(Context context) {
        super(context);
        init();
    }

    public FlavorRadarView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public FlavorRadarView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setColor(COLOR_GRID);
        gridPaint.setStrokeWidth(dp(1));

        axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        axisPaint.setStyle(Paint.Style.STROKE);
        axisPaint.setColor(COLOR_AXIS);
        axisPaint.setStrokeWidth(dp(1));

        fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(COLOR_FILL);

        strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setColor(COLOR_STROKE);
        strokePaint.setStrokeWidth(dp(2));
        strokePaint.setStrokeJoin(Paint.Join.ROUND);

        vertexPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        vertexPaint.setStyle(Paint.Style.FILL);
        vertexPaint.setColor(COLOR_VERTEX);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(COLOR_LABEL);
        labelPaint.setTextSize(sp(12));

        if (isInEditMode()) {
            // Sample data so the Android Studio layout preview shows something.
            values = new float[]{8, 7, 5, 8, 4, 6};
        }
    }

    /** Binds the six flavour dimensions in the label order Fruit..Oak. */
    public void setProfile(FlavorProfile profile) {
        if (profile == null) {
            setValues(new float[0]);
            return;
        }
        setValues(new float[]{
                profile.getFruitiness(), profile.getTannin(), profile.getAcidity(),
                profile.getBody(), profile.getSweetness(), profile.getOak()});
    }

    /** Binds raw values (any length matching the labels); copied defensively. */
    public void setValues(float[] newValues) {
        this.values = newValues == null ? new float[0] : newValues.clone();
        invalidate();
    }

    /** Overrides the axis labels (length should match the value count). */
    public void setLabels(String[] newLabels) {
        this.labels = newLabels == null ? DEFAULT_LABELS : newLabels.clone();
        invalidate();
    }

    /** Sets the preferred upper bound; the scale still expands if data exceeds it. */
    public void setMaxValue(float max) {
        this.configuredMax = max;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desired = (int) dp(240);
        setMeasuredDimension(
                resolveSize(desired, widthMeasureSpec),
                resolveSize(desired, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int axisCount = Math.max(labels.length, values.length);
        if (axisCount < 3) {
            return; // a radar needs at least 3 axes
        }

        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float labelPad = sp(12) + dp(12);
        float radius = Math.min(getWidth(), getHeight()) / 2f - labelPad;
        if (radius <= 0) {
            return;
        }

        float effectiveMax = RadarScale.niceMax(values, configuredMax);

        drawGrid(canvas, cx, cy, radius, axisCount);
        drawData(canvas, cx, cy, radius, axisCount, effectiveMax);
        drawLabels(canvas, cx, cy, radius, axisCount);
    }

    private void drawGrid(Canvas canvas, float cx, float cy, float radius, int axisCount) {
        for (int ring = 1; ring <= RING_COUNT; ring++) {
            float r = radius * ring / RING_COUNT;
            path.reset();
            for (int i = 0; i < axisCount; i++) {
                double a = angle(i, axisCount);
                float x = cx + (float) (r * Math.cos(a));
                float y = cy + (float) (r * Math.sin(a));
                if (i == 0) {
                    path.moveTo(x, y);
                } else {
                    path.lineTo(x, y);
                }
            }
            path.close();
            canvas.drawPath(path, gridPaint);
        }
        for (int i = 0; i < axisCount; i++) {
            double a = angle(i, axisCount);
            canvas.drawLine(cx, cy,
                    cx + (float) (radius * Math.cos(a)),
                    cy + (float) (radius * Math.sin(a)), axisPaint);
        }
    }

    private void drawData(Canvas canvas, float cx, float cy, float radius,
                          int axisCount, float effectiveMax) {
        if (values.length == 0) {
            return;
        }
        path.reset();
        for (int i = 0; i < axisCount; i++) {
            float value = i < values.length ? values[i] : 0f;
            float frac = RadarScale.fraction(value, effectiveMax);
            double a = angle(i, axisCount);
            float x = cx + (float) (radius * frac * Math.cos(a));
            float y = cy + (float) (radius * frac * Math.sin(a));
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.close();
        canvas.drawPath(path, fillPaint);
        canvas.drawPath(path, strokePaint);

        for (int i = 0; i < axisCount; i++) {
            float value = i < values.length ? values[i] : 0f;
            float frac = RadarScale.fraction(value, effectiveMax);
            double a = angle(i, axisCount);
            canvas.drawCircle(
                    cx + (float) (radius * frac * Math.cos(a)),
                    cy + (float) (radius * frac * Math.sin(a)),
                    dp(3), vertexPaint);
        }
    }

    private void drawLabels(Canvas canvas, float cx, float cy, float radius, int axisCount) {
        for (int i = 0; i < axisCount; i++) {
            double a = angle(i, axisCount);
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            float x = cx + (radius + dp(8)) * cos;
            float y = cy + (radius + dp(8)) * sin + sp(12) / 3f;

            if (cos > 0.3f) {
                labelPaint.setTextAlign(Paint.Align.LEFT);
            } else if (cos < -0.3f) {
                labelPaint.setTextAlign(Paint.Align.RIGHT);
            } else {
                labelPaint.setTextAlign(Paint.Align.CENTER);
            }

            String name = i < labels.length ? labels[i] : "";
            String text = i < values.length
                    ? name + " " + formatValue(values[i])
                    : name;
            canvas.drawText(text, x, y, labelPaint);
        }
    }

    /** Angle of axis i: start at the top (-90 deg) and go clockwise. */
    private static double angle(int index, int axisCount) {
        return -Math.PI / 2 + 2 * Math.PI * index / axisCount;
    }

    /** Drops a redundant ".0" for whole numbers. */
    private static String formatValue(float v) {
        return v == Math.rint(v) ? String.valueOf((int) v) : String.valueOf(v);
    }

    private float dp(float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    private float sp(float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, value, getResources().getDisplayMetrics());
    }
}
