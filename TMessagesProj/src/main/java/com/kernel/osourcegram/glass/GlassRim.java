package com.kernel.osourcegram.glass;

import static org.telegram.messenger.AndroidUtilities.dpf2;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathEffect;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Looper;

import org.telegram.ui.ActionBar.Theme;

/**
 * The light on the edge of the surfaces that have nothing behind them to bend: cards, buttons, bubbles, hints.
 * Only a gradient line, without a layer or a blur: it is drawn for each row of a list.
 */
public final class GlassRim {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Matrix matrix = new Matrix();
    private static final RectF tmp = new RectF();
    private static final Path path = new Path();
    private static final float[] radii = new float[8];

    // of a unit square, stretched over the surface: the light comes from the top left and leaves at the bottom right
    private static final LinearGradient light = gradient(0x30FFFFFF, 0x0AFFFFFF, 0x06FFFFFF, 0x1AFFFFFF);
    private static final LinearGradient dim = gradient(0x1CFFFFFF, 0x08FFFFFF, 0x04FFFFFF, 0x10FFFFFF);
    // white can't be seen on white, the shade of the edge can
    private static final LinearGradient shade = gradient(0x0A000000, 0x08000000, 0x10000000, 0x26000000);

    static {
        paint.setStyle(Paint.Style.STROKE);
    }

    private GlassRim() {
    }

    private static LinearGradient gradient(int... colors) {
        return new LinearGradient(0, 0, 1, 1, colors, new float[]{0f, 0.35f, 0.65f, 1f}, Shader.TileMode.CLAMP);
    }

    private static boolean prepare(LinearGradient gradient, float left, float top, float width, float height, float alpha) {
        // the paint is shared: bubbles are also drawn into bitmaps on other threads
        if (alpha <= 0.01f || width <= 0f || height <= 0f || !LiquidGlass.isEnabled() || Looper.myLooper() != Looper.getMainLooper()) {
            return false;
        }
        matrix.setScale(width, height);
        matrix.postTranslate(left, top);
        gradient.setLocalMatrix(matrix);
        paint.setShader(gradient);
        paint.setPathEffect(null);
        paint.setAlpha((int) (255 * Math.min(1f, alpha)));
        paint.setStrokeWidth(dpf2(1f));
        return true;
    }

    /** A card of a list, it may have different corners at the top and at the bottom. */
    public static void drawCard(Canvas canvas, RectF rect, float topRadius, float bottomRadius, float alpha) {
        if (!prepare(Theme.isCurrentThemeDark() ? dim : shade, rect.left, rect.top, rect.width(), rect.height(), alpha)) {
            return;
        }
        final float inset = paint.getStrokeWidth() / 2f;
        tmp.set(rect);
        tmp.inset(inset, inset);
        if (tmp.isEmpty()) {
            return;
        }
        if (topRadius == bottomRadius) {
            final float r = Math.max(0f, topRadius - inset);
            canvas.drawRoundRect(tmp, r, r, paint);
            return;
        }
        for (int i = 0; i < 8; i++) {
            radii[i] = Math.max(0f, (i < 4 ? topRadius : bottomRadius) - inset);
        }
        path.rewind();
        path.addRoundRect(tmp, radii, Path.Direction.CW);
        canvas.drawPath(path, paint);
    }

    /** A colored surface: a button, a floating panel. */
    public static void drawButton(Canvas canvas, float left, float top, float right, float bottom, float radius, float alpha) {
        if (!prepare(light, left, top, right - left, bottom - top, alpha)) {
            return;
        }
        final float inset = paint.getStrokeWidth() / 2f;
        tmp.set(left, top, right, bottom);
        tmp.inset(inset, inset);
        final float r = Math.max(0f, Math.min(radius, Math.min(right - left, bottom - top) / 2f) - inset);
        canvas.drawRoundRect(tmp, r, r, paint);
    }

    /** A shape of its own: a bubble with a tail, a hint with an arrow. */
    public static void drawShape(Canvas canvas, Path shape, float left, float top, float right, float bottom, PathEffect effect, boolean colored, float alpha) {
        if (!prepare(colored ? light : Theme.isCurrentThemeDark() ? dim : shade, left, top, right - left, bottom - top, alpha)) {
            return;
        }
        paint.setPathEffect(effect);
        canvas.drawPath(shape, paint);
        paint.setPathEffect(null);
    }

    /** For a view that has only a background: the rim is its foreground. */
    public static Drawable asForeground(float radius) {
        return new Drawable() {
            private int alpha = 255;

            @Override
            public void draw(Canvas canvas) {
                tmp2.set(getBounds());
                drawCard(canvas, tmp2, Math.min(radius, tmp2.height() / 2f), Math.min(radius, tmp2.height() / 2f), alpha / 255f);
            }

            private final RectF tmp2 = new RectF();

            @Override
            public void setAlpha(int alpha) {
                this.alpha = alpha;
            }

            @Override
            public void setColorFilter(ColorFilter colorFilter) {
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        };
    }
}
