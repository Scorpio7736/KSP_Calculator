package com.example.kspcalculator.ui.orbitalcalculator;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.example.kspcalculator.R;
import com.example.kspcalculator.data.StockOrbit;
import com.example.kspcalculator.math.KspTransferMath;

/** Live, schematic diagrams of the two maneuver angles used by the transfer calculator. */
public class TransferDiagramView extends View {
    private static final float WIDTH = 320f;
    private static final float HEIGHT = 260f;
    private static final float CX = 160f;
    private static final float CY = 119f;
    private static final float KERBOL_DRAW_RADIUS = 16f;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF kerbolBounds = new RectF(
            CX - KERBOL_DRAW_RADIUS,
            CY - KERBOL_DRAW_RADIUS,
            CX + KERBOL_DRAW_RADIUS,
            CY + KERBOL_DRAW_RADIUS);
    private final DashPathEffect dotted = new DashPathEffect(new float[]{1f, 5f}, 0f);
    private final int orbitColor;
    private final int textColor;
    private final int mutedColor;
    private final int angleColor;
    private final int transferColor;
    private final int backgroundColor;
    private int originColor;
    private int destinationColor;
    private int parentColor;
    private StockOrbit origin;
    private StockOrbit destination;
    private TopDownPlanetImage originImage;
    private TopDownPlanetImage destinationImage;
    @Nullable
    private Bitmap kerbolBitmap;
    private KspTransferMath.TransferResult result;
    private double phaseAngle;
    private double parkingAltitude;
    private boolean showEjection;

