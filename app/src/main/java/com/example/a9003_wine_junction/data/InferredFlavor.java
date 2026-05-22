package com.example.a9003_wine_junction.data;

import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.TrustLevel;

import java.util.Collections;
import java.util.List;

/**
 * Result of a Layer 2 inference -- the composed flavor profile, the keyword list,
 * and the trust level assigned to this inference.
 *
 * <p>OOP role: an immutable result value object. Kept separate from
 * {@code WineLabel} on purpose, because at the Layer 2 stage we may not yet have
 * a concrete {@link com.example.a9003_wine_junction.model.Wine} instance to bind
 * to. Upstream code (the Repository or AI service) is responsible for wrapping
 * this into a {@code WineLabel}.
 */
public final class InferredFlavor {

    private final FlavorProfile flavorProfile;
    private final List<String> flavorKeywords;
    private final TrustLevel trustLevel;

    public InferredFlavor(FlavorProfile flavorProfile,
                          List<String> flavorKeywords,
                          TrustLevel trustLevel) {
        this.flavorProfile = flavorProfile;
        this.flavorKeywords = flavorKeywords == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(flavorKeywords);
        this.trustLevel = trustLevel;
    }

    public FlavorProfile getFlavorProfile() {
        return flavorProfile;
    }

    public List<String> getFlavorKeywords() {
        return flavorKeywords;
    }

    public TrustLevel getTrustLevel() {
        return trustLevel;
    }

    @Override
    public String toString() {
        return "InferredFlavor{trust=" + trustLevel
                + ", profile=" + flavorProfile
                + ", keywords=" + flavorKeywords + '}';
    }
}
