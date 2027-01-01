/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.kernel.osourcegram.glass;

import android.view.View;

import org.telegram.messenger.SharedConfig;

/** How the icons of the settings move: they sink under the finger, and spring up when they appear. */
public final class IconMotion {

    private static final float PRESSED_SCALE = .84f, HIDDEN_SCALE = .4f;
    private static final long STAGGER = 22, MAX_DELAY = 260;

    private IconMotion() {
    }

    public static void press(View icon, boolean pressed) {
        if (icon == null || !SharedConfig.animationsEnabled()) {
            return;
        }
        final float scale = pressed ? PRESSED_SCALE : 1f;
        if (!pressed && icon.getScaleX() == 1f) {
            return;
        }
        // not cancelled: the row may be fading in or getting disabled, and its alpha has to get to the end
        icon.animate()
                .scaleX(scale).scaleY(scale)
                .setStartDelay(0)
                .setDuration(pressed ? 160 : 520)
                .setInterpolator(pressed ? LiquidSpring.SOFT : LiquidSpring.BOUNCY)
                .start();
    }

    /** @param index the place on the screen, those below come later */
    public static void appear(View icon, int index) {
        if (icon == null || !SharedConfig.animationsEnabled()) {
            return;
        }
        icon.animate().cancel();
        icon.setScaleX(HIDDEN_SCALE);
        icon.setScaleY(HIDDEN_SCALE);
        icon.setAlpha(0f);
        icon.animate()
                .scaleX(1f).scaleY(1f).alpha(1f)
                .setStartDelay(Math.min(MAX_DELAY, Math.max(0, index) * STAGGER))
                .setDuration(520)
                .setInterpolator(LiquidSpring.BOUNCY)
                .start();
    }

    /** The cell went off the screen, or shows another item: nothing is left of the motion. */
    public static void reset(View icon) {
        if (icon == null) {
            return;
        }
        icon.animate().cancel();
        icon.setScaleX(1f);
        icon.setScaleY(1f);
        icon.setAlpha(1f);
    }

    /** A cell with an icon that can appear by itself. */
    public interface Host {
        View getMotionIcon();
    }
}
