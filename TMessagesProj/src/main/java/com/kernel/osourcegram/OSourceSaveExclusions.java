package com.kernel.osourcegram;

import com.kernel.osourcegram.config.BasePref;
import com.kernel.osourcegram.config.BooleanPref;
import com.kernel.osourcegram.config.IntegerPref;
import com.kernel.osourcegram.config.StringSetPref;
import java.util.Set;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmOverloads;
import org.telegram.tlgen.*;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.tgnet.TLRPC;

public abstract class OSourceSaveExclusions {
    private static final StringSetPref saveExclusionsAlwaysPref;
    private static final IntegerPref saveExclusionsAlwaysFlagsPref;
    private static final StringSetPref saveExclusionsNeverPref;
    private static final IntegerPref saveExclusionsNeverFlagsPref;
    private static final BooleanPref saveExclusionsWhitelistPref;

    static {
        saveExclusionsWhitelistPref = new BooleanPref(false, "saveExclusionsWhitelist");
        saveExclusionsAlwaysPref = new StringSetPref(java.util.Collections.emptySet(), "saveExclusionsAlways");
        saveExclusionsAlwaysFlagsPref = new IntegerPref(0, "saveExclusionsAlwaysFlags");
        saveExclusionsNeverPref = new StringSetPref(java.util.Collections.emptySet(), "saveExclusionsNever");
        saveExclusionsNeverFlagsPref = new IntegerPref(!OSourceConfig.getPreferences().getBoolean("saveForBots", true) ? 1 : 0, "saveExclusionsNeverFlags");
    }

    private static final TLGen_Chat getChat(int i, long j) {
        MessagesController messagesController = MessagesController.getInstance(i);
        TLGen_Chat chat = messagesController.getChat(Long.valueOf(j));
        if (chat != null) {
            return chat;
        }
        TLGen_Chat chatSync = MessagesStorage.getInstance(i).getChatSync(j);
        messagesController.putChat(chatSync, true);
        return chatSync;
    }

    public static final int getChatSavingType(long j) {
        String strValueOf = String.valueOf(j);
        if (getSaveExclusionsNever().contains(strValueOf)) {
            return 1;
        }
        return getSaveExclusionsAlways().contains(strValueOf) ? 2 : 0;
    }

    private static final int getSaveExclusionDialogFlag(int i, long j) {
        if (DialogObject.isEncryptedDialog(j)) {
            return 128;
        }
        if (DialogObject.isUserDialog(j)) {
            TLGen_User user = getUser(i, j);
            return (user == null || !user.bot) ? 4 : 1;
        }
        TLGen_Chat chat = getChat(i, -j);
        if (chat == null) {
            return 0;
        }
        boolean zIsPublic = ChatObject.isPublic(chat);
        if (ChatObject.isChannelAndNotMegaGroup(chat)) {
            return zIsPublic ? 8 : 16;
        }
        return zIsPublic ? 32 : 64;
    }

    public static final Set<String> getSaveExclusionsAlways() {
        return saveExclusionsAlwaysPref.getValue();
    }

    public static final int getSaveExclusionsAlwaysFlags() {
        return saveExclusionsAlwaysFlagsPref.getValue();
    }

    public static final Set<String> getSaveExclusionsNever() {
        return saveExclusionsNeverPref.getValue();
    }

    public static final int getSaveExclusionsNeverFlags() {
        return saveExclusionsNeverFlagsPref.getValue();
    }

    public static final boolean getSaveExclusionsWhitelist() {
        return saveExclusionsWhitelistPref.getValue();
    }

    private static final TLGen_User getUser(int i, long j) {
        MessagesController messagesController = MessagesController.getInstance(i);
        TLGen_User user = messagesController.getUser(Long.valueOf(j));
        if (user != null) {
            return user;
        }
        TLGen_User userSync = MessagesStorage.getInstance(i).getUserSync(j);
        messagesController.putUser(userSync, true);
        return userSync;
    }

