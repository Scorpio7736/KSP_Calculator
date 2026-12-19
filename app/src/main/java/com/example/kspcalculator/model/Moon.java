package com.example.kspcalculator.model;

import java.util.List;

public class Moon extends Celestial_Body {

    // What this moon orbits (Kerbin, Jool, etc.)
    private final Planets orbits;

    public Moon(
            String name,
            float diameterKm,
            float massTonnes,
            boolean hasAtmosphere,
            Astronomical_Terms composition,
            boolean supportsLife,
            boolean hasOceans,
            boolean hasLand,
            int imageResId,
            float gravityMps2,
            Planets orbits
    ) {
        super(
                name,
                diameterKm,
                massTonnes,
                hasAtmosphere,
                Astronomical_Terms.MOON,
                composition,
                supportsLife,
                hasOceans,
                hasLand,
                imageResId,
                gravityMps2
        );

        this.orbits = orbits;
    }

    public Planets getOrbits() {
        return orbits;
    }

    public String getMoonOf()
    {
        return String.format("Moon of %s", orbits.toString());
    }

    @Override
    public List<String> getAttributes() {
        List<String> out = super.getAttributes();
        out.add(String.format("Orbits: %s", orbits));
        return out;
    }
}
