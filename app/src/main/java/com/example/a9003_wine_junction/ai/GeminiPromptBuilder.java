package com.example.a9003_wine_junction.ai;

import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.Wine;
import com.example.a9003_wine_junction.model.WineLabel;

/**
 * Builds the text prompt sent to Gemini for Layer 3 enhancement.
 *
 * <p>OOP role: a pure helper with no IO, so the exact prompt wording can be unit
 * tested. {@link GeminiClient} wraps the returned text into the HTTP request body;
 * {@link GeminiResponseParser} parses the model's reply back. The prompt feeds the
 * model the raw OCR text plus the Layer 1/2 draft and demands a <b>strict JSON</b>
 * object so the response is machine-parseable.
 */
public final class GeminiPromptBuilder {

    private GeminiPromptBuilder() {
        // utility class
    }

    /**
     * Builds the prompt for one enrichment call.
     *
     * @param rawText the raw OCR text from the label (null treated as empty)
     * @param draft   the Layer 1/2 draft label (may be null / partially filled)
     * @return the prompt text to send to the model
     */
    public static String build(String rawText, WineLabel draft) {
        String safeRaw = rawText == null ? "" : rawText.trim();

        StringBuilder sb = new StringBuilder();
        sb.append("You are a professional wine taster. Analyse a wine from its label ")
          .append("text and refine the draft flavour analysis.\n\n");

        sb.append("Known draft (from local rules, may be incomplete):\n");
        appendDraft(sb, draft);
        sb.append('\n');

        sb.append("Raw OCR text from the label:\n\"\"\"\n")
          .append(safeRaw)
          .append("\n\"\"\"\n\n");

        sb.append("Return ONLY a strict JSON object, no markdown, no commentary, ")
          .append("with exactly these keys:\n")
          .append("{\n")
          .append("  \"fruitiness\": integer 0-10,\n")
          .append("  \"tannin\": integer 0-10,\n")
          .append("  \"acidity\": integer 0-10,\n")
          .append("  \"body\": integer 0-10,\n")
          .append("  \"sweetness\": integer 0-10,\n")
          .append("  \"oak\": integer 0-10,\n")
          .append("  \"keywords\": array of up to 6 short flavour descriptors,\n")
          .append("  \"tastingNote\": one or two sentences\n")
          .append("}\n")
          .append("All six numeric dimensions are required and must be integers in [0, 10].");

        return sb.toString();
    }

    /**
     * Builds a one-shot "identify everything" prompt for the demo path: Gemini
     * receives the full raw OCR text and is asked to both identify the wine
     * (name / producer / grape / region / vintage) and estimate its flavour, all in
     * one strict-JSON object. This skips the local Layer 1/2 parsing entirely.
     *
     * @param rawOcrText the full OCR text from the label (null treated as empty)
     * @return the prompt text to send to the model
     */
    public static String buildIdentify(String rawOcrText) {
        String safeRaw = rawOcrText == null ? "" : rawOcrText.trim();

        StringBuilder sb = new StringBuilder();
        sb.append("You are a professional sommelier and an expert at reading messy ")
          .append("wine-label OCR text. Identify the wine and estimate its flavour ")
          .append("from the text below.\n\n");

        sb.append("Raw OCR text from the label:\n\"\"\"\n")
          .append(safeRaw)
          .append("\n\"\"\"\n\n");

        sb.append("Determine the wine name, producer, grape variety, region and ")
          .append("vintage. Prefer the grape names \"Shiraz\", \"Cabernet Sauvignon\" ")
          .append("or \"Chardonnay\" when they fit; otherwise give your best guess. ")
          .append("Then estimate the six flavour dimensions on a 0-10 scale.\n\n");

        appendStandardJsonSchema(sb);
        return sb.toString();
    }

    /**
     * Builds a multimodal "identify from image" prompt: Gemini reads the label
     * directly from the attached image (catching stylised brand names that OCR
     * misses), with the OCR text as an optional hint.
     *
     * @param ocrText optional OCR text to include as a hint (may be null/empty)
     * @return the prompt text to send alongside the image
     */
    public static String buildIdentifyFromImage(String ocrText) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are a professional sommelier. The attached image is a wine ")
          .append("label. Read it directly from the image -- including stylised or ")
          .append("decorative brand names that OCR often misses -- and identify the ")
          .append("wine.\n\n");

