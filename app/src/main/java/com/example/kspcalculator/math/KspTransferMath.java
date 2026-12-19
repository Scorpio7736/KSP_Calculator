package com.example.kspcalculator.math;

/**
 * Patched-conic Hohmann transfer estimates for two bodies orbiting the same parent.
 * Assumes circular, coplanar body orbits and a circular, prograde parking orbit.
 * All inputs use metres, seconds and gravitational parameters (mu) in m^3/s^2.
 * Angles returned to the caller are in degrees.
 * See https://ksp.olex.biz/ for the guide to the transfer geometry.
 */
public final class KspTransferMath {

    private KspTransferMath() {
    }

    /** Calculate a complete departure solution. Parking altitude is above the origin's surface. */
    public static TransferResult calculateTransfer(double parentMu, double originOrbitRadius,
            double destinationOrbitRadius, double originMu, double originBodyRadius,
            double originSoiRadius, double parkingAltitude) {
        requirePositive(originBodyRadius, "Origin body radius");
        requireNonNegative(parkingAltitude, "Parking altitude");
        if (originOrbitRadius == destinationOrbitRadius) {
            throw new IllegalArgumentException("Transfer requires distinct orbital radii");
        }

        double parkingRadius = originBodyRadius + parkingAltitude;
        double duration = transferTimeSeconds(parentMu, originOrbitRadius, destinationOrbitRadius);
        double phase = phaseAngleDegrees(originOrbitRadius, destinationOrbitRadius);
        double departureDeltaV = transferDepartureDeltaV(parentMu, originOrbitRadius,
                destinationOrbitRadius);
        double exitSpeed = Math.abs(departureDeltaV);
        double parkingSpeed = circularOrbitalSpeed(originMu, parkingRadius);
        double ejectionSpeed = ejectionVelocity(originMu, parkingRadius, originSoiRadius, exitSpeed);
        double ejectionAngle = ejectionAngleDegrees(originMu, parkingRadius, originSoiRadius,
                ejectionSpeed);

        return new TransferResult(phase, ejectionAngle, ejectionSpeed, ejectionSpeed - parkingSpeed,
                duration, parkingSpeed, exitSpeed, destinationOrbitRadius > originOrbitRadius);
    }

    public static double circularOrbitalSpeed(double mu, double radius) {
        requirePositive(mu, "Gravitational parameter");
        requirePositive(radius, "Orbital radius");
        return Math.sqrt(mu / radius);
    }

    public static double orbitalPeriodSeconds(double mu, double radius) {
        return 2.0 * Math.PI * radius / circularOrbitalSpeed(mu, radius);
    }

    /** Radius of the origin's sphere of influence using the patched-conic approximation. */
    public static double sphereOfInfluenceRadius(double orbitRadius, double bodyMu, double parentMu) {
        requirePositive(orbitRadius, "Orbital radius");
        requirePositive(bodyMu, "Body gravitational parameter");
        requirePositive(parentMu, "Parent gravitational parameter");
        return orbitRadius * Math.pow(bodyMu / parentMu, 0.4);
    }

    /** Time for half an orbit along the Hohmann transfer ellipse. */
    public static double transferTimeSeconds(double parentMu, double originRadius,
            double destinationRadius) {
        return orbitalPeriodSeconds(parentMu, transferSemiMajorAxis(originRadius, destinationRadius))
                / 2.0;
    }

    /** Destination angle relative to the origin (positive ahead, negative behind), in [-180, 180). */
    public static double phaseAngleDegrees(double originRadius, double destinationRadius) {
        double semiMajorAxis = transferSemiMajorAxis(originRadius, destinationRadius);
        double angle = 180.0 * (1.0 - Math.pow(semiMajorAxis / destinationRadius, 1.5));
        double normalizedAngle = angle % 360.0;
        if (normalizedAngle >= 180.0) {
            normalizedAngle -= 360.0;
        } else if (normalizedAngle < -180.0) {
            normalizedAngle += 360.0;
        }
        return normalizedAngle;
    }

    /** Signed velocity change relative to the origin on its orbit around the common parent. */
    public static double transferDepartureDeltaV(double parentMu, double originRadius,
            double destinationRadius) {
        double semiMajorAxis = transferSemiMajorAxis(originRadius, destinationRadius);
        double circularSpeed = circularOrbitalSpeed(parentMu, originRadius);
        double transferSpeed = circularSpeed * Math.sqrt(2.0 - originRadius / semiMajorAxis);
        return transferSpeed - circularSpeed;
    }

