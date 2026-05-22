package com.example.a9003_wine_junction.data;

import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.TrustLevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Layer 2 rule-based flavor inference engine.
 *
 * <p>OOP role: a pure-logic service. Given a grape variety and (optional) region,
 * it looks up the baseline + region delta in the supplied {@link RuleData} and
 * produces an {@link InferredFlavor}. It does no IO and no Android calls -- all
 * IO happens in {@link RuleDataLoader}. This makes the engine fully
 * unit-testable on a plain JVM.
 *
 * <p><b>Composition rules</b> (mirrors the JSON contract documented in
 * {@code ARCHITECTURE.md} section 6):
 * <ol>
 *   <li>Look up the grape baseline. If absent, return {@code null} (unknown grape).</li>
 *   <li>Build a 6-dim {@link FlavorProfile} from the baseline {@code structure}.</li>
 *   <li>If a region is provided <i>and</i> a region x grape override exists,
 *       apply the {@code structureDelta} (per dimension), then replace the
 *       keyword list with the region's keywords.</li>
 *   <li>Otherwise keep the baseline keywords.</li>
 *   <li>Dimensions are clamped to [0, 10] automatically by FlavorProfile setters.</li>
 * </ol>
 * Region and grape name lookups are <b>case-insensitive</b>.
 */
public final class RuleMatchEngine {

    private final RuleData ruleData;

    public RuleMatchEngine(RuleData ruleData) {
        this.ruleData = Objects.requireNonNull(ruleData, "ruleData must not be null");
    }

    /**
     * Infers flavor for a grape variety + region combination.
     *
     * @param grapeVariety grape name (case-insensitive); may be null
     * @param region       region name (case-insensitive); may be null, meaning "unknown region"
     * @return an {@link InferredFlavor} with {@link TrustLevel#RULE_BASED}, or
     *         {@code null} if the grape is unknown
     */
    public InferredFlavor infer(String grapeVariety, String region) {
        if (grapeVariety == null) {
            return null;
        }
        RuleData.GrapeBaseline baseline =
                lookupCaseInsensitive(ruleData.getGrapeBaselines(), grapeVariety);
        if (baseline == null) {
            return null;
        }

        // Start from the baseline structure & keywords.
        FlavorProfile flavor = toFlavorProfile(baseline.getStructure());
        List<String> keywords = baseline.getFlavorKeywords() == null
                ? new ArrayList<>()
                : new ArrayList<>(baseline.getFlavorKeywords());

        // Apply region override if both the region exists and it has a grape entry.
        if (region != null) {
            Map<String, RuleData.RegionOverride> regionMap =
                    lookupCaseInsensitive(ruleData.getRegionOverrides(), region);
            if (regionMap != null) {
                RuleData.RegionOverride override =
                        lookupCaseInsensitive(regionMap, grapeVariety);
                if (override != null) {
                    applyDelta(flavor, override.getStructureDelta());
                    if (override.getFlavorKeywords() != null) {
                        keywords = new ArrayList<>(override.getFlavorKeywords());
                    }
                }
            }
        }

        return new InferredFlavor(flavor, keywords, TrustLevel.RULE_BASED);
    }

    /**
     * Builds a 6-dim FlavorProfile from a string-keyed map. Missing dimensions
     * default to 5 (the FlavorProfile mid-point), so partial rule data still
     * yields a valid object.
     */
    private static FlavorProfile toFlavorProfile(Map<String, Integer> structure) {
        if (structure == null) {
            return new FlavorProfile();
        }
        return new FlavorProfile(
                dim(structure, "fruitiness"),
                dim(structure, "tannin"),
                dim(structure, "acidity"),
                dim(structure, "body"),
                dim(structure, "sweetness"),
                dim(structure, "oak"));
    }

    /** Reads one dimension from a map, defaulting to 5 when absent. */
    private static int dim(Map<String, Integer> structure, String key) {
        Integer v = structure.get(key);
        return v == null ? 5 : v;
    }

    /**
     * Adds the given delta (per dimension) to the flavor profile. Setters on
     * FlavorProfile clamp to [0, 10], so overflow is impossible.
     */
    private static void applyDelta(FlavorProfile fp, Map<String, Integer> delta) {
        if (delta == null) {
            return;
        }
        if (delta.containsKey("fruitiness")) {
            fp.setFruitiness(fp.getFruitiness() + delta.get("fruitiness"));
        }
        if (delta.containsKey("tannin")) {
            fp.setTannin(fp.getTannin() + delta.get("tannin"));
        }
        if (delta.containsKey("acidity")) {
            fp.setAcidity(fp.getAcidity() + delta.get("acidity"));
        }
        if (delta.containsKey("body")) {
            fp.setBody(fp.getBody() + delta.get("body"));
        }
        if (delta.containsKey("sweetness")) {
            fp.setSweetness(fp.getSweetness() + delta.get("sweetness"));
        }
        if (delta.containsKey("oak")) {
            fp.setOak(fp.getOak() + delta.get("oak"));
        }
    }

    /**
     * Case-insensitive map lookup. The maps loaded from JSON keep their original
     * casing (e.g. "Barossa Valley", "Shiraz"), but user / OCR input is not
     * guaranteed to. Linear scan is fine for our small data size.
     */
    private static <V> V lookupCaseInsensitive(Map<String, V> map, String key) {
        if (map == null || key == null) {
            return null;
        }
        for (Map.Entry<String, V> entry : map.entrySet()) {
            if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(key)) {
                return entry.getValue();
            }
        }
        return null;
    }
}
