package com.kernel.osourcegram.glass;

import android.graphics.Color;
import android.os.Build;

import androidx.core.graphics.ColorUtils;

import com.exteragram.messenger.ExteraConfig;

import org.telegram.messenger.LiteMode;
import org.telegram.messenger.SharedConfig;
import org.telegram.utils.glass.GlassEngine;

/** The liquid glass of the client: one switch for the lens of the glass, the controls and the springs. */
public final class LiquidGlass {

    private LiquidGlass() {
    }

    /** The switch itself: the controls and the springs follow it on every Android. */
    public static boolean isEnabled() {
        return ExteraConfig.getLiquidGlass();
    }

    /** The lens is a runtime shader: Android 13+, and not on the weakest phones. */
    public static boolean isLensSupported() {
        return Build.VERSION.SDK_INT >= 33 && SharedConfig.getDevicePerformanceClass() >= SharedConfig.PERFORMANCE_CLASS_AVERAGE && LiquidLens.isAvailable();
    }

    /** Whether the glass is drawn with the lens now: the blur is on and the phone doesn't save power. */
    public static boolean isLensEnabled() {
        return isEnabled() && isLensSupported() && !LiteMode.isPowerSaverApplied() && LiteMode.isEnabled(LiteMode.FLAG_CHAT_BLUR);
    }

    /** After the switch or the tint has changed: the glass drawn by hand looks at the generation of the settings. */
    public static void onSettingsChanged() {
        GlassEngine.getCurrentGlassSettings();
    }

    /** The edge lines of the client's own glass: the lens has its light already, together they make a thick white border. */
    public static int softenStroke(int color) {
        return isEnabled() ? ColorUtils.setAlphaComponent(color, Math.round(Color.alpha(color) * 0.25f)) : color;
    }

    /** How much of a glass' own tint is left: less of it, more of what is behind. */
    public static float getTintFactor() {
        switch (ExteraConfig.getLiquidGlassTint()) {
            case CLEAR:
                return 0.36f;
            case TINTED:
                return 0.84f;
            default:
                return 0.56f;
        }
    }
}
