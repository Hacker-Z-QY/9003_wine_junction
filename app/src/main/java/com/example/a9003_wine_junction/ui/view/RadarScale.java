package com.example.a9003_wine_junction.ui.view;

/**
 * Pure scale maths for {@link FlavorRadarView}, kept Android-free so it can be
 * unit-tested on a plain JVM.
 *
 * <p>The lower bound of the scale is always 0 (scores never go negative). The upper
 * bound is not hard-coded: it defaults to {@link #DEFAULT_MAX} (10) but expands
 * automatically if a data point exceeds it -- a future profile could carry a value
 * above 10 (e.g. an "intensity" beyond the current range) without being clipped.
 */
public final class RadarScale {

    /** Default upper bound when nothing larger is configured or present. */
    public static final float DEFAULT_MAX = 10f;

    private RadarScale() {
        // utility class
    }

    /**
     * Computes the upper bound of the radar scale.
     *
     * @param values       the data points (null / empty allowed)
     * @param configuredMax the caller's preferred max; non-positive falls back to {@link #DEFAULT_MAX}
     * @return the larger of the configured max and the data max; if the data
     *         exceeds the configured max it is rounded up to the next multiple of 5
     *         so the rings stay on tidy numbers
     */
    public static float niceMax(float[] values, float configuredMax) {
        float floorMax = configuredMax > 0f ? configuredMax : DEFAULT_MAX;

        float dataMax = 0f;
        if (values != null) {
            for (float v : values) {
                if (v > dataMax) {
                    dataMax = v;
                }
            }
        }

        if (dataMax <= floorMax) {
            return floorMax;
        }
        return (float) (Math.ceil(dataMax / 5.0) * 5.0);
    }

    /**
     * Maps a value to its [0, 1] position on the scale. Values below 0 clamp to 0
     * and values above {@code max} clamp to 1.
     *
     * @param value the data value
     * @param max   the scale upper bound (must be &gt; 0 to be meaningful)
     * @return the fraction in [0, 1]
     */
    public static float fraction(float value, float max) {
        if (max <= 0f) {
            return 0f;
        }
        float v = value < 0f ? 0f : value;
        if (v > max) {
            v = max;
        }
        return v / max;
    }
}
