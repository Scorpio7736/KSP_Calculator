package com.example.kspcalculator.math;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class KspTransferMathTest {
    // Published practice examples from Kosmo-not's interplanetary transfer guide.
    private static final double PARENT_MU = 1.167922e18;
    private static final double ORIGIN_MU = 3.530461e12;
    private static final double ORIGIN_ORBIT = 13.5e9;
    private static final double ORIGIN_RADIUS = 600_000;
    private static final double SOI_RADIUS = 82_000_000;
    private static final double PARKING_ALTITUDE = 100_000;

    @Test
    public void outwardTransferMatchesPublishedExample() {
        KspTransferMath.TransferResult result = transferTo(3.0 * ORIGIN_ORBIT);

        assertTrue(result.outwardTransfer);
        assertEquals(82.0, result.phaseAngleDegrees, 0.1);
        assertEquals(122.7, result.ejectionAngleDegrees, 0.2);
        assertEquals(3790.9, result.ejectionVelocityMps, 0.1);
        assertEquals(1545.1, result.ejectionBurnDeltaVMps, 0.1);
        assertEquals(2090.4, result.soiExitVelocityMps, 0.1);
        assertEquals(12_897_000, result.transferTimeSeconds, 100);
    }

    @Test
    public void inwardTransferMatchesPublishedExample() {
        KspTransferMath.TransferResult result = transferTo(0.7 * ORIGIN_ORBIT);

        assertFalse(result.outwardTransfer);
        assertEquals(-60.9, result.phaseAngleDegrees, 0.1);
        assertEquals(152.3, result.ejectionAngleDegrees, 0.2);
        assertEquals(3277.4, result.ejectionVelocityMps, 0.1);
        assertEquals(1031.6, result.ejectionBurnDeltaVMps, 0.1);
        assertEquals(860.5, result.soiExitVelocityMps, 0.1);
        assertEquals(3_573_300, result.transferTimeSeconds, 100);
    }

    @Test
    public void ellipticalEjectionCanReachFiniteSphereOfInfluence() {
        KspTransferMath.TransferResult result = transferTo(1.06 * ORIGIN_ORBIT);
        double parkingRadius = ORIGIN_RADIUS + PARKING_ALTITUDE;
        double eccentricity = parkingRadius * result.ejectionVelocityMps
                * result.ejectionVelocityMps / ORIGIN_MU - 1.0;
        double exitEnergy = result.soiExitVelocityMps * result.soiExitVelocityMps / 2.0
                - ORIGIN_MU / SOI_RADIUS;
        double parkingEnergy = result.ejectionVelocityMps * result.ejectionVelocityMps / 2.0
                - ORIGIN_MU / parkingRadius;

        assertTrue(eccentricity > 0.0 && eccentricity < 1.0);
        assertEquals(parkingEnergy, exitEnergy, 1e-6);
        assertEquals(186.7834, result.ejectionAngleDegrees, 0.01);
        assertTrue(result.ejectionBurnDeltaVMps > 0.0);
    }

    @Test
    public void invalidOrUnreachableOrbitsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> transferTo(ORIGIN_ORBIT));
        assertThrows(IllegalArgumentException.class, () -> transferTo(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> KspTransferMath.calculateTransfer(
                PARENT_MU, ORIGIN_ORBIT, 2 * ORIGIN_ORBIT, ORIGIN_MU, ORIGIN_RADIUS,
                SOI_RADIUS, -1));
        assertThrows(IllegalArgumentException.class, () -> KspTransferMath.ejectionVelocity(
                ORIGIN_MU, SOI_RADIUS, SOI_RADIUS, 1000));
        assertThrows(IllegalArgumentException.class, () -> KspTransferMath.ejectionVelocity(
                ORIGIN_MU, 700_000, SOI_RADIUS, 1));
    }

    @Test
    public void largePhaseAnglesAreNormalized() {
        double angle = KspTransferMath.phaseAngleDegrees(1e9, 1e8);
        assertTrue(angle >= -180.0 && angle < 180.0);
        assertEquals(0.0, (angle - 180.0 * (1.0 - Math.pow(5.5, 1.5))) % 360.0, 1e-9);
    }

    @Test
    public void circularOrbitSpeedAndPeriodMatchAnalyticExample() {
        assertEquals(100.0, KspTransferMath.circularOrbitalSpeed(1_000_000, 100), 1e-10);
        assertEquals(2.0 * Math.PI, KspTransferMath.orbitalPeriodSeconds(1_000_000, 100), 1e-10);
        assertEquals(50.0, KspTransferMath.circularOrbitalSpeed(1_000_000, 400), 1e-10);
        assertEquals(16.0 * Math.PI, KspTransferMath.orbitalPeriodSeconds(1_000_000, 400), 1e-10);
    }

    @Test
    public void sphereOfInfluenceUsesBodyToParentMassRatio() {
        assertEquals(1000.0, KspTransferMath.sphereOfInfluenceRadius(100_000, 1, 100_000), 1e-9);
        assertEquals(2000.0, KspTransferMath.sphereOfInfluenceRadius(200_000, 1, 100_000), 1e-9);
    }

    @Test
    public void transferTimeIsSymmetricAndDepartureDeltaVHasCorrectSign() {
        double outerRadius = ORIGIN_ORBIT * 3;
        double outwardTime = KspTransferMath.transferTimeSeconds(PARENT_MU, ORIGIN_ORBIT, outerRadius);
        double inwardTime = KspTransferMath.transferTimeSeconds(PARENT_MU, outerRadius, ORIGIN_ORBIT);

        assertEquals(outwardTime, inwardTime, 1e-6);
        assertEquals(2090.402, KspTransferMath.transferDepartureDeltaV(PARENT_MU, ORIGIN_ORBIT,
                outerRadius), 0.001);
        assertTrue(KspTransferMath.transferDepartureDeltaV(PARENT_MU, outerRadius, ORIGIN_ORBIT) < 0);
        assertEquals(0.0, KspTransferMath.transferDepartureDeltaV(PARENT_MU, ORIGIN_ORBIT,
                ORIGIN_ORBIT), 1e-10);
    }

    @Test
    public void parabolicEjectionAngleAccountsForFiniteSphereOfInfluence() {
        double ejectionSpeed = Math.sqrt(20_000);

        assertEquals(161.565051, KspTransferMath.ejectionAngleDegrees(1_000_000, 100, 1000,
                ejectionSpeed), 1e-5);
        assertEquals(ejectionSpeed, KspTransferMath.ejectionVelocity(1_000_000, 100, 1000,
                Math.sqrt(2000)), 1e-9);
    }

    @Test
    public void parkingAltitudeIsMeasuredFromSurface() {
        KspTransferMath.TransferResult atSurface = KspTransferMath.calculateTransfer(PARENT_MU,
                ORIGIN_ORBIT, ORIGIN_ORBIT * 3, ORIGIN_MU, ORIGIN_RADIUS, SOI_RADIUS, 0);
        KspTransferMath.TransferResult aboveSurface = transferTo(ORIGIN_ORBIT * 3);

        assertEquals(Math.sqrt(ORIGIN_MU / ORIGIN_RADIUS), atSurface.parkingVelocityMps, 1e-8);
        assertEquals(Math.sqrt(ORIGIN_MU / (ORIGIN_RADIUS + PARKING_ALTITUDE)),
                aboveSurface.parkingVelocityMps, 1e-8);
        assertEquals(aboveSurface.ejectionVelocityMps - aboveSurface.parkingVelocityMps,
                aboveSurface.ejectionBurnDeltaVMps, 1e-8);
        assertTrue(atSurface.parkingVelocityMps > aboveSurface.parkingVelocityMps);
        assertEquals(atSurface.phaseAngleDegrees, aboveSurface.phaseAngleDegrees, 1e-10);
    }

    @Test
    public void individualCalculationsRejectNonPhysicalInputs() {
        assertThrows(IllegalArgumentException.class, () -> KspTransferMath.circularOrbitalSpeed(0, 100));
        assertThrows(IllegalArgumentException.class, () -> KspTransferMath.orbitalPeriodSeconds(100, -1));
        assertThrows(IllegalArgumentException.class, () -> KspTransferMath.sphereOfInfluenceRadius(100,
                Double.POSITIVE_INFINITY, 1000));
        assertThrows(IllegalArgumentException.class, () -> KspTransferMath.sphereOfInfluenceRadius(100,
                1, 0));
        assertThrows(IllegalArgumentException.class, () -> KspTransferMath.phaseAngleDegrees(0, 100));
        assertThrows(IllegalArgumentException.class, () -> KspTransferMath.transferTimeSeconds(-1, 100, 200));
        assertThrows(IllegalArgumentException.class, () -> KspTransferMath.ejectionVelocity(1000, 100,
                1000, 0));
        assertThrows(IllegalArgumentException.class, () -> KspTransferMath.ejectionAngleDegrees(1000, 100,
                1000, 1));
        assertThrows(IllegalArgumentException.class, () -> KspTransferMath.ejectionAngleDegrees(1_000_000,
                100, 1000, 110));
    }

    private KspTransferMath.TransferResult transferTo(double destinationOrbit) {
        return KspTransferMath.calculateTransfer(PARENT_MU, ORIGIN_ORBIT, destinationOrbit,
                ORIGIN_MU, ORIGIN_RADIUS, SOI_RADIUS, PARKING_ALTITUDE);
    }
}
