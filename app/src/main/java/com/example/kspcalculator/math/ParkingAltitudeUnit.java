package com.example.kspcalculator.math;

import java.math.BigDecimal;

/** Units accepted by the parking-altitude input, with exact decimal conversion. */
public enum ParkingAltitudeUnit {
    METRES(0),
    KILOMETRES(3);

    private final int metreExponent;

    ParkingAltitudeUnit(int metreExponent) {
        this.metreExponent = metreExponent;
    }

    public BigDecimal toMetres(BigDecimal altitude) {
        return altitude.movePointRight(metreExponent);
    }

    public BigDecimal fromMetres(BigDecimal altitude) {
        return altitude.movePointLeft(metreExponent);
    }
}
