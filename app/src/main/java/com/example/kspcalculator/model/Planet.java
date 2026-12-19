package com.example.kspcalculator.model;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Planet extends Celestial_Body {
    private final Suns planetOrbits;
    private final List<Moons> moons;

    public Planet(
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
            Suns planetOrbits,
            List<Moons> moons
    ) {
        super(
                name,
                diameterKm,
                massTonnes,
                hasAtmosphere,
                Astronomical_Terms.PLANET,     // Planet is a type of CelestialBody
                composition,
                supportsLife,
                hasOceans,
                hasLand,
                imageResId,
                gravityMps2
        );

        this.planetOrbits = planetOrbits;
        this.moons = (moons == null) ? List.of() : List.copyOf(moons); // immutable defensive copy
    }

    public Suns getPlanetOrbits() {
        return planetOrbits;
    }

    public List<Moons> getMoons() {
        return Collections.unmodifiableList(moons);
    }

    public String getMoonsString() {
        return moons.stream()
                .map(Enum::name)                 // or String::valueOf / Moons::toString
                .collect(Collectors.joining(", "));
    }

    @Override
    public List<String> getAttributes() {
        List<String> out = super.getAttributes();

        out.add(String.format("Planet Orbits: %s", planetOrbits));

        if (!moons.isEmpty()) {
            out.add(String.format("Moons: %s", getMoonsString()));
        }

        return out;
    }
}
