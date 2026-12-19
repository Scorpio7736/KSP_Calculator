package com.example.kspcalculator.data;

import com.example.kspcalculator.R;
import com.example.kspcalculator.math.KspTransferMath;
import com.example.kspcalculator.model.Celestial_Body;

import java.util.ArrayList;
import java.util.List;

/**
 * Stock KSP orbital parameters in SI units, using semi-major axes as circular orbit radii.
 * Body characteristics: https://wikiwiki.jp/ksp/%E5%A4%A9%E4%BD%93
 */
public enum StockOrbit {
    KERBOL(StockKspSolarSystem.KERBOL, null, 0, 1.1723328e18, 600_000, R.color.ksp_body_kerbol),
    MOHO(StockKspSolarSystem.MOHO, KERBOL, 5_263_138_304L, 1.6860938e11, 0, R.color.ksp_body_moho),
    EVE(StockKspSolarSystem.EVE, KERBOL, 9_832_684_544L, 8.1717302e12, 90_000, R.color.ksp_body_eve),
    KERBIN(StockKspSolarSystem.KERBIN, KERBOL, 13_599_840_256L, 3.5316000e12, 70_000, R.color.ksp_body_kerbin),
    DUNA(StockKspSolarSystem.DUNA, KERBOL, 20_726_155_264L, 3.0136321e11, 50_000, R.color.ksp_body_duna),
    DRES(StockKspSolarSystem.DRES, KERBOL, 40_839_348_203L, 2.1484489e10, 0, R.color.ksp_body_dres),
    JOOL(StockKspSolarSystem.JOOL, KERBOL, 68_773_560_320L, 2.8252800e14, 200_000, R.color.ksp_body_jool),
    EELOO(StockKspSolarSystem.EELOO, KERBOL, 90_118_820_000L, 7.4410815e10, 0, R.color.ksp_body_eeloo),
    GILLY(StockKspSolarSystem.GILLY, EVE, 31_500_000, 8.2894498e6, 0, R.color.ksp_body_gilly),
    MUN(StockKspSolarSystem.MUN, KERBIN, 12_000_000, 6.5138398e10, 0, R.color.ksp_body_mun),
    MINMUS(StockKspSolarSystem.MINMUS, KERBIN, 47_000_000, 1.7658000e9, 0, R.color.ksp_body_minmus),
    IKE(StockKspSolarSystem.IKE, DUNA, 3_200_000, 1.8568369e10, 0, R.color.ksp_body_ike),
    LAYTHE(StockKspSolarSystem.LAYTHE, JOOL, 27_184_000, 1.9620000e12, 50_000, R.color.ksp_body_laythe),
    VALL(StockKspSolarSystem.VALL, JOOL, 43_152_000, 2.0748150e11, 0, R.color.ksp_body_vall),
    TYLO(StockKspSolarSystem.TYLO, JOOL, 68_500_000, 2.8252800e12, 0, R.color.ksp_body_tylo),
    BOP(StockKspSolarSystem.BOP, JOOL, 128_500_000, 2.4868349e9, 0, R.color.ksp_body_bop),
    POL(StockKspSolarSystem.POL, JOOL, 179_890_000, 7.2170208e8, 0, R.color.ksp_body_pol);

    private final Celestial_Body body;
    private final StockOrbit parent;
    private final double orbitRadius;
    private final double mu;
    private final double atmosphereHeight;
    private final int mapColorResId;

    StockOrbit(Celestial_Body body, StockOrbit parent, double orbitRadius, double mu,
            double atmosphereHeight, int mapColorResId) {
        this.body = body;
        this.parent = parent;
        this.orbitRadius = orbitRadius;
        this.mu = mu;
        this.atmosphereHeight = atmosphereHeight;
        this.mapColorResId = mapColorResId;
    }

    public StockOrbit getParent() { return parent; }
    public double getMu() { return mu; }
    public double getOrbitRadius() { return orbitRadius; }
    public double getBodyRadius() { return body.getDiameterKm() * 500.0; }
    public double getAtmosphereHeight() { return atmosphereHeight; }
    public int getMapColorResId() { return mapColorResId; }

    public double getSoiRadius() {
        return parent == null ? Double.POSITIVE_INFINITY
                : KspTransferMath.sphereOfInfluenceRadius(orbitRadius, mu, parent.mu);
    }

    public List<StockOrbit> getDestinations() {
        List<StockOrbit> destinations = new ArrayList<>();
        if (parent != null) {
            for (StockOrbit candidate : values()) {
                if (candidate != this && candidate.parent == parent) {
                    destinations.add(candidate);
                }
            }
        }
        return destinations;
    }

    public static List<StockOrbit> getOrigins() {
        List<StockOrbit> origins = new ArrayList<>();
        for (StockOrbit candidate : values()) {
            if (!candidate.getDestinations().isEmpty()) {
                origins.add(candidate);
            }
        }
        return origins;
    }

    public KspTransferMath.TransferResult transferTo(StockOrbit destination, double parkingAltitude) {
        if (destination == null || destination == this || parent == null || destination.parent != parent) {
            throw new IllegalArgumentException("Choose different bodies orbiting the same parent");
        }
        return KspTransferMath.calculateTransfer(parent.mu, orbitRadius, destination.orbitRadius,
                mu, getBodyRadius(), getSoiRadius(), parkingAltitude);
    }

    @Override
    public String toString() {
        return this == KERBOL ? "Kerbol" : body.getName();
    }
}
