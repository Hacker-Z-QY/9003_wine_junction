package com.example.a9003_wine_junction.ai;

import com.example.a9003_wine_junction.model.FlavorProfile;

import java.util.Collections;
import java.util.List;

/**
 * Immutable result of a Layer 3 (AI) enhancement: the refined 6-dim flavor, the
 * keyword list, and a short tasting note.
 *
 * <p>OOP role: a value object that decouples "what the model returned" from the
 * {@code WineLabel} the caller ultimately builds. {@link GeminiResponseParser}
 * produces it; {@code AiServiceImpl} turns it into an AI_ENHANCED {@code WineLabel}.
 */
public final class AiFlavorResult {

    private final int fruitiness;
    private final int tannin;
    private final int acidity;
    private final int body;
    private final int sweetness;
    private final int oak;
    private final List<String> keywords;
    private final String tastingNote;

    public AiFlavorResult(int fruitiness, int tannin, int acidity, int body,
                          int sweetness, int oak, List<String> keywords,
                          String tastingNote) {
        this.fruitiness = fruitiness;
        this.tannin = tannin;
        this.acidity = acidity;
        this.body = body;
        this.sweetness = sweetness;
        this.oak = oak;
        this.keywords = keywords == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(keywords);
        this.tastingNote = tastingNote == null ? "" : tastingNote;
    }

    /** Builds a {@link FlavorProfile}; out-of-range values are clamped by it. */
    public FlavorProfile toFlavorProfile() {
        return new FlavorProfile(fruitiness, tannin, acidity, body, sweetness, oak);
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public String getTastingNote() {
        return tastingNote;
    }

    @Override
    public String toString() {
        return "AiFlavorResult{" + toFlavorProfile()
                + ", keywords=" + keywords
                + ", note='" + tastingNote + "'}";
    }
}
