package com.example.a9003_wine_junction.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.service.SimilarityCalculator;

import org.junit.Test;

/**
 * Unit tests for {@link EuclideanSimilarityCalculator}.
 *
 * <p>Most of the maths is already covered by {@code FlavorProfileTest}, so these
 * tests focus on the wrapper contract: identity, symmetry, null safety, and the
 * fact that this class is an {@link SimilarityCalculator} (interface coupling).
 */
public class EuclideanSimilarityCalculatorTest {

    private static final double EPS = 1e-9;

    /** The calculator is reachable via the interface type. */
    private final SimilarityCalculator calculator = new EuclideanSimilarityCalculator();

    @Test
    public void distance_sameProfile_isZero() {
        FlavorProfile a = new FlavorProfile(8, 7, 5, 8, 3, 6);
        assertEquals(0.0, calculator.distance(a, a), EPS);
        assertEquals(0.0, calculator.distance(a, new FlavorProfile(8, 7, 5, 8, 3, 6)), EPS);
    }

    @Test
    public void distance_knownDifference_returnsEuclidean() {
        // Diff vector (3, -4, 0, 0, 0, 0) -> distance = 5
        FlavorProfile a = new FlavorProfile(3, 0, 0, 0, 0, 0);
        FlavorProfile b = new FlavorProfile(0, 4, 0, 0, 0, 0);
        assertEquals(5.0, calculator.distance(a, b), EPS);
    }

    @Test
    public void distance_isSymmetric() {
        FlavorProfile a = new FlavorProfile(8, 7, 5, 8, 3, 6);
        FlavorProfile b = new FlavorProfile(6, 9, 6, 8, 3, 7);
        assertEquals(calculator.distance(a, b),
                calculator.distance(b, a),
                EPS);
    }

    @Test
    public void distance_nullFirstArg_throws() {
        try {
            calculator.distance(null, new FlavorProfile());
            fail("expected NPE for null a");
        } catch (NullPointerException expected) {
            // ok
        }
    }

    @Test
    public void distance_nullSecondArg_throws() {
        try {
            calculator.distance(new FlavorProfile(), null);
            fail("expected NPE for null b");
        } catch (NullPointerException expected) {
            // ok
        }
    }
}
