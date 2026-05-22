package com.example.a9003_wine_junction.model;

/**
 * Sparkling wine -- the third classification layer of the Wine hierarchy.
 *
 * <p>OOP role: an <b>abstract subclass / architecture extension point</b>.
 * This demo does not ship a concrete sparkling variety, but the layer is kept to
 * prove the extensibility of the Wine hierarchy: future varieties such as
 * Champagne or Prosecco only need to {@code extends SparklingWine} and implement
 * the two abstract methods, with no change to existing code (open-closed principle).
 */
public abstract class SparklingWine extends Wine {

    protected SparklingWine() {
        super();
    }

    protected SparklingWine(String name, String producer, String region,
                            int vintage, String grapeVariety) {
        super(name, producer, region, vintage, grapeVariety);
    }

    @Override
    public String describe() {
        return "Sparkling wine - " + super.describe();
    }
}
