package com.kernel.osourcegram;

import android.content.SharedPreferences;
import com.exteragram.messenger.backup.PreferencesUtils;
import com.kernel.osourcegram.utils.OSourceWorker;
import com.kernel.osourcegram.utils.network.OSourceRequestUtils;
import java.util.HashMap;
import kotlin.Unit;
import kotlin.jvm.JvmOverloads;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.LaunchActivity;

public abstract class OSourceGhostConfig {
    private static boolean ghostConfigLoaded;
    private static final SharedPreferences.Editor ghostEditor;
    private static final SharedPreferences ghostPreferences;
    private static final Object ghostSync = new Object();
    private static final Unit initialGhostLoad;
    private static HashMap<Long, GhostModeSettings> settings;
    private static boolean useGlobalConfig;

    public static void $r8$lambda$8Q98MYfbUE_z9EiivfqSgBqMh9k(BulletinFactory bulletinFactory, long j) {
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.mainUserInfoChanged, new Object[0]);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.currentUserPremiumStatusChanged, new Object[0]);
        if (bulletinFactory == null || !LaunchActivity.isActive || LaunchActivity.getSafeLastFragment() == null) {
            return;
        }
        try {
            if (isGhostModeActive(j)) {
                bulletinFactory.createSuccessBulletin(LocaleController.getString(org.telegram.messenger.R.string.GhostModeEnabled)).show();
            } else {
                bulletinFactory.createErrorBulletin(LocaleController.getString(org.telegram.messenger.R.string.GhostModeDisabled)).show();
            }
        } catch (Throwable unused) {
        }
    }

    static {
        SharedPreferences preferences = PreferencesUtils.getPreferences("osourceghostconfig");
        ghostPreferences = preferences;
        ghostEditor = preferences.edit();
        settings = new HashMap<>();
        useGlobalConfig = true;
        loadConfig();
        initialGhostLoad = Unit.INSTANCE;
    }

        public static final SharedPreferences.Editor getEditor() {
        return ghostEditor;
    }

    public static final GhostModeSettings getGhostModeSettings(long j) {
        if (isGlobalOverride()) {
            j = -1;
        }
        GhostModeSettings ghostModeSettings = settings.get(Long.valueOf(j));
        if (ghostModeSettings != null) {
            return ghostModeSettings;
        }
        GhostModeSettings ghostModeSettings2 = new GhostModeSettings(j);
        settings.put(Long.valueOf(j), ghostModeSettings2);
        return ghostModeSettings2;
    }

        public static final SharedPreferences getPreferences() {
        return ghostPreferences;
    }

    public static final boolean isGhostModeActive(long j) {
        GhostModeSettings ghostModeSettings = getGhostModeSettings(j);
        if (ghostModeSettings.sendReadMessagePackets && !ghostModeSettings.sendReadMessagePacketsLocked) {
            return false;
        }
        if (ghostModeSettings.sendReadStoryPackets && !ghostModeSettings.sendReadStoryPacketsLocked) {
            return false;
        }
        if (ghostModeSettings.sendOnlinePackets && !ghostModeSettings.sendOnlinePacketsLocked) {
            return false;
        }
        if (!ghostModeSettings.sendUploadProgress || ghostModeSettings.sendUploadProgressLocked) {
            return ghostModeSettings.sendOfflinePacketAfterOnline || ghostModeSettings.sendOfflinePacketAfterOnlineLocked;
        }
        return false;
    }

    public static final boolean isGlobalOverride() {
        return useGlobalConfig;
    }

    public static final boolean isMarkReadAfterAction(long j) {
        return getGhostModeSettings(j).markReadAfterAction;
    }

    public static final boolean isSendOfflinePacketAfterOnline(long j) {
        return getGhostModeSettings(j).sendOfflinePacketAfterOnline;
    }

    public static final boolean isSendOnlinePackets(long j) {
        return getGhostModeSettings(j).sendOnlinePackets;
    }

    public static final boolean isSendReadMessagePackets(long j) {
        return getGhostModeSettings(j).sendReadMessagePackets;
    }

    public static final boolean isSendReadStoryPackets(long j) {
        return getGhostModeSettings(j).sendReadStoryPackets;
    }

    public static final boolean isSendUploadProgress(long j) {
        return getGhostModeSettings(j).sendUploadProgress;
    }

    public static final boolean isSendWithoutSound(long j) {
        int i = getGhostModeSettings(j).sendWithoutSound;
        return i == 2 || (i == 1 && isGhostModeActive(j));
    }

    public static final boolean isSuggestGhostModeBeforeViewingStory(long j) {
        return getGhostModeSettings(j).suggestGhostModeBeforeViewingStory;
    }

    public static final boolean isUseScheduledMessages(long j) {
        return getGhostModeSettings(j).useScheduledMessages && isGhostModeActive(j);
    }

        public static final void loadConfig() {
        synchronized (ghostSync) {
            try {
                if (ghostConfigLoaded) {
                    return;
                }
                settings = new HashMap<>();
                for (int i = 0; i < 16; i++) {
                    if (UserConfig.isValidAccount(i)) {
                        long clientUserId = UserConfig.getInstance(i).getClientUserId();
                        settings.put(Long.valueOf(clientUserId), new GhostModeSettings(clientUserId));
                    }
                }
                settings.put(-1L, new GhostModeSettings(-1L));
                useGlobalConfig = ghostPreferences.getBoolean("useGlobalConfig", true);
                ghostConfigLoaded = true;
                Unit unit = Unit.INSTANCE;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

        public static final void reloadConfig() {
        synchronized (ghostSync) {
            ghostConfigLoaded = false;
            loadConfig();
            Unit unit = Unit.INSTANCE;
        }
    }

    public static final void setGhostMode(final long j, boolean z, final BulletinFactory bulletinFactory) {
        GhostModeSettings ghostModeSettings = getGhostModeSettings(j);
        if (!ghostModeSettings.sendReadMessagePacketsLocked) {
            ghostModeSettings.sendReadMessagePackets = !z;
        }
        if (!ghostModeSettings.sendReadStoryPacketsLocked) {
            ghostModeSettings.sendReadStoryPackets = !z;
        }
        if (!ghostModeSettings.sendOnlinePacketsLocked) {
            ghostModeSettings.sendOnlinePackets = !z;
        }
        if (!ghostModeSettings.sendUploadProgressLocked) {
            ghostModeSettings.sendUploadProgress = !z;
        }
        if (!ghostModeSettings.sendOfflinePacketAfterOnlineLocked) {
            ghostModeSettings.sendOfflinePacketAfterOnline = z;
        }
        ghostModeSettings.save();
        OSourceState.resetGhostMode();
        if (z && ghostModeSettings.sendOfflinePacketAfterOnline) {
            OSourceWorker.setOnline(UserConfig.selectedAccount, true);
        } else if (!z && ghostModeSettings.sendOnlinePackets) {
            OSourceRequestUtils.sendOnline(UserConfig.selectedAccount);
            if (ghostModeSettings.sendOfflinePacketAfterOnline) {
                OSourceWorker.setOnline(UserConfig.selectedAccount, true);
            }
        }
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                OSourceGhostConfig.$r8$lambda$8Q98MYfbUE_z9EiivfqSgBqMh9k(bulletinFactory, j);
            }
        });
    }

    @JvmOverloads
    public static final void setGlobalOverride(boolean z, BulletinFactory bulletinFactory) {
        boolean z2 = useGlobalConfig;
        useGlobalConfig = z;
        ghostEditor.putBoolean("useGlobalConfig", z).apply();
        if (z2 != z) {
            if (z) {
                bulletinFactory.createSimpleBulletin(org.telegram.messenger.R.raw.info, LocaleController.getString(org.telegram.messenger.R.string.GhostModeSwitchedToGlobalSettings)).show();
            } else {
                bulletinFactory.createSimpleBulletin(org.telegram.messenger.R.raw.info, LocaleController.getString(org.telegram.messenger.R.string.GhostModeSwitchedToIndividualSettings)).show();
            }
        }
    }

    public static final void toggleGhostMode(long j, BulletinFactory bulletinFactory) {
        setGhostMode(j, !isGhostModeActive(j), bulletinFactory);
    }
}
