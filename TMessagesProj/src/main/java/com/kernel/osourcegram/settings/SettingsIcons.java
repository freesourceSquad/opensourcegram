/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.kernel.osourcegram.settings;

import org.telegram.messenger.R;
import org.telegram.ui.Components.IconBackgroundColors;

/** The coloured icons of the found settings: the same as those of their sections. */
public final class SettingsIcons {

    public record Style(int icon, int top, int bottom) {
        private Style(int icon, IconBackgroundColors colors) {
            this(icon, colors.top, colors.bottom);
        }
    }

    private static final int VIOLET_TOP = 0xFF9570FF, VIOLET_BOTTOM = 0xFF6F3DF0;

    private SettingsIcons() {
    }

    public static Style of(int icon) {
        // Telegram
        if (icon == R.drawable.msg_notifications) return new Style(R.drawable.settings_sounds, IconBackgroundColors.RED);
        if (icon == R.drawable.msg_secret || icon == R.drawable.msg2_secret) return new Style(R.drawable.settings_privacy, IconBackgroundColors.GREEN);
        if (icon == R.drawable.msg2_devices) return new Style(R.drawable.settings_devices, IconBackgroundColors.CYAN);
        if (icon == R.drawable.msg2_data) return new Style(R.drawable.settings_data, IconBackgroundColors.BLUE_DEEP);
        if (icon == R.drawable.msg2_discussion) return new Style(R.drawable.settings_chat, IconBackgroundColors.ORANGE);
        if (icon == R.drawable.msg2_folder) return new Style(R.drawable.settings_folders, IconBackgroundColors.BLUE_ALT);
        if (icon == R.drawable.msg2_battery) return new Style(R.drawable.settings_power, IconBackgroundColors.ORANGE_DEEP);
        if (icon == R.drawable.msg2_language) return new Style(R.drawable.settings_language, IconBackgroundColors.PURPLE);
        if (icon == R.drawable.msg2_help) return new Style(R.drawable.settings_faq, IconBackgroundColors.BLUE_LIGHT);
        if (icon == R.drawable.msg_settings_premium) return new Style(R.drawable.settings_premium, 0xFFB659FF, 0xFF617CFF);
        if (icon == R.drawable.settings_stars) return new Style(icon, IconBackgroundColors.ORANGE_BRIGHT);
        if (icon == R.drawable.settings_gift || icon == R.drawable.msg2_sticker || icon == R.drawable.input_smile) return new Style(icon, IconBackgroundColors.ORANGE_DEEP);
        if (icon == R.drawable.settings_dollar_circle) return new Style(icon, IconBackgroundColors.RED);
        if (icon == R.drawable.msg2_speech) return new Style(icon, IconBackgroundColors.PURPLE);
        if (icon == R.drawable.msg_language) return new Style(icon, IconBackgroundColors.CYAN);
        // extera
        if (icon == R.drawable.extera_outline) return new Style(icon, 0xFFF45255, 0xFFE83030);
        if (icon == R.drawable.msg_media) return new Style(icon, IconBackgroundColors.GRAY);
        if (icon == R.drawable.msg_theme) return new Style(icon, IconBackgroundColors.PURPLE);
        if (icon == R.drawable.msg_discussion || icon == R.drawable.menu_reply) return new Style(icon, IconBackgroundColors.ORANGE);
        if (icon == R.drawable.msg_plugins) return new Style(icon, IconBackgroundColors.GREEN);
        if (icon == R.drawable.msg_fave) return new Style(icon, IconBackgroundColors.ORANGE_BRIGHT);
        if (icon == R.drawable.msg_bot) return new Style(icon, 0xFFB659FF, 0xFF617CFF);
        if (icon == R.drawable.msg_calculator) return new Style(icon, IconBackgroundColors.GREEN_DEEP);
        // ours
        if (icon == R.drawable.osource_ghost || icon == R.drawable.msg2_reactions2) return new Style(icon, VIOLET_TOP, VIOLET_BOTTOM);
        if (icon == R.drawable.msg_bots) return new Style(icon, IconBackgroundColors.BLUE_DEEP);
        if (icon == R.drawable.menu_tag_filter) return new Style(icon, IconBackgroundColors.CYAN);
        return new Style(icon == 0 ? R.drawable.msg_settings : icon, IconBackgroundColors.BLUE);
    }
}
