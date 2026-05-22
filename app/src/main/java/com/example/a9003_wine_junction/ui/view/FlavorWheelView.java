package com.example.a9003_wine_junction.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;

/**
 * Static WSET-style aroma wheel: a concentric ring split into broad aroma clusters
 * (Floral, Citrus, Black fruit, Oak, Earth, ...), each in a WSET-inspired colour.
 *
 * <p>Custom {@link View} drawn entirely on a {@link Canvas}. Unlike
 * {@link FlavorRadarView}, this wheel is deliberately <b>not quantified</b>: it
 * carries no scores or intensities, because Module 2's data has no per-aroma
 * measurement. It serves as the qualitative WSET reference base; the quantitative
 * story is told by the radar. (An optional, purely visual highlight hook is
 * provided for the future but is off by default.)
 */
public class FlavorWheelView extends View {

    /** One aroma cluster: a label and its WSET-inspired colour. */
    private static final class Cluster {
        final String label;
        final int color;

        Cluster(String label, int color) {
            this.label = label;
            this.color = color;
        }
    }

    /** The WSET-inspired clusters, drawn clockwise from the top. */
    private static final Cluster[] CLUSTERS = {
            new Cluster("Floral", 0xFFC9A0DC),
            new Cluster("Green", 0xFFA7C957),
            new Cluster("Citrus", 0xFFF4D35E),
            new Cluster("Stone", 0xFFF2A65A),
            new Cluster("Tropical", 0xFFF6BD60),
            new Cluster("Red Fruit", 0xFFE63946),
            new Cluster("Black Fruit", 0xFF6A2E5D),
            new Cluster("Dried", 0xFF8C3A2B),
            new Cluster("Spice", 0xFFB5651D),
            new Cluster("Herbal", 0xFF6B8E23),
            new Cluster("Oak", 0xFF8B5A2B),
            new Cluster("Earth", 0xFF7A6C5D),
    };

    private static final int COLOR_CREAM = 0xFFFFF8F5;   // matches the result page bg
    private static final int COLOR_INK = 0xFF3A1F1F;
    private static final int COLOR_SEPARATOR = 0xFFFFF8F5;

    private Paint sectorPaint;
    private Paint separatorPaint;
    private Paint centerPaint;
    private Paint labelPaint;
    private Paint titlePaint;
    private final RectF oval = new RectF();

    public FlavorWheelView(Context context) {
        super(context);
        init();
    }

    public FlavorWheelView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public FlavorWheelView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        sectorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        sectorPaint.setStyle(Paint.Style.FILL);

        separatorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        separatorPaint.setStyle(Paint.Style.STROKE);
        separatorPaint.setColor(COLOR_SEPARATOR);
        separatorPaint.setStrokeWidth(dp(2));

        centerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerPaint.setStyle(Paint.Style.FILL);
        centerPaint.setColor(COLOR_CREAM);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(0xFF2A1414);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(sp(10));

        titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(COLOR_INK);
        titlePaint.setTextAlign(Paint.Align.CENTER);
        titlePaint.setTextSize(sp(13));
        titlePaint.setFakeBoldText(true);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desired = (int) dp(260);
        setMeasuredDimension(
                resolveSize(desired, widthMeasureSpec),
                resolveSize(desired, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float outerR = Math.min(getWidth(), getHeight()) / 2f - dp(4);
        if (outerR <= 0) {
            return;
        }
        float innerR = outerR * 0.42f;
        float labelR = (outerR + innerR) / 2f;

        int n = CLUSTERS.length;
        float sweep = 360f / n;
        oval.set(cx - outerR, cy - outerR, cx + outerR, cy + outerR);

        // Filled wedges from the centre; the centre hole is punched afterwards.
        for (int i = 0; i < n; i++) {
            float start = -90f + i * sweep;
            sectorPaint.setColor(CLUSTERS[i].color);
            canvas.drawArc(oval, start, sweep, true, sectorPaint);
        }

        // Separator spokes between clusters.
        for (int i = 0; i < n; i++) {
            double a = Math.toRadians(-90f + i * sweep);
            canvas.drawLine(cx, cy,
                    cx + (float) (outerR * Math.cos(a)),
                    cy + (float) (outerR * Math.sin(a)), separatorPaint);
        }

        // Centre hole + title.
        canvas.drawCircle(cx, cy, innerR, centerPaint);
        canvas.drawText("Aroma", cx, cy - sp(2), titlePaint);
        canvas.drawText("Wheel", cx, cy + sp(13), titlePaint);

        // Cluster labels at each sector's mid-band, drawn horizontally for legibility.
        for (int i = 0; i < n; i++) {
            double mid = Math.toRadians(-90f + (i + 0.5f) * sweep);
            float x = cx + (float) (labelR * Math.cos(mid));
            float y = cy + (float) (labelR * Math.sin(mid)) + sp(10) / 3f;
            canvas.drawText(CLUSTERS[i].label, x, y, labelPaint);
        }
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
