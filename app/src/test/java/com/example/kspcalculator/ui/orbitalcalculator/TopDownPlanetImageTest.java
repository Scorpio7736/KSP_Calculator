package com.example.kspcalculator.ui.orbitalcalculator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class TopDownPlanetImageTest {
    private static final int SIZE = 12;

    @Test
    public void opaqueNightSideAndTransparentPaddingDetermineFullDisk() {
        int[] pixels = planetPixels(false);
        pixels[0] = 0x30FFFFFF; // Semitransparent corona outside the disk.

        TopDownPlanetImage.BodyGeometry geometry = TopDownPlanetImage.findGeometry(pixels, SIZE, SIZE);

        assertNotNull(geometry);
        assertEquals(6f, geometry.centerX, 0f);
        assertEquals(6f, geometry.centerY, 0f);
        assertEquals(4f, geometry.radius, 0f);
        assertEquals(0f, geometry.illuminationDegrees, 0.01f);
    }

    @Test
    public void rotationAlignsTerminatorWithHeadingForBothTransferDirections() {
        TopDownPlanetImage.BodyGeometry rightLit = TopDownPlanetImage.findGeometry(
                planetPixels(false), SIZE, SIZE);
        TopDownPlanetImage.BodyGeometry bottomLit = TopDownPlanetImage.findGeometry(
                planetPixels(true), SIZE, SIZE);

        assertNotNull(rightLit);
        assertNotNull(bottomLit);
        for (TopDownPlanetImage.BodyGeometry geometry : new TopDownPlanetImage.BodyGeometry[]{rightLit, bottomLit}) {
            assertEquals(-90f, geometry.illuminationDegrees + geometry.rotationDegrees(-90f), 0.01f);
            assertEquals(90f, geometry.illuminationDegrees + geometry.rotationDegrees(90f), 0.01f);
        }
    }

    @Test
    public void illuminationCanFaceTheSunAtAnyPhaseAngle() {
        TopDownPlanetImage.BodyGeometry geometry = TopDownPlanetImage.findGeometry(
                planetPixels(true), SIZE, SIZE);
        assertNotNull(geometry);

        // Direction from the right-hand origin to the sun, and from destinations in each quadrant.
        for (float sunDirection : new float[]{180f, 135f, 45f, -45f, -135f}) {
            assertEquals(sunDirection, geometry.illuminationDegrees
                    + geometry.rotationDegrees(sunDirection), 0.01f);
        }
    }

    @Test
    public void imageWithNoOpaqueBodyIsRejected() {
        assertNull(TopDownPlanetImage.findGeometry(new int[SIZE * SIZE], SIZE, SIZE));
    }

    private int[] planetPixels(boolean illuminatedFromBottom) {
        int[] pixels = new int[SIZE * SIZE];
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                double dx = x + 0.5 - 6;
                double dy = y + 0.5 - 6;
                if (dx * dx + dy * dy <= 16) {
                    boolean daySide = illuminatedFromBottom ? dy > 0 : dx > 0;
                    pixels[y * SIZE + x] = daySide ? 0xFFFFFFFF : 0xFF000000;
                }
            }
        }
        return pixels;
    }
}
