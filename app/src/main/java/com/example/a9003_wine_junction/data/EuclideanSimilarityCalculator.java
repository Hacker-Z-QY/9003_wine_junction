package com.example.a9003_wine_junction.data;

import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.service.SimilarityCalculator;

import java.util.Objects;

/**
 * Default {@link SimilarityCalculator} implementation: 6-dim Euclidean distance.
 *
 * <p>OOP role: a concrete strategy that satisfies the {@code SimilarityCalculator}
 * contract by delegating to {@link FlavorProfile#distanceTo(FlavorProfile)}. The
 * dedicated class exists so the rest of the data layer can depend on the
 * interface rather than the model method directly -- making it trivial to swap
 * in a weighted distance, cosine similarity, etc. later (strategy pattern /
 * dependency inversion).
 */
public final class EuclideanSimilarityCalculator implements SimilarityCalculator {

    @Override
    public double distance(FlavorProfile a, FlavorProfile b) {
        Objects.requireNonNull(a, "a must not be null");
        Objects.requireNonNull(b, "b must not be null");
        return a.distanceTo(b);
    }
}
