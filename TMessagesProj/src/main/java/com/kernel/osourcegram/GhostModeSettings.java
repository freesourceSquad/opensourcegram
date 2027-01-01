package com.kernel.osourcegram;

import kotlin.jvm.JvmField;

public final class GhostModeSettings {

    @JvmField
    public boolean markReadAfterAction;

    @JvmField
    public boolean sendOfflinePacketAfterOnline;

    @JvmField
    public boolean sendOfflinePacketAfterOnlineLocked;

    @JvmField
    public boolean sendOnlinePackets;

    @JvmField
    public boolean sendOnlinePacketsLocked;

    @JvmField
    public boolean sendReadMessagePackets;

    @JvmField
    public boolean sendReadMessagePacketsLocked;

    @JvmField
    public boolean sendReadStoryPackets;

    @JvmField
    public boolean sendReadStoryPacketsLocked;

    @JvmField
    public boolean sendUploadProgress;

    @JvmField
    public boolean sendUploadProgressLocked;

    @JvmField
    public int sendWithoutSound;

    @JvmField
    public boolean suggestGhostModeBeforeViewingStory;

    @JvmField
    public boolean useScheduledMessages;

    @JvmField
    public long userId;

    public GhostModeSettings(long j) {
        String str;
        this.userId = j;
        if (j == -1) {
            str = "";
        } else {
            str = "_" + this.userId;
        }
        this.sendReadMessagePackets = OSourceGhostConfig.getPreferences().getBoolean("sendReadMessagePackets".concat(str), true);
        this.sendReadMessagePacketsLocked = OSourceGhostConfig.getPreferences().getBoolean("sendReadMessagePacketsLocked".concat(str), false);
        this.sendReadStoryPackets = OSourceGhostConfig.getPreferences().getBoolean("sendReadStoryPackets".concat(str), true);
        this.sendReadStoryPacketsLocked = OSourceGhostConfig.getPreferences().getBoolean("sendReadStoryPacketsLocked".concat(str), false);
        this.sendOnlinePackets = OSourceGhostConfig.getPreferences().getBoolean("sendOnlinePackets".concat(str), true);
        this.sendOnlinePacketsLocked = OSourceGhostConfig.getPreferences().getBoolean("sendOnlinePacketsLocked".concat(str), false);
        this.sendUploadProgress = OSourceGhostConfig.getPreferences().getBoolean("sendUploadProgress".concat(str), true);
        this.sendUploadProgressLocked = OSourceGhostConfig.getPreferences().getBoolean("sendUploadProgressLocked".concat(str), false);
        this.sendOfflinePacketAfterOnline = OSourceGhostConfig.getPreferences().getBoolean("sendOfflinePacketAfterOnline".concat(str), false);
        this.sendOfflinePacketAfterOnlineLocked = OSourceGhostConfig.getPreferences().getBoolean("sendOfflinePacketAfterOnlineLocked".concat(str), false);
        this.markReadAfterAction = OSourceGhostConfig.getPreferences().getBoolean("markReadAfterAction".concat(str), true);
        this.useScheduledMessages = OSourceGhostConfig.getPreferences().getBoolean("useScheduledMessages".concat(str), false);
        this.sendWithoutSound = OSourceGhostConfig.getPreferences().getInt("sendWithoutSound2".concat(str), 0);
        this.suggestGhostModeBeforeViewingStory = OSourceGhostConfig.getPreferences().getBoolean("suggestGhostModeBeforeViewingStory".concat(str), true);
    }

    public final void save() {
        String str;
        if (this.userId == -1) {
            str = "";
        } else {
            str = "_" + this.userId;
        }
        OSourceGhostConfig.getEditor().putBoolean("sendReadMessagePackets".concat(str), this.sendReadMessagePackets).putBoolean("sendReadMessagePacketsLocked".concat(str), this.sendReadMessagePacketsLocked).putBoolean("sendReadStoryPackets".concat(str), this.sendReadStoryPackets).putBoolean("sendReadStoryPacketsLocked".concat(str), this.sendReadStoryPacketsLocked).putBoolean("sendOnlinePackets".concat(str), this.sendOnlinePackets).putBoolean("sendOnlinePacketsLocked".concat(str), this.sendOnlinePacketsLocked).putBoolean("sendUploadProgress".concat(str), this.sendUploadProgress).putBoolean("sendUploadProgressLocked".concat(str), this.sendUploadProgressLocked).putBoolean("sendOfflinePacketAfterOnline".concat(str), this.sendOfflinePacketAfterOnline).putBoolean("sendOfflinePacketAfterOnlineLocked".concat(str), this.sendOfflinePacketAfterOnlineLocked).putBoolean("markReadAfterAction".concat(str), this.markReadAfterAction).putBoolean("useScheduledMessages".concat(str), this.useScheduledMessages).putInt("sendWithoutSound2".concat(str), this.sendWithoutSound).putBoolean("suggestGhostModeBeforeViewingStory".concat(str), this.suggestGhostModeBeforeViewingStory).apply();
    }
}
