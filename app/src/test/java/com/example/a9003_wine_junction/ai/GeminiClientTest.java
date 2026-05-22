package com.example.a9003_wine_junction.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.Test;

/**
 * Unit tests for {@link GeminiClient#buildRequestBody(String)} -- the request JSON
 * shape, verified without any network call.
 */
public class GeminiClientTest {

    @Test
    public void buildRequestBody_hasContentsAndJsonMimeType() {
        String body = GeminiClient.buildRequestBody("hello prompt");
        JsonObject root = JsonParser.parseString(body).getAsJsonObject();

        String text = root.getAsJsonArray("contents")
                .get(0).getAsJsonObject()
                .getAsJsonArray("parts")
                .get(0).getAsJsonObject()
                .get("text").getAsString();
        assertEquals("hello prompt", text);

        String mime = root.getAsJsonObject("generationConfig")
                .get("responseMimeType").getAsString();
        assertEquals("application/json", mime);
    }

    @Test
    public void buildRequestBody_escapesSpecialCharacters() {
        // A prompt with quotes / newlines must still yield valid JSON.
        String body = GeminiClient.buildRequestBody("line1 \"q\"\nline2");
        JsonObject root = JsonParser.parseString(body).getAsJsonObject();
        String text = root.getAsJsonArray("contents")
                .get(0).getAsJsonObject()
                .getAsJsonArray("parts")
                .get(0).getAsJsonObject()
                .get("text").getAsString();
        assertTrue(text.contains("line1"));
        assertTrue(text.contains("line2"));
    }

    @Test
    public void buildRequestBody_nullPrompt_isEmptyString() {
        String body = GeminiClient.buildRequestBody(null);
        JsonObject root = JsonParser.parseString(body).getAsJsonObject();
        String text = root.getAsJsonArray("contents")
                .get(0).getAsJsonObject()
                .getAsJsonArray("parts")
                .get(0).getAsJsonObject()
                .get("text").getAsString();
        assertEquals("", text);
    }

    @Test
    public void buildRequestBody_withImage_addsInlineDataPart() {
        String body = GeminiClient.buildRequestBody("look at this", "QUJD", "image/jpeg");
        JsonArray parts = JsonParser.parseString(body).getAsJsonObject()
                .getAsJsonArray("contents")
                .get(0).getAsJsonObject()
                .getAsJsonArray("parts");
        assertEquals(2, parts.size());
        JsonObject inline = parts.get(1).getAsJsonObject().getAsJsonObject("inline_data");
        assertEquals("image/jpeg", inline.get("mime_type").getAsString());
        assertEquals("QUJD", inline.get("data").getAsString());
    }

    @Test
    public void buildRequestBody_noImage_hasSingleTextPart() {
        JsonArray parts = JsonParser.parseString(GeminiClient.buildRequestBody("text only"))
                .getAsJsonObject()
                .getAsJsonArray("contents")
                .get(0).getAsJsonObject()
                .getAsJsonArray("parts");
        assertEquals(1, parts.size());
    }
}
