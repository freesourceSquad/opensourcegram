package com.exteragram.messenger.preferences.components;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** The background of the app icon, as in {@code ic_launcher_background}. */
public class BrandDrawable extends Drawable {

    private final Paint base = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG);

    @Override
    protected void onBoundsChange(@NonNull Rect b) {
        if (b.isEmpty()) {
            return;
        }
        // the icon shows the middle 72 of 108, and so do the bounds
        float w = b.width() * 1.5f, h = b.height() * 1.5f;
        float x = b.left - b.width() * .25f, y = b.top - b.height() * .25f;
        base.setShader(new LinearGradient(x, y, x + w, y + h, new int[]{0xFF4F7BFF, 0xFF6F3DF0, 0xFFC637D6}, null, Shader.TileMode.CLAMP));
        light.setShader(new RadialGradient(x + w * .26f, y + h * .2f, Math.max(w, h) * .7f, 0xB26FE6FF, 0x006FE6FF, Shader.TileMode.CLAMP));
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        canvas.drawRect(getBounds(), base);
        canvas.drawRect(getBounds(), light);
    }

    @Override
    public void setAlpha(int alpha) {
        base.setAlpha(alpha);
        light.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        base.setColorFilter(colorFilter);
        light.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
