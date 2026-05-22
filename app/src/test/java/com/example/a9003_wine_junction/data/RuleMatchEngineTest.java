package com.example.a9003_wine_junction.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.TrustLevel;

import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for {@link RuleMatchEngine}.
 *
 * <p>The tests deliberately go through {@link RuleDataLoader#fromJsonStrings} so
 * we exercise both the JSON parsing path and the engine logic in one shot,
 * while staying entirely on the JVM (no Android Context needed).
 */
public class RuleMatchEngineTest {

    /** Two grapes: Shiraz and Chardonnay. Compact baseline JSON. */
    private static final String BASELINE_JSON =
            "{"
            + "  \"Shiraz\": {"
            + "    \"wineType\": \"RedWine\","
            + "    \"structure\": {\"fruitiness\": 8, \"tannin\": 7, \"acidity\": 5,"
            + "                    \"body\": 8, \"sweetness\": 3, \"oak\": 6},"
            + "    \"flavorKeywords\": [\"blackcurrant\", \"pepper\"]"
            + "  },"
            + "  \"Chardonnay\": {"
            + "    \"wineType\": \"WhiteWine\","
            + "    \"structure\": {\"fruitiness\": 6, \"tannin\": 1, \"acidity\": 7,"
            + "                    \"body\": 6, \"sweetness\": 3, \"oak\": 4},"
            + "    \"flavorKeywords\": [\"lemon\", \"apple\"]"
            + "  }"
            + "}";

    /**
     * Three region overrides:
     * - "Barossa Valley" -> Shiraz (real-shaped)
     * - "Yarra Valley" -> Chardonnay (real-shaped)
     * - "OverflowTest" -> Shiraz (deliberately huge delta to exercise clamping)
     */
    private static final String OVERRIDES_JSON =
            "{"
            + "  \"Barossa Valley\": {"
            + "    \"Shiraz\": {"
            + "      \"structureDelta\": {\"fruitiness\": 1, \"tannin\": 0, \"acidity\": 0,"
            + "                            \"body\": 1, \"sweetness\": 1, \"oak\": 1},"
            + "      \"flavorKeywords\": [\"chocolate\", \"vanilla\"]"
            + "    }"
            + "  },"
            + "  \"Yarra Valley\": {"
            + "    \"Chardonnay\": {"
            + "      \"structureDelta\": {\"fruitiness\": 0, \"tannin\": 0, \"acidity\": 1,"
            + "                            \"body\": -1, \"sweetness\": 0, \"oak\": -1},"
            + "      \"flavorKeywords\": [\"mineral\", \"citrus\"]"
            + "    }"
            + "  },"
            + "  \"OverflowTest\": {"
            + "    \"Shiraz\": {"
            + "      \"structureDelta\": {\"fruitiness\": 99, \"tannin\": -99, \"acidity\": 0,"
            + "                            \"body\": 0, \"sweetness\": 0, \"oak\": 0},"
            + "      \"flavorKeywords\": [\"extreme\"]"
            + "    }"
            + "  }"
            + "}";

    private RuleMatchEngine engine;

    @Before
    public void setUp() {
        RuleData data = RuleDataLoader.fromJsonStrings(BASELINE_JSON, OVERRIDES_JSON);
        engine = new RuleMatchEngine(data);
    }

    @Test
    public void infer_knownGrape_noRegion_returnsBaseline() {
        InferredFlavor result = engine.infer("Shiraz", null);
        assertNotNull(result);
        FlavorProfile fp = result.getFlavorProfile();
        assertEquals(8, fp.getFruitiness());
        assertEquals(7, fp.getTannin());
        assertEquals(5, fp.getAcidity());
        assertEquals(8, fp.getBody());
        assertEquals(3, fp.getSweetness());
        assertEquals(6, fp.getOak());
        assertEquals(2, result.getFlavorKeywords().size());
        assertTrue(result.getFlavorKeywords().contains("blackcurrant"));
        assertTrue(result.getFlavorKeywords().contains("pepper"));
    }

    @Test
    public void infer_regionOverride_appliesDeltaAndReplacesKeywords() {
        InferredFlavor result = engine.infer("Shiraz", "Barossa Valley");
        assertNotNull(result);
        FlavorProfile fp = result.getFlavorProfile();
        // baseline +1 fruitiness, +1 body, +1 sweetness, +1 oak; tannin / acidity untouched
        assertEquals(9, fp.getFruitiness());
        assertEquals(7, fp.getTannin());
        assertEquals(5, fp.getAcidity());
        assertEquals(9, fp.getBody());
        assertEquals(4, fp.getSweetness());
        assertEquals(7, fp.getOak());
        // Layer 1 keywords fully replace baseline keywords
        assertEquals(2, result.getFlavorKeywords().size());
        assertTrue(result.getFlavorKeywords().contains("chocolate"));
        assertTrue(result.getFlavorKeywords().contains("vanilla"));
        assertTrue("baseline keyword should NOT appear when region keywords win",
                !result.getFlavorKeywords().contains("blackcurrant"));
    }

    @Test
    public void infer_unknownGrape_returnsNull() {
        assertNull(engine.infer("Pinot Noir", "Barossa Valley"));
    }

    @Test
    public void infer_nullGrape_returnsNull() {
        assertNull(engine.infer(null, "Barossa Valley"));
    }

    @Test
    public void infer_unknownRegion_returnsBaseline() {
        InferredFlavor result = engine.infer("Shiraz", "Napa Valley");
        assertNotNull(result);
        // Baseline values, no delta applied
        assertEquals(8, result.getFlavorProfile().getFruitiness());
        assertEquals(8, result.getFlavorProfile().getBody());
        assertTrue(result.getFlavorKeywords().contains("blackcurrant"));
    }

    @Test
    public void infer_regionExistsButGrapeNotInIt_returnsBaseline() {
        // Barossa Valley has Shiraz override but no Chardonnay override.
        // Asking Chardonnay + Barossa Valley should fall back to Chardonnay baseline.
        InferredFlavor result = engine.infer("Chardonnay", "Barossa Valley");
        assertNotNull(result);
        // Chardonnay baseline: fruitiness 6, body 6, oak 4
        assertEquals(6, result.getFlavorProfile().getFruitiness());
        assertEquals(6, result.getFlavorProfile().getBody());
        assertEquals(4, result.getFlavorProfile().getOak());
        assertTrue(result.getFlavorKeywords().contains("lemon"));
    }

    @Test
    public void infer_nullRegion_returnsBaseline() {
        InferredFlavor a = engine.infer("Shiraz", null);
        InferredFlavor b = engine.infer("Shiraz", "Napa Valley"); // unknown region
        assertEquals(a.getFlavorProfile(), b.getFlavorProfile());
    }

    @Test
    public void infer_caseInsensitive_grapeAndRegion() {
        // Lower-case grape + lower-case region should still match.
        InferredFlavor result = engine.infer("shiraz", "barossa valley");
        assertNotNull(result);
        assertEquals(9, result.getFlavorProfile().getFruitiness());
        assertTrue(result.getFlavorKeywords().contains("chocolate"));
    }

    @Test
    public void infer_trustLevel_isRuleBased() {
        InferredFlavor baselineOnly = engine.infer("Shiraz", null);
        InferredFlavor withRegion = engine.infer("Shiraz", "Barossa Valley");
        assertSame(TrustLevel.RULE_BASED, baselineOnly.getTrustLevel());
        assertSame(TrustLevel.RULE_BASED, withRegion.getTrustLevel());
    }

    @Test
    public void infer_extremeDelta_isClampedTo0And10() {
        // OverflowTest pushes fruitiness +99 and tannin -99
        InferredFlavor result = engine.infer("Shiraz", "OverflowTest");
        assertNotNull(result);
        assertEquals("fruitiness must be clamped to 10",
                10, result.getFlavorProfile().getFruitiness());
        assertEquals("tannin must be clamped to 0",
                0, result.getFlavorProfile().getTannin());
    }

    @Test
    public void constructor_nullRuleData_throws() {
        try {
            new RuleMatchEngine(null);
            fail("constructor should reject null RuleData");
        } catch (NullPointerException expected) {
            // ok
        }
    }
}
