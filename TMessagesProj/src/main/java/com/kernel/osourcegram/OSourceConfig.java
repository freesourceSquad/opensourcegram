package com.kernel.osourcegram;

import android.content.SharedPreferences;
import android.os.Environment;
import android.text.TextUtils;
import com.exteragram.messenger.backup.PreferencesUtils;
import com.kernel.osourcegram.config.BasePref;
import com.kernel.osourcegram.config.BooleanPref;
import com.kernel.osourcegram.config.IntegerPref;
import com.kernel.osourcegram.config.LongPref;
import com.kernel.osourcegram.config.PrefClassesKt;
import com.kernel.osourcegram.config.StringPref;
import com.kernel.osourcegram.config.StringSetPref;
import java.io.File;
import java.util.Iterator;
import java.util.Set;
import kotlin.collections.SetsKt;

public abstract class OSourceConfig {
    private static final File defaultSavePath;
    private static final IntegerPref deletedIconPref;
    private static final IntegerPref deletedIconColorPref;
    private static final BooleanPref disableAdsPref;
    private static final BooleanPref disableHookPref;
    private static final BooleanPref displayGhostStatusPref;
    private static final SharedPreferences.Editor editor;
    private static final BooleanPref filtersEnabledPref;
    private static final BooleanPref forceShowDownloadButtonsPref;
    private static final BooleanPref hideFromBlockedPref;
    private static final BooleanPref keepAliveServicePref;
    private static final BooleanPref localPremiumPref;
    private static final SharedPreferences preferences;
    private static final BooleanPref probeUsingOtherAccountsPref;
    private static final BooleanPref regexFiltersInChatsPref;
    private static final BooleanPref saveDeletedMessagesPref;
    private static final BooleanPref saveLocalOnlinePref;
    private static final BooleanPref saveMediaPref;
    private static final BooleanPref saveMediaInPrivateChannelsPref;
    private static final BooleanPref saveMediaInPrivateChatsPref;
    private static final BooleanPref saveMediaInPrivateGroupsPref;
    private static final BooleanPref saveMediaInPublicChannelsPref;
    private static final BooleanPref saveMediaInPublicGroupsPref;
    private static final IntegerPref saveMediaMaxCacheSizePref;
    private static final LongPref saveMediaOnCellularDataLimitPref;
    private static final LongPref saveMediaOnWiFiLimitPref;
    private static final BooleanPref saveMessagesHistoryPref;
    private static final StringPref savePathValuePref;
    private static final BooleanPref saveReadDatePref;
    private static final BooleanPref sawExteraChatsAlertPref;
    private static final BooleanPref sawFirstLaunchAlertPref;
    private static final BooleanPref sawLocalPremiumAlertPref;
    private static final BooleanPref sawSaveAttachmentsAlertPref;
    private static final BooleanPref semiTransparentDeletedMessagesPref;
    private static final StringSetPref shadowBanListPref;
    private static final BooleanPref showScreenshotPref;
    private static final BooleanPref walModePref;

