package com.example.a9003_wine_junction.model;

/**
 * Abstract base class for wine -- demonstrates abstraction, inheritance and polymorphism.
 *
 * <p>OOP role:
 * <ul>
 *   <li><b>abstract class</b>: defines the properties common to every wine
 *       (name / producer / region / vintage / grape variety);</li>
 *   <li><b>abstract method</b> {@link #getBaselineFlavor()}: forces every concrete
 *       variety to define its own flavor baseline;</li>
 *   <li><b>non-abstract method</b> {@link #describe()}: provides a default
 *       description that subclasses may override at multiple levels to demonstrate
 *       polymorphism.</li>
 * </ul>
 *
 * <p>History: a previous abstract method {@code applyRegionAdjustment(String)} used
 * to live here, but it was removed on 2026-05-21. Region-based flavor adjustment is
 * now data-driven and owned by {@code data.RuleMatchEngine}, which reads
 * {@code assets/grape_baseline.json} + {@code assets/region_overrides.json}. This
 * keeps the {@code model} package free of business rules and avoids the
 * dual-source-of-truth problem between code and JSON.
 */
public abstract class Wine {

    private String name;          // wine name
    private String producer;      // producer / winery
    private String region;        // region
    private int vintage;          // vintage year
    private String grapeVariety;  // grape variety

    protected Wine() {
    }

    protected Wine(String name, String producer, String region,
                   int vintage, String grapeVariety) {
        this.name = name;
        this.producer = producer;
        this.region = region;
        this.vintage = vintage;
        this.grapeVariety = grapeVariety;
    }

    // ---- getters / setters ----

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getProducer() { return producer; }

    public void setProducer(String producer) { this.producer = producer; }

    public String getRegion() { return region; }

    public void setRegion(String region) { this.region = region; }

    public int getVintage() { return vintage; }

    public void setVintage(int vintage) { this.vintage = vintage; }

    public String getGrapeVariety() { return grapeVariety; }

    public void setGrapeVariety(String grapeVariety) { this.grapeVariety = grapeVariety; }

    // ---- abstract method: implemented by concrete varieties ----

    /**
     * Returns the "flavor baseline" of this variety -- the default flavor that
     * ignores any regional differences. Used for OOP demonstration and as a
     * reference value in unit tests; the runtime composition path uses the
     * JSON-backed {@code data.RuleMatchEngine} instead.
     *
     * @return a new FlavorProfile (each call should return an independent object)
     */
    public abstract FlavorProfile getBaselineFlavor();

    /**
     * Builds a human-readable description.
     *
     * <p>The default implementation gives a generic format; subclasses may
     * override it to provide a more variety-specific description (polymorphism).
     */
    public String describe() {
        return vintage + " " + name + " (" + grapeVariety + ", region: " + region + ")";
    }
}
