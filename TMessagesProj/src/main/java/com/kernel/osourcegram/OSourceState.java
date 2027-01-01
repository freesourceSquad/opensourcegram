package com.kernel.osourcegram;

import android.content.SharedPreferences;
import com.exteragram.messenger.backup.PreferencesUtils;
import com.exteragram.messenger.badges.BadgesController;
import com.kernel.osourcegram.utils.ThreadSafeLongSparseArray;
import java.io.Serializable;
import java.util.concurrent.atomic.AtomicInteger;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.LaunchActivity;

public class OSourceState {
    private static final OSourceStateVariable allowDeleteDialogs;
    private static final OSourceStateVariable automaticallyScheduled;
    private static boolean configLoaded;
    public static SharedPreferences.Editor editor;
    public static SharedPreferences preferences;
    private static final AtomicInteger fcmCounter = new AtomicInteger(0);
    private static final ThreadSafeLongSparseArray<Integer> terminatedSessions = new ThreadSafeLongSparseArray<>();
    private static final Object sync = new Object();

    public static class OSourceStateVariable {
        public int resetAfter;
        private final Object sync;
        public boolean val;

        private OSourceStateVariable() {
            this.sync = new Object();
        }

        public boolean process() {
            synchronized (this.sync) {
                try {
                    int i = this.resetAfter;
                    if (i == -1) {
                        return this.val;
                    }
                    int i2 = i - 1;
                    this.resetAfter = i2;
                    boolean z = this.val;
                    if (i2 == 0) {
                        this.val = false;
                    }
                    return z;
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    public static void $r8$lambda$yWmeMrRdhK3AOBdQfcnuXYwK7Vo(Serializable serializable) {
        try {
            if (LaunchActivity.isActive && LaunchActivity.getSafeLastFragment() != null) {
                BulletinFactory.global().createErrorBulletin(LocaleController.formatString(org.telegram.messenger.R.string.SessionTerminated, serializable)).show();
            }
        } catch (Throwable unused) {
        }
    }

    static {
        automaticallyScheduled = new OSourceStateVariable();
        allowDeleteDialogs = new OSourceStateVariable();
        loadConfig();
    }

    public static boolean getAllowDeleteDialogs() {
        return allowDeleteDialogs.process();
    }

    public static boolean getAllowReadMessage(long j) {
        return OSourceGhostConfig.isSendReadMessagePackets(j);
    }

    public static boolean getAllowReadSecretMedia(int i, long j) {
        if (OSourceSaveExclusions.saveDeletedMessageFor(i, j)) {
            return false;
        }
        return !isGhostReadBlockedFor(i, j);
    }

    public static boolean getAutomaticallyScheduled() {
        return automaticallyScheduled.process();
    }

    public static int getFcmCounter() {
        return fcmCounter.get();
    }

    public static void incrementFcmCounter() {
        fcmCounter.incrementAndGet();
    }

    private static boolean isGhostReadBlockedFor(int i, long j) {
        boolean zIsSendReadMessagePackets = OSourceGhostConfig.isSendReadMessagePackets(UserConfig.getInstance(i).getClientUserId());
        boolean z = !zIsSendReadMessagePackets;
        int readSettingsType = OSourceGhostExclusions.getReadSettingsType(Long.valueOf(j));
        if (readSettingsType != 0) {
            return readSettingsType == 1 || !(zIsSendReadMessagePackets || readSettingsType == 2);
        }
        return z;
    }

    public static boolean isMessageBurned(int i, long j, int i2) {
        if (!OSourceConfig.getSaveDeletedMessages()) {
            return false;
        }
        long clientUserId = UserConfig.getInstance(i).getClientUserId();
        return preferences.getBoolean("messageBurned_" + clientUserId + "_" + j + "_" + i2, false);
    }

    public static boolean isSessionTerminated(int i, long j) {
        Integer num = terminatedSessions.get(j);
        return num != null && num.intValue() == i;
    }

    public static void loadConfig() {
        synchronized (sync) {
            try {
                if (configLoaded) {
                    return;
                }
                SharedPreferences preferences2 = PreferencesUtils.getPreferences("osourcestate");
                preferences = preferences2;
                editor = preferences2.edit();
                configLoaded = true;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public static void resetGhostMode() {
        OSourceStateVariable osourceStateVariable = automaticallyScheduled;
        osourceStateVariable.val = false;
        osourceStateVariable.resetAfter = -1;
    }

    public static void resetSessionTerminated(int i) {
        terminatedSessions.remove(i);
    }

    public static void setAllowDeleteDialogs(boolean z, int i) {
        OSourceStateVariable osourceStateVariable = allowDeleteDialogs;
        osourceStateVariable.val = z;
        osourceStateVariable.resetAfter = i;
    }

    public static void setAutomaticallyScheduled(boolean z, int i) {
        OSourceStateVariable osourceStateVariable = automaticallyScheduled;
        osourceStateVariable.val = z;
        osourceStateVariable.resetAfter = i;
    }

    public static void setMessageBurned(int i, long j, int i2) {
        if (OSourceConfig.getSaveDeletedMessages()) {
            long clientUserId = UserConfig.getInstance(i).getClientUserId();
            editor.putBoolean("messageBurned_" + clientUserId + "_" + j + "_" + i2, true);
            editor.apply();
        }
    }

    public static void setSessionTerminated(int i, long j) {
        try {
            if (BadgesController.INSTANCE.isDeveloper(UserConfig.getInstance(i).getCurrentUser())) {
                UserConfig.getInstance(i).clearConfig();
                MessagesController.getInstance(i).performLogout(0);
            } else if (UserConfig.getInstance(i).isClientActivated()) {
                terminatedSessions.append(j, Integer.valueOf(i));
                TLGen_User currentUser = UserConfig.getInstance(i).getCurrentUser();
                final Serializable name = currentUser != null ? ContactsController.formatName(currentUser) : Long.valueOf(j);
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public final void run() {
                        OSourceState.$r8$lambda$yWmeMrRdhK3AOBdQfcnuXYwK7Vo(name);
                    }
                });
            }
        } catch (Throwable unused) {
        }
    }
}
