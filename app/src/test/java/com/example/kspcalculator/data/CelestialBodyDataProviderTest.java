package com.example.kspcalculator.data;

import com.example.kspcalculator.model.Celestial_Body;
import com.example.kspcalculator.model.Suns;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

public class CelestialBodyDataProviderTest {
    @Test
    public void kerbolSelectionReturnsCompleteStockSystemInOrder() {
        List<Celestial_Body> bodies = CelestialBodyDataProvider.getCelestialBodies(Suns.KERBOL);

        assertEquals(17, bodies.size());
        assertEquals(StockKspSolarSystem.Stock_Solar_System, bodies);
        assertEquals(StockKspSolarSystem.KERBOL, bodies.get(0));
    }

    @Test
    public void changingReturnedListDoesNotAffectLaterRequests() {
        List<Celestial_Body> first = CelestialBodyDataProvider.getCelestialBodies(Suns.KERBOL);
        List<Celestial_Body> second = CelestialBodyDataProvider.getCelestialBodies(Suns.KERBOL);

        assertNotSame(first, second);
        first.clear();

        assertEquals(17, second.size());
        assertEquals(17, CelestialBodyDataProvider.getCelestialBodies(Suns.KERBOL).size());
        assertEquals(17, StockKspSolarSystem.Stock_Solar_System.size());
    }

    @Test
    public void noSolarSystemSelectionReturnsEmptyList() {
        assertTrue(CelestialBodyDataProvider.getCelestialBodies(null).isEmpty());
    }
}
