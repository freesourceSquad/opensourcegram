package com.kernel.osourcegram.glass;

import static org.telegram.messenger.AndroidUtilities.dpf2;
import static org.telegram.messenger.AndroidUtilities.lerp;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

/** The thumb of a switch or of a slider: a white drop that rises and turns into clear glass while it is held or moves. */
public final class LiquidThumb {

    private static final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF tmp = new RectF();
    private static final Matrix matrix = new Matrix();
    // of a unit height, scaled to the thumb
    private static final LinearGradient rimGradient = new LinearGradient(0, 0, 0, 1,
        new int[]{0x99FFFFFF, 0x40FFFFFF, 0x22FFFFFF, 0x70FFFFFF}, new float[]{0f, 0.35f, 0.65f, 1f}, Shader.TileMode.CLAMP);

    static {
        rim.setStyle(Paint.Style.STROKE);
        rim.setShader(rimGradient);
    }

    private LiquidThumb() {
    }

    /** How high the drop is over its place: held, or on the way from 0 to 1. */
    public static float getLift(float progress, float pressed) {
        final float p = Math.max(0f, Math.min(1f, progress));
        return Math.max(Math.max(0f, Math.min(1f, pressed)), (float) Math.sin(Math.PI * p));
    }

    /** @param lift 0 for the white thumb in its place, 1 for the glass one */
    public static void draw(Canvas canvas, RectF bounds, float lift, float alpha) {
        final float r = bounds.height() / 2f;

        // two soft layers: a blurred shadow would need a layer of its own for each switch of a list
        for (int i = 2; i >= 1; i--) {
            final float grow = dpf2(0.5f) * i * (1f + lift);
            tmp.set(bounds.left - grow, bounds.top - grow + dpf2(0.6f), bounds.right + grow, bounds.bottom + grow + dpf2(0.6f));
            shadow.setColor((int) (255 * alpha * lerp(0.055f, 0.075f, lift)) << 24);
            canvas.drawRoundRect(tmp, tmp.height() / 2f, tmp.height() / 2f, shadow);
        }

        fill.setColor(0xFFFFFFFF);
        fill.setAlpha((int) (255 * alpha * lerp(1f, 0.52f, lift)));
        canvas.drawRoundRect(bounds, r, r, fill);

        if (lift > 0.01f) {
            final float width = dpf2(1.2f);
            matrix.setScale(1f, bounds.height());
            matrix.postTranslate(0, bounds.top);
            rimGradient.setLocalMatrix(matrix);
            rim.setStrokeWidth(width);
            rim.setAlpha((int) (255 * alpha * lift));
            tmp.set(bounds);
            tmp.inset(width / 2f, width / 2f);
            canvas.drawRoundRect(tmp, tmp.height() / 2f, tmp.height() / 2f, rim);
        }
    }
}
