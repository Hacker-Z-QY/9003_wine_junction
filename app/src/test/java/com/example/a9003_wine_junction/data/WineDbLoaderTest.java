package com.example.a9003_wine_junction.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.a9003_wine_junction.model.Chardonnay;
import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.Shiraz;
import com.example.a9003_wine_junction.model.TrustLevel;
import com.example.a9003_wine_junction.model.WineLabel;

import org.junit.Test;

import java.util.List;

/**
 * Unit tests for {@link WineDbLoader}: JSON parsing into concrete {@link WineLabel}
 * objects, use of the curated flavor (not the subclass baseline), defensive skip of
 * unknown grapes, trust-level defaulting, and empty-input handling.
 */
public class WineDbLoaderTest {

    /** Two mappable wines (Shiraz, Chardonnay) plus one unknown grape (Merlot). */
    private static final String JSON =
            "{"
          + "  \"_meta\": { \"schemaVersion\": 1 },"
          + "  \"wines\": ["
          + "    {"
          + "      \"name\": \"Penfolds Grange\", \"producer\": \"Penfolds\","
          + "      \"region\": \"Barossa Valley\", \"vintage\": 2018,"
          + "      \"grapeVariety\": \"Shiraz\","
          + "      \"flavorProfile\": { \"fruitiness\": 9, \"tannin\": 9, \"acidity\": 6,"
          + "                           \"body\": 10, \"sweetness\": 4, \"oak\": 9 },"
          + "      \"trustLevel\": \"CURATED\""
          + "    },"
          + "    {"
          + "      \"name\": \"Yarra Chardonnay\", \"producer\": \"Giant Steps\","
          + "      \"region\": \"Yarra Valley\", \"vintage\": 2021,"
          + "      \"grapeVariety\": \"Chardonnay\","
          + "      \"flavorProfile\": { \"fruitiness\": 6, \"tannin\": 1, \"acidity\": 8,"
          + "                           \"body\": 5, \"sweetness\": 3, \"oak\": 3 }"
          + "    },"
          + "    {"
          + "      \"name\": \"Some Merlot\", \"producer\": \"X\","
          + "      \"region\": \"Y\", \"vintage\": 2020,"
          + "      \"grapeVariety\": \"Merlot\","
          + "      \"flavorProfile\": { \"fruitiness\": 6, \"tannin\": 5, \"acidity\": 5,"
          + "                           \"body\": 6, \"sweetness\": 3, \"oak\": 4 }"
          + "    }"
          + "  ]"
          + "}";

    @Test
    public void fromJson_parsesKnownGrapes_intoConcreteSubclasses_andSkipsUnknown() {
        List<WineLabel> wines = WineDbLoader.fromJson(JSON);

        // Merlot has no concrete class, so it is skipped: 3 entries -> 2 labels.
        assertEquals(2, wines.size());
        assertTrue(wines.get(0).getWine() instanceof Shiraz);
        assertEquals("Penfolds Grange", wines.get(0).getWine().getName());
        assertTrue(wines.get(1).getWine() instanceof Chardonnay);
        assertEquals("Yarra Chardonnay", wines.get(1).getWine().getName());
    }

    @Test
    public void fromJson_usesCuratedFlavor_notSubclassBaseline() {
        WineLabel grange = WineDbLoader.fromJson(JSON).get(0);

        FlavorProfile curated = new FlavorProfile(9, 9, 6, 10, 4, 9);
        assertEquals(curated, grange.getFlavorProfile());
        // Sanity check: the curated values differ from the Shiraz baseline (8,7,5,8,4,6).
        assertNotEquals(new Shiraz().getBaselineFlavor(), grange.getFlavorProfile());
    }

    @Test
    public void fromJson_trustDefaultsToCurated_whenMissing() {
        WineLabel chardonnay = WineDbLoader.fromJson(JSON).get(1);
        assertEquals(TrustLevel.CURATED, chardonnay.getTrustLevel());
    }

    @Test
    public void fromJson_curatedEntriesHaveZeroTimestampAndNoOcr() {
        WineLabel grange = WineDbLoader.fromJson(JSON).get(0);
        assertEquals(0L, grange.getTimestamp());
        assertNull(grange.getRawOcrText());
    }

    @Test
    public void fromJson_emptyOrAbsentWines_returnsEmptyList() {
        assertTrue(WineDbLoader.fromJson("{ \"wines\": [] }").isEmpty());
        assertTrue(WineDbLoader.fromJson("{}").isEmpty());
    }
}
