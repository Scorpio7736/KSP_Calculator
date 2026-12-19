package com.example.kspcalculator.ui.bodyinfo;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.IdRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.example.kspcalculator.R;
import com.example.kspcalculator.data.StockOrbit;
import com.example.kspcalculator.model.Astronomical_Terms;
import com.example.kspcalculator.model.Celestial_Body;
import com.example.kspcalculator.model.Moon;
import com.example.kspcalculator.model.Moons;
import com.example.kspcalculator.model.Planet;
import com.example.kspcalculator.model.Sun;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;
import java.util.Locale;

/** Populates the shared celestial body detail layout for suns, planets, and moons. */
public final class CelestialBodyInfoBinder {
    private CelestialBodyInfoBinder() {
    }

    public static void bind(View root, @Nullable String requestedBodyId, String defaultBodyId) {
        Context context = root.getContext();
        Celestial_Body body = CelestialBodyInfoFormatter.findBody(requestedBodyId);
        if (body == null) {
            body = CelestialBodyInfoFormatter.findBody(defaultBodyId);
        }
        if (body == null) {
            return;
        }
        StockOrbit orbit = CelestialBodyInfoFormatter.findOrbit(body);
        int accentColor = ContextCompat.getColor(context,
                orbit != null ? orbit.getMapColorResId() : R.color.ksp_cyan);

        bindHero(root, context, body, accentColor);
        bindHighlightStats(root, context, body, orbit);
        bindTraitChips(root, context, body, orbit);
        bindProperties(root, context, body, orbit);
        bindRelations(root, context, body);
    }

    private static void bindHero(View root, Context context, Celestial_Body body, @ColorInt int accentColor) {
        ImageView image = root.findViewById(R.id.body_image);
        image.setImageResource(body.getImageResId());

        View glow = root.findViewById(R.id.body_glow);
        GradientDrawable radialGlow = new GradientDrawable();
        radialGlow.setShape(GradientDrawable.OVAL);
        radialGlow.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        radialGlow.setGradientRadius(dpToPx(context, 78));
        radialGlow.setColors(new int[]{
                ColorUtils.setAlphaComponent(accentColor, 85),
                ColorUtils.setAlphaComponent(accentColor, 24),
                ColorUtils.setAlphaComponent(accentColor, 0)
        });
        glow.setBackground(radialGlow);

        View accentBar = root.findViewById(R.id.body_accent_bar);
        GradientDrawable bar = new GradientDrawable();
        bar.setShape(GradientDrawable.RECTANGLE);
        bar.setCornerRadius(dpToPx(context, 2));
        bar.setColor(accentColor);
        accentBar.setBackground(bar);

        TextView name = root.findViewById(R.id.body_name);
        name.setText(CelestialBodyInfoFormatter.displayName(body.getName()));

        TextView subtitle = root.findViewById(R.id.body_subtitle);
        String composition = CelestialBodyInfoFormatter.compositionLabel(body.getComposition());
        if (body instanceof Sun) {
            subtitle.setText(context.getString(R.string.body_info_subtitle_sun, composition));
        } else if (body instanceof Planet) {
            subtitle.setText(context.getString(R.string.body_info_subtitle_planet, composition));
        } else if (body instanceof Moon) {
            String parentName = CelestialBodyInfoFormatter.formatEnumLabel(((Moon) body).getOrbits());
            subtitle.setText(context.getString(R.string.body_info_subtitle_moon, parentName, composition));
        }

        TextView description = root.findViewById(R.id.body_description);
        @StringRes int descRes = CelestialBodyInfoFormatter.descriptionResId(body.getName());
        if (descRes != 0) {
            description.setText(descRes);
            description.setVisibility(View.VISIBLE);
        } else {
            description.setVisibility(View.GONE);
        }
    }

    private static void bindHighlightStats(View root, Context context, Celestial_Body body,
            @Nullable StockOrbit orbit) {
        TextView gravityValue = root.findViewById(R.id.stat_gravity_value);
        TextView gravitySub = root.findViewById(R.id.stat_gravity_sub);
        gravityValue.setText(context.getString(R.string.body_info_gravity_value, body.getGravityMps2()));
        gravitySub.setText(context.getString(R.string.body_info_gravity_g,
                CelestialBodyInfoFormatter.gravityInGs(body.getGravityMps2())));

        TextView diameterValue = root.findViewById(R.id.stat_diameter_value);
        diameterValue.setText(CelestialBodyInfoFormatter.formatDiameterKm(body.getDiameterKm()));

        TextView atmosphereValue = root.findViewById(R.id.stat_atmosphere_value);
        if (orbit != null && orbit.getAtmosphereHeight() > 0) {
            atmosphereValue.setText(CelestialBodyInfoFormatter.formatDistanceMetres(orbit.getAtmosphereHeight()));
        } else if (body.hasAtmosphere()) {
            atmosphereValue.setText(R.string.body_info_atmosphere);
        } else {
            atmosphereValue.setText(R.string.body_info_none);
        }
    }

