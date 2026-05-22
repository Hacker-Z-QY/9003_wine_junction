package com.example.a9003_wine_junction.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.Shiraz;
import com.example.a9003_wine_junction.model.TrustLevel;
import com.example.a9003_wine_junction.model.WineLabel;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for {@link HistoryStore}: JSON round-trip through a real temp file,
 * concrete-subclass rebuild, newest-first ordering, and graceful handling of
 * missing / corrupt files. Runs on a plain JVM because the store is built on a
 * {@link File} rather than an Android Context.
 */
public class HistoryStoreTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private static WineLabel shirazLabel(String name, long timestamp) {
        WineLabel label = new WineLabel();
        label.setWine(new Shiraz(name, "Penfolds", "Barossa Valley", 2018));
        label.setFlavorProfile(new FlavorProfile(9, 9, 6, 10, 4, 9));
        label.setTrustLevel(TrustLevel.CURATED);
        label.setTimestamp(timestamp);
        label.setRawOcrText("PENFOLDS GRANGE 2018");
        return label;
    }

    @Test
    public void load_missingFile_returnsEmpty() {
        HistoryStore store = new HistoryStore(new File(tmp.getRoot(), "nope.json"));
        assertTrue(store.load().isEmpty());
    }

    @Test
    public void saveThenLoad_roundTripsConcreteTypeAndFields() throws IOException {
        File file = new File(tmp.getRoot(), "history.json");
        HistoryStore store = new HistoryStore(file);

        WineLabel original = shirazLabel("Penfolds Grange", 1_000L);
        store.save(new ArrayList<>(Arrays.asList(original)));

        // A fresh store proves the data really came back from disk.
        List<WineLabel> loaded = new HistoryStore(file).load();
        assertEquals(1, loaded.size());

        WineLabel back = loaded.get(0);
        assertTrue(back.getWine() instanceof Shiraz);
        assertEquals("Penfolds Grange", back.getWine().getName());
        assertEquals("Barossa Valley", back.getWine().getRegion());
        assertEquals(2018, back.getWine().getVintage());
        assertEquals(new FlavorProfile(9, 9, 6, 10, 4, 9), back.getFlavorProfile());
        assertEquals(TrustLevel.CURATED, back.getTrustLevel());
        assertEquals(1_000L, back.getTimestamp());
        assertEquals("PENFOLDS GRANGE 2018", back.getRawOcrText());
    }

    @Test
    public void load_sortsNewestFirst() throws IOException {
        File file = new File(tmp.getRoot(), "history.json");
        HistoryStore store = new HistoryStore(file);

        // Saved oldest-first on purpose; load() must return newest-first.
        store.save(new ArrayList<>(Arrays.asList(
                shirazLabel("Older", 1_000L),
                shirazLabel("Newer", 2_000L))));

        List<WineLabel> loaded = store.load();
        assertEquals("Newer", loaded.get(0).getWine().getName());
        assertEquals("Older", loaded.get(1).getWine().getName());
    }

    @Test
    public void load_corruptFile_returnsEmpty() throws IOException {
        File file = new File(tmp.getRoot(), "history.json");
        try (OutputStream os = new FileOutputStream(file)) {
            os.write("not valid json {{{".getBytes(StandardCharsets.UTF_8));
        }
        assertTrue(new HistoryStore(file).load().isEmpty());
    }

    @Test
    public void save_nullList_writesEmptyHistory() throws IOException {
        File file = new File(tmp.getRoot(), "history.json");
        HistoryStore store = new HistoryStore(file);
        store.save(null);
        assertTrue(file.exists());
        assertTrue(store.load().isEmpty());
    }
}
