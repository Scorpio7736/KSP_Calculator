package com.example.kspcalculator.data;

import com.example.kspcalculator.model.Celestial_Body;
import com.example.kspcalculator.model.Suns;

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