    private static void bindTraitChips(View root, Context context, Celestial_Body body,
            @Nullable StockOrbit orbit) {
        ChipGroup chipGroup = root.findViewById(R.id.body_chips);
        chipGroup.removeAllViews();

        if (body.hasAtmosphere() && orbit != null && orbit.getAtmosphereHeight() > 0) {
            addTraitChip(chipGroup, context,
                    context.getString(R.string.body_info_chip_atmosphere,
                            CelestialBodyInfoFormatter.formatDistanceMetres(orbit.getAtmosphereHeight())),
                    R.color.ksp_cyan);
        } else if (!body.hasAtmosphere()) {
            addTraitChip(chipGroup, context,
                    context.getString(R.string.body_info_chip_no_atmosphere),
                    R.color.ksp_text_muted);
        }

        if (body.supportsLife()) {
            addTraitChip(chipGroup, context,
                    context.getString(R.string.body_info_chip_life),
                    R.color.ksp_kerbal_green);
        }
        if (body.hasOceans()) {
            addTraitChip(chipGroup, context,
                    context.getString(R.string.body_info_chip_oceans),
                    R.color.ksp_body_kerbin);
        }
        if (body.hasLand()) {
            addTraitChip(chipGroup, context,
                    context.getString(R.string.body_info_chip_land),
                    R.color.ksp_orbit_line);
        } else if (body.getComposition() == Astronomical_Terms.GASEOUS) {
            addTraitChip(chipGroup, context,
                    context.getString(R.string.body_info_chip_gas),
                    R.color.ksp_body_jool);
        } else if (body.getComposition() == Astronomical_Terms.PLASMA) {
            addTraitChip(chipGroup, context,
                    context.getString(R.string.body_info_chip_plasma),
                    R.color.ksp_star_yellow);
        }
    }

    private static void bindProperties(View root, Context context, Celestial_Body body,
            @Nullable StockOrbit orbit) {
        LinearLayout container = root.findViewById(R.id.body_properties_container);
        container.removeAllViews();

        addPropertyRow(container, context, R.string.body_info_type,
                CelestialBodyInfoFormatter.formatEnumLabel(body.getType()), false);
        addPropertyRow(container, context, R.string.body_info_composition,
                CelestialBodyInfoFormatter.compositionLabel(body.getComposition()), true);
        addPropertyRow(container, context, R.string.body_info_mass,
                CelestialBodyInfoFormatter.formatScientific(body.getMassTonnes(), "t"), true);
        addPropertyRow(container, context, R.string.body_info_radius,
                CelestialBodyInfoFormatter.formatDiameterKm(body.getDiameterKm() / 2f), true);

        if (orbit != null) {
            addPropertyRow(container, context, R.string.body_info_escape_velocity,
                    CelestialBodyInfoFormatter.formatSpeedMps(
                            CelestialBodyInfoFormatter.escapeVelocityMps(orbit)), true);
        }

        if (body instanceof Sun) {
            Sun sun = (Sun) body;
            addPropertyRow(container, context, R.string.body_info_luminosity,
                    CelestialBodyInfoFormatter.formatScientific(sun.getLuminosity(), "W"), true);
            if (sun.getSurfaceTempK() >= 0) {
                addPropertyRow(container, context, R.string.body_info_surface_temp,
                        String.format(Locale.US, "%,.0f K", sun.getSurfaceTempK()), true);
            }
        }

        if (orbit != null && orbit.getParent() != null) {
            addPropertyRow(container, context, R.string.body_info_orbits,
                    orbit.getParent().toString(), true);
            addPropertyRow(container, context, R.string.body_info_semi_major_axis,
                    CelestialBodyInfoFormatter.formatDistanceMetres(orbit.getOrbitRadius()), true);
            addPropertyRow(container, context, R.string.body_info_orbital_speed,
                    CelestialBodyInfoFormatter.formatSpeedMps(
                            CelestialBodyInfoFormatter.orbitalSpeedMps(orbit)), true);
            addPropertyRow(container, context, R.string.body_info_soi,
                    CelestialBodyInfoFormatter.formatDistanceMetres(orbit.getSoiRadius()), true);
        }

        addPropertyRow(container, context, R.string.body_info_atmosphere_height,
                orbit != null && orbit.getAtmosphereHeight() > 0
                        ? CelestialBodyInfoFormatter.formatDistanceMetres(orbit.getAtmosphereHeight())
                        : context.getString(R.string.body_info_none), true);
    }

