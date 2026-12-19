package com.example.kspcalculator.ui.bodyinfo;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.kspcalculator.R;
import com.example.kspcalculator.data.StockKspSolarSystem;
import com.example.kspcalculator.data.StockOrbit;
import com.example.kspcalculator.model.Astronomical_Terms;
import com.example.kspcalculator.model.Celestial_Body;

import java.util.Locale;

/** Pure lookup and formatting helpers for celestial body detail screens. */
public final class CelestialBodyInfoFormatter {
    private static final double KERBIN_GRAVITY_MPS2 = 9.81;
    private static final char[] SUPERSCRIPTS = {'⁰', '¹', '²', '³', '⁴', '⁵', '⁶', '⁷', '⁸', '⁹'};

    private CelestialBodyInfoFormatter() {
    }

    @Nullable
    public static Celestial_Body findBody(@Nullable String bodyId) {
        if (bodyId == null || bodyId.isEmpty()) {
            return null;
        }
        for (Celestial_Body body : StockKspSolarSystem.Stock_Solar_System) {
            if (body.getName().equalsIgnoreCase(bodyId)) {
                return body;
            }
        }
        return null;
    }

    @Nullable
    public static StockOrbit findOrbit(@Nullable Celestial_Body body) {
        if (body == null) {
            return null;
        }
        for (StockOrbit orbit : StockOrbit.values()) {
            if (orbit.name().equalsIgnoreCase(body.getName())) {
                return orbit;
            }
        }
        return null;
    }

    public static String displayName(String rawName) {
        if (rawName == null || rawName.isEmpty()) {
            return "";
        }
        if (rawName.equals(rawName.toUpperCase(Locale.ROOT))) {
            return rawName.substring(0, 1).toUpperCase(Locale.ROOT)
                    + rawName.substring(1).toLowerCase(Locale.ROOT);
        }
        return rawName;
    }

    public static String formatEnumLabel(Enum<?> value) {
        return displayName(value.name());
    }

    public static String formatDiameterKm(float diameterKm) {
        return String.format(Locale.US, "%,.0f km", diameterKm);
    }

    public static String formatDistanceMetres(double metres) {
        if (!Double.isFinite(metres) || metres <= 0) {
            return "—";
        }
        if (metres >= 1e9) {
            return String.format(Locale.US, "%.2f Gm", metres / 1e9);
        }
        if (metres >= 1e3) {
            return String.format(Locale.US, "%,.0f km", metres / 1e3);
        }
        return String.format(Locale.US, "%,.0f m", metres);
    }

    public static String formatSpeedMps(double speedMps) {
        if (!Double.isFinite(speedMps) || speedMps <= 0) {
            return "—";
        }
        if (speedMps >= 1000.0) {
            return String.format(Locale.US, "%.2f km/s", speedMps / 1000.0);
        }
        return String.format(Locale.US, "%.1f m/s", speedMps);
    }

    public static String formatScientific(double value, String unit) {
        if (!Double.isFinite(value) || value == 0.0) {
            return "0 " + unit;
        }
        int exponent = (int) Math.floor(Math.log10(Math.abs(value)));
        double mantissa = value / Math.pow(10.0, exponent);
        if (Math.abs(mantissa) >= 9.995) {
            mantissa /= 10.0;
            exponent++;
        }
        String suffix = unit.isEmpty() ? "" : " " + unit;
        return String.format(Locale.US, "%.2f × 10%s%s", mantissa, toSuperscript(exponent), suffix);
    }

    public static double gravityInGs(float gravityMps2) {
        return gravityMps2 / KERBIN_GRAVITY_MPS2;
    }

    public static double escapeVelocityMps(StockOrbit orbit) {
        return Math.sqrt(2.0 * orbit.getMu() / orbit.getBodyRadius());
    }

    public static double orbitalSpeedMps(StockOrbit orbit) {
        StockOrbit parent = orbit.getParent();
        if (parent == null || orbit.getOrbitRadius() <= 0) {
            return Double.NaN;
        }
        return Math.sqrt(parent.getMu() / orbit.getOrbitRadius());
    }

    @StringRes
    public static int descriptionResId(String bodyName) {
        if (bodyName == null) {
            return 0;
        }
        switch (bodyName.toLowerCase(Locale.ROOT)) {
            case "kerbol": return R.string.body_desc_kerbol;
            case "moho": return R.string.body_desc_moho;
            case "eve": return R.string.body_desc_eve;
            case "gilly": return R.string.body_desc_gilly;
            case "kerbin": return R.string.body_desc_kerbin;
            case "mun": return R.string.body_desc_mun;
            case "minmus": return R.string.body_desc_minmus;
            case "duna": return R.string.body_desc_duna;
            case "ike": return R.string.body_desc_ike;
            case "dres": return R.string.body_desc_dres;
            case "jool": return R.string.body_desc_jool;
            case "laythe": return R.string.body_desc_laythe;
            case "vall": return R.string.body_desc_vall;
            case "tylo": return R.string.body_desc_tylo;
            case "bop": return R.string.body_desc_bop;
            case "pol": return R.string.body_desc_pol;
            case "eeloo": return R.string.body_desc_eeloo;
            default: return 0;
        }
    }

    public static String compositionLabel(Astronomical_Terms composition) {
        return formatEnumLabel(composition);
    }

    private static String toSuperscript(int number) {
        String raw = Integer.toString(number);
        StringBuilder builder = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch == '-') {
                builder.append('⁻');
            } else if (ch >= '0' && ch <= '9') {
                builder.append(SUPERSCRIPTS[ch - '0']);
            } else {
                builder.append(ch);
            }
        }
        return builder.toString();
    }
}
