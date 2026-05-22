package com.example.a9003_wine_junction.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for FlavorProfile -- covers Euclidean distance, deep copy, clamping
 * and ordering.
 */
public class FlavorProfileTest {

    /** Floating-point comparison tolerance. */
    private static final double EPS = 1e-9;

    @Test
    public void distanceTo_knownInputs_returnsEuclideanDistance() {
        // Difference vector (3, -4, 0, 0, 0, 0) -> distance = sqrt(9 + 16) = 5
        FlavorProfile a = new FlavorProfile(3, 0, 0, 0, 0, 0);
        FlavorProfile b = new FlavorProfile(0, 4, 0, 0, 0, 0);
        assertEquals(5.0, a.distanceTo(b), EPS);
    }

    @Test
    public void distanceTo_allDimensionsDifferByOne_returnsSqrt6() {
        FlavorProfile a = new FlavorProfile(0, 0, 0, 0, 0, 0);
        FlavorProfile b = new FlavorProfile(1, 1, 1, 1, 1, 1);
        assertEquals(Math.sqrt(6), a.distanceTo(b), EPS);
    }

    @Test
    public void distanceTo_self_isZero() {
        FlavorProfile a = new FlavorProfile(5, 6, 7, 8, 3, 2);
        assertEquals(0.0, a.distanceTo(a), EPS);
    }

    @Test
    public void clone_isDeepCopy_modifyingCloneDoesNotAffectOriginal() {
        FlavorProfile original = new FlavorProfile(8, 7, 5, 8, 4, 6);
        FlavorProfile copy = original.clone();

        assertNotSame("clone should return a new object", original, copy);
        assertEquals("clone should be equal to the original in content", original, copy);

        // Modify the copy.
        copy.setBody(0);
        copy.setFruitiness(0);

        assertEquals("modifying the clone must not affect the original body", 8, original.getBody());
        assertEquals("modifying the clone must not affect the original fruitiness", 8, original.getFruitiness());
        assertEquals("the clone itself should have been modified", 0, copy.getBody());
    }

    @Test
    public void constructor_clampsOutOfRangeValues() {
        FlavorProfile fp = new FlavorProfile(99, -5, 10, 0, 20, -1);
        assertEquals(10, fp.getFruitiness());
        assertEquals(0, fp.getTannin());
        assertEquals(10, fp.getAcidity());
        assertEquals(0, fp.getBody());
        assertEquals(10, fp.getSweetness());
        assertEquals(0, fp.getOak());
    }

    @Test
    public void setter_clampsOutOfRangeValues() {
        FlavorProfile fp = new FlavorProfile();
        fp.setBody(100);
        assertEquals(10, fp.getBody());
        fp.setBody(-100);
        assertEquals(0, fp.getBody());
    }

    @Test
    public void compareTo_ordersByBody() {
        FlavorProfile light = new FlavorProfile(5, 5, 5, 3, 5, 5);
        FlavorProfile full = new FlavorProfile(5, 5, 5, 9, 5, 5);
        assertTrue("a lighter body should sort first", light.compareTo(full) < 0);
        assertTrue("a fuller body should sort later", full.compareTo(light) > 0);
        assertEquals("equal body should compare as equal", 0,
                light.compareTo(new FlavorProfile(0, 0, 0, 3, 0, 0)));
    }
}