    private static void bindRelations(View root, Context context, Celestial_Body body) {
        MaterialCardView card = root.findViewById(R.id.body_relations_card);
        TextView title = root.findViewById(R.id.body_relations_title);
        ChipGroup chipGroup = root.findViewById(R.id.body_relations_chips);
        chipGroup.removeAllViews();

        if (body instanceof Planet) {
            Planet planet = (Planet) body;
            List<Moons> moons = planet.getMoons();
            if (moons.isEmpty()) {
                card.setVisibility(View.GONE);
                return;
            }
            card.setVisibility(View.VISIBLE);
            title.setText(context.getString(R.string.body_info_section_moons, moons.size()));
            for (Moons moon : moons) {
                String moonName = CelestialBodyInfoFormatter.formatEnumLabel(moon);
                Celestial_Body moonBody = CelestialBodyInfoFormatter.findBody(moon.name());
                StockOrbit moonOrbit = CelestialBodyInfoFormatter.findOrbit(moonBody);
                @ColorRes int colorRes = moonOrbit != null ? moonOrbit.getMapColorResId() : R.color.ksp_cyan;
                addNavigationChip(root, chipGroup, context, moonName, colorRes,
                        R.id.nav_moon_info, moon.name().toLowerCase(Locale.ROOT));
            }
        } else if (body instanceof Moon) {
            Moon moon = (Moon) body;
            String parentName = CelestialBodyInfoFormatter.formatEnumLabel(moon.getOrbits());
            Celestial_Body parentBody = CelestialBodyInfoFormatter.findBody(moon.getOrbits().name());
            StockOrbit parentOrbit = CelestialBodyInfoFormatter.findOrbit(parentBody);
            @ColorRes int colorRes = parentOrbit != null ? parentOrbit.getMapColorResId() : R.color.ksp_cyan;
            card.setVisibility(View.VISIBLE);
            title.setText(R.string.body_info_section_orbiting);
            addNavigationChip(root, chipGroup, context, parentName, colorRes,
                    R.id.nav_planet_info_details, moon.getOrbits().name().toLowerCase(Locale.ROOT));
        } else {
            card.setVisibility(View.GONE);
        }
    }

    private static void addTraitChip(ChipGroup group, Context context, String label, @ColorRes int colorRes) {
        int color = ContextCompat.getColor(context, colorRes);
        Chip chip = new Chip(context);
        chip.setText(label);
        chip.setClickable(false);
        chip.setCheckable(false);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setChipStrokeWidth(dpToPx(context, 1));
        chip.setChipStrokeColor(ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 180)));
        chip.setChipBackgroundColor(ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 36)));
        chip.setEnsureMinTouchTargetSize(false);
        group.addView(chip);
    }

    private static void addNavigationChip(View root, ChipGroup group, Context context, String label,
            @ColorRes int colorRes, @IdRes int destinationId, String targetBodyId) {
        int color = ContextCompat.getColor(context, colorRes);
        Chip chip = new Chip(context);
        chip.setText(label);
        chip.setClickable(true);
        chip.setCheckable(false);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        chip.setChipStrokeWidth(dpToPx(context, 1));
        chip.setChipStrokeColor(ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 200)));
        chip.setChipBackgroundColor(ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 40)));
        chip.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(root);
            Bundle args = new Bundle();
            args.putString("bodyId", targetBodyId);
            navController.navigate(destinationId, args);
        });
        group.addView(chip);
    }

    private static void addPropertyRow(LinearLayout container, Context context, @StringRes int labelRes,
            String valueText, boolean addDividerAbove) {
        if (addDividerAbove) {
            View divider = new View(context);
            LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1f, dpToPx(context, 1)));
            divider.setLayoutParams(dividerParams);
            divider.setBackgroundColor(ColorUtils.setAlphaComponent(
                    resolveThemeColor(context, android.R.attr.textColorPrimary), 24));
            container.addView(divider);
        }

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int verticalPad = (int) dpToPx(context, 10);
        row.setPadding(0, verticalPad, 0, verticalPad);

        TextView label = new TextView(context);
        label.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        label.setText(labelRes);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        label.setTextColor(resolveThemeColor(context, android.R.attr.textColorSecondary));

        TextView value = new TextView(context);
        value.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        value.setText(valueText);
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        value.setTypeface(Typeface.DEFAULT_BOLD);
        value.setGravity(Gravity.END);
        value.setTextColor(resolveThemeColor(context, android.R.attr.textColorPrimary));
        value.setPadding((int) dpToPx(context, 12), 0, 0, 0);

        row.addView(label);
        row.addView(value);
        container.addView(row);
    }

    private static int resolveThemeColor(Context context, int attrRes) {
        TypedValue typedValue = new TypedValue();
        context.getTheme().resolveAttribute(attrRes, typedValue, true);
        if (typedValue.resourceId != 0) {
            return ContextCompat.getColor(context, typedValue.resourceId);
        }
        return typedValue.data;
    }

    private static float dpToPx(Context context, float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                context.getResources().getDisplayMetrics());
    }
}
