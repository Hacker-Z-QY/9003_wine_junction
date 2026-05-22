package com.example.a9003_wine_junction.data;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * In-memory representation of the Layer 2 rule data loaded from
 * {@code assets/grape_baseline.json} + {@code assets/region_overrides.json}.
 *
 * <p>OOP role: an immutable data container (the result of loading). It is
 * deliberately decoupled from how it was loaded -- {@link RuleDataLoader} turns
 * JSON (or any reader) into this object, and {@link RuleMatchEngine} consumes
 * it. Tests can therefore construct {@code RuleData} directly, with no Android
 * dependency.
 *
 * <p>Note: the nested POJOs {@link GrapeBaseline} and {@link RegionOverride} are
 * populated by Gson via reflection, so their fields stay non-final and
 * package-private getters are provided for the engine to consume.
 */
public final class RuleData {

    /** Map: grape variety name -> baseline data. */
    private final Map<String, GrapeBaseline> grapeBaselines;

    /** Map: region name -> (grape variety name -> region override). */
    private final Map<String, Map<String, RegionOverride>> regionOverrides;

    public RuleData(Map<String, GrapeBaseline> grapeBaselines,
                    Map<String, Map<String, RegionOverride>> regionOverrides) {
        this.grapeBaselines = grapeBaselines == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(grapeBaselines);
        this.regionOverrides = regionOverrides == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(regionOverrides);
    }

    public Map<String, GrapeBaseline> getGrapeBaselines() {
        return grapeBaselines;
    }

    public Map<String, Map<String, RegionOverride>> getRegionOverrides() {
        return regionOverrides;
    }

    /**
     * One entry in {@code grape_baseline.json}.
     *
     * <p>Example:
     * <pre>{@code
     * "Shiraz": {
     *   "wineType": "RedWine",
     *   "structure": { "fruitiness": 8, "tannin": 7, ... },
     *   "flavorKeywords": ["blackcurrant", ...]
     * }
     * }</pre>
     */
    public static final class GrapeBaseline {
        private String wineType;
        private Map<String, Integer> structure;
        private List<String> flavorKeywords;

        public String getWineType() { return wineType; }

        public Map<String, Integer> getStructure() { return structure; }

        public List<String> getFlavorKeywords() { return flavorKeywords; }
    }

    /**
     * One entry in {@code region_overrides.json} (under {@code region -> grape}).
     *
     * <p>Example:
     * <pre>{@code
     * "Barossa Valley": {
     *   "Shiraz": {
     *     "structureDelta": { "fruitiness": 1, "tannin": 0, ... },
     *     "flavorKeywords": ["chocolate", "mocha", ...]
     *   }
     * }
     * }</pre>
     */
    public static final class RegionOverride {
        private Map<String, Integer> structureDelta;
        private List<String> flavorKeywords;

        public Map<String, Integer> getStructureDelta() { return structureDelta; }

        public List<String> getFlavorKeywords() { return flavorKeywords; }
    }
}
