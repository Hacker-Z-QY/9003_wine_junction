package com.example.a9003_wine_junction.data;

import android.content.Context;

import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.Wine;
import com.example.a9003_wine_junction.model.WineLabel;
import com.example.a9003_wine_junction.service.SimilarityCalculator;
import com.example.a9003_wine_junction.service.WineRepository;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * JSON-backed {@link WineRepository} -- Layer 1 exact match, Top-N similarity
 * search, and the scan-history gateway for Module 2.
 *
 * <p>OOP role: the concrete implementation behind the {@code WineRepository}
 * interface. Dependencies are injected through the main constructor (a curated
 * wine list, a {@link SimilarityCalculator} strategy, and a {@link HistoryStore}),
 * which keeps the class free of any Android type and unit-testable on a plain JVM.
 * The {@link #create(Context)} convenience wires the production dependencies for
 * Module 4.
 *
 * <p>Design notes:
 * <ul>
 *   <li>{@link #findExact} and {@link #findSimilar} search the <b>curated library
 *       only</b> -- it is the recommendation source. History is the user's scan log
 *       and is returned solely by {@link #getAllHistory}.</li>
 *   <li>{@link #findSimilar} ranks by flavor distance and may include a wine whose
 *       profile equals the target (distance 0); callers that already know the
 *       scanned wine can de-duplicate by name.</li>
 *   <li>{@link #save} appends a scan and re-persists; an IO failure keeps the
 *       in-memory history intact for the current session rather than crashing.</li>
 * </ul>
 */
public final class WineRepositoryImpl implements WineRepository {

    private final List<WineLabel> curatedWines;
    private final SimilarityCalculator calculator;
    private final HistoryStore historyStore;
    private final List<WineLabel> history; // in-memory cache, kept newest-first

    /**
     * Main constructor (dependency injection).
     *
     * @param curatedWines the curated library (Layer 1 source + similarity corpus)
     * @param calculator   the flavor-distance strategy, must not be null
     * @param historyStore the persistence gateway for scan history, must not be null
     */
    public WineRepositoryImpl(List<WineLabel> curatedWines,
                              SimilarityCalculator calculator,
                              HistoryStore historyStore) {
        this.curatedWines = curatedWines == null
                ? new ArrayList<>() : new ArrayList<>(curatedWines);
        this.calculator = Objects.requireNonNull(calculator, "calculator must not be null");
        this.historyStore = Objects.requireNonNull(historyStore, "historyStore must not be null");
        this.history = historyStore.load(); // already newest-first
    }

    /**
     * Wires the production dependencies: curated library from {@code assets/}, a
     * Euclidean similarity calculator, and history at
     * {@code <filesDir>/history.json}.
     */
    public static WineRepositoryImpl create(Context context) throws IOException {
        List<WineLabel> curated = WineDbLoader.fromAssets(context);
        HistoryStore store = new HistoryStore(new File(context.getFilesDir(), "history.json"));
        return new WineRepositoryImpl(curated, new EuclideanSimilarityCalculator(), store);
    }

    @Override
    public WineLabel findExact(String name, int vintage) {
        if (name == null) {
            return null;
        }
        for (WineLabel label : curatedWines) {
            Wine wine = label.getWine();
            if (wine != null
                    && name.equalsIgnoreCase(wine.getName())
                    && wine.getVintage() == vintage) {
                return label;
            }
        }
        return null;
    }

    @Override
    public List<WineLabel> findSimilar(FlavorProfile target, int topN) {
        List<WineLabel> result = new ArrayList<>();
        if (target == null || topN <= 0) {
            return result;
        }
        List<WineLabel> ranked = new ArrayList<>(curatedWines);
        ranked.sort(Comparator.<WineLabel>comparingDouble(label -> distanceTo(target, label)));

        for (WineLabel label : ranked) {
            if (result.size() >= topN) {
                break;
            }
            result.add(label);
        }
        return result;
    }

    /** Distance from the target to a label; missing flavor sorts last. */
    private double distanceTo(FlavorProfile target, WineLabel label) {
        FlavorProfile flavor = label.getFlavorProfile();
        return flavor == null ? Double.MAX_VALUE : calculator.distance(target, flavor);
    }

    @Override
    public void save(WineLabel label) {
        if (label == null) {
            return;
        }
        history.add(label);
        Collections.sort(history); // keep newest-first
        try {
            historyStore.save(history);
        } catch (IOException e) {
            // Persistence failed: keep the in-memory history so the running session
            // still works; surface the cause for debugging.
            e.printStackTrace();
        }
    }

    @Override
    public List<WineLabel> getAllHistory() {
        return new ArrayList<>(history);
    }
}
