package com.kernel.osourcegram.controllers;

import com.kernel.osourcegram.OSourceGhostConfig;
import org.telegram.messenger.BaseController;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.Components.BulletinFactory;

public class OSourceGhostController extends BaseController {
    private static final OSourceGhostController[] Instance = new OSourceGhostController[16];

    public OSourceGhostController(int i) {
        super(i);
    }

    public static OSourceGhostController getInstance(int i) {
        OSourceGhostController osourceGhostController;
        OSourceGhostController[] osourceGhostControllerArr = Instance;
        OSourceGhostController osourceGhostController2 = osourceGhostControllerArr[i];
        if (osourceGhostController2 != null) {
            return osourceGhostController2;
        }
        synchronized (OSourceGhostController.class) {
            try {
                osourceGhostController = osourceGhostControllerArr[i];
                if (osourceGhostController == null) {
                    osourceGhostController = new OSourceGhostController(i);
                    osourceGhostControllerArr[i] = osourceGhostController;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return osourceGhostController;
    }

    public int getSendWithoutSoundIcon() {
        return isSendWithoutSound() ? R.drawable.input_notify_on : R.drawable.input_notify_off;
    }

    public String getSendWithoutSoundString() {
        return LocaleController.getString(isSendWithoutSound() ? R.string.SendWithSound : R.string.SendWithoutSound);
    }

    public boolean isGhostModeActive() {
        return OSourceGhostConfig.isGhostModeActive(getUserConfig().getClientUserId());
    }

    public boolean isMarkReadAfterAction() {
        return OSourceGhostConfig.isMarkReadAfterAction(getUserConfig().getClientUserId());
    }

    public boolean isSendOfflinePacketAfterOnline() {
        return OSourceGhostConfig.isSendOfflinePacketAfterOnline(getUserConfig().getClientUserId());
    }

    public boolean isSendOnlinePackets() {
        return OSourceGhostConfig.isSendOnlinePackets(getUserConfig().getClientUserId());
    }

    public boolean isSendReadMessagePackets() {
        return OSourceGhostConfig.isSendReadMessagePackets(getUserConfig().getClientUserId());
    }

    public boolean isSendReadStoryPackets() {
        return OSourceGhostConfig.isSendReadStoryPackets(getUserConfig().getClientUserId());
    }

    public boolean isSendUploadProgress() {
        return OSourceGhostConfig.isSendUploadProgress(getUserConfig().getClientUserId());
    }

    public boolean isSendWithoutSound() {
        return OSourceGhostConfig.isSendWithoutSound(getUserConfig().getClientUserId());
    }

    public boolean isSuggestGhostModeBeforeViewingStory() {
        return OSourceGhostConfig.isSuggestGhostModeBeforeViewingStory(getUserConfig().getClientUserId());
    }

    public boolean isUseScheduledMessages() {
        return OSourceGhostConfig.isUseScheduledMessages(getUserConfig().getClientUserId());
    }

    public void setGhostMode(boolean z, BulletinFactory bulletinFactory) {
        OSourceGhostConfig.setGhostMode(getUserConfig().getClientUserId(), z, bulletinFactory);
    }

    public boolean showLastOnline() {
        return !isSendOnlinePackets() || isSendOfflinePacketAfterOnline() || isGhostModeActive();
    }

    public void toggleGhostMode(BulletinFactory bulletinFactory) {
        OSourceGhostConfig.toggleGhostMode(getUserConfig().getClientUserId(), bulletinFactory);
    }
}