    private static final boolean isSavingAllowedFor(int i, long j, long j2) {
        TLGen_User user;
        String strValueOf = String.valueOf(j);
        if (getSaveExclusionsNever().contains(strValueOf)) {
            return false;
        }
        if (getSaveExclusionsAlways().contains(strValueOf)) {
            return true;
        }
        int saveExclusionsAlwaysFlags = getSaveExclusionsAlwaysFlags();
        int saveExclusionsNeverFlags = getSaveExclusionsNeverFlags();
        int i2 = saveExclusionsAlwaysFlags | saveExclusionsNeverFlags;
        if ((i2 & 2) != 0 && DialogObject.isChatDialog(j) && j2 > 0 && (user = getUser(i, j2)) != null && user.bot) {
            return (saveExclusionsNeverFlags & 2) == 0;
        }
        if ((i2 & (-3)) != 0) {
            int saveExclusionDialogFlag = getSaveExclusionDialogFlag(i, j);
            if ((saveExclusionsNeverFlags & saveExclusionDialogFlag) != 0) {
                return false;
            }
            if ((saveExclusionDialogFlag & saveExclusionsAlwaysFlags) != 0) {
                return true;
            }
        }
        return !getSaveExclusionsWhitelist();
    }

    public static final void registerSaveExclusionPrefs() {
    }

    @JvmOverloads
    public static final boolean saveDeletedMessageFor(int i, long j) {
        return saveDeletedMessageFor$default(i, j, 0L, 4, null);
    }

    @JvmOverloads
    public static final boolean saveDeletedMessageFor(int i, long j, long j2) {
        return OSourceConfig.getSaveDeletedMessages() && isSavingAllowedFor(i, j, j2);
    }

    public static boolean saveDeletedMessageFor$default(int i, long j, long j2, int i2, Object obj) {
        if ((i2 & 4) != 0) {
            j2 = 0;
        }
        return saveDeletedMessageFor(i, j, j2);
    }

    @JvmOverloads
    public static final boolean saveEditedMessageFor(int i, long j, long j2) {
        return OSourceConfig.getSaveMessagesHistory() && isSavingAllowedFor(i, j, j2);
    }

    public static final void setChatSavingType(long j, int i) {
        String strValueOf = String.valueOf(j);
        setSaveExclusionsAlways(i == 2 ? SetsKt.plus(getSaveExclusionsAlways(), strValueOf) : SetsKt.minus(getSaveExclusionsAlways(), strValueOf));
        setSaveExclusionsNever(i == 1 ? SetsKt.plus(getSaveExclusionsNever(), strValueOf) : SetsKt.minus(getSaveExclusionsNever(), strValueOf));
    }

    public static final void setSaveExclusions(boolean z, Set<String> set, int i) {
        if (z) {
            setSaveExclusionsAlways(set);
            setSaveExclusionsAlwaysFlags(i);
            setSaveExclusionsNever(SetsKt.minus((Set) getSaveExclusionsNever(), (Iterable) set));
            setSaveExclusionsNeverFlags(getSaveExclusionsNeverFlags() & (~i));
            return;
        }
        setSaveExclusionsNever(set);
        setSaveExclusionsNeverFlags(i);
        setSaveExclusionsAlways(SetsKt.minus((Set) getSaveExclusionsAlways(), (Iterable) set));
        setSaveExclusionsAlwaysFlags(getSaveExclusionsAlwaysFlags() & (~i));
    }

    public static final void setSaveExclusionsAlways(Set<String> set) {
        saveExclusionsAlwaysPref.setValue(set);
    }

    public static final void setSaveExclusionsAlwaysFlags(int i) {
        saveExclusionsAlwaysFlagsPref.setValue(i);
    }

    public static final void setSaveExclusionsNever(Set<String> set) {
        saveExclusionsNeverPref.setValue(set);
    }

    public static final void setSaveExclusionsNeverFlags(int i) {
        saveExclusionsNeverFlagsPref.setValue(i);
    }

    public static final void setSaveExclusionsWhitelist(boolean z) {
        saveExclusionsWhitelistPref.setValue(z);
    }
}
