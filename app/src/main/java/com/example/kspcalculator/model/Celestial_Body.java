package com.example.kspcalculator.model;

import java.util.ArrayList;
import java.util.List;

public class Celestial_Body
{
    private final String name;
    private final float diameterKm;     // km
    private final float massTonnes;     // tonnes
    private final float gravityMps2;    // m/s^2

    private final boolean hasAtmosphere;
    private final boolean supportsLife;
    private final boolean hasOceans;
    private final boolean hasLand;

    private final Astronomical_Terms type;        // STAR, PLANET, MOON, etc.
    private final Astronomical_Terms composition; // TERRESTRIAL, GAS, PLASMA, etc.
    private final int imageResId;

    public Celestial_Body(
            String name,
            float diameterKm,
            float massTonnes,
            boolean hasAtmosphere,
            Astronomical_Terms type,
            Astronomical_Terms composition,
            boolean supportsLife,
            boolean hasOceans,
            boolean hasLand,
            int imageResId,
            float gravityMps2
    ) {
        this.name = name;
        this.diameterKm = diameterKm;
        this.massTonnes = massTonnes;
        this.hasAtmosphere = hasAtmosphere;
        this.type = type;
        this.composition = composition;
        this.supportsLife = supportsLife;
        this.hasOceans = hasOceans;
        this.hasLand = hasLand;
        this.imageResId = imageResId;
        this.gravityMps2 = gravityMps2;
    }

    // --- Getters (use these instead of direct field access) ---
    public String getName() { return name; }
    public float getDiameterKm() { return diameterKm; }
    public float getMassTonnes() { return massTonnes; }
    public float getGravityMps2() { return gravityMps2; }
    public boolean hasAtmosphere() { return hasAtmosphere; }
    public boolean supportsLife() { return supportsLife; }
    public boolean hasOceans() { return hasOceans; }
    public boolean hasLand() { return hasLand; }
    public Astronomical_Terms getType() { return type; }
    public Astronomical_Terms getComposition() { return composition; }
    public int getImageResId() { return imageResId; }

    /** Base attributes for ANY celestial body. Subclasses override and extend. */
    public List<String> getAttributes() {
        List<String> out = new ArrayList<>();
        out.add(String.format("Name: %s", name));
        out.add(String.format("Type: %s", type));
        out.add(String.format("Diameter (km): %.0f", diameterKm));
        out.add(String.format("Mass (tonnes): %e", massTonnes));
        out.add(String.format("Composition: %s", composition));
        out.add(String.format("Gravity (m/s^2): %.2f", gravityMps2));
        out.add(String.format("Has Atmosphere: %b", hasAtmosphere));
        out.add(String.format("Has Life: %b", supportsLife));
        out.add(String.format("Has Oceans: %b", hasOceans));
        out.add(String.format("Has Land: %b", hasLand));
        return out;
    }
}
