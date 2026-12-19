package com.example.kspcalculator.model;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class PlanetTest {
    @Test
    public void planetAttributesIncludeParentAndMoons() {
        Planet planet = createPlanet(Arrays.asList(Moons.MUN, Moons.MINMUS));

        assertEquals(Astronomical_Terms.PLANET, planet.getType());
        assertEquals(Suns.KERBOL, planet.getPlanetOrbits());
        assertEquals(Arrays.asList(Moons.MUN, Moons.MINMUS), planet.getMoons());
        assertEquals("MUN, MINMUS", planet.getMoonsString());
        assertTrue(planet.getAttributes().contains("Name: Test planet"));
        assertTrue(planet.getAttributes().contains("Planet Orbits: KERBOL"));
        assertTrue(planet.getAttributes().contains("Moons: MUN, MINMUS"));
    }

    @Test
    public void constructorMakesDefensiveCopyOfMoonList() {
        List<Moons> moons = new ArrayList<>(Collections.singletonList(Moons.MUN));
        Planet planet = createPlanet(moons);

        moons.add(Moons.MINMUS);

        assertEquals(Collections.singletonList(Moons.MUN), planet.getMoons());
        assertThrows(UnsupportedOperationException.class, () -> planet.getMoons().clear());
    }

    @Test
    public void nullAndEmptyMoonListsAreHandledAsNoMoons() {
        for (Planet planet : Arrays.asList(createPlanet(null), createPlanet(Collections.emptyList()))) {
            assertTrue(planet.getMoons().isEmpty());
            assertEquals("", planet.getMoonsString());
            assertTrue(planet.getAttributes().contains("Planet Orbits: KERBOL"));
            assertFalse(planet.getAttributes().stream().anyMatch(attribute -> attribute.startsWith("Moons:")));
        }
    }

    private Planet createPlanet(List<Moons> moons) {
        return new Planet("Test planet", 1200f, 5e19f, true,
                Astronomical_Terms.TERRESTRIAL, true, true, true, 42, 9.81f,
                Suns.KERBOL, moons);
    }
}
