package com.example.a9003_wine_junction.data;

import com.example.a9003_wine_junction.model.CabernetSauvignon;
import com.example.a9003_wine_junction.model.Chardonnay;
import com.example.a9003_wine_junction.model.Shiraz;
import com.example.a9003_wine_junction.model.Wine;

import java.util.Locale;

/**
 * Builds a concrete {@link Wine} subclass from a grape-variety string.
 *
 * <p>OOP role: a small factory that owns the single mapping from "grape name" to
 * the matching concrete class ({@link Shiraz} / {@link CabernetSauvignon} /
 * {@link Chardonnay}). It is shared by {@link WineDbLoader} (loading the curated
 * library) and {@link HistoryStore} (rebuilding persisted history), so the rule
 * lives in exactly one place.
 *
 * <p>The lookup is <b>case-insensitive</b> and accepts the common "Syrah" synonym
 * for Shiraz. An unknown grape returns {@code null} so callers can decide whether
 * to skip the entry or fail -- this layer never throws on bad data.
 */
public final class WineFactory {

    private WineFactory() {
        // utility class, no instances
    }

    /**
     * Creates a concrete wine for the given grape variety.
     *
     * @param grapeVariety grape name (case-insensitive); may be null
     * @param name         wine name
     * @param producer     producer / winery
     * @param region       region
     * @param vintage      vintage year
     * @return a concrete {@link Wine}, or {@code null} if the grape is unknown
     */
    public static Wine create(String grapeVariety, String name, String producer,
                              String region, int vintage) {
        if (grapeVariety == null) {
            return null;
        }
        String g = grapeVariety.trim().toLowerCase(Locale.ROOT);
        switch (g) {
            case "shiraz":
            case "syrah":
                return new Shiraz(name, producer, region, vintage);
            case "cabernet sauvignon":
            case "cabernet":
                return new CabernetSauvignon(name, producer, region, vintage);
            case "chardonnay":
                return new Chardonnay(name, producer, region, vintage);
            default:
                return null;
        }
    }
}
