package com.example.kspcalculator.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SunTest {
    @Test
    public void sunReportsStarPropertiesAndAttributes() {
        Sun sun = new Sun("Test star", 100_000f, 1e25f, true,
                Astronomical_Terms.PLASMA, 42, 17.13f, 1000f, 5000f);

        assertEquals(Astronomical_Terms.STAR, sun.getType());
        assertEquals(Astronomical_Terms.PLASMA, sun.getComposition());
        assertEquals(1000f, sun.getLuminosity(), 0f);
        assertEquals(5000f, sun.getSurfaceTempK(), 0f);
        assertFalse(sun.supportsLife());
        assertFalse(sun.hasLand());
        assertFalse(sun.hasOceans());
        assertTrue(sun.getAttributes().contains(String.format("Luminosity: %f", 1000f)));
        assertTrue(sun.getAttributes().contains(String.format("Surface Temp (K): %f", 5000f)));
    }
}
