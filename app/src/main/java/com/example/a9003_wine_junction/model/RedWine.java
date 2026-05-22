package com.example.a9003_wine_junction.model;

/**
 * Red wine -- the intermediate abstract layer of the Wine hierarchy.
 *
 * <p>OOP role: an <b>abstract subclass</b>. It introduces "red wine" as a
 * classification layer, still without implementing {@code getBaselineFlavor()} /
 * {@code applyRegionAdjustment()}, pushing those abstract methods further down to
 * concrete varieties ({@link Shiraz}, {@link CabernetSauvignon}).
 * It also overrides {@link #describe()} to add a shared prefix for all red wines,
 * demonstrating multi-level polymorphism.
 */
public abstract class RedWine extends Wine {

    protected RedWine() {
        super();
    }

    protected RedWine(String name, String producer, String region,
                      int vintage, String grapeVariety) {
        super(name, producer, region, vintage, grapeVariety);
    }

    @Override
    public String describe() {
        return "Red wine - " + super.describe();
    }
}
