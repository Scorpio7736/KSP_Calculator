package com.example.kspcalculator.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class MoonTest {
    @Test
    public void moonReportsItsTypeAndParent() {
        Moon moon = new Moon("Test moon", 400f, 9e17f, false,
                Astronomical_Terms.TERRESTRIAL, false, false, true, 42, 1.63f,
                Planets.KERBIN);

        assertEquals(Astronomical_Terms.MOON, moon.getType());
        assertEquals(Planets.KERBIN, moon.getOrbits());
        assertEquals("Moon of KERBIN", moon.getMoonOf());
        assertTrue(moon.getAttributes().contains("Type: MOON"));
        assertTrue(moon.getAttributes().contains("Orbits: KERBIN"));
    }
}
