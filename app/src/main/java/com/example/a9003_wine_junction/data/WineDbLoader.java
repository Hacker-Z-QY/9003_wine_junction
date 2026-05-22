package com.example.a9003_wine_junction.data;

import android.content.Context;

import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.TrustLevel;
import com.example.a9003_wine_junction.model.Wine;
import com.example.a9003_wine_junction.model.WineLabel;
import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Loads the curated wine library (Layer 1 exact-match source) from
 * {@code assets/wine_db.json}.
 *
 * <p>OOP role: an IO boundary, mirroring {@link RuleDataLoader}. All JSON / asset
 * concerns live here, so {@link WineRepositoryImpl} can stay pure logic and be
 * unit-tested on a plain JVM. Three entry points are offered:
 * <ul>
 *   <li>{@link #fromAssets(Context)} -- production path, reads the bundled asset;</li>
 *   <li>{@link #fromJson(String)} -- test path, accepts JSON as a string;</li>
 *   <li>{@link #fromReader(Reader)} -- low-level path used by the two above.</li>
 * </ul>
 *
 * <p>Each JSON entry is mapped to a {@link WineLabel} whose {@code wine} is the
 * concrete subclass chosen by {@link WineFactory}. Because curated entries are not
 * scans, their {@code timestamp} is 0 and {@code rawOcrText} is null. Entries with
 * an unknown grape variety are skipped (defensive load) rather than aborting the
 * whole file. The {@code flavorProfile} in the JSON is the authoritative curated
 * flavor and takes precedence over the subclass baseline.
 */
public final class WineDbLoader {

    private static final String WINE_DB_ASSET = "wine_db.json";

    private WineDbLoader() {
        // utility class, no instances
    }

    /** Loads the curated library from {@code assets/wine_db.json}. */
    public static List<WineLabel> fromAssets(Context context) throws IOException {
        return fromAssets(context, WINE_DB_ASSET);
    }

    /** Loads any wine library from a specified asset file. */
    public static List<WineLabel> fromAssets(Context context, String assetPath) throws IOException {
        try (Reader reader = new InputStreamReader(
                context.getAssets().open(assetPath), StandardCharsets.UTF_8)) {
            return fromReader(reader);
        }
    }

    /** Loads from a raw JSON string -- intended for unit tests. */
    public static List<WineLabel> fromJson(String json) {
        return fromReader(new StringReader(json));
    }

    /** Low-level reader-based load; the reader may be closed by the caller. */
    public static List<WineLabel> fromReader(Reader reader) {
        Gson gson = new Gson();
        WineDbFile file = gson.fromJson(reader, WineDbFile.class);

        List<WineLabel> labels = new ArrayList<>();
        if (file == null || file.wines == null) {
            return labels;
        }
        for (Entry entry : file.wines) {
            WineLabel label = toWineLabel(entry);
            if (label != null) {
                labels.add(label);
            }
        }
        return labels;
    }

    /** Maps one JSON entry to a WineLabel; returns null for unknown grapes. */
    private static WineLabel toWineLabel(Entry entry) {
        if (entry == null) {
            return null;
        }
        Wine wine = WineFactory.create(
                entry.grapeVariety, entry.name, entry.producer, entry.region, entry.vintage);
        if (wine == null) {
            // Unknown grape variety -- skip defensively so one bad row does not
            // break the whole library.
            return null;
        }
        FlavorProfile flavor = entry.flavorProfile == null
                ? new FlavorProfile()
                : entry.flavorProfile.toFlavorProfile();
        TrustLevel trust = parseTrustLevel(entry.trustLevel);
        // Curated entries are not scans: timestamp 0, no raw OCR text.
        return new WineLabel(wine, flavor, trust, 0L, null);
    }

    /** Parses a trust-level name, defaulting to CURATED for the curated library. */
    private static TrustLevel parseTrustLevel(String name) {
        if (name == null) {
            return TrustLevel.CURATED;
        }
        try {
            return TrustLevel.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return TrustLevel.CURATED;
        }
    }

    // ---- Gson POJOs mirroring assets/wine_db.json (populated by reflection) ----

    /** Top-level shape of wine_db.json (the {@code _meta} block is ignored). */
    private static final class WineDbFile {
        private List<Entry> wines;
    }

    /** One element of the {@code wines} array. */
    private static final class Entry {
        private String name;
        private String producer;
        private String region;
        private int vintage;
        private String grapeVariety;
        private FlavorJson flavorProfile;
        private String trustLevel;
    }

    /** The {@code flavorProfile} object inside each entry. */
    private static final class FlavorJson {
        private int fruitiness;
        private int tannin;
        private int acidity;
        private int body;
        private int sweetness;
        private int oak;

        FlavorProfile toFlavorProfile() {
            return new FlavorProfile(fruitiness, tannin, acidity, body, sweetness, oak);
        }
    }
}
