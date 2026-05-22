package com.example.a9003_wine_junction.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.example.a9003_wine_junction.model.CabernetSauvignon;
import com.example.a9003_wine_junction.model.Chardonnay;
import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.Shiraz;
import com.example.a9003_wine_junction.model.TrustLevel;
import com.example.a9003_wine_junction.model.Wine;
import com.example.a9003_wine_junction.model.WineLabel;
import com.example.a9003_wine_junction.service.WineRepository;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for {@link WineRepositoryImpl}: Layer 1 exact match, Top-N similarity
 * search over the curated corpus, and the save / history round-trip backed by a
 * real {@link HistoryStore} on a temp file.
 */
public class WineRepositoryImplTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private WineLabel shiraz;
    private WineLabel cabernet;
    private WineLabel chardonnay;
    private List<WineLabel> curated;

    @Before
    public void setUp() {
        shiraz = curatedLabel(new Shiraz("A Shiraz", "P", "Barossa Valley", 2018),
                new FlavorProfile(8, 7, 5, 8, 4, 6));
        cabernet = curatedLabel(new CabernetSauvignon("A Cabernet", "P", "Coonawarra", 2019),
                new FlavorProfile(6, 9, 6, 8, 3, 7));
        chardonnay = curatedLabel(new Chardonnay("A Chardonnay", "P", "Yarra Valley", 2021),
                new FlavorProfile(6, 1, 7, 5, 4, 5));
        curated = Arrays.asList(shiraz, cabernet, chardonnay);
    }

    private static WineLabel curatedLabel(Wine wine, FlavorProfile flavor) {
        return new WineLabel(wine, flavor, TrustLevel.CURATED, 0L, null);
    }

    private WineRepository newRepo() {
        return new WineRepositoryImpl(
                curated,
                new EuclideanSimilarityCalculator(),
                new HistoryStore(new File(tmp.getRoot(), "history.json")));
    }

    private static WineLabel scan(Wine wine, long timestamp) {
        return new WineLabel(wine, new FlavorProfile(8, 7, 5, 8, 4, 6),
                TrustLevel.RULE_BASED, timestamp, "raw");
    }

    // ---- findExact ----

    @Test
    public void findExact_matchIsCaseInsensitive() {
        assertSame(shiraz, newRepo().findExact("a shiraz", 2018));
    }

    @Test
    public void findExact_wrongVintage_returnsNull() {
        assertNull(newRepo().findExact("A Shiraz", 1999));
    }

    @Test
    public void findExact_unknownName_returnsNull() {
        assertNull(newRepo().findExact("Nonexistent", 2018));
    }

    @Test
    public void findExact_nullName_returnsNull() {
        assertNull(newRepo().findExact(null, 2018));
    }

    // ---- findSimilar ----

    @Test
    public void findSimilar_ordersByFlavorDistance() {
        // Target equals the Chardonnay profile -> Chardonnay must rank first.
        FlavorProfile target = new FlavorProfile(6, 1, 7, 5, 4, 5);
        List<WineLabel> result = newRepo().findSimilar(target, 3);
        assertEquals(3, result.size());
        assertSame(chardonnay, result.get(0));
    }

    @Test
    public void findSimilar_capsAtTopN() {
        FlavorProfile target = new FlavorProfile(8, 7, 5, 8, 4, 6);
        assertEquals(2, newRepo().findSimilar(target, 2).size());
    }

    @Test
    public void findSimilar_topNLargerThanCorpus_returnsAll() {
        FlavorProfile target = new FlavorProfile(8, 7, 5, 8, 4, 6);
        assertEquals(3, newRepo().findSimilar(target, 99).size());
    }

    @Test
    public void findSimilar_nullTargetOrNonPositiveN_returnsEmpty() {
        WineRepository repo = newRepo();
        assertTrue(repo.findSimilar(null, 3).isEmpty());
        assertTrue(repo.findSimilar(new FlavorProfile(), 0).isEmpty());
        assertTrue(repo.findSimilar(new FlavorProfile(), -1).isEmpty());
    }

    // ---- save / getAllHistory ----

    @Test
    public void save_thenGetAllHistory_isNewestFirst() {
        WineRepository repo = newRepo();
        repo.save(scan(new Shiraz("Older Scan", "P", "Barossa Valley", 2018), 1_000L));
        repo.save(scan(new Shiraz("Newer Scan", "P", "Barossa Valley", 2019), 2_000L));

        List<WineLabel> history = repo.getAllHistory();
        assertEquals(2, history.size());
        assertEquals("Newer Scan", history.get(0).getWine().getName());
        assertEquals("Older Scan", history.get(1).getWine().getName());
    }

    @Test
    public void save_persistsAcrossNewRepositoryInstances() {
        File file = new File(tmp.getRoot(), "history.json");
        WineRepository first = new WineRepositoryImpl(
                curated, new EuclideanSimilarityCalculator(), new HistoryStore(file));
        first.save(scan(new Shiraz("Scan One", "P", "Barossa Valley", 2018), 1_000L));

        // A brand-new repository on the same file should see the saved scan.
        WineRepository second = new WineRepositoryImpl(
                curated, new EuclideanSimilarityCalculator(), new HistoryStore(file));
        assertEquals(1, second.getAllHistory().size());
        assertEquals("Scan One", second.getAllHistory().get(0).getWine().getName());
    }

    @Test
    public void save_null_isNoop() {
        WineRepository repo = newRepo();
        repo.save(null);
        assertTrue(repo.getAllHistory().isEmpty());
    }

    @Test
    public void getAllHistory_returnsDefensiveCopy() {
        WineRepository repo = newRepo();
        repo.getAllHistory().add(scan(new Shiraz("Sneaky", "P", "x", 2018), 1L));
        assertTrue(repo.getAllHistory().isEmpty());
    }
}