    public TransferDiagramView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        orbitColor = ContextCompat.getColor(context, R.color.ksp_orbit_line);
        textColor = ContextCompat.getColor(context, R.color.ksp_text_primary);
        mutedColor = ContextCompat.getColor(context, R.color.ksp_text_secondary);
        angleColor = ContextCompat.getColor(context, R.color.ksp_star_yellow);
        transferColor = ContextCompat.getColor(context, R.color.ksp_transfer_path);
        backgroundColor = ContextCompat.getColor(context, R.color.ksp_surface_1);
        updateDescription();
    }

    public void setTransfer(StockOrbit origin, StockOrbit destination, double phaseAngle,
            double parkingAltitude, @Nullable KspTransferMath.TransferResult result) {
        if (this.origin != origin) {
            originImage = TopDownPlanetImage.load(getContext(), origin);
        }
        if (this.destination != destination) {
            destinationImage = TopDownPlanetImage.load(getContext(), destination);
        }
        if (origin.getParent() == StockOrbit.KERBOL && kerbolBitmap == null) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inScaled = false;
            kerbolBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.kerbol, options);
        }
        this.origin = origin;
        this.destination = destination;
        this.phaseAngle = phaseAngle;
        this.parkingAltitude = parkingAltitude;
        this.result = result;
        originColor = ContextCompat.getColor(getContext(), origin.getMapColorResId());
        destinationColor = ContextCompat.getColor(getContext(), destination.getMapColorResId());
        parentColor = ContextCompat.getColor(getContext(), origin.getParent().getMapColorResId());
        updateDescription();
        invalidate();
    }

    public void setShowEjection(boolean showEjection) {
        this.showEjection = showEjection;
        updateDescription();
        invalidate();
    }

    private void updateDescription() {
        if (origin == null || (showEjection && result == null)) {
            setContentDescription(getResources().getString(R.string.transfer_diagram_empty));
        } else if (showEjection) {
            setContentDescription(getResources().getString(R.string.transfer_diagram_ejection_description,
                    result.ejectionAngleDegrees, departureDirection()));
        } else {
            setContentDescription(getResources().getString(R.string.transfer_diagram_phase_description,
                    phaseAngle, origin, destination));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float scale = Math.min(getWidth() / WIDTH, getHeight() / HEIGHT);
        canvas.save();
        canvas.translate((getWidth() - WIDTH * scale) / 2f, (getHeight() - HEIGHT * scale) / 2f);
        canvas.scale(scale, scale);

        if (origin == null || (showEjection && result == null)) {
            label(canvas, getResources().getString(R.string.transfer_diagram_empty), CX, 130f,
                    mutedColor, 13f, false);
        } else if (showEjection) {
            drawEjection(canvas);
        } else {
            drawPhase(canvas);
        }
        canvas.restore();
    }

    private void drawPhase(Canvas canvas) {
        boolean outward = destination.getOrbitRadius() > origin.getOrbitRadius();
        float originRadius = outward ? 55f : 88f;
        float destinationRadius = outward ? 88f : 55f;
        double angle = Math.toRadians(phaseAngle);
        float targetX = CX + destinationRadius * (float) Math.cos(angle);
        float targetY = CY - destinationRadius * (float) Math.sin(angle);

        title(canvas, phaseAngle);
        ring(canvas, originRadius, ColorUtils.setAlphaComponent(originColor, 180));
        ring(canvas, destinationRadius, ColorUtils.setAlphaComponent(destinationColor, 180));

        // Half of a transfer ellipse from the departure point to the opposite orbital radius.
        float a = (originRadius + destinationRadius) / 2f;
        float b = (float) Math.sqrt(originRadius * destinationRadius);
        float ellipseCenter = CX + (originRadius - destinationRadius) / 2f;
        stroke(transferColor, 2.2f);
        paint.setPathEffect(dotted);
        canvas.drawArc(new RectF(ellipseCenter - a, CY - b, ellipseCenter + a, CY + b),
                0f, -180f, false, paint);
        paint.setPathEffect(null);

        stroke(originColor, 1.2f);
        canvas.drawLine(CX, CY, CX + originRadius, CY, paint);
        stroke(destinationColor, 1.2f);
        canvas.drawLine(CX, CY, targetX, targetY, paint);
        angleArc(canvas, 36f, -(float) phaseAngle);

        if (origin.getParent() == StockOrbit.KERBOL && kerbolBitmap != null) {
            canvas.drawBitmap(kerbolBitmap, null, kerbolBounds, bitmapPaint);
        } else {
            dot(canvas, CX, CY, 12f, parentColor);
        }
        drawPhaseBody(canvas, CX + originRadius, CY, originColor, originImage);
        drawPhaseBody(canvas, targetX, targetY, destinationColor, destinationImage);
        label(canvas, origin.getParent().toString(), CX, CY + 26f, mutedColor, 10f, false);

        legend(canvas, 26f, 237f, originColor, origin.toString());
        legend(canvas, 125f, 237f, destinationColor, destination.toString());
        pathLegend(canvas, 211f, 237f);
    }

    private void drawPhaseBody(Canvas canvas, float x, float y, int color,
            @Nullable TopDownPlanetImage image) {
        if (image == null) {
            dot(canvas, x, y, 7f, color);
            return;
        }

        // Rotate the illuminated hemisphere toward the common parent at the center of the plot.
        float lightDirection = (float) Math.toDegrees(Math.atan2(CY - y, CX - x));
        image.draw(canvas, x, y, 11f, lightDirection);
    }

    private void drawEjection(Canvas canvas) {
        float radius = 58f;
        double burnAngle = -Math.toRadians(result.ejectionAngleDegrees);
        float burnX = CX + radius * (float) Math.cos(burnAngle);
        float burnY = CY - radius * (float) Math.sin(burnAngle);

        title(canvas, result.ejectionAngleDegrees);
        ring(canvas, radius, orbitColor);

        // The reference heading is the origin's prograde (or retrograde for an inward transfer).
        arrow(canvas, CX, CY, CX + 117f, CY, mutedColor);
        label(canvas, departureDirection(), CX + 94f, CY - 11f, mutedColor, 10f, false);
        stroke(originColor, 1.2f);
        canvas.drawLine(CX, CY, burnX, burnY, paint);
        angleArc(canvas, 38f, (float) result.ejectionAngleDegrees);

        drawDeparturePath(canvas, radius, burnAngle);
        if (originImage != null) {
            // With prograde pointing right, the parent is above; retrograde reverses that direction.
            originImage.draw(canvas, CX, CY, 25f, result.outwardTransfer ? -90f : 90f);
        } else {
            dot(canvas, CX, CY, 23f, originColor);
            int planetTextColor = ColorUtils.calculateContrast(textColor, originColor)
                    >= ColorUtils.calculateContrast(backgroundColor, originColor) ? textColor : backgroundColor;
            label(canvas, origin.toString(), CX, CY + 3f, planetTextColor, 10f, true);
        }

        // Tangential burn along the circular prograde parking orbit.
        float tangentX = -(float) Math.sin(burnAngle);
        float tangentY = -(float) Math.cos(burnAngle);
        arrow(canvas, burnX, burnY, burnX + tangentX * 28f, burnY + tangentY * 28f, angleColor);
        float heading = (float) Math.toDegrees(Math.atan2(tangentY, tangentX));
        rocket(canvas, burnX, burnY, heading + 90f, 1.1f);

        rocket(canvas, 28f, 234f, 0f, 0.65f);
        legendText(canvas, 40f, 237f, getResources().getString(R.string.transfer_burn_point));
        pathLegend(canvas, 150f, 237f);
        label(canvas, getResources().getString(R.string.transfer_parking_orbit), 76f, 218f,
                mutedColor, 10f, false);
    }

    private void drawDeparturePath(Canvas canvas, float displayRadius, double burnAngle) {
        double parkingRadius = origin.getBodyRadius() + parkingAltitude;
        double speed = result.ejectionVelocityMps;
        double eccentricity = parkingRadius * speed * speed / origin.getMu() - 1.0;
        double maxRadiusRatio = Math.min(1.82, origin.getSoiRadius() / parkingRadius);
        Path path = new Path();
        path.moveTo(CX + displayRadius * (float) Math.cos(burnAngle),
                CY - displayRadius * (float) Math.sin(burnAngle));
        for (int step = 1; step <= 180; step++) {
            double anomaly = Math.toRadians(step);
            double denominator = 1.0 + eccentricity * Math.cos(anomaly);
            if (denominator <= 0) break;
            double radiusRatio = (1.0 + eccentricity) / denominator;
            if (radiusRatio > maxRadiusRatio) break;
            double angle = burnAngle + anomaly;
            float r = displayRadius * (float) radiusRatio;
            path.lineTo(CX + r * (float) Math.cos(angle), CY - r * (float) Math.sin(angle));
        }
        stroke(transferColor, 2.2f);
        paint.setPathEffect(dotted);
        canvas.drawPath(path, paint);
        paint.setPathEffect(null);
    }

    private String departureDirection() {
        return getResources().getString(result.outwardTransfer ? R.string.transfer_prograde
                : R.string.transfer_retrograde);
    }

    private void title(Canvas canvas, double angle) {
        label(canvas, getResources().getString(R.string.transfer_angle_value, angle), CX, 18f,
                angleColor, 16f, true);
    }

    private void ring(Canvas canvas, float radius, int color) {
        stroke(color, 2f);
        canvas.drawCircle(CX, CY, radius, paint);
    }

    private void angleArc(Canvas canvas, float radius, float sweep) {
        stroke(angleColor, 2.5f);
        canvas.drawArc(new RectF(CX - radius, CY - radius, CX + radius, CY + radius),
                0f, sweep, false, paint);
    }

    private void arrow(Canvas canvas, float x1, float y1, float x2, float y2, int color) {
        stroke(color, 1.8f);
        canvas.drawLine(x1, y1, x2, y2, paint);
        double angle = Math.atan2(y2 - y1, x2 - x1);
        canvas.drawLine(x2, y2, x2 - 7f * (float) Math.cos(angle - 0.5),
                y2 - 7f * (float) Math.sin(angle - 0.5), paint);
        canvas.drawLine(x2, y2, x2 - 7f * (float) Math.cos(angle + 0.5),
                y2 - 7f * (float) Math.sin(angle + 0.5), paint);
    }

    private void stroke(int color, float width) {
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    private void dot(Canvas canvas, float x, float y, float radius, int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawCircle(x, y, radius, paint);
    }

    private void legend(Canvas canvas, float x, float y, int color, String text) {
        dot(canvas, x, y - 3f, 3.5f, color);
        legendText(canvas, x + 9f, y, text);
    }

    private void pathLegend(Canvas canvas, float x, float y) {
        stroke(transferColor, 2.2f);
        paint.setPathEffect(dotted);
        canvas.drawLine(x, y - 3f, x + 15f, y - 3f, paint);
        paint.setPathEffect(null);
        legendText(canvas, x + 21f, y, getResources().getString(R.string.transfer_path));
    }

    /** A small rocket pointing along the prograde tangent at the ejection burn. */
    private void rocket(Canvas canvas, float x, float y, float rotation, float scale) {
        canvas.save();
        canvas.translate(x, y);
        canvas.rotate(rotation);
        canvas.scale(scale, scale);

        Path outline = new Path();
        outline.moveTo(0f, -11f);
        outline.quadTo(5f, -6f, 5f, 1f);
        outline.lineTo(8f, 7f);
        outline.lineTo(3f, 5f);
        outline.lineTo(3f, 8f);
        outline.lineTo(-3f, 8f);
        outline.lineTo(-3f, 5f);
        outline.lineTo(-8f, 7f);
        outline.lineTo(-5f, 1f);
        outline.quadTo(-5f, -6f, 0f, -11f);
        outline.close();

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(angleColor);
        canvas.drawPath(outline, paint);
        stroke(backgroundColor, 0.9f);
        canvas.drawPath(outline, paint);
        dot(canvas, 0f, -2f, 2f, backgroundColor);
        canvas.restore();
    }

    private void legendText(Canvas canvas, float x, float y, String text) {
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(11f);
        paint.setTypeface(Typeface.DEFAULT);
        paint.setColor(textColor);
        canvas.drawText(text, x, y, paint);
    }

    private void label(Canvas canvas, String text, float x, float y, int color, float size, boolean bold) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(size);
        paint.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        canvas.drawText(text, x, y, paint);
    }
}
