package com.example.kspcalculator.model;

import java.util.List;

public class Sun extends Celestial_Body {

    // Optional “sun-specific” attributes (add/remove as needed)
    private final float luminosity;     // arbitrary units or W if you decide later
    private final float surfaceTempK;   // Kelvin

    public Sun(
            String name,
            float diameterKm,
            float massTonnes,
            boolean hasAtmosphere,
            Astronomical_Terms composition,
            int imageResId,
            float gravityMps2,
            float luminosity,
            float surfaceTempK
    ) {
        super(
                name,
                diameterKm,
                massTonnes,
                hasAtmosphere,
                Astronomical_Terms.STAR,
                composition,
                false,   // supportsLife
                false,   // hasOceans
                false,   // hasLand
                imageResId,
                gravityMps2
        );

        this.luminosity = luminosity;
        this.surfaceTempK = surfaceTempK;
    }

    public float getLuminosity() {
        return luminosity;
    }

    public float getSurfaceTempK() {
        return surfaceTempK;
    }

    @Override
    public List<String> getAttributes() {
        List<String> out = super.getAttributes();

        // Optional extras
        out.add(String.format("Luminosity: %f", luminosity));
        out.add(String.format("Surface Temp (K): %f", surfaceTempK));

        return out;
    }
}
