package com.example.a9003_wine_junction.ai;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

/**
 * Parses the JSON returned by the Gemini {@code generateContent} endpoint into an
 * {@link AiFlavorResult}.
 *
 * <p>OOP role: a pure parser (no IO), so it is unit-testable on a plain JVM. The
 * response nests the model's answer at
 * {@code candidates[0].content.parts[0].text}; that inner text is itself the strict
 * JSON we asked the model for. The parser is defensive: it strips any stray
 * markdown ```json fences before parsing, and throws {@link AiResponseException}
 * for any structural problem so the caller can fall back to the Layer 2 result.
 */
public final class GeminiResponseParser {

    private static final Gson GSON = new Gson();

    private GeminiResponseParser() {
        // utility class
    }

    /** Thrown when the Gemini response cannot be turned into an {@link AiFlavorResult}. */
    public static final class AiResponseException extends RuntimeException {
        public AiResponseException(String message) {
            super(message);
        }

        public AiResponseException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Parses a full Gemini response body.
     *
     * @param responseJson the raw HTTP response body
     * @return the parsed flavor result
     * @throws AiResponseException if the structure or inner JSON is malformed
     */
    public static AiFlavorResult parse(String responseJson) {
        String innerJson = extractCandidateText(responseJson);
        return parsePayload(stripCodeFences(innerJson));
    }

    /**
     * Parses a full Gemini response from the one-shot "identify" prompt into an
     * {@link AiWineAnalysis} (identity + flavor).
     *
     * @param responseJson the raw HTTP response body
     * @return the parsed wine analysis
     * @throws AiResponseException if the structure or inner JSON is malformed
     */
    public static AiWineAnalysis parseAnalysis(String responseJson) {
        String innerJson = stripCodeFences(extractCandidateText(responseJson));
        AnalysisPayload payload;
        try {
            payload = GSON.fromJson(innerJson, AnalysisPayload.class);
        } catch (RuntimeException e) {
            throw new AiResponseException("inner JSON is not parseable", e);
        }
        if (payload == null) {
            throw new AiResponseException("inner JSON is empty");
        }
        return new AiWineAnalysis(
                payload.name, payload.producer, payload.grapeVariety,
                payload.region, payload.vintage,
                payload.fruitiness, payload.tannin, payload.acidity,
                payload.body, payload.sweetness, payload.oak,
                payload.keywords, payload.tastingNote);
    }

    /**
     * Parses an OCR response (the {@code {"text": ...}} JSON from
     * {@link GeminiPromptBuilder#buildOcr()}) into the raw label text.
     *
     * @param responseJson the raw HTTP response body
     * @return the transcribed label text (empty if the model returned none)
     * @throws AiResponseException if the structure is malformed
     */
    public static String parseOcr(String responseJson) {
        String inner = stripCodeFences(extractCandidateText(responseJson));
        try {
            JsonObject obj = JsonParser.parseString(inner).getAsJsonObject();
            JsonElement text = obj.get("text");
            return text == null ? "" : text.getAsString();
        } catch (AiResponseException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new AiResponseException("OCR JSON missing 'text'", e);
        }
    }

    /** Pulls candidates[0].content.parts[0].text out of the envelope. */
    private static String extractCandidateText(String responseJson) {
        if (responseJson == null || responseJson.trim().isEmpty()) {
            throw new AiResponseException("empty response");
        }
        try {
            JsonObject root = JsonParser.parseString(responseJson).getAsJsonObject();
            JsonArray candidates = root.getAsJsonArray("candidates");
            if (candidates == null || candidates.size() == 0) {
                throw new AiResponseException("response has no candidates");
            }
            JsonObject content = candidates.get(0).getAsJsonObject().getAsJsonObject("content");
            JsonArray parts = content == null ? null : content.getAsJsonArray("parts");
            if (parts == null || parts.size() == 0) {
                throw new AiResponseException("candidate has no content parts");
            }
            JsonElement text = parts.get(0).getAsJsonObject().get("text");
            if (text == null) {
                throw new AiResponseException("content part has no text");
            }
            return text.getAsString();
        } catch (AiResponseException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new AiResponseException("unexpected response envelope", e);
        }
    }

    /** Parses the inner strict-JSON flavor object. */
    private static AiFlavorResult parsePayload(String json) {
        Payload payload;
        try {
            payload = GSON.fromJson(json, Payload.class);
        } catch (RuntimeException e) {
            throw new AiResponseException("inner JSON is not parseable", e);
        }
        if (payload == null) {
            throw new AiResponseException("inner JSON is empty");
        }
        List<String> keywords = payload.keywords == null
                ? new ArrayList<>() : payload.keywords;
        return new AiFlavorResult(
                payload.fruitiness, payload.tannin, payload.acidity,
                payload.body, payload.sweetness, payload.oak,
                keywords, payload.tastingNote);
    }

    /** Removes a leading ```json / ``` fence and trailing ``` if the model added them. */
    private static String stripCodeFences(String text) {
        String t = text == null ? "" : text.trim();
        if (t.startsWith("```")) {
            int firstNewline = t.indexOf('\n');
            if (firstNewline >= 0) {
                t = t.substring(firstNewline + 1);
            }
            if (t.endsWith("```")) {
                t = t.substring(0, t.length() - 3);
            }
        }
        return t.trim();
    }

    /** Gson POJO mirroring the strict JSON the model is asked to produce. */
    private static final class Payload {
        int fruitiness;
        int tannin;
        int acidity;
        int body;
        int sweetness;
        int oak;
        List<String> keywords;
        String tastingNote;
    }

    /** Gson POJO for the richer one-shot "identify" JSON (identity + flavor). */
    private static final class AnalysisPayload {
        String name;
        String producer;
        String grapeVariety;
        String region;
        int vintage;
        int fruitiness;
        int tannin;
        int acidity;
        int body;
        int sweetness;
        int oak;
        List<String> keywords;
        String tastingNote;
    }
}
