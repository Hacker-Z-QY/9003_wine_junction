package com.example.a9003_wine_junction.ai;

import static org.junit.Assert.assertTrue;

import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.Shiraz;
import com.example.a9003_wine_junction.model.TrustLevel;
import com.example.a9003_wine_junction.model.WineLabel;

import org.junit.Test;

/**
 * Unit tests for {@link GeminiPromptBuilder}: the prompt carries the draft fields
 * and the strict-JSON schema instruction, and it tolerates null inputs.
 */
public class GeminiPromptBuilderTest {

    private static WineLabel draft() {
        WineLabel label = new WineLabel(
                new Shiraz("Penfolds Grange", "Penfolds", "Barossa Valley", 2018),
                new FlavorProfile(8, 7, 5, 8, 4, 6),
                TrustLevel.RULE_BASED, 0L, null);
        return label;
    }

    @Test
    public void build_includesDraftFields() {
        String prompt = GeminiPromptBuilder.build("PENFOLDS GRANGE 2018", draft());
        assertTrue(prompt.contains("Shiraz"));
        assertTrue(prompt.contains("Barossa Valley"));
        assertTrue(prompt.contains("2018"));
        assertTrue(prompt.contains("PENFOLDS GRANGE 2018"));
    }

    @Test
    public void build_demandsStrictJsonSchema() {
        String prompt = GeminiPromptBuilder.build("text", draft());
        assertTrue(prompt.contains("strict JSON"));
        for (String key : new String[]{
                "fruitiness", "tannin", "acidity", "body", "sweetness", "oak",
                "keywords", "tastingNote"}) {
            assertTrue("prompt should mention " + key, prompt.contains(key));
        }
    }

    @Test
    public void build_nullInputs_doNotThrow() {
        String prompt = GeminiPromptBuilder.build(null, null);
        assertTrue(prompt.contains("unknown"));
        assertTrue(prompt.contains("tastingNote"));
    }

    @Test
    public void buildIdentify_includesRawTextAndFullSchema() {
        String prompt = GeminiPromptBuilder.buildIdentify("PENFOLDS GRANGE SHIRAZ 2018");
        assertTrue(prompt.contains("PENFOLDS GRANGE SHIRAZ 2018"));
        for (String key : new String[]{
                "name", "producer", "grapeVariety", "region", "vintage",
                "fruitiness", "tannin", "acidity", "body", "sweetness", "oak",
                "keywords", "tastingNote"}) {
            assertTrue("identify prompt should mention " + key, prompt.contains(key));
        }
    }

    @Test
    public void buildIdentifyFromImage_mentionsImageSchemaAndOcrHint() {
        String prompt = GeminiPromptBuilder.buildIdentifyFromImage("PENFOLDS 2018");
        assertTrue(prompt.toLowerCase().contains("image"));
        assertTrue(prompt.contains("PENFOLDS 2018"));
        for (String key : new String[]{
                "name", "producer", "grapeVariety", "region", "vintage", "tastingNote"}) {
            assertTrue("image prompt should mention " + key, prompt.contains(key));
        }
    }

    @Test
    public void buildIdentifyFromImage_nullOcr_doesNotThrow() {
        assertTrue(GeminiPromptBuilder.buildIdentifyFromImage(null).contains("strict JSON"));
    }

    @Test
    public void buildIdentify_nullText_doesNotThrow() {
        assertTrue(GeminiPromptBuilder.buildIdentify(null).contains("strict JSON"));
    }

    @Test
    public void buildOcr_asksForJsonTextField() {
        String prompt = GeminiPromptBuilder.buildOcr();
        assertTrue(prompt.toLowerCase().contains("ocr"));
        assertTrue(prompt.toLowerCase().contains("json"));
        assertTrue(prompt.contains("text"));
    }
}
