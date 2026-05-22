package com.example.a9003_wine_junction.demo;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Demo-only helper that pulls a grape variety, region and vintage out of raw OCR
 * text with a simple keyword / regex scan.
 *
 * <p>This is throwaway glue for {@link PipelineDemoActivity} so the rest of the
 * pipeline (rule engine + repository) has structured input to work on. The real
 * app will get these fields from the AI layer (Module 3); this class is not part
 * of the production flow and is never unit-tested.
 */
final class DemoLabelParser {

    /** Longer names first so "Cabernet Sauvignon" wins over "Cabernet". */
    private static final String[] GRAPES = {
            "Cabernet Sauvignon", "Cabernet", "Shiraz", "Syrah", "Chardonnay"
    };

    private static final String[] REGIONS = {
            "Barossa Valley", "McLaren Vale", "Hunter Valley",
            "Coonawarra", "Margaret River", "Yarra Valley"
    };

    private static final Pattern YEAR = Pattern.compile("\\b(19|20)\\d{2}\\b");

    private DemoLabelParser() {
        // utility class
    }

    /** Parsed fields; any of them may be {@code null} / 0 when not detected. */
    static final class Parsed {
        final String grape;   // canonical grape name, or null
        final String region;  // region name, or null
        final int vintage;    // 4-digit year, or 0

        Parsed(String grape, String region, int vintage) {
            this.grape = grape;
            this.region = region;
            this.vintage = vintage;
        }
    }

    static Parsed parse(String rawText) {
        String text = rawText == null ? "" : rawText;
        String lower = text.toLowerCase(Locale.ROOT);

        String grape = null;
        for (String g : GRAPES) {
            if (lower.contains(g.toLowerCase(Locale.ROOT))) {
                grape = canonicalGrape(g);
                break;
            }
        }

        String region = null;
        for (String r : REGIONS) {
            if (lower.contains(r.toLowerCase(Locale.ROOT))) {
                region = r;
                break;
            }
        }

        return new Parsed(grape, region, findYear(text));
    }

    /** Maps detected synonyms to the canonical names used in the JSON rule data. */
    private static String canonicalGrape(String detected) {
        if (detected.equalsIgnoreCase("Syrah")) {
            return "Shiraz";
        }
        if (detected.equalsIgnoreCase("Cabernet")) {
            return "Cabernet Sauvignon";
        }
        return detected;
    }

    private static int findYear(String text) {
        Matcher m = YEAR.matcher(text);
        return m.find() ? Integer.parseInt(m.group()) : 0;
    }
}
