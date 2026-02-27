package com.example.kspcalculator;

import java.util.ArrayList;
import java.util.List;

public class CelestialBodyDataProvider {

    public static List<Celestial_Body> getCelestialBodies(Suns sun) {
        List<Celestial_Body> bodies = new ArrayList<>();
        if (sun == Suns.KERBOL) {
            bodies.addAll(StockKspSolarSystem.Stock_Solar_System);
        }
        return bodies;
    }
}