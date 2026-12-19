package com.example.kspcalculator.data;

import com.example.kspcalculator.R;
import com.example.kspcalculator.math.KspTransferMath;

import org.junit.Test;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class StockOrbitTest {
    @Test
    public void kerbinToDunaUsesStockOrbitalParametersAndMetres() {
        KspTransferMath.TransferResult result = StockOrbit.KERBIN.transferTo(StockOrbit.DUNA, 100_000);

        assertEquals(600_000, StockOrbit.KERBIN.getBodyRadius(), 0);
        assertEquals(84_159_286, StockOrbit.KERBIN.getSoiRadius(), 2);
        assertEquals(44.36, result.phaseAngleDegrees, 0.02);
        assertEquals(150.32, result.ejectionAngleDegrees, 0.02);
        assertEquals(3293.89, result.ejectionVelocityMps, 0.02);
        assertEquals(1047.75, result.ejectionBurnDeltaVMps, 0.02);
    }

    @Test
    public void destinationListOnlyContainsOtherBodiesWithSameParent() {
        assertEquals(List.of(StockOrbit.MOHO, StockOrbit.EVE, StockOrbit.DUNA,
                StockOrbit.DRES, StockOrbit.JOOL, StockOrbit.EELOO), StockOrbit.KERBIN.getDestinations());
        assertEquals(List.of(StockOrbit.MINMUS), StockOrbit.MUN.getDestinations());
        assertEquals(List.of(StockOrbit.VALL, StockOrbit.TYLO, StockOrbit.BOP, StockOrbit.POL),
                StockOrbit.LAYTHE.getDestinations());
        assertTrue(StockOrbit.GILLY.getDestinations().isEmpty());
        assertTrue(StockOrbit.IKE.getDestinations().isEmpty());
        assertFalse(StockOrbit.getOrigins().contains(StockOrbit.KERBOL));
        for (StockOrbit origin : StockOrbit.getOrigins()) {
            assertFalse(origin.getDestinations().isEmpty());
            for (StockOrbit destination : origin.getDestinations()) {
                assertEquals(origin.getParent(), destination.getParent());
                assertFalse(origin == destination);
            }
        }
    }

    @Test
    public void moonTransfersUsePlanetaryParentGravity() {
        KspTransferMath.TransferResult result = StockOrbit.MUN.transferTo(StockOrbit.MINMUS, 20_000);
        KspTransferMath.TransferResult expected = KspTransferMath.calculateTransfer(
                StockOrbit.KERBIN.getMu(), 12_000_000, 47_000_000, StockOrbit.MUN.getMu(),
                200_000, StockOrbit.MUN.getSoiRadius(), 20_000);

        assertEquals(expected.phaseAngleDegrees, result.phaseAngleDegrees, 1e-9);
        assertEquals(expected.ejectionBurnDeltaVMps, result.ejectionBurnDeltaVMps, 1e-9);
        assertTrue(result.outwardTransfer);
    }

    @Test
    public void unsupportedTransfersAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> StockOrbit.KERBIN.transferTo(StockOrbit.KERBIN, 100_000));
        assertThrows(IllegalArgumentException.class,
                () -> StockOrbit.KERBIN.transferTo(StockOrbit.MUN, 100_000));
        assertThrows(IllegalArgumentException.class,
                () -> StockOrbit.KERBOL.transferTo(StockOrbit.KERBIN, 100_000));
    }

    @Test
    public void eachBodyHasItsOwnMapColorResource() {
        assertEquals(R.color.ksp_body_kerbin, StockOrbit.KERBIN.getMapColorResId());
        assertEquals(R.color.ksp_body_duna, StockOrbit.DUNA.getMapColorResId());
        assertEquals(R.color.ksp_body_eve, StockOrbit.EVE.getMapColorResId());
        assertEquals(R.color.ksp_body_jool, StockOrbit.JOOL.getMapColorResId());

        Set<Integer> colors = new HashSet<>();
        for (StockOrbit body : StockOrbit.values()) {
            assertTrue(body.getMapColorResId() != 0);
            assertTrue(colors.add(body.getMapColorResId()));
        }
    }
}
