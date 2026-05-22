package com.example.a9003_wine_junction.demo;

import com.example.a9003_wine_junction.model.FlavorProfile;

import java.util.ArrayList;
import java.util.List;

/**
 * Plain handoff object carrying one analysed wine from {@link PipelineDemoActivity}
 * to {@link DemoResultActivity}.
 *
 * <p>Demo-only: it is passed through a static {@link #current} slot rather than
 * Intent extras to avoid making {@link FlavorProfile} parcelable. Both the AI path
 * and the local Layer 2 path fill the same shape, so the result screen does not
 * care where the data came from.
 */
final class DemoResult {

    /** The most recently produced result, read by DemoResultActivity on start. */
    static DemoResult current;

    String name = "";
    String producer = "";
    String grapeVariety = "";
    String region = "";
    int vintage = 0;

    FlavorProfile flavor = new FlavorProfile();
    List<String> keywords = new ArrayList<>();
    String tastingNote = "";

    /** "AI_ENHANCED" or "RULE_BASED" -- drives the star rating on screen. */
    String trust = "RULE_BASED";

    /** Pre-formatted Top-3 similar wines (already human-readable). */
    List<String> top3 = new ArrayList<>();

    String rawText = "";
}
