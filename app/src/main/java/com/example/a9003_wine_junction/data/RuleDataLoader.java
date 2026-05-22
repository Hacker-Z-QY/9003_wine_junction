package com.example.a9003_wine_junction.data;

import android.content.Context;
import android.content.res.AssetManager;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Loads {@link RuleData} from various sources. All IO concerns live here so
 * {@link RuleMatchEngine} can stay pure and unit-testable on the JVM.
 *
 * <p>OOP role: an IO boundary. Three loaders are offered:
 * <ul>
 *   <li>{@link #fromAssets(Context)} -- production path, reads the two JSON
 *       files bundled in {@code app/src/main/assets/};</li>
 *   <li>{@link #fromJsonStrings(String, String)} -- test path, accepts JSON
 *       directly as strings (no Android Context needed);</li>
 *   <li>{@link #fromReaders(Reader, Reader)} -- low-level path used by the two
 *       above.</li>
 * </ul>
 */
public final class RuleDataLoader {

    private static final String GRAPE_BASELINE_ASSET = "grape_baseline.json";
    private static final String REGION_OVERRIDES_ASSET = "region_overrides.json";

    private RuleDataLoader() {
        // utility class, no instances
    }

    /** Loads from the two JSON files bundled in {@code assets/}. */
    public static RuleData fromAssets(Context context) throws IOException {
        AssetManager am = context.getAssets();
        try (Reader baselineR = new InputStreamReader(
                     am.open(GRAPE_BASELINE_ASSET), StandardCharsets.UTF_8);
             Reader overridesR = new InputStreamReader(
                     am.open(REGION_OVERRIDES_ASSET), StandardCharsets.UTF_8)) {
            return fromReaders(baselineR, overridesR);
        }
    }

    /** Loads from raw JSON strings -- intended for unit tests. */
    public static RuleData fromJsonStrings(String grapeBaselineJson,
                                           String regionOverridesJson) {
        return fromReaders(
                new StringReader(grapeBaselineJson),
                new StringReader(regionOverridesJson));
    }

    /** Low-level reader-based load; the two readers may stay closed by the caller. */
    public static RuleData fromReaders(Reader grapeBaselineReader,
                                       Reader regionOverridesReader) {
        Gson gson = new Gson();

        Type baselineMapType = new TypeToken<Map<String, RuleData.GrapeBaseline>>(){}.getType();
        Type overridesMapType =
                new TypeToken<Map<String, Map<String, RuleData.RegionOverride>>>(){}.getType();

        Map<String, RuleData.GrapeBaseline> baselines =
                gson.fromJson(grapeBaselineReader, baselineMapType);
        Map<String, Map<String, RuleData.RegionOverride>> overrides =
                gson.fromJson(regionOverridesReader, overridesMapType);

        return new RuleData(baselines, overrides);
    }
}
