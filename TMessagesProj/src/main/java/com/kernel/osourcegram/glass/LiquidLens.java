package com.kernel.osourcegram.glass;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Color;
import android.graphics.RuntimeShader;
import android.graphics.Shader;

import androidx.annotation.RequiresApi;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;

/** The lens of the liquid glass: a thick piece of it with a round edge, see liquid_glass_vivid_shader. */
@RequiresApi(api = 33)
public final class LiquidLens {

    private static final float STRENGTH = 1.2f;
    private static final float DISPERSION = 0.1f;
    private static final float GLOW = 0.2f;
    private static final float LIGHT_X = -0.6f, LIGHT_Y = -0.8f;

    private static String code;

    public static RuntimeShader createShader() {
        if (code == null) {
            code = AndroidUtilities.readRes(R.raw.liquid_glass_vivid_shader);
        }
        return new RuntimeShader(code);
    }

    private static Boolean available;

    /** The shader is built by the phone itself: when it can't, the glass is as it was before the lens. */
    static boolean isAvailable() {
        if (available == null) {
            if (ApplicationLoader.applicationContext == null) {
                return false; // not known yet
            }
            try {
                createShader();
                available = true;
            } catch (Throwable e) {
                FileLog.e(e);
                available = false;
            }
        }
        return available;
    }

    /** The width of the round edge: of a small shape it is most of it, a big one stays flat in the middle for the text. */
    public static float getBevel(float width, float height) {
        return Math.max(1f, Math.min(dp(20), Math.min(width, height) * 0.36f));
    }

    /** The radii are in the order of a path's corners: top left, top right, bottom right, bottom left. */
    public static void setUniforms(
        RuntimeShader shader, float width, float height,
        float leftTop, float rightTop, float rightBottom, float leftBottom,
        int tint, float saturation, float scale
    ) {
        final float a = Color.alpha(tint) / 255f;
        final float maxRadius = Math.min(width, height) / 2f;
        shader.setFloatUniform("size", width / 2f * scale, height / 2f * scale);
        shader.setFloatUniform("radius",
            Math.min(rightBottom, maxRadius) * scale, Math.min(rightTop, maxRadius) * scale,
            Math.min(leftBottom, maxRadius) * scale, Math.min(leftTop, maxRadius) * scale);
        shader.setFloatUniform("bevel", getBevel(width, height) * scale);
        shader.setFloatUniform("strength", STRENGTH);
        shader.setFloatUniform("dispersion", DISPERSION);
        shader.setFloatUniform("saturation", saturation);
        shader.setFloatUniform("glow", GLOW);
        shader.setFloatUniform("light", LIGHT_X, LIGHT_Y);
        shader.setFloatUniform("foreground_color_premultiplied",
            Color.red(tint) / 255f * a, Color.green(tint) / 255f * a, Color.blue(tint) / 255f * a, a);
    }

    private final RuntimeShader shader = createShader();

    /** The lens over a picture, in the coordinates it is drawn in: for a paint of a shape. */
    public Shader over(Shader picture, float left, float top, float right, float bottom, float[] radii, int tint) {
        setUniforms(shader, right - left, bottom - top, radii[0], radii[2], radii[4], radii[6], tint, 1.35f, 1f);
        shader.setFloatUniform("center", (left + right) / 2f, (top + bottom) / 2f);
        shader.setInputShader("img", picture);
        return shader;
    }
}
