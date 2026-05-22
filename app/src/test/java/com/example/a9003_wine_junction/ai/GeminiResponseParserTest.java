package com.example.a9003_wine_junction.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.example.a9003_wine_junction.model.FlavorProfile;

import org.junit.Test;

/**
 * Unit tests for {@link GeminiResponseParser}: it extracts the candidate text,
 * parses the inner strict JSON, tolerates markdown fences, and throws on malformed
 * structure.
 */
public class GeminiResponseParserTest {

    /** Wraps an inner JSON string into a Gemini response envelope. */
    private static String envelope(String innerTextJson) {
        // The inner JSON is itself a JSON-encoded string inside "text".
        String escaped = innerTextJson.replace("\\", "\\\\").replace("\"", "\\\"");
        return "{ \"candidates\": [ { \"content\": { \"parts\": [ { \"text\": \""
                + escaped + "\" } ] } } ] }";
    }

    private static final String INNER =
            "{ \"fruitiness\": 9, \"tannin\": 8, \"acidity\": 6, \"body\": 9,"
          + " \"sweetness\": 4, \"oak\": 7,"
          + " \"keywords\": [\"blackcurrant\", \"mocha\"],"
          + " \"tastingNote\": \"Rich and structured.\" }";

    @Test
    public void parse_extractsFlavorKeywordsAndNote() {
        AiFlavorResult result = GeminiResponseParser.parse(envelope(INNER));

        assertEquals(new FlavorProfile(9, 8, 6, 9, 4, 7), result.toFlavorProfile());
        assertEquals(2, result.getKeywords().size());
        assertTrue(result.getKeywords().contains("blackcurrant"));
        assertEquals("Rich and structured.", result.getTastingNote());
    }

    @Test
    public void parse_stripsMarkdownFences() {
        String fenced = "```json\n" + INNER + "\n```";
        AiFlavorResult result = GeminiResponseParser.parse(envelope(fenced));
        assertEquals(new FlavorProfile(9, 8, 6, 9, 4, 7), result.toFlavorProfile());
    }

    @Test
    public void parse_emptyResponse_throws() {
        assertThrows(() -> GeminiResponseParser.parse(""));
        assertThrows(() -> GeminiResponseParser.parse(null));
    }

    @Test
    public void parse_noCandidates_throws() {
        assertThrows(() -> GeminiResponseParser.parse("{ \"candidates\": [] }"));
    }

    @Test
    public void parse_innerNotJson_throws() {
        assertThrows(() -> GeminiResponseParser.parse(envelope("not json at all")));
    }

    private static final String INNER_ANALYSIS =
            "{ \"name\": \"Penfolds Grange\", \"producer\": \"Penfolds\","
          + " \"grapeVariety\": \"Shiraz\", \"region\": \"Barossa Valley\","
          + " \"vintage\": 2018,"
          + " \"fruitiness\": 9, \"tannin\": 9, \"acidity\": 6, \"body\": 10,"
          + " \"sweetness\": 4, \"oak\": 9,"
          + " \"keywords\": [\"blackcurrant\"], \"tastingNote\": \"Iconic.\" }";

    @Test
    public void parseAnalysis_extractsIdentityAndFlavor() {
        AiWineAnalysis a = GeminiResponseParser.parseAnalysis(envelope(INNER_ANALYSIS));
        assertEquals("Penfolds Grange", a.getName());
        assertEquals("Penfolds", a.getProducer());
        assertEquals("Shiraz", a.getGrapeVariety());
        assertEquals("Barossa Valley", a.getRegion());
        assertEquals(2018, a.getVintage());
        assertEquals(new FlavorProfile(9, 9, 6, 10, 4, 9), a.toFlavorProfile());
        assertEquals("Iconic.", a.getTastingNote());
    }

    @Test
    public void parseAnalysis_stripsFences() {
        String fenced = "```json\n" + INNER_ANALYSIS + "\n```";
        AiWineAnalysis a = GeminiResponseParser.parseAnalysis(envelope(fenced));
        assertEquals("Shiraz", a.getGrapeVariety());
    }

    @Test
    public void parseAnalysis_malformed_throws() {
        assertThrows(() -> GeminiResponseParser.parseAnalysis(envelope("nope")));
        assertThrows(() -> GeminiResponseParser.parseAnalysis("{ \"candidates\": [] }"));
    }

    @Test
    public void parseOcr_extractsTextField() {
        String inner = "{ \"text\": \"PENFOLDS GRANGE 2018\" }";
        assertEquals("PENFOLDS GRANGE 2018",
                GeminiResponseParser.parseOcr(envelope(inner)));
    }

    @Test
    public void parseOcr_malformedInner_throws() {
        assertThrows(() -> GeminiResponseParser.parseOcr(envelope("not json")));
    }

    private static void assertThrows(Runnable r) {
        try {
            r.run();
            fail("expected AiResponseException");
        } catch (GeminiResponseParser.AiResponseException expected) {
            // ok
        }
    }
}
