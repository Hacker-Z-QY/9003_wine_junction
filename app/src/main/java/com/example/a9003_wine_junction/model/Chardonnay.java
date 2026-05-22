package com.example.a9003_wine_junction.model;

/**
 * Chardonnay -- an extension white-wine variety.
 *
 * <p>OOP role: a <b>concrete subclass</b> of {@link WhiteWine}. It proves that the
 * Wine hierarchy applies equally well outside the red-wine branch. It implements
 * {@link #getBaselineFlavor()} and overrides {@link #describe()}.
 *
 * <p>History: a previous {@code applyRegionAdjustment(String)} override (with the
 * Chablis rule) was removed on 2026-05-21. Region adjustment is now data-driven
 * via {@code data.RuleMatchEngine}.
 */
public class Chardonnay extends WhiteWine {

    public Chardonnay() {
        super();
        setGrapeVariety("Chardonnay");
    }

    public Chardonnay(String name, String producer, String region, int vintage) {
        super(name, producer, region, vintage, "Chardonnay");
    }

    /**
     * Chardonnay flavor baseline: fruitiness 6 / tannin 1 / acidity 7 / body 5 /
     * sweetness 4 / oak 5. A white wine has very low tannin and higher acidity.
     */
    @Override
    public FlavorProfile getBaselineFlavor() {
        return new FlavorProfile(6, 1, 7, 5, 4, 5);
    }

    @Override
    public String describe() {
        return super.describe()
                + " - Chardonnay: versatile in style, from crisp and mineral to rich and oaky.";
    }
}
