package com.example.a9003_wine_junction.model;

/**
 * Wine label -- the complete result record produced by one scan.
 *
 * <p>OOP role: an <b>aggregation / composition object</b>. It combines a wine
 * ({@link Wine}), its flavor profile ({@link FlavorProfile}), the data trust level
 * ({@link TrustLevel}) and scan metadata. It implements {@link Comparable}, sorting
 * by timestamp in <b>descending</b> order so the newest scan comes first, which is
 * convenient for the home-screen history list.
 */
public class WineLabel implements Comparable<WineLabel> {

    private Wine wine;                   // the associated wine (composition)
    private FlavorProfile flavorProfile; // the final flavor profile
    private TrustLevel trustLevel;       // trust level of this result
    private long timestamp;              // scan timestamp (milliseconds)
    private String rawOcrText;           // raw OCR text (nullable)

    /** No-arg constructor: the timestamp defaults to the current time. */
    public WineLabel() {
        this.timestamp = System.currentTimeMillis();
    }

    public WineLabel(Wine wine, FlavorProfile flavorProfile,
                     TrustLevel trustLevel, long timestamp, String rawOcrText) {
        this.wine = wine;
        this.flavorProfile = flavorProfile;
        this.trustLevel = trustLevel;
        this.timestamp = timestamp;
        this.rawOcrText = rawOcrText;
    }

    // ---- getters / setters ----

    public Wine getWine() { return wine; }

    public void setWine(Wine wine) { this.wine = wine; }

    public FlavorProfile getFlavorProfile() { return flavorProfile; }

    public void setFlavorProfile(FlavorProfile flavorProfile) {
        this.flavorProfile = flavorProfile;
    }

    public TrustLevel getTrustLevel() { return trustLevel; }

    public void setTrustLevel(TrustLevel trustLevel) { this.trustLevel = trustLevel; }

    public long getTimestamp() { return timestamp; }

    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    /** @return the raw OCR text, may be null. */
    public String getRawOcrText() { return rawOcrText; }

    public void setRawOcrText(String rawOcrText) { this.rawOcrText = rawOcrText; }

    /**
     * Sorts by timestamp in <b>descending</b> order: a larger (newer) timestamp
     * comes first.
     */
    @Override
    public int compareTo(WineLabel other) {
        return Long.compare(other.timestamp, this.timestamp);
    }

    @Override
    public String toString() {
        return "WineLabel{wine=" + (wine == null ? "null" : wine.getName())
                + ", trustLevel=" + trustLevel
                + ", timestamp=" + timestamp + '}';
    }
}
