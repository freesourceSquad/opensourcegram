/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.kernel.osourcegram.newyear;

import android.os.SystemClock;
import android.util.SparseIntArray;

import com.exteragram.messenger.ExteraConfig;
import com.exteragram.messenger.utils.AppUtils;

import org.telegram.ui.ActionBar.Theme;

/** The New Year theme: red buttons and counters, snow and a garland. By default it lives in winter only. */
public final class NewYear {

    private static final int RED = 0xffd3404f, RED_LIGHT = 0xffe0565f, RED_PRESSED = 0xffb8323f, WHITE = 0xffffffff;
    private static final long SEASON_CHECK_INTERVAL = 60_000;

    private static volatile boolean winter;
    private static volatile long seasonCheckedAt = -SEASON_CHECK_INTERVAL;

    private NewYear() {
    }

    public static boolean isActive() {
        switch (ExteraConfig.getNewYearTheme()) {
            case ALWAYS:
                return true;
            case OFF:
                return false;
            default:
                return isWinter();
        }
    }

    /** Asked on every frame of the snow, hence the cache. */
    private static boolean isWinter() {
        final long now = SystemClock.elapsedRealtime();
        if (now - seasonCheckedAt >= SEASON_CHECK_INTERVAL) {
            winter = AppUtils.isWinter();
            seasonCheckedAt = now;
        }
        return winter;
    }

    public static void onSettingsChanged() {
        Theme.refreshThemeColors();
    }

    /**
     * The colors to lay over a built-in theme. Telegram's blue stays: with the snow it is the winter already. What asks to
     * be pressed or read turns red.
     */
    public static SparseIntArray createColors() {
        final SparseIntArray colors = new SparseIntArray();
        colors.put(Theme.key_chats_actionBackground, RED);
        colors.put(Theme.key_chats_actionPressedBackground, RED_PRESSED);
        colors.put(Theme.key_dialogFloatingButton, RED);
        colors.put(Theme.key_featuredStickers_addButton, RED);
        colors.put(Theme.key_featuredStickers_addButton2, RED_LIGHT);
        colors.put(Theme.key_featuredStickers_addButtonPressed, RED_PRESSED);
        colors.put(Theme.key_featuredStickers_buttonText, WHITE);
        colors.put(Theme.key_chats_actionIcon, WHITE);
        colors.put(Theme.key_chats_unreadCounter, RED);
        colors.put(Theme.key_chats_unreadCounterText, WHITE);
        colors.put(Theme.key_chats_tabUnreadActiveBackground, RED);
        colors.put(Theme.key_chat_goDownButtonCounterBackground, RED);
        return colors;
    }
}
