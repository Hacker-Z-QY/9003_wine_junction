package com.example.a9003_wine_junction.model;

/**
 * Shiraz -- the demo main-line red-wine variety.
 *
 * <p>OOP role: a <b>concrete subclass</b> of {@link RedWine}. It implements
 * {@link #getBaselineFlavor()} and overrides {@link #describe()} to provide a
 * Shiraz-specific description (the three-level polymorphism chain
 * Wine -&gt; RedWine -&gt; Shiraz).
 *
 * <p>History: a previous {@code applyRegionAdjustment(String)} override used to
 * live here with hardcoded Barossa / McLaren Vale / Hunter Valley rules. It was
 * removed on 2026-05-21 to avoid duplicating the rules that already live in
 * {@code assets/region_overrides.json}; region adjustment is now handled by
 * {@code data.RuleMatchEngine}.
 */
public class Shiraz extends RedWine {

    /** The variety is fixed to Shiraz. */
    public Shiraz() {
        super();
        setGrapeVariety("Shiraz");
    }

    public Shiraz(String name, String producer, String region, int vintage) {
        super(name, producer, region, vintage, "Shiraz");
    }

    /**
     * Shiraz flavor baseline: fruitiness 8 / tannin 7 / acidity 5 / body 8 /
     * sweetness 4 / oak 6. Each call returns an independent new object.
     */
    @Override
    public FlavorProfile getBaselineFlavor() {
        return new FlavorProfile(8, 7, 5, 8, 4, 6);
    }

    @Override
    public String describe() {
        return super.describe()
                + " - classic Australian Shiraz: rich dark fruit, medium-high tannin, full body.";
    }
}
