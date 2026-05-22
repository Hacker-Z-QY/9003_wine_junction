package com.example.a9003_wine_junction.ai;

import com.example.a9003_wine_junction.model.FlavorProfile;

import java.util.Collections;
import java.util.List;

/**
 * Immutable result of the one-shot Gemini "identify + estimate" call: the wine's
 * identity (name / producer / grape / region / vintage) together with the 6-dim
 * flavor, keywords and a tasting note.
 *
 * <p>OOP role: a pure value object produced by {@link GeminiResponseParser}. It is
 * deliberately independent of the {@code model}/{@code data} layers (no
 * {@code WineFactory}, no {@code Wine}) so the {@code ai} package stays free of
 * Module 2 dependencies; the caller maps it into a {@code WineLabel} where needed.
 */
public final class AiWineAnalysis {

    private final String name;
    private final String producer;
    private final String grapeVariety;
    private final String region;
    private final int vintage;

    private final int fruitiness;
    private final int tannin;
    private final int acidity;
    private final int body;
    private final int sweetness;
    private final int oak;

    private final List<String> keywords;
    private final String tastingNote;

    public AiWineAnalysis(String name, String producer, String grapeVariety,
                          String region, int vintage,
                          int fruitiness, int tannin, int acidity, int body,
                          int sweetness, int oak,
                          List<String> keywords, String tastingNote) {
        this.name = nz(name);
        this.producer = nz(producer);
        this.grapeVariety = nz(grapeVariety);
        this.region = nz(region);
        this.vintage = vintage;
        this.fruitiness = fruitiness;
        this.tannin = tannin;
        this.acidity = acidity;
        this.body = body;
        this.sweetness = sweetness;
        this.oak = oak;
        this.keywords = keywords == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(keywords);
        this.tastingNote = nz(tastingNote);
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    /** Builds a {@link FlavorProfile}; out-of-range values are clamped by it. */
    public FlavorProfile toFlavorProfile() {
        return new FlavorProfile(fruitiness, tannin, acidity, body, sweetness, oak);
    }

    public String getName() { return name; }

    public String getProducer() { return producer; }

    public String getGrapeVariety() { return grapeVariety; }

    public String getRegion() { return region; }

    public int getVintage() { return vintage; }

    public List<String> getKeywords() { return keywords; }

    public String getTastingNote() { return tastingNote; }

    @Override
    public String toString() {
        return "AiWineAnalysis{" + vintage + " " + name + " (" + grapeVariety
                + ", " + region + "), " + toFlavorProfile()
                + ", keywords=" + keywords + "}";
    }
}