    /** Speed needed in the parking orbit after the burn to reach the specified speed at the SOI. */
    public static double ejectionVelocity(double originMu, double parkingRadius,
            double soiRadius, double soiExitSpeed) {
        validateEjectionOrbit(originMu, parkingRadius, soiRadius);
        requirePositive(soiExitSpeed, "SOI exit speed");

        double speed = Math.sqrt(soiExitSpeed * soiExitSpeed
                + 2.0 * originMu * (1.0 / parkingRadius - 1.0 / soiRadius));
        // Angular momentum requires at least this tangential speed at the SOI.
        double minimumExitSpeed = speed * parkingRadius / soiRadius;
        if (soiExitSpeed < minimumExitSpeed) {
            throw new IllegalArgumentException("Required exit speed cannot reach the sphere of influence");
        }
        return speed;
    }

    /**
     * Burn position before the origin's orbital prograde (outward transfer) or retrograde
     * (inward transfer) direction, measured along the prograde parking orbit.
     * Uses the velocity direction at the finite SOI boundary, including elliptical escapes.
     */
    public static double ejectionAngleDegrees(double originMu, double parkingRadius,
            double soiRadius, double ejectionSpeed) {
        validateEjectionOrbit(originMu, parkingRadius, soiRadius);
        requirePositive(ejectionSpeed, "Ejection speed");

        double angularMomentum = parkingRadius * ejectionSpeed;
        double semiLatusRectum = angularMomentum * angularMomentum / originMu;
        double eccentricity = semiLatusRectum / parkingRadius - 1.0;
        if (eccentricity <= 0.0) {
            throw new IllegalArgumentException("Ejection requires a prograde burn from the parking orbit");
        }

        // The conic equation gives the spacecraft's position on reaching the SOI.
        double cosine = (semiLatusRectum / soiRadius - 1.0) / eccentricity;
        if (cosine < -1.0 - 1e-12 || cosine > 1.0 + 1e-12) {
            throw new IllegalArgumentException("Ejection orbit does not reach the sphere of influence");
        }
        double trueAnomaly = Math.acos(Math.max(-1.0, Math.min(1.0, cosine)));

        // The outgoing velocity is tilted from the radial direction by atan2(vTangential, vRadial).
        double radialSpeed = originMu / angularMomentum * eccentricity * Math.sin(trueAnomaly);
        double tangentialSpeed = angularMomentum / soiRadius;
        return Math.toDegrees(trueAnomaly + Math.atan2(tangentialSpeed, radialSpeed));
    }

    private static double transferSemiMajorAxis(double originRadius, double destinationRadius) {
        requirePositive(originRadius, "Origin orbital radius");
        requirePositive(destinationRadius, "Destination orbital radius");
        return originRadius / 2.0 + destinationRadius / 2.0;
    }

    private static void validateEjectionOrbit(double mu, double parkingRadius, double soiRadius) {
        requirePositive(mu, "Origin gravitational parameter");
        requirePositive(parkingRadius, "Parking radius");
        requirePositive(soiRadius, "Sphere of influence radius");
        if (parkingRadius >= soiRadius) {
            throw new IllegalArgumentException("Parking orbit must be inside the sphere of influence");
        }
    }

    private static void requirePositive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(name + " must be finite and positive");
        }
    }

    private static void requireNonNegative(double value, String name) {
        if (!Double.isFinite(value) || value < 0.0) {
            throw new IllegalArgumentException(name + " must be finite and non-negative");
        }
    }

    /** Immutable values from the departure calculation, ready for display in the fragment. */
    public static final class TransferResult {
        public final double phaseAngleDegrees;
        public final double ejectionAngleDegrees;
        public final double ejectionVelocityMps;
        public final double ejectionBurnDeltaVMps;
        public final double transferTimeSeconds;
        public final double parkingVelocityMps;
        public final double soiExitVelocityMps;
        public final boolean outwardTransfer;

        private TransferResult(double phaseAngleDegrees, double ejectionAngleDegrees,
                double ejectionVelocityMps, double ejectionBurnDeltaVMps, double transferTimeSeconds,
                double parkingVelocityMps, double soiExitVelocityMps, boolean outwardTransfer) {
            this.phaseAngleDegrees = phaseAngleDegrees;
            this.ejectionAngleDegrees = ejectionAngleDegrees;
            this.ejectionVelocityMps = ejectionVelocityMps;
            this.ejectionBurnDeltaVMps = ejectionBurnDeltaVMps;
            this.transferTimeSeconds = transferTimeSeconds;
            this.parkingVelocityMps = parkingVelocityMps;
            this.soiExitVelocityMps = soiExitVelocityMps;
            this.outwardTransfer = outwardTransfer;
        }
    }
}
