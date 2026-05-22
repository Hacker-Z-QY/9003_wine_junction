package com.example.a9003_wine_junction.ui.view;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Unit tests for {@link RadarScale}: the non-hard-coded upper bound (floor 0,
 * default 10, auto-expand above 10) and the [0,1] fraction mapping.
 */
public class RadarScaleTest {

    private static final float EPS = 1e-4f;

    @Test
    public void niceMax_withinDefault_staysTen() {
        assertEquals(10f, RadarScale.niceMax(new float[]{8, 7, 5, 8, 4, 6}, 10f), EPS);
        assertEquals(10f, RadarScale.niceMax(new float[]{10, 10}, 10f), EPS);
    }

    @Test
    public void niceMax_emptyOrNull_returnsConfigured() {
        assertEquals(10f, RadarScale.niceMax(new float[]{}, 10f), EPS);
        assertEquals(10f, RadarScale.niceMax(null, 10f), EPS);
    }

    @Test
    public void niceMax_aboveTen_expandsAndRoundsUpToMultipleOfFive() {
        assertEquals(15f, RadarScale.niceMax(new float[]{12, 3}, 10f), EPS);
        assertEquals(20f, RadarScale.niceMax(new float[]{16}, 10f), EPS);
        assertEquals(15f, RadarScale.niceMax(new float[]{15}, 10f), EPS);
    }

    @Test
    public void niceMax_nonPositiveConfigured_fallsBackToDefault() {
        assertEquals(10f, RadarScale.niceMax(new float[]{2, 3}, 0f), EPS);
        assertEquals(10f, RadarScale.niceMax(new float[]{2, 3}, -5f), EPS);
    }

    @Test
    public void fraction_clampsToZeroAndOne() {
        assertEquals(0f, RadarScale.fraction(-3f, 10f), EPS);   // floor 0
        assertEquals(0.5f, RadarScale.fraction(5f, 10f), EPS);
        assertEquals(1f, RadarScale.fraction(10f, 10f), EPS);
        assertEquals(1f, RadarScale.fraction(99f, 10f), EPS);   // clamp to 1
    }

    @Test
    public void fraction_nonPositiveMax_returnsZero() {
        assertEquals(0f, RadarScale.fraction(5f, 0f), EPS);
    }
}
