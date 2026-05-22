package com.example.a9003_wine_junction.data;

import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.TrustLevel;
import com.example.a9003_wine_junction.model.Wine;
import com.example.a9003_wine_junction.model.WineLabel;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Reads and writes the scan history as JSON on disk.
 *
 * <p>OOP role: an IO boundary for Module 2's history feature. It is intentionally
 * built on a plain {@link File} rather than an Android {@code Context}: the Android
 * caller passes {@code new File(context.getFilesDir(), "history.json")}, while unit
 * tests pass a temp file -- so this class (and {@link WineRepositoryImpl} on top of
 * it) is fully testable on a plain JVM.
 *
 * <p>{@link WineLabel#getWine()} is an abstract {@link Wine}, which Gson cannot
 * deserialize directly. To avoid a fragile polymorphic adapter, history is
 * persisted as a list of flat {@link HistoryEntry} DTOs; on load the concrete
 * subclass is rebuilt via {@link WineFactory}. A missing or corrupt file yields an
 * empty list rather than an error, so the home screen always has something to show.
 */
public final class HistoryStore {

    private final File file;
    private final Gson gson = new Gson();

    public HistoryStore(File file) {
        this.file = Objects.requireNonNull(file, "file must not be null");
    }

    /**
     * Loads all history records, sorted newest-first.
     *
     * @return the history list (empty when the file is missing or unreadable,
     *         never null)
     */
    public List<WineLabel> load() {
        List<WineLabel> labels = new ArrayList<>();
        if (!file.exists()) {
            return labels;
        }
        Type listType = new TypeToken<List<HistoryEntry>>() {}.getType();
        try (Reader reader = new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8)) {
            List<HistoryEntry> entries = gson.fromJson(reader, listType);
            if (entries == null) {
                return labels;
            }
            for (HistoryEntry entry : entries) {
                WineLabel label = entry.toWineLabel();
                if (label != null) {
                    labels.add(label);
                }
            }
        } catch (Exception e) {
            // Corrupt or unreadable file: degrade to an empty history rather than
            // crashing the app. WineLabel.compareTo handles the ordering below.
            return new ArrayList<>();
        }
        Collections.sort(labels); // newest-first (WineLabel sorts by timestamp desc)
        return labels;
    }

    /**
     * Overwrites the history file with the given labels.
     *
     * @param labels the records to persist (null is treated as empty)
     * @throws IOException if the file cannot be written
     */
    public void save(List<WineLabel> labels) throws IOException {
        List<HistoryEntry> entries = new ArrayList<>();
        if (labels != null) {
            for (WineLabel label : labels) {
                HistoryEntry entry = HistoryEntry.from(label);
                if (entry != null) {
                    entries.add(entry);
                }
            }
        }
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8)) {
            gson.toJson(entries, writer);
        }
    }

    /**
     * Flat, Gson-friendly representation of a {@link WineLabel}. Flattening the
     * wine and flavor fields sidesteps Gson's inability to (de)serialize the
     * abstract {@link Wine} type.
     */
    static final class HistoryEntry {
        private String name;
        private String producer;
        private String region;
        private int vintage;
        private String grapeVariety;
        private String trustLevel;
        private long timestamp;
        private String rawOcrText;

        private int fruitiness;
        private int tannin;
        private int acidity;
        private int body;
        private int sweetness;
        private int oak;

        /** Flattens a WineLabel; returns null if it has no wine to persist. */
        static HistoryEntry from(WineLabel label) {
            if (label == null || label.getWine() == null) {
                return null;
            }
            Wine wine = label.getWine();
            HistoryEntry entry = new HistoryEntry();
            entry.name = wine.getName();
            entry.producer = wine.getProducer();
            entry.region = wine.getRegion();
            entry.vintage = wine.getVintage();
            entry.grapeVariety = wine.getGrapeVariety();
            entry.trustLevel = label.getTrustLevel() == null
                    ? null : label.getTrustLevel().name();
            entry.timestamp = label.getTimestamp();
            entry.rawOcrText = label.getRawOcrText();

            FlavorProfile fp = label.getFlavorProfile() == null
                    ? new FlavorProfile() : label.getFlavorProfile();
            entry.fruitiness = fp.getFruitiness();
            entry.tannin = fp.getTannin();
            entry.acidity = fp.getAcidity();
            entry.body = fp.getBody();
            entry.sweetness = fp.getSweetness();
            entry.oak = fp.getOak();
            return entry;
        }

        /** Rebuilds a WineLabel; returns null if the grape can no longer be mapped. */
        WineLabel toWineLabel() {
            Wine wine = WineFactory.create(grapeVariety, name, producer, region, vintage);
            if (wine == null) {
                return null;
            }
            FlavorProfile fp =
                    new FlavorProfile(fruitiness, tannin, acidity, body, sweetness, oak);
            return new WineLabel(wine, fp, parseTrustLevel(trustLevel), timestamp, rawOcrText);
        }

        private static TrustLevel parseTrustLevel(String name) {
            if (name == null) {
                return TrustLevel.RULE_BASED;
            }
            try {
                return TrustLevel.valueOf(name.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                return TrustLevel.RULE_BASED;
            }
        }
    }
}