    static {
        SharedPreferences preferences2 = PreferencesUtils.getPreferences("osourceconfig");
        preferences = preferences2;
        editor = preferences2.edit();
        File file = new File(new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), OSourceConstants.APP_NAME), "Saved Attachments");
        defaultSavePath = file;
        saveDeletedMessagesPref = new BooleanPref(true, "saveDeletedMessages");
        saveMessagesHistoryPref = new BooleanPref(true, "saveMessagesHistory");
        saveReadDatePref = new BooleanPref(false, "saveReadDate");
        saveLocalOnlinePref = new BooleanPref(false, "saveLocalOnline");
        saveMediaPref = new BooleanPref(true, "saveMedia");
        saveMediaInPrivateChatsPref = new BooleanPref(true, "saveMediaInPrivateChats");
        saveMediaInPublicChannelsPref = new BooleanPref(false, "saveMediaInPublicChannels");
        saveMediaInPrivateChannelsPref = new BooleanPref(true, "saveMediaInPrivateChannels");
        saveMediaInPublicGroupsPref = new BooleanPref(false, "saveMediaInPublicGroups");
        saveMediaInPrivateGroupsPref = new BooleanPref(true, "saveMediaInPrivateGroups");
        saveMediaOnCellularDataLimitPref = new LongPref(16777216L, "saveMediaOnCellularDataLimit");
        saveMediaOnWiFiLimitPref = new LongPref(67108864L, "saveMediaOnWiFiLimit");
        saveMediaMaxCacheSizePref = new IntegerPref(Integer.MAX_VALUE, "saveMediaMaxCacheSize");
        savePathValuePref = new StringPref(file.getAbsolutePath(), "savePath");
        filtersEnabledPref = new BooleanPref(false, "filtersEnabled");
        hideFromBlockedPref = new BooleanPref(false, "hideFromBlocked");
        regexFiltersInChatsPref = new BooleanPref(false, "regexFiltersInChats");
        shadowBanListPref = new StringSetPref(java.util.Collections.emptySet(), "shadowBanList");
        semiTransparentDeletedMessagesPref = new BooleanPref(true, "semiTransparentDeletedMessages");
        displayGhostStatusPref = new BooleanPref(false, "displayGhostStatus");
        deletedIconPref = new IntegerPref(1, "deletedIcon");
        deletedIconColorPref = new IntegerPref(0, "deletedIconColor");
        keepAliveServicePref = new BooleanPref(true, "keepAliveService");
        disableAdsPref = new BooleanPref(true, "disableAds");
        localPremiumPref = new BooleanPref(false, "localPremium");
        walModePref = new BooleanPref(true, "walMode");
        showScreenshotPref = new BooleanPref(false, "showScreenshot");
        forceShowDownloadButtonsPref = new BooleanPref(false, "forceShowDownloadButtons");
        probeUsingOtherAccountsPref = new BooleanPref(true, "probeUsingOtherAccounts");
        disableHookPref = new BooleanPref(false, "disableHook");
        sawFirstLaunchAlertPref = new BooleanPref(false, "sawFirstLaunchAlert");
        sawLocalPremiumAlertPref = new BooleanPref(false, "sawLocalPremiumAlert");
        sawExteraChatsAlertPref = new BooleanPref(false, "sawExteraChatsAlert");
        sawSaveAttachmentsAlertPref = new BooleanPref(false, "sawSaveAttachmentsAlert");
    }

    public static final PreferencesUtils.BackupItem[] getBackupKeys() {
        OSourceSaveExclusions.registerSaveExclusionPrefs();
        return (PreferencesUtils.BackupItem[]) PrefClassesKt.getRegisteredKeys().toArray(new PreferencesUtils.BackupItem[0]);
    }

    public static final int getDeletedIcon() {
        return deletedIconPref.getValue();
    }

    public static final int getDeletedIconColor() {
        return deletedIconColorPref.getValue();
    }

    public static final boolean getDisableAds() {
        return disableAdsPref.getValue();
    }

    public static final boolean getDisableHook() {
        return disableHookPref.getValue();
    }

    public static final boolean getDisplayGhostStatus() {
        return displayGhostStatusPref.getValue();
    }

    public static final SharedPreferences.Editor getEditor() {
        return editor;
    }

    public static final boolean getFiltersEnabled() {
        return filtersEnabledPref.getValue();
    }

    public static final boolean getForceShowDownloadButtons() {
        return forceShowDownloadButtonsPref.getValue();
    }

    public static final boolean getHideFromBlocked() {
        return hideFromBlockedPref.getValue();
    }

    public static final boolean getKeepAliveService() {
        return keepAliveServicePref.getValue();
    }

    public static final boolean getLocalPremium() {
        return localPremiumPref.getValue();
    }

    public static final SharedPreferences getPreferences() {
        return preferences;
    }

    public static final boolean getProbeUsingOtherAccounts() {
        return probeUsingOtherAccountsPref.getValue();
    }

    public static final boolean getRegexFiltersInChats() {
        return regexFiltersInChatsPref.getValue();
    }

    public static final boolean getSaveDeletedMessages() {
        return saveDeletedMessagesPref.getValue();
    }

    public static final boolean getSaveLocalOnline() {
        return saveLocalOnlinePref.getValue();
    }

    public static final boolean getSaveMedia() {
        return saveMediaPref.getValue();
    }

    public static final boolean getSaveMediaInPrivateChannels() {
        return saveMediaInPrivateChannelsPref.getValue();
    }

    public static final boolean getSaveMediaInPrivateChats() {
        return saveMediaInPrivateChatsPref.getValue();
    }

    public static final boolean getSaveMediaInPrivateGroups() {
        return saveMediaInPrivateGroupsPref.getValue();
    }

    public static final boolean getSaveMediaInPublicChannels() {
        return saveMediaInPublicChannelsPref.getValue();
    }

    public static final boolean getSaveMediaInPublicGroups() {
        return saveMediaInPublicGroupsPref.getValue();
    }

    public static final int getSaveMediaMaxCacheSize() {
        return saveMediaMaxCacheSizePref.getValue();
    }

    public static final long getSaveMediaOnCellularDataLimit() {
        return saveMediaOnCellularDataLimitPref.getValue();
    }

    public static final long getSaveMediaOnWiFiLimit() {
        return saveMediaOnWiFiLimitPref.getValue();
    }

    public static final boolean getSaveMessagesHistory() {
        return saveMessagesHistoryPref.getValue();
    }

    public static final String getSavePath() {
        return getSavePathValue();
    }

    public static final String getSavePathFolder() {
        try {
            String savePath = getSavePath();
            return TextUtils.isEmpty(savePath) ? "Saved Attachments" : new File(savePath).getName();
        } catch (Exception unused) {
            return "Saved Attachments";
        }
    }

    public static final File getSavePathJava() {
        return new File(getSavePath());
    }

    public static final String getSavePathValue() {
        return savePathValuePref.getValue();
    }

    public static final boolean getSaveReadDate() {
        return saveReadDatePref.getValue();
    }

    public static final boolean getSawExteraChatsAlert() {
        return sawExteraChatsAlertPref.getValue();
    }

    public static final boolean getSawFirstLaunchAlert() {
        return sawFirstLaunchAlertPref.getValue();
    }

    public static final boolean getSawLocalPremiumAlert() {
        return sawLocalPremiumAlertPref.getValue();
    }

    public static final boolean getSawSaveAttachmentsAlert() {
        return sawSaveAttachmentsAlertPref.getValue();
    }

    public static final boolean getSemiTransparentDeletedMessages() {
        return semiTransparentDeletedMessagesPref.getValue();
    }

    public static final Set<String> getShadowBanList() {
        return shadowBanListPref.getValue();
    }

    public static final boolean getShowScreenshot() {
        return showScreenshotPref.getValue();
    }

    public static final String getWALMode() {
        return getWalMode() ? "WAL" : "OFF";
    }

    public static final boolean getWalMode() {
        return walModePref.getValue();
    }

    public static final void reloadConfig() {
        Iterator<?> it = PrefClassesKt.getAllDelegates().iterator();
        while (it.hasNext()) {
            ((BasePref) it.next()).invalidate();
        }
    }

    public static final void setDeletedIcon(int i) {
        deletedIconPref.setValue(i);
    }

    public static final void setDeletedIconColor(int i) {
        deletedIconColorPref.setValue(i);
    }

    public static final void setDisableAds(boolean z) {
        disableAdsPref.setValue(z);
    }

    public static final void setDisableHook(boolean z) {
        disableHookPref.setValue(z);
    }

    public static final void setDisplayGhostStatus(boolean z) {
        displayGhostStatusPref.setValue(z);
    }

    public static final void setFiltersEnabled(boolean z) {
        filtersEnabledPref.setValue(z);
    }

    public static final void setForceShowDownloadButtons(boolean z) {
        forceShowDownloadButtonsPref.setValue(z);
    }

    public static final void setHideFromBlocked(boolean z) {
        hideFromBlockedPref.setValue(z);
    }

    public static final void setKeepAliveService(boolean z) {
        keepAliveServicePref.setValue(z);
    }

    public static final void setLocalPremium(boolean z) {
        localPremiumPref.setValue(z);
    }

    public static final void setProbeUsingOtherAccounts(boolean z) {
        probeUsingOtherAccountsPref.setValue(z);
    }

    public static final void setRegexFiltersInChats(boolean z) {
        regexFiltersInChatsPref.setValue(z);
    }

    public static final void setSaveDeletedMessages(boolean z) {
        saveDeletedMessagesPref.setValue(z);
    }

    public static final void setSaveLocalOnline(boolean z) {
        saveLocalOnlinePref.setValue(z);
    }

    public static final void setSaveMedia(boolean z) {
        saveMediaPref.setValue(z);
    }

    public static final void setSaveMediaInPrivateChannels(boolean z) {
        saveMediaInPrivateChannelsPref.setValue(z);
    }

    public static final void setSaveMediaInPrivateChats(boolean z) {
        saveMediaInPrivateChatsPref.setValue(z);
    }

    public static final void setSaveMediaInPrivateGroups(boolean z) {
        saveMediaInPrivateGroupsPref.setValue(z);
    }

    public static final void setSaveMediaInPublicChannels(boolean z) {
        saveMediaInPublicChannelsPref.setValue(z);
    }

    public static final void setSaveMediaInPublicGroups(boolean z) {
        saveMediaInPublicGroupsPref.setValue(z);
    }

    public static final void setSaveMediaMaxCacheSize(int i) {
        saveMediaMaxCacheSizePref.setValue(i);
    }

    public static final void setSaveMediaOnCellularDataLimit(long j) {
        saveMediaOnCellularDataLimitPref.setValue(j);
    }

    public static final void setSaveMediaOnWiFiLimit(long j) {
        saveMediaOnWiFiLimitPref.setValue(j);
    }

    public static final void setSaveMessagesHistory(boolean z) {
        saveMessagesHistoryPref.setValue(z);
    }

    public static final void setSavePathValue(String str) {
        savePathValuePref.setValue(str);
    }

    public static final void setSaveReadDate(boolean z) {
        saveReadDatePref.setValue(z);
    }

    public static final void setSawExteraChatsAlert(boolean z) {
        sawExteraChatsAlertPref.setValue(z);
    }

    public static final void setSawFirstLaunchAlert(boolean z) {
        sawFirstLaunchAlertPref.setValue(z);
    }

    public static final void setSawLocalPremiumAlert(boolean z) {
        sawLocalPremiumAlertPref.setValue(z);
    }

    public static final void setSawSaveAttachmentsAlert(boolean z) {
        sawSaveAttachmentsAlertPref.setValue(z);
    }

    public static final void setSemiTransparentDeletedMessages(boolean z) {
        semiTransparentDeletedMessagesPref.setValue(z);
    }

    public static final void setShadowBanList(Set<String> set) {
        shadowBanListPref.setValue(set);
    }

    public static final void setShowScreenshot(boolean z) {
        showScreenshotPref.setValue(z);
    }

    public static final void setWalMode(boolean z) {
        walModePref.setValue(z);
    }
}
