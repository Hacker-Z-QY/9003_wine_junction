package com.example.a9003_wine_junction.model;

import java.util.Objects;

/**
 * Flavor profile -- quantifies a wine's taste using 6 integer dimensions, each 0-10.
 *
 * <p>OOP role: a core value object.
 * <ul>
 *   <li>implements {@link Comparable}: sortable by "body";</li>
 *   <li>implements {@link Cloneable}: deep-copyable, so a region adjustment can be
 *       applied on a copy without polluting the baseline;</li>
 *   <li>provides Euclidean distance via {@link #distanceTo}, the algorithmic basis
 *       for similarity recommendation.</li>
 * </ul>
 * Every dimension is clamped to [0, 10] in the constructor and the setters, so the
 * object is always in a valid state.
 */
public class FlavorProfile implements Comparable<FlavorProfile>, Cloneable {

    /** Lower bound of the valid range for a dimension. */
    public static final int MIN_VALUE = 0;
    /** Upper bound of the valid range for a dimension. */
    public static final int MAX_VALUE = 10;
    /** Default value used by the no-arg constructor (mid-point 5, meaning "neutral / unknown"). */
    private static final int DEFAULT_VALUE = 5;

    private int fruitiness; // fruitiness
    private int tannin;     // tannin
    private int acidity;    // acidity
    private int body;       // body
    private int sweetness;  // sweetness
    private int oak;        // oak (ageing) character

    /** No-arg constructor: all 6 dimensions take the mid-point default value 5. */
    public FlavorProfile() {
        this(DEFAULT_VALUE, DEFAULT_VALUE, DEFAULT_VALUE,
                DEFAULT_VALUE, DEFAULT_VALUE, DEFAULT_VALUE);
    }

    /** Full constructor: incoming values are clamped to [0, 10]. */
    public FlavorProfile(int fruitiness, int tannin, int acidity,
                         int body, int sweetness, int oak) {
        this.fruitiness = clamp(fruitiness);
        this.tannin = clamp(tannin);
        this.acidity = clamp(acidity);
        this.body = clamp(body);
        this.sweetness = clamp(sweetness);
        this.oak = clamp(oak);
    }

    /** Clamps an arbitrary integer into the valid range [MIN_VALUE, MAX_VALUE]. */
    private static int clamp(int value) {
        return Math.max(MIN_VALUE, Math.min(MAX_VALUE, value));
    }

    // ---- getters / setters (setters always clamp to preserve the invariant) ----

    public int getFruitiness() { return fruitiness; }

    public void setFruitiness(int fruitiness) { this.fruitiness = clamp(fruitiness); }

    public int getTannin() { return tannin; }

    public void setTannin(int tannin) { this.tannin = clamp(tannin); }

    public int getAcidity() { return acidity; }

    public void setAcidity(int acidity) { this.acidity = clamp(acidity); }

    public int getBody() { return body; }

    public void setBody(int body) { this.body = clamp(body); }

    public int getSweetness() { return sweetness; }

    public void setSweetness(int sweetness) { this.sweetness = clamp(sweetness); }

    public int getOak() { return oak; }

    public void setOak(int oak) { this.oak = clamp(oak); }

    /**
     * Computes the Euclidean distance to another flavor profile (6 dimensions).
     * The smaller the distance, the more similar.
     *
     * @param other the profile to compare with, must not be null
     * @return the Euclidean distance, in range [0, sqrt(6) * 10]
     */
    public double distanceTo(FlavorProfile other) {
        Objects.requireNonNull(other, "other must not be null");
        int df = fruitiness - other.fruitiness;
        int dt = tannin - other.tannin;
        int da = acidity - other.acidity;
        int db = body - other.body;
        int ds = sweetness - other.sweetness;
        int dk = oak - other.oak;
        return Math.sqrt(df * df + dt * dt + da * da + db * db + ds * ds + dk * dk);
    }

    /**
     * Orders by "body" in ascending order.
     *
     * <p>OOP note: implementing Comparable lets FlavorProfile be used directly
     * with standard APIs such as {@code Collections.sort} / {@code TreeSet}.
     */
    @Override
    public int compareTo(FlavorProfile other) {
        return Integer.compare(this.body, other.body);
    }

    /**
     * Deep copy. All fields of FlavorProfile are primitive int values, so
     * {@code super.clone()} already produces a fully independent copy
     * (modifying the copy does not affect the original).
     */
    @Override
    public FlavorProfile clone() {
        try {
            return (FlavorProfile) super.clone();
        } catch (CloneNotSupportedException e) {
            // This class implements Cloneable, so this branch is unreachable.
            throw new AssertionError(e);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FlavorProfile that = (FlavorProfile) o;
        return fruitiness == that.fruitiness
                && tannin == that.tannin
                && acidity == that.acidity
                && body == that.body
                && sweetness == that.sweetness
                && oak == that.oak;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fruitiness, tannin, acidity, body, sweetness, oak);
    }

    @Override
    public String toString() {
        return "FlavorProfile{fruitiness=" + fruitiness
                + ", tannin=" + tannin
                + ", acidity=" + acidity
                + ", body=" + body
                + ", sweetness=" + sweetness
                + ", oak=" + oak + '}';
    }
}
