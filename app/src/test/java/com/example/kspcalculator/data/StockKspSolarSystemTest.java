package com.example.kspcalculator.data;

import com.example.kspcalculator.R;
import com.example.kspcalculator.model.Astronomical_Terms;
import com.example.kspcalculator.model.Celestial_Body;
import com.example.kspcalculator.model.Moon;
import com.example.kspcalculator.model.Moons;
import com.example.kspcalculator.model.Planet;
import com.example.kspcalculator.model.Planets;
import com.example.kspcalculator.model.Suns;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class StockKspSolarSystemTest {
    @Test
    public void stockBodiesAppearInSolarSystemDisplayOrder() {
        List<String> expected = Arrays.asList("KERBOL", "Moho", "Eve", "Gilly", "Kerbin",
                "Mun", "Minmus", "Duna", "Ike", "Dres", "Jool", "Laythe", "Vall", "Tylo",
                "Bop", "Pol", "Eeloo");
        List<String> actual = StockKspSolarSystem.Stock_Solar_System.stream()
                .map(Celestial_Body::getName)
                .collect(Collectors.toList());

        assertEquals(expected, actual);
    }

    @Test
    public void categorizedListsContainExactlyTheStockBodies() {
        Set<Celestial_Body> categorizedBodies = new HashSet<>();
        categorizedBodies.addAll(StockKspSolarSystem.ALL_SUNS);
        categorizedBodies.addAll(StockKspSolarSystem.ALL_PLANETS);
        categorizedBodies.addAll(StockKspSolarSystem.ALL_MOONS);

        assertEquals(1, StockKspSolarSystem.ALL_SUNS.size());
        assertEquals(Planets.values().length, StockKspSolarSystem.ALL_PLANETS.size());
        assertEquals(Moons.values().length, StockKspSolarSystem.ALL_MOONS.size());
        assertEquals(17, categorizedBodies.size());
        assertEquals(categorizedBodies, new HashSet<>(StockKspSolarSystem.Stock_Solar_System));
        assertEquals(Astronomical_Terms.STAR, StockKspSolarSystem.KERBOL.getType());
    }

    @Test
    public void planetAndMoonParentRelationshipsAgree() {
        Map<Planets, List<Moons>> expectedMoons = Map.of(
                Planets.MOHO, List.of(),
                Planets.EVE, List.of(Moons.GILLY),
                Planets.KERBIN, List.of(Moons.MUN, Moons.MINMUS),
                Planets.DUNA, List.of(Moons.IKE),
                Planets.DRES, List.of(),
                Planets.JOOL, List.of(Moons.LAYTHE, Moons.VALL, Moons.TYLO, Moons.BOP, Moons.POL),
                Planets.EELOO, List.of());

        for (Planet planet : StockKspSolarSystem.ALL_PLANETS) {
            Planets planetId = Planets.valueOf(planet.getName().toUpperCase(Locale.ROOT));
            assertEquals(planet.getName(), Suns.KERBOL, planet.getPlanetOrbits());
            assertEquals(planet.getName(), expectedMoons.get(planetId), planet.getMoons());
        }
        for (Moon moon : StockKspSolarSystem.ALL_MOONS) {
            Moons moonId = Moons.valueOf(moon.getName().toUpperCase(Locale.ROOT));
            assertTrue(moon.getName(), expectedMoons.get(moon.getOrbits()).contains(moonId));
        }
    }

    @Test
    public void everyStockBodyHasPositivePhysicalPropertiesAndAnImage() {
        List<Integer> expectedImages = Arrays.asList(R.drawable.kerbol, R.drawable.moho,
                R.drawable.eve, R.drawable.gilly, R.drawable.kerbin, R.drawable.mun,
                R.drawable.minmus, R.drawable.duna, R.drawable.ike, R.drawable.dres,
                R.drawable.jool, R.drawable.laythe, R.drawable.vall, R.drawable.tylo,
                R.drawable.bop, R.drawable.pol, R.drawable.eeloo);
        List<Integer> actualImages = StockKspSolarSystem.Stock_Solar_System.stream()
                .map(Celestial_Body::getImageResId)
                .collect(Collectors.toList());

        assertEquals(expectedImages, actualImages);
        assertEquals(17, new HashSet<>(actualImages).size());
        for (Celestial_Body body : StockKspSolarSystem.Stock_Solar_System) {
            assertTrue(body.getName(), Float.isFinite(body.getDiameterKm()) && body.getDiameterKm() > 0);
            assertTrue(body.getName(), Float.isFinite(body.getMassTonnes()) && body.getMassTonnes() > 0);
            assertTrue(body.getName(), Float.isFinite(body.getGravityMps2()) && body.getGravityMps2() > 0);
            assertTrue(body.getName(), body.getImageResId() != 0);
        }
    }

    @Test
    public void representativeStockBodiesExposeTheirDistinctProperties() {
        assertEquals(1200f, StockKspSolarSystem.KERBIN.getDiameterKm(), 0f);
        assertEquals(9.81f, StockKspSolarSystem.KERBIN.getGravityMps2(), 0f);
        assertTrue(StockKspSolarSystem.KERBIN.supportsLife());
        assertTrue(StockKspSolarSystem.KERBIN.hasOceans());
        assertFalse(StockKspSolarSystem.MUN.hasAtmosphere());
        assertTrue(StockKspSolarSystem.LAYTHE.hasOceans());
        assertEquals(Astronomical_Terms.GASEOUS, StockKspSolarSystem.JOOL.getComposition());
        assertFalse(StockKspSolarSystem.JOOL.hasLand());
    }
}
