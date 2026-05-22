package com.example.a9003_wine_junction.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for Shiraz -- covers the in-code flavor baseline and the three-level
 * polymorphic description chain.
 *
 * <p>Note: tests for region-based flavor adjustment used to live here, but the
 * model layer no longer owns that logic (see Wine.java change-log). The
 * equivalent tests will reappear in {@code RuleMatchEngineTest} once the engine
 * is implemented in the {@code data} package.
 */
public class ShirazTest {

    @Test
    public void baseline_hasExpectedValues() {
        FlavorProfile base = new Shiraz().getBaselineFlavor();
        assertEquals(8, base.getFruitiness());
        assertEquals(7, base.getTannin());
        assertEquals(5, base.getAcidity());
        assertEquals(8, base.getBody());
        assertEquals(4, base.getSweetness());
        assertEquals(6, base.getOak());
    }

    @Test
    public void baseline_returnsIndependentObjects() {
        Shiraz shiraz = new Shiraz();
        FlavorProfile first = shiraz.getBaselineFlavor();
        FlavorProfile second = shiraz.getBaselineFlavor();
        // Mutating the first copy must not affect a fresh fetch.
        first.setBody(0);
        assertEquals("every getBaselineFlavor() call must return a fresh object",
                8, second.getBody());
    }

    @Test
    public void describe_chainsThreeLevelsOfPolymorphism() {
        Shiraz shiraz = new Shiraz("Test Bottle", "Test Producer",
                "Barossa Valley", 2018);
        String description = shiraz.describe();
        // Wine.describe() injects the variety and region;
        // RedWine.describe() prepends "Red wine - ";
        // Shiraz.describe() appends "classic Australian Shiraz ...".
        assertTrue("should carry the RedWine prefix",
                description.contains("Red wine"));
        assertTrue("should carry the variety name from Wine.describe()",
                description.contains("Shiraz"));
        assertTrue("should carry the Shiraz-specific suffix",
                description.contains("classic Australian Shiraz"));
    }
}
