/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.kernel.osourcegram.newyear;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.dpf2;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LiteMode;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.Theme;

import java.util.Random;

/** Snow and a garland in front of a whole screen. It takes no touches. */
public class NewYearView extends View {

    private static final int[] BULBS = {0xffe5484d, 0xffffc53d, 0xff30a46c, 0xff4aa8ff};
    private static final int BULBS_IN_SWAG = 3;
    private static final int CRYSTAL_SIZE_DP = 14;
    private static final float APPEAR_MS = 900f;

    private static class Flake {
        float x, y, speed, radius, alpha, swayPhase, swaySpeed, sway, angle, spin;
        boolean crystal;
    }

    private final Random random = new Random();
    private final Paint flakePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint wirePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bulbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint driftPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wire = new Path();
    private final Path farDrift = new Path(), nearDrift = new Path();
    private final boolean withDrift;

    private Flake[] flakes = new Flake[0];
    private float[] bulbs = new float[0]; // x, y pairs
    private Bitmap crystal;
    private float time;
    private long lastFrame;

    public NewYearView(Context context, boolean withDrift) {
        super(context);
        this.withDrift = withDrift;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        wirePaint.setStyle(Paint.Style.STROKE);
        wirePaint.setStrokeWidth(dpf2(1.2f));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) {
            return;
        }
        if (w != oldw) {
            createGarland(w);
        }
        if (w != oldw || flakes.length == 0) { // the keyboard changes the height only: the snow goes on
            createFlakes(w, h);
        }
        if (withDrift) {
            createDrift(farDrift, w, h, dp(30), .7f);
            createDrift(nearDrift, w, h, dp(20), 2.6f);
        }
    }

    private void createFlakes(int w, int h) {
        final float area = w / AndroidUtilities.density * h / AndroidUtilities.density;
        final boolean weak = SharedConfig.getDevicePerformanceClass() == SharedConfig.PERFORMANCE_CLASS_LOW;
        final int count = Math.max(16, Math.min(weak ? 40 : 110, Math.round(area / 3400f)));
        flakes = new Flake[count];
        for (int i = 0; i < count; i++) {
            final Flake flake = flakes[i] = new Flake();
            final float depth = random.nextFloat(); // 0 is far: small, slow and pale
            flake.crystal = depth > .72f;
            flake.radius = flake.crystal ? dpf2(3.2f + 3.2f * random.nextFloat()) : dpf2(.8f + 1.7f * depth);
            flake.speed = dpf2(16 + 34 * depth + 8 * random.nextFloat());
            flake.alpha = .3f + .55f * depth;
            flake.sway = dpf2(5 + 12 * depth);
            flake.swayPhase = random.nextFloat() * 6.28f;
            flake.swaySpeed = .35f + .6f * random.nextFloat();
            flake.angle = random.nextFloat() * 360f;
            flake.spin = (random.nextFloat() - .5f) * 50f;
            flake.x = random.nextFloat() * w;
            flake.y = random.nextFloat() * h;
        }
    }

    private void createGarland(int w) {
        final int swags = Math.max(3, Math.round(w / (float) dp(76)));
        final float step = w / (float) swags, sag = dpf2(9);
        final float top = (AndroidUtilities.isTablet() ? 0 : AndroidUtilities.statusBarHeight) + dpf2(1);
        bulbs = new float[swags * BULBS_IN_SWAG * 2];
        wire.rewind();
        wire.moveTo(0, top);
        int n = 0;
        for (int i = 0; i < swags; i++) {
            final float x = i * step;
            wire.quadTo(x + step / 2f, top + sag * 2f, x + step, top);
            for (int j = 0; j < BULBS_IN_SWAG; j++) {
                final float t = (j + .5f) / BULBS_IN_SWAG;
                bulbs[n++] = x + step * t;
                bulbs[n++] = top + 4f * sag * t * (1f - t) + dpf2(3);
            }
        }
    }

    private static void createDrift(Path path, int w, int h, float height, float phase) {
        path.rewind();
        path.moveTo(0, h);
        final int steps = 32;
        for (int i = 0; i <= steps; i++) {
            final float t = i / (float) steps;
            final float hill = .62f + .24f * (float) Math.sin(t * 5.2f + phase) + .14f * (float) Math.sin(t * 11f + phase * 2f);
            path.lineTo(w * t, h - height * hill);
        }
        path.lineTo(w, h);
        path.close();
    }

    private static boolean isAnimated() {
        return !LiteMode.isPowerSaverApplied() && (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        final boolean animated = isAnimated();
        final long now = SystemClock.uptimeMillis();
        final float dt = animated && lastFrame != 0 ? Math.min(now - lastFrame, 34) / 1000f : 0;
        lastFrame = now;
        time += dt;

        final int background = Theme.getColor(Theme.key_windowBackgroundWhite);
        final boolean dark = ColorUtils.calculateLuminance(background | 0xff000000) < .4;
        final float appear = animated ? Math.min(1f, time * 1000f / APPEAR_MS) : 1f;

        if (withDrift) {
            driftPaint.setColor(dark ? 0x33d6e8fa : 0xffe6f1fa);
            canvas.drawPath(farDrift, driftPaint);
            driftPaint.setColor(dark ? 0x4de6f1fc : 0xffd6e7f5);
            canvas.drawPath(nearDrift, driftPaint);
        }
        drawSnow(canvas, w, h, dt, dark ? 0xffffffff : 0xff86b7de, appear);
        drawGarland(canvas, dark, appear);

        if (animated) {
            postInvalidateOnAnimation();
        }
    }

    private void drawSnow(Canvas canvas, int w, int h, float dt, int color, float appear) {
        if (crystal == null) {
            crystal = createCrystal();
        }
        flakePaint.setColor(color);
        final float half = crystal.getWidth() / 2f;
        for (Flake flake : flakes) {
            flake.y += flake.speed * dt;
            flake.angle += flake.spin * dt;
            if (flake.y > h + flake.radius * 2) {
                flake.y = -flake.radius * 2;
                flake.x = random.nextFloat() * w;
            }
            final float x = flake.x + flake.sway * (float) Math.sin(flake.swayPhase + time * flake.swaySpeed);
            final float melt = Math.min(1f, Math.max(0f, (h - flake.y) / dpf2(90))); // it melts near the bottom
            flakePaint.setAlpha((int) (255 * flake.alpha * melt * appear));
            if (flake.crystal) {
                final float scale = flake.radius / half;
                canvas.save();
                canvas.translate(x, flake.y);
                canvas.rotate(flake.angle);
                canvas.scale(scale, scale);
                canvas.drawBitmap(crystal, -half, -half, flakePaint);
                canvas.restore();
            } else {
                canvas.drawCircle(x, flake.y, flake.radius, flakePaint);
            }
        }
    }

    private void drawGarland(Canvas canvas, boolean dark, float appear) {
        wirePaint.setColor(dark ? 0xff4d7a68 : 0xff2f6b55);
        wirePaint.setAlpha((int) (255 * .8f * appear));
        canvas.drawPath(wire, wirePaint);
        for (int i = 0; i < bulbs.length / 2; i++) {
            final int color = BULBS[i % BULBS.length];
            final float light = .5f + .5f * (float) Math.sin(time * 2.1f + (i % BULBS.length) * 1.57f);
            final float x = bulbs[i * 2], y = bulbs[i * 2 + 1];
            bulbPaint.setColor(ColorUtils.setAlphaComponent(color, (int) (38 * light * appear)));
            canvas.drawCircle(x, y, dpf2(8), bulbPaint);
            bulbPaint.setColor(ColorUtils.setAlphaComponent(color, (int) (70 * light * appear)));
            canvas.drawCircle(x, y, dpf2(5), bulbPaint);
            bulbPaint.setColor(ColorUtils.setAlphaComponent(color, (int) (255 * (.55f + .45f * light) * appear)));
            canvas.drawCircle(x, y, dpf2(2.8f), bulbPaint);
        }
    }

    /** A six-armed crystal; only its alpha is kept, the paint gives the color. */
    private static Bitmap createCrystal() {
        final int size = dp(CRYSTAL_SIZE_DP);
        final Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ALPHA_8);
        final Canvas canvas = new Canvas(bitmap);
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xffffffff);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(size * .075f);
        canvas.translate(size / 2f, size / 2f);
        final float arm = size * .44f, twig = size * .14f;
        for (int i = 0; i < 6; i++) {
            canvas.drawLine(0, 0, 0, -arm, paint);
            canvas.drawLine(0, -arm * .58f, -twig, -arm * .58f - twig, paint);
            canvas.drawLine(0, -arm * .58f, twig, -arm * .58f - twig, paint);
            canvas.rotate(60);
        }
        return bitmap;
    }
}