        String safeRaw = ocrText == null ? "" : ocrText.trim();
        if (!safeRaw.isEmpty()) {
            sb.append("OCR text (may be incomplete; use only as a hint):\n\"\"\"\n")
              .append(safeRaw)
              .append("\n\"\"\"\n\n");
        }

        sb.append("Determine the wine name, producer, grape variety, region and ")
          .append("vintage. Prefer the grape names \"Shiraz\", \"Cabernet Sauvignon\" ")
          .append("or \"Chardonnay\" when they fit; otherwise give your best guess. ")
          .append("Then estimate the six flavour dimensions on a 0-10 scale.\n\n");

        appendStandardJsonSchema(sb);
        return sb.toString();
    }

    /**
     * Builds an OCR prompt: ask Gemini to transcribe all text from the label image
     * (including stylised brand names) and return it as strict JSON {@code {"text": ...}}.
     * Using Gemini as the OCR engine reads decorative fonts that ML Kit misses.
     */
    public static String buildOcr() {
        return "You are an OCR engine for wine labels. Read ALL text visible in the "
                + "attached image, including stylised or decorative brand names. "
                + "Return ONLY strict JSON, no markdown, no commentary, of the form "
                + "{\"text\": \"<all label text, keep line breaks as \\n>\"}.";
    }

    /** Appends the shared strict-JSON output contract used by both identify prompts. */
    private static void appendStandardJsonSchema(StringBuilder sb) {
        sb.append("Return ONLY a strict JSON object, no markdown, no commentary, ")
          .append("with exactly these keys:\n")
          .append("{\n")
          .append("  \"name\": string,\n")
          .append("  \"producer\": string,\n")
          .append("  \"grapeVariety\": string,\n")
          .append("  \"region\": string,\n")
          .append("  \"vintage\": integer (4-digit year, 0 if unknown),\n")
          .append("  \"fruitiness\": integer 0-10,\n")
          .append("  \"tannin\": integer 0-10,\n")
          .append("  \"acidity\": integer 0-10,\n")
          .append("  \"body\": integer 0-10,\n")
          .append("  \"sweetness\": integer 0-10,\n")
          .append("  \"oak\": integer 0-10,\n")
          .append("  \"keywords\": array of up to 6 short flavour descriptors,\n")
          .append("  \"tastingNote\": one or two sentences\n")
          .append("}\n")
          .append("Use an empty string or 0 for any field you cannot determine. ")
          .append("All six numeric dimensions are required integers in [0, 10].");
    }

    /** Appends the draft's known fields, or a placeholder when unavailable. */
    private static void appendDraft(StringBuilder sb, WineLabel draft) {
        Wine wine = draft == null ? null : draft.getWine();
        if (wine != null) {
            sb.append("- grape: ").append(nullToUnknown(wine.getGrapeVariety())).append('\n');
            sb.append("- region: ").append(nullToUnknown(wine.getRegion())).append('\n');
            sb.append("- vintage: ")
              .append(wine.getVintage() > 0 ? wine.getVintage() : "unknown").append('\n');
        } else {
            sb.append("- grape: unknown\n- region: unknown\n- vintage: unknown\n");
        }

        FlavorProfile fp = draft == null ? null : draft.getFlavorProfile();
        if (fp != null) {
            sb.append("- draft flavour (0-10): fruitiness ").append(fp.getFruitiness())
              .append(", tannin ").append(fp.getTannin())
              .append(", acidity ").append(fp.getAcidity())
              .append(", body ").append(fp.getBody())
              .append(", sweetness ").append(fp.getSweetness())
              .append(", oak ").append(fp.getOak()).append('\n');
        }
    }

    private static String nullToUnknown(String value) {
        return value == null || value.trim().isEmpty() ? "unknown" : value;
    }
}
