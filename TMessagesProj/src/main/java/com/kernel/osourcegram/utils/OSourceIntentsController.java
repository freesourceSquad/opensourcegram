package com.kernel.osourcegram.utils;

import android.content.Intent;
import android.net.Uri;
import com.exteragram.messenger.preferences.utils.SettingsRegistry;
import com.kernel.osourcegram.controllers.OSourceGhostController;
import java.util.List;
import java.util.Set;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.LaunchActivity;

/** Links to the settings screens and the "ghost mode" launcher shortcut. */
public final class OSourceIntentsController {
    public static final OSourceIntentsController INSTANCE = new OSourceIntentsController();
    public static final String GHOST_MODE_INTENT = "ghost_mode";

    private static final String SETTINGS_PATH = "osourceSettings";
    private static final Set<String> TELEGRAM_HOSTS = Set.of("t.me", "telegram.me", "telegram.dog", "telegram.org");

    private OSourceIntentsController() {
    }

    public boolean handleIntent(Intent intent) {
        if (GHOST_MODE_INTENT.equals(intent.getAction())) {
            OSourceGhostController.getInstance(UserConfig.selectedAccount).toggleGhostMode(BulletinFactory.global());
            return true;
        }
        final Uri data = intent.getData();
        if ((intent.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0 || data == null || !Intent.ACTION_VIEW.equals(intent.getAction())) {
            return false;
        }
        if (!isSettingsLink(data)) {
            return handleAppLink(data.toString());
        }
        SettingsRegistry.getInstance().handleLink(data.getQueryParameter("s"), data.getQueryParameter("p"));
        return true;
    }

    private static boolean handleAppLink(String link) {
        final BaseFragment fragment = LaunchActivity.getSafeLastFragment();
        if (link.startsWith("tg:xiaomi") || link.startsWith("tg://xiaomi")) {
            if (fragment != null) {
                OSourceInAppHandlers.handleXiaomi(fragment);
            }
            return true;
        }
        if (link.startsWith("tg://osource")) {
            // other apps can send this link too, so the ones a chat would not open are ignored
            if (fragment != null && !OSourceInAppHandlers.isDangerous(link)) {
                OSourceInAppHandlers.handleOSourcePath(link, fragment);
            }
            return true;
        }
        if (link.startsWith("tg://nya")) {
            if (fragment != null) {
                OSourceInAppHandlers.handleNekogram(fragment);
            }
            return true;
        }
        return false;
    }

    private static boolean isSettingsLink(Uri link) {
        final String scheme = link.getScheme();
        final String host = link.getHost();
        if (scheme == null || host == null) {
            return false;
        }
        if ("tg".equals(scheme)) {
            return SETTINGS_PATH.equalsIgnoreCase(host);
        }
        final List<String> path = link.getPathSegments();
        return ("http".equals(scheme) || "https".equals(scheme)) && TELEGRAM_HOSTS.contains(host) && !path.isEmpty() && SETTINGS_PATH.equals(path.get(0));
    }
}
