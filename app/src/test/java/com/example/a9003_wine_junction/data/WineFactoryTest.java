package com.example.a9003_wine_junction.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.a9003_wine_junction.model.CabernetSauvignon;
import com.example.a9003_wine_junction.model.Chardonnay;
import com.example.a9003_wine_junction.model.Shiraz;
import com.example.a9003_wine_junction.model.Wine;

import org.junit.Test;

/**
 * Unit tests for {@link WineFactory}: the grape-name to concrete-class mapping,
 * case-insensitivity, accepted synonyms, and the null fallback for unknown grapes.
 */
public class WineFactoryTest {

    @Test
    public void create_shiraz_isShirazAndCarriesFields() {
        Wine wine = WineFactory.create("Shiraz", "Grange", "Penfolds", "Barossa Valley", 2018);
        assertTrue(wine instanceof Shiraz);
        assertEquals("Grange", wine.getName());
        assertEquals("Penfolds", wine.getProducer());
        assertEquals("Barossa Valley", wine.getRegion());
        assertEquals(2018, wine.getVintage());
        assertEquals("Shiraz", wine.getGrapeVariety());
    }

    @Test
    public void create_syrahSynonym_caseInsensitive_mapsToShiraz() {
        assertTrue(WineFactory.create("  syRAH ", "x", "y", "z", 2020) instanceof Shiraz);
    }

    @Test
    public void create_cabernet_acceptsFullNameAndAbbreviation() {
        assertTrue(WineFactory.create("Cabernet Sauvignon", "x", "y", "z", 2019)
                instanceof CabernetSauvignon);
        assertTrue(WineFactory.create("cabernet", "x", "y", "z", 2019)
                instanceof CabernetSauvignon);
    }

    @Test
    public void create_chardonnay_isChardonnay() {
        assertTrue(WineFactory.create("CHARDONNAY", "x", "y", "z", 2021) instanceof Chardonnay);
    }

    @Test
    public void create_unknownGrape_returnsNull() {
        assertNull(WineFactory.create("Merlot", "x", "y", "z", 2020));
    }

    @Test
    public void create_nullGrape_returnsNull() {
        assertNull(WineFactory.create(null, "x", "y", "z", 2020));
    }
}
