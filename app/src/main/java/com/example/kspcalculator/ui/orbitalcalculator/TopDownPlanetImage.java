package com.example.kspcalculator.ui.orbitalcalculator;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import androidx.annotation.Nullable;

import com.example.kspcalculator.data.StockOrbit;

import java.io.IOException;
import java.io.InputStream;

/** A captured planet disk, centered on its opaque silhouette and oriented toward a light source. */
final class TopDownPlanetImage {
    private static final String ASSET_FOLDER = "top_down_views/";
    private static final int BODY_ALPHA_THRESHOLD = 230;
    private final Bitmap bitmap;
    private final BodyGeometry geometry;
    private final RectF bitmapBounds;
    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    private TopDownPlanetImage(Bitmap bitmap, BodyGeometry geometry) {
        this.bitmap = bitmap;
        this.geometry = geometry;
        bitmapBounds = new RectF(-geometry.centerX, -geometry.centerY,
                bitmap.getWidth() - geometry.centerX, bitmap.getHeight() - geometry.centerY);
    }

    @Nullable
    static TopDownPlanetImage load(Context context, StockOrbit body) {
        String asset = ASSET_FOLDER + body.toString() + "_TopDownView.png";
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 2;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;

        try (InputStream stream = context.getAssets().open(asset)) {
            Bitmap bitmap = BitmapFactory.decodeStream(stream, null, options);
            if (bitmap == null) {
                return null;
            }
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            int[] pixels = new int[width * height];
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
            BodyGeometry geometry = findGeometry(pixels, width, height);
            return geometry == null ? null : new TopDownPlanetImage(bitmap, geometry);
        } catch (IOException exception) {
            // Moon origins have no top-down screenshot yet.
            return null;
        }
    }

    void draw(Canvas canvas, float centerX, float centerY, float radius, float lightDirectionDegrees) {
        float scale = radius / geometry.radius;
        canvas.save();
        canvas.translate(centerX, centerY);
        canvas.rotate(geometry.rotationDegrees(lightDirectionDegrees));
        canvas.scale(scale, scale);
        canvas.drawBitmap(bitmap, null, bitmapBounds, bitmapPaint);
        canvas.restore();
    }

    /** Detects both the physical disk and the direction of illumination from the captured pixels. */
    @Nullable
    static BodyGeometry findGeometry(int[] pixels, int width, int height) {
        int left = width;
        int top = height;
        int right = -1;
        int bottom = -1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if ((pixels[y * width + x] >>> 24) >= BODY_ALPHA_THRESHOLD) {
                    left = Math.min(left, x);
                    top = Math.min(top, y);
                    right = Math.max(right, x);
                    bottom = Math.max(bottom, y);
                }
            }
        }
        if (right < left || bottom < top) {
            return null;
        }

        float centerX = (left + right + 1) / 2f;
        float centerY = (top + bottom + 1) / 2f;
        float radius = Math.max(right - left + 1, bottom - top + 1) / 2f;
        double sampleRadiusSquared = Math.pow(radius * 0.9, 2);
        double lightX = 0;
        double lightY = 0;

        // Use the brightness-weighted direction of the illuminated hemisphere, ignoring the
        // atmospheric rim. The opaque dark side still determines the full disk's size and center.
        for (int y = top; y <= bottom; y++) {
            for (int x = left; x <= right; x++) {
                int color = pixels[y * width + x];
                double dx = x + 0.5 - centerX;
                double dy = y + 0.5 - centerY;
                if ((color >>> 24) < BODY_ALPHA_THRESHOLD || dx * dx + dy * dy > sampleRadiusSquared) {
                    continue;
                }
                double brightness = 0.2126 * ((color >> 16) & 255)
                        + 0.7152 * ((color >> 8) & 255) + 0.0722 * (color & 255);
                lightX += dx * brightness;
                lightY += dy * brightness;
            }
        }
        float lightDirection = (float) Math.toDegrees(Math.atan2(lightY, lightX));
        return new BodyGeometry(centerX, centerY, radius, lightDirection);
    }

    static final class BodyGeometry {
        final float centerX;
        final float centerY;
        final float radius;
        final float illuminationDegrees;

        BodyGeometry(float centerX, float centerY, float radius, float illuminationDegrees) {
            this.centerX = centerX;
            this.centerY = centerY;
            this.radius = radius;
            this.illuminationDegrees = illuminationDegrees;
        }

        /** Rotate the captured day side to the desired Canvas direction, clockwise from the right. */
        float rotationDegrees(float lightDirectionDegrees) {
            return lightDirectionDegrees - illuminationDegrees;
        }
    }
}
