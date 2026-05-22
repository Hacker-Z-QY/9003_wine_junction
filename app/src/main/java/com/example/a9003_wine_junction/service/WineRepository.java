package com.example.a9003_wine_junction.service;

import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.WineLabel;

import java.util.List;

/**
 * Local wine repository -- Layer 1 of the three-layer matching mechanism, and the
 * data gateway for history records and similarity search.
 *
 * <p>OOP role: the abstract contract of Module 2 (Data). The concrete
 * implementation (based on a JSON file) lives in the {@code data} package; callers
 * depend only on this interface.
 *
 * <p><b>Contract:</b>
 * <ul>
 *   <li>{@link #findExact} -- Layer 1 exact match, returns {@code null} on miss;</li>
 *   <li>{@link #findSimilar} -- Top-N similarity search based on flavor distance;</li>
 *   <li>{@link #save} -- inserts / updates a wine-label record;</li>
 *   <li>{@link #getAllHistory} -- returns every history record (recommended newest-first).</li>
 * </ul>
 */
public interface WineRepository {

    /**
     * Layer 1 exact match: looks up the local repository by wine name + vintage.
     *
     * @param name    wine name
     * @param vintage vintage year
     * @return the matched wine label; {@code null} if not found
     */
    WineLabel findExact(String name, int vintage);

    /**
     * Similarity search: returns the wines whose flavor is closest to the target.
     *
     * @param target the target flavor profile
     * @param topN   the maximum number of results
     * @return wine labels ordered from most to least similar (size at most topN,
     *         may be empty, never null)
     */
    List<WineLabel> findSimilar(FlavorProfile target, int topN);

    /**
     * Inserts or updates a wine-label record.
     *
     * @param label the wine label to save, must not be null
     */
    void save(WineLabel label);

    /**
     * Returns every scan history record.
     *
     * @return the history list (recommended sorted by timestamp descending,
     *         may be empty, never null)
     */
    List<WineLabel> getAllHistory();
}
