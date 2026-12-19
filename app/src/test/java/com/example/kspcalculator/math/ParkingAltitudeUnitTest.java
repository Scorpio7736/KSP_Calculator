package com.example.kspcalculator.math;

import com.example.kspcalculator.data.StockOrbit;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;

public class ParkingAltitudeUnitTest {
    @Test
    public void metresAndKilometresConvertWithoutLosingFractionalAltitude() {
        BigDecimal metres = new BigDecimal("123456.789");
        BigDecimal kilometres = ParkingAltitudeUnit.KILOMETRES.fromMetres(metres);

        assertEquals(new BigDecimal("123.456789"), kilometres);
        assertEquals(metres, ParkingAltitudeUnit.KILOMETRES.toMetres(kilometres));
        assertEquals(metres, ParkingAltitudeUnit.METRES.toMetres(metres));
    }

    @Test
    public void switchingUnitsPreservesAllTransferResults() {
        double altitudeInMetres = ParkingAltitudeUnit.METRES.toMetres(new BigDecimal("97500")).doubleValue();
        double altitudeInKilometres = ParkingAltitudeUnit.KILOMETRES.toMetres(new BigDecimal("97.5")).doubleValue();
        KspTransferMath.TransferResult metres = StockOrbit.KERBIN.transferTo(StockOrbit.DUNA, altitudeInMetres);
        KspTransferMath.TransferResult kilometres = StockOrbit.KERBIN.transferTo(StockOrbit.DUNA, altitudeInKilometres);

        assertEquals(metres.phaseAngleDegrees, kilometres.phaseAngleDegrees, 0);
        assertEquals(metres.ejectionAngleDegrees, kilometres.ejectionAngleDegrees, 0);
        assertEquals(metres.ejectionVelocityMps, kilometres.ejectionVelocityMps, 0);
        assertEquals(metres.ejectionBurnDeltaVMps, kilometres.ejectionBurnDeltaVMps, 0);
    }
}
