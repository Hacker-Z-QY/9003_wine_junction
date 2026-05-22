package com.example.a9003_wine_junction.service;

import com.example.a9003_wine_junction.model.FlavorProfile;

/**
 * Similarity calculator -- abstracts "how close two flavor profiles are" into a
 * replaceable algorithm.
 *
 * <p>OOP role: an abstract contract of Module 2 (Data). The default implementation
 * is Euclidean distance, but isolating it behind an interface means it can later
 * be swapped for a weighted distance, cosine similarity, etc. without affecting
 * callers (strategy pattern / dependency inversion).
 *
 * <p><b>Contract:</b> {@link #distance} returns a non-negative value where
 * <b>smaller means more similar</b>, and it must be symmetric:
 * {@code distance(a, b) == distance(b, a)}.
 */
public interface SimilarityCalculator {

    /**
     * Computes the distance between two flavor profiles.
     *
     * @param a flavor profile A, must not be null
     * @param b flavor profile B, must not be null
     * @return a non-negative distance; the smaller, the more similar
     */
    double distance(FlavorProfile a, FlavorProfile b);
}
