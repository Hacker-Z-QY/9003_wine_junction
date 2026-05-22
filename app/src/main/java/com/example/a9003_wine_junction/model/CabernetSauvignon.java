package com.example.a9003_wine_junction.model;

/**
 * Cabernet Sauvignon -- an extension red-wine variety.
 *
 * <p>OOP role: a <b>concrete subclass</b> of {@link RedWine}. Together with
 * {@link Shiraz} it proves that multiple varieties can hang off the same abstract
 * base class. It implements {@link #getBaselineFlavor()} and overrides
 * {@link #describe()} for a variety-specific suffix.
 *
 * <p>History: a previous {@code applyRegionAdjustment(String)} override (with
 * Coonawarra / Margaret River rules) was removed on 2026-05-21. Region adjustment
 * is now data-driven via {@code data.RuleMatchEngine}.
 */
public class CabernetSauvignon extends RedWine {

    public CabernetSauvignon() {
        super();
        setGrapeVariety("Cabernet Sauvignon");
    }

    public CabernetSauvignon(String name, String producer, String region, int vintage) {
        super(name, producer, region, vintage, "Cabernet Sauvignon");
    }

    /**
     * Cabernet flavor baseline: fruitiness 6 / tannin 9 / acidity 6 / body 8 /
     * sweetness 3 / oak 7. Compared with Shiraz it has higher tannin and lower sweetness.
     */
    @Override
    public FlavorProfile getBaselineFlavor() {
        return new FlavorProfile(6, 9, 6, 8, 3, 7);
    }

    @Override
    public String describe() {
        return super.describe()
                + " - Cabernet Sauvignon: powerful tannin, tight structure, good for ageing.";
    }
}
