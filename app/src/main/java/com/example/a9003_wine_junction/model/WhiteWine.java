package com.example.a9003_wine_junction.model;

/**
 * White wine -- the intermediate abstract layer of the Wine hierarchy.
 *
 * <p>OOP role: an <b>abstract subclass</b>. Peer to {@link RedWine}, it introduces
 * "white wine" as a classification layer; the abstract methods are pushed further
 * down to concrete varieties ({@link Chardonnay}).
 * It overrides {@link #describe()} to add a shared prefix for all white wines.
 */
public abstract class WhiteWine extends Wine {

    protected WhiteWine() {
        super();
    }

    protected WhiteWine(String name, String producer, String region,
                        int vintage, String grapeVariety) {
        super(name, producer, region, vintage, grapeVariety);
    }

    @Override
    public String describe() {
        return "White wine - " + super.describe();
    }
}
