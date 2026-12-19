package com.example.kspcalculator.ui.bodyinfo;

import com.example.kspcalculator.data.StockKspSolarSystem;
import com.example.kspcalculator.data.StockOrbit;
import com.example.kspcalculator.model.Celestial_Body;
import com.example.kspcalculator.model.Planets;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CelestialBodyInfoFormatterTest {

    @Test
    public void everyStockBodyResolvesOrbitAndDescription() {
        for (Celestial_Body body : StockKspSolarSystem.Stock_Solar_System) {
            assertNotNull("findBody failed for " + body.getName(),
                    CelestialBodyInfoFormatter.findBody(body.getName().toLowerCase()));
            assertNotNull("findOrbit failed for " + body.getName(),
                    CelestialBodyInfoFormatter.findOrbit(body));
            assertNotEquals("missing description for " + body.getName(),
                    0, CelestialBodyInfoFormatter.descriptionResId(body.getName()));
        }
    }

    @Test
    public void unknownAndNullBodyIdsReturnNull() {
        assertNull(CelestialBodyInfoFormatter.findBody(null));
        assertNull(CelestialBodyInfoFormatter.findBody(""));
        assertNull(CelestialBodyInfoFormatter.findBody("pluto"));
    }

    @Test
    public void displayNameAndEnumFormattingNormalizesAllCaps() {
        assertEquals("Kerbol", CelestialBodyInfoFormatter.displayName("KERBOL"));
        assertEquals("Kerbin", CelestialBodyInfoFormatter.displayName("Kerbin"));
        assertEquals("Jool", CelestialBodyInfoFormatter.formatEnumLabel(Planets.JOOL));
    }

    @Test
    public void distanceSpeedAndScientificFormattingAreReadable() {
        assertEquals("13.60 Gm", CelestialBodyInfoFormatter.formatDistanceMetres(13_599_840_256.0));
        assertEquals("70 km", CelestialBodyInfoFormatter.formatDistanceMetres(70_000.0));
        assertEquals("84,159 km", CelestialBodyInfoFormatter.formatDistanceMetres(84_159_286.0));
        assertEquals("—", CelestialBodyInfoFormatter.formatDistanceMetres(0.0));

        assertEquals("9.28 km/s", CelestialBodyInfoFormatter.formatSpeedMps(9_284.5));
        assertEquals("542.5 m/s", CelestialBodyInfoFormatter.formatSpeedMps(542.5));
        assertEquals("—", CelestialBodyInfoFormatter.formatSpeedMps(Double.NaN));

        assertEquals("5.29 × 10¹⁹ t", CelestialBodyInfoFormatter.formatScientific(5.2915793e19, "t"));
        assertEquals("3.06 × 10²⁴ W", CelestialBodyInfoFormatter.formatScientific(3.06e24, "W"));
    }

    @Test
    public void derivedOrbitalMetricsMatchKerbinValues() {
        assertEquals(1.0, CelestialBodyInfoFormatter.gravityInGs(9.81f), 0.001);
        assertEquals(3431.0, CelestialBodyInfoFormatter.escapeVelocityMps(StockOrbit.KERBIN), 2.0);
        assertEquals(9284.5, CelestialBodyInfoFormatter.orbitalSpeedMps(StockOrbit.KERBIN), 1.0);
        assertTrue(Double.isNaN(CelestialBodyInfoFormatter.orbitalSpeedMps(StockOrbit.KERBOL)));
    }
}
