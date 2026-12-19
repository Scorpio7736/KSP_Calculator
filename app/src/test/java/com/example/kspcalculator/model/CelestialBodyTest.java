package com.example.kspcalculator.model;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CelestialBodyTest {
    private final Celestial_Body body = new Celestial_Body("Test body", 1200f, 5e19f, true,
            Astronomical_Terms.PLANET, Astronomical_Terms.TERRESTRIAL,
            false, true, false, 42, 9.81f);

    @Test
    public void constructorRetainsAllBodyProperties() {
        assertEquals("Test body", body.getName());
        assertEquals(1200f, body.getDiameterKm(), 0f);
        assertEquals(5e19f, body.getMassTonnes(), 0f);
        assertEquals(9.81f, body.getGravityMps2(), 0f);
        assertEquals(Astronomical_Terms.PLANET, body.getType());
        assertEquals(Astronomical_Terms.TERRESTRIAL, body.getComposition());
        assertEquals(42, body.getImageResId());
        assertTrue(body.hasAtmosphere());
        assertFalse(body.supportsLife());
        assertTrue(body.hasOceans());
        assertFalse(body.hasLand());
    }

    @Test
    public void attributesIncludeAllDisplayProperties() {
        List<String> expected = Arrays.asList(
                "Name: Test body",
                "Type: PLANET",
                String.format("Diameter (km): %.0f", 1200f),
                String.format("Mass (tonnes): %e", 5e19f),
                "Composition: TERRESTRIAL",
                String.format("Gravity (m/s^2): %.2f", 9.81f),
                "Has Atmosphere: true",
                "Has Life: false",
                "Has Oceans: true",
                "Has Land: false");

        assertEquals(expected, body.getAttributes());
    }

    @Test
    public void modifyingReturnedAttributesDoesNotChangeBody() {
        List<String> attributes = body.getAttributes();
        attributes.clear();

        assertEquals(10, body.getAttributes().size());
        assertEquals("Test body", body.getName());
    }
}
