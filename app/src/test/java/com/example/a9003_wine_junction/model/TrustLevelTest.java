package com.example.a9003_wine_junction.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for TrustLevel -- covers the trust-level override rule canOverride().
 */
public class TrustLevelTest {

    @Test
    public void curated_canOverride_allLowerLevels() {
        assertTrue(TrustLevel.CURATED.canOverride(TrustLevel.AI_ENHANCED));
        assertTrue(TrustLevel.CURATED.canOverride(TrustLevel.RULE_BASED));
        assertTrue(TrustLevel.CURATED.canOverride(TrustLevel.USER_NOTE));
    }

    @Test
    public void sameLevel_cannotOverride() {
        // Equally trusted data does not override each other.
        assertFalse(TrustLevel.CURATED.canOverride(TrustLevel.CURATED));
        assertFalse(TrustLevel.AI_ENHANCED.canOverride(TrustLevel.AI_ENHANCED));
        assertFalse(TrustLevel.RULE_BASED.canOverride(TrustLevel.RULE_BASED));
    }

    @Test
    public void lowerLevel_cannotOverrideHigher() {
        assertFalse(TrustLevel.RULE_BASED.canOverride(TrustLevel.AI_ENHANCED));
        assertFalse(TrustLevel.RULE_BASED.canOverride(TrustLevel.CURATED));
        assertFalse(TrustLevel.USER_NOTE.canOverride(TrustLevel.CURATED));
    }

    @Test
    public void higherLevel_canOverrideLower() {
        assertTrue(TrustLevel.AI_ENHANCED.canOverride(TrustLevel.RULE_BASED));
        assertTrue(TrustLevel.AI_ENHANCED.canOverride(TrustLevel.USER_NOTE));
        assertTrue(TrustLevel.RULE_BASED.canOverride(TrustLevel.USER_NOTE));
    }

    @Test
    public void rank_isStrictlyDescending() {
        assertTrue(TrustLevel.CURATED.getRank() > TrustLevel.AI_ENHANCED.getRank());
        assertTrue(TrustLevel.AI_ENHANCED.getRank() > TrustLevel.RULE_BASED.getRank());
        assertTrue(TrustLevel.RULE_BASED.getRank() > TrustLevel.USER_NOTE.getRank());
    }

    @Test(expected = IllegalArgumentException.class)
    public void canOverride_null_throwsException() {
        TrustLevel.CURATED.canOverride(null);
    }
}
