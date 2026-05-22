package com.example.a9003_wine_junction.model;

/**
 * Trust level -- marks the source reliability of a piece of flavor data.
 *
 * <p>OOP role: an enum with behavior. Each constant carries a {@code rank}
 * (the larger, the more trustworthy), and {@link #canOverride} encapsulates the
 * business rule "higher-trust data may override lower-trust data" inside the
 * enum itself. This is the code embodiment of the project's core
 * "three-layer matching + trust level" mechanism.
 */
public enum TrustLevel {

    /** Five stars -- human-curated, the gold standard, never overridden. */
    CURATED(5),
    /** Four stars -- AI-enhanced result, can only be overridden by CURATED. */
    AI_ENHANCED(4),
    /** Three stars -- local rule-based match, overridden by AI_ENHANCED / CURATED. */
    RULE_BASED(3),
    /** Two stars -- user note, stored independently, the least trustworthy. */
    USER_NOTE(2);

    /** Trustworthiness value; the larger, the more trustworthy. */
    private final int rank;

    TrustLevel(int rank) {
        this.rank = rank;
    }

    /** @return the trust rank (the larger, the more trustworthy). */
    public int getRank() {
        return rank;
    }

    /**
     * Decides whether this level may override the data of another level.
     *
     * <p>Rule: returns true if and only if this level's rank is <b>strictly
     * greater</b> than {@code other}'s. Equal levels (including itself) return
     * false -- equally trusted data does not override each other.
     *
     * @param other the level being compared against, must not be null
     * @return true if this level is strictly more trustworthy
     */
    public boolean canOverride(TrustLevel other) {
        if (other == null) {
            throw new IllegalArgumentException("other must not be null");
        }
        return this.rank > other.rank;
    }
}
