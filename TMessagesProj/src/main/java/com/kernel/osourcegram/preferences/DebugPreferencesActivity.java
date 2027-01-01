package com.kernel.osourcegram.preferences;

import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.system.Os;
import android.system.OsConstants;
import android.util.SparseArray;
import android.util.SparseIntArray;
import android.util.SparseLongArray;
import android.view.View;
import androidx.core.util.Consumer;
import com.exteragram.messenger.plugins.PluginsConstants;
import com.exteragram.messenger.preferences.BasePreferencesActivity;
import com.exteragram.messenger.utils.chats.ChatUtils;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.OSourceState;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.database.OSourceData;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.CloseableKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.PushListenerController;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

public final class DebugPreferencesActivity extends BasePreferencesActivity {
    private double averageGetFilePathTime;
    private double currentRamMb;
    private final SparseIntArray tidRowMap = new SparseIntArray();
    private final SparseArray<String> threadNames = new SparseArray<>();
    private final SparseLongArray lastTidCpu = new SparseLongArray();
    private final HashMap<Integer, Double> tidCpuPercent = new HashMap<>();
    private final long ticksPerSecond = getTicksPerSecond();
    private final Handler statsHandler = new Handler(Looper.getMainLooper());
    private final Runnable statsRunnable = new Runnable() {
        @Override
        public void run() {
            DebugPreferencesActivity.this.refreshStats();
            DebugPreferencesActivity.this.statsHandler.postDelayed(this, 1000L);
        }
    };

    public enum ItemId {
        HEADER_GENERAL,
        FORCE_SHOW_DOWNLOAD,
        PROBE_OTHER_ACCOUNTS,
        DISABLE_HOOK,
        SHADOW_BUTTONS,
        HEADER_DEBUG,
        WAL_MODE,
        SHOW_SCREENSHOT,
        SHADOW_COUNTERS,
        GOOGLE_AVAILABLE,
        FCM_TOKEN,
        PUSH_STATUS,
        PUSHES_RECEIVED,
        GET_FILE_PATH_AVG,
        RESET_ALERTS,
        SHADOW_DEBUG,
        HEADER_STATE,
        DELETED_MESSAGES_COUNT,
        DELETED_DIALOGS_COUNT,
        LAST_SEEN_COUNT,
        LAST_MESSAGES_COUNT,
        SHADOW_STATE,
        HEADER_STATS,
        MEMORY_USAGE;

        private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
        private final int id = ordinal() + 1;

        ItemId() {
        }

        public static EnumEntries<ItemId> getEntries() {
            return $ENTRIES;
        }
    }

    public static final class WhenMappings {
        public static final int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[ItemId.values().length];
            try {
                iArr[ItemId.FORCE_SHOW_DOWNLOAD.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[ItemId.PROBE_OTHER_ACCOUNTS.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[ItemId.DISABLE_HOOK.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[ItemId.WAL_MODE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[ItemId.SHOW_SCREENSHOT.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[ItemId.FCM_TOKEN.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr[ItemId.PUSH_STATUS.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                iArr[ItemId.GET_FILE_PATH_AVG.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                iArr[ItemId.RESET_ALERTS.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }
    public static void m2537$r8$lambda$Eoka2CHjhjuPrcCgXUjXBo7Awg(final DebugPreferencesActivity debugPreferencesActivity) {
        FileLoader fileLoader = FileLoader.getInstance(UserConfig.selectedAccount);
        long jCurrentTimeMillis = System.currentTimeMillis();
        for (int i = 0; i < 100; i++) {
            fileLoader.getFileDatabase().getPath(5469733571210003142L, 2, 3, true);
        }
        final double dCurrentTimeMillis = (System.currentTimeMillis() - jCurrentTimeMillis) / 100.0d;
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                DebugPreferencesActivity.$r8$lambda$YSpKB8l00PocWTbDPOr7io3tA54(debugPreferencesActivity, dCurrentTimeMillis);
            }
        });
    }

    public static void $r8$lambda$YSpKB8l00PocWTbDPOr7io3tA54(DebugPreferencesActivity debugPreferencesActivity, double d) {
        debugPreferencesActivity.averageGetFilePathTime = d;
        debugPreferencesActivity.getListView().adapter.update(true);
    }

    private final long getThreadCpuTicks(int tid) {
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/self/task/" + tid + "/stat"))) {
            final String line = reader.readLine();
            if (line == null) {
                return 0L;
            }
            final List<String> fields = new Regex("\\s+").split(line, 0);
            return Long.parseLong(fields.get(13)) + Long.parseLong(fields.get(14));
        } catch (Exception ignore) {
            return 0L;
        }
    }

    private final long getTicksPerSecond() {
        try {
            return Os.sysconf(OsConstants._SC_CLK_TCK);
        } catch (Exception unused) {
            return 100L;
        }
    }

    private final void initThreadRows() {
        try {
            File[] fileArrListFiles = new File("/proc/self/task").listFiles();
            if (fileArrListFiles == null) {
                return;
            }
            for (File file : fileArrListFiles) {
                String name = file.getName();
                int i = Integer.parseInt(name);
                String string = "tid " + i;
                try {
                    BufferedReader bufferedReader = new BufferedReader(new FileReader(new File(file, "comm")));
                    try {
                        String line = bufferedReader.readLine();
                        if (line != null) {
                            string = StringsKt.trim((CharSequence) line).toString();
                        }
                        Unit unit = Unit.INSTANCE;
                        CloseableKt.closeFinally(bufferedReader, null);
                    } catch (Throwable th) {
                        try {
                            throw th;
                        } catch (Throwable th2) {
                            CloseableKt.closeFinally(bufferedReader, th);
                            throw th2;
                        }
                    }
                } catch (Exception unused) {
                }
                this.threadNames.put(i, string);
                this.lastTidCpu.put(i, getThreadCpuTicks(i));
                this.tidCpuPercent.put(Integer.valueOf(i), Double.valueOf(0.0d));
            }
        } catch (Exception unused2) {
        }
    }
    public final void refreshStats() {
        Debug.MemoryInfo memoryInfo = new Debug.MemoryInfo();
        Debug.getMemoryInfo(memoryInfo);
        this.currentRamMb = ((double) memoryInfo.getTotalPss()) / 1024.0d;
        int size = this.threadNames.size();
        for (int i = 0; i < size; i++) {
            int iKeyAt = this.threadNames.keyAt(i);
            long threadCpuTicks = getThreadCpuTicks(iKeyAt);
            long j = threadCpuTicks - this.lastTidCpu.get(iKeyAt, threadCpuTicks);
            this.lastTidCpu.put(iKeyAt, threadCpuTicks);
            long j2 = this.ticksPerSecond;
            this.tidCpuPercent.put(Integer.valueOf(iKeyAt), Double.valueOf(j2 > 0 ? (j * 100.0d) / j2 : 0.0d));
        }
        getListView().adapter.update(false);
    }

    private final void setAverageGetFilePathTime() {
        ChatUtils.utilsQueue.postRunnable(new Runnable() {
            @Override
            public final void run() {
                DebugPreferencesActivity.m2537$r8$lambda$Eoka2CHjhjuPrcCgXUjXBo7Awg(DebugPreferencesActivity.this);
            }
        });
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(LocaleController.getString(R.string.General)));
        items.add(this.uCheck(ItemId.FORCE_SHOW_DOWNLOAD, "Force show download buttons", OSourceConfig.getForceShowDownloadButtons(), null, 0, false, null, true, 0));
        items.add(this.uCheck(ItemId.PROBE_OTHER_ACCOUNTS, "Peek online using other accounts", OSourceConfig.getProbeUsingOtherAccounts(), null, 0, false, null, true, 0));
        items.add(this.uCheck(ItemId.DISABLE_HOOK, "Disable hook", OSourceConfig.getDisableHook(), null, 0, false, null, true, 0));
        items.add(UItem.asShadow());
        items.add(UItem.asHeader(LocaleController.getString(R.string.SettingsDebug)));
        ItemId itemId = ItemId.WAL_MODE;
        String string = LocaleController.getString(R.string.WALMode);
        items.add(this.uCheck(itemId, string, OSourceConfig.getWalMode(), null, 0, false, null, true, 0));
        items.add(this.uCheck(ItemId.SHOW_SCREENSHOT, "Show screenshot btn", OSourceConfig.getShowScreenshot(), null, 0, false, null, true, 0));
        items.add(UItem.asShadow());
        items.add(this.uButton(ItemId.GOOGLE_AVAILABLE, "FCM available", 0, PushListenerController.GooglePushListenerServiceProvider.INSTANCE.hasServices() ? "yes" : "no", null, null, false, null, false, false, null));
        items.add(this.uButton(ItemId.FCM_TOKEN, "FCM token", 0, SharedConfig.pushString, null, null, false, null, false, false, null));
        items.add(this.uButton(ItemId.PUSH_STATUS, "Push status", 0, SharedConfig.pushStringStatus, null, null, false, null, false, false, null));
        ItemId itemId2 = ItemId.PUSHES_RECEIVED;
        String string2 = LocaleController.getString(R.string.PushNotificationCount);
        items.add(this.uButton(itemId2, string2, 0, String.valueOf(OSourceState.getFcmCounter()), null, null, false, null, false, false, null));
        items.add(this.uButton(ItemId.GET_FILE_PATH_AVG, "getPath average", 0, (this.averageGetFilePathTime > 0.0d ? this.averageGetFilePathTime + " ms" : "..."), null, null, false, null, false, false, null));
        items.add(this.uButton(ItemId.RESET_ALERTS, "Reset alerts", 0, "click", null, null, false, null, false, false, null));
        items.add(UItem.asShadow());
        items.add(UItem.asHeader("Database State"));
        items.add(this.uButton(ItemId.DELETED_MESSAGES_COUNT, "Deleted messages", 0, String.valueOf(OSourceData.getDeletedMessageDao().getDeletedCount()), null, null, false, null, false, false, null));
        items.add(this.uButton(ItemId.DELETED_DIALOGS_COUNT, "Deleted dialogs", 0, String.valueOf(OSourceData.getDeletedDialogDao().getDeletedCount()), null, null, false, null, false, false, null));
        items.add(this.uButton(ItemId.LAST_SEEN_COUNT, "Last seen", 0, String.valueOf(OSourceData.getSpyDao().getLastSeenCount()), null, null, false, null, false, false, null));
        int lastMessagesCount = 0;
        for (int i = 0; i < 16; i++) {
            lastMessagesCount += OSourceMessagesController.getInstance(i).getLastMessagesCount();
        }
        int i2 = lastMessagesCount;
        ItemId itemId3 = ItemId.LAST_MESSAGES_COUNT;
        String string3 = "Last messages";
        String strValueOf = String.valueOf(i2);
        final DebugPreferencesActivity debugPreferencesActivity = this;
        items.add(debugPreferencesActivity.uButton(itemId3, string3, 0, strValueOf, null, null, false, null, false, false, null));
        items.add(UItem.asShadow());
        items.add(UItem.asHeader("Stats"));
        ItemId itemId4 = ItemId.MEMORY_USAGE;
        String string4 = "RAM";
        String str = String.format(Locale.US, "%.2f MB", Arrays.copyOf(new Object[]{Double.valueOf(debugPreferencesActivity.currentRamMb)}, 1));
        items.add(debugPreferencesActivity.uButton(itemId4, string4, 0, str, null, null, false, null, false, false, null));
        Set<Integer> setKeySet = debugPreferencesActivity.tidCpuPercent.keySet();
        List<Integer> listSortedWith = CollectionsKt.sortedWith(setKeySet, new Comparator<Integer>() {
            @Override
            public final int compare(Integer t, Integer t2) {
                HashMap map = DebugPreferencesActivity.this.tidCpuPercent;
                Double dValueOf = Double.valueOf(0.0d);
                return ComparisonsKt.compareValues((Double) map.getOrDefault((Integer) t2, dValueOf), (Double) DebugPreferencesActivity.this.tidCpuPercent.getOrDefault((Integer) t, dValueOf));
            }
        });
        int i3 = 0;
        for (int iMin = Math.min(listSortedWith.size(), 20); i3 < iMin; iMin = iMin) {
            Object obj = listSortedWith.get(i3);
            int iIntValue = ((Number) obj).intValue();
            String str2 = debugPreferencesActivity.threadNames.get(iIntValue, "TID " + iIntValue);
            Double orDefault = debugPreferencesActivity.tidCpuPercent.getOrDefault(Integer.valueOf(iIntValue), Double.valueOf(0.0d));
            double dDoubleValue = orDefault.doubleValue();
            String str3 = "CPU " + str2;
            String str4 = String.format(Locale.US, "%.1f %%", Arrays.copyOf(new Object[]{Double.valueOf(dDoubleValue)}, 1));
            items.add(debugPreferencesActivity.uButton(50000 + i3, str3, 0, str4, null, null, false, null, false, false, null));
            i3++;
            listSortedWith = listSortedWith;
        }
    }

    @Override
    public String getTitle() {
        return "\ud83e\udd14";
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        int i = item.id;
        if (i < 50000 && i > 0 && i <= ItemId.getEntries().size()) {
            switch (WhenMappings.$EnumSwitchMapping$0[ItemId.getEntries().get(item.id - 1).ordinal()]) {
                case 1:
                    toggleBooleanSettingAndRefresh(item, new Consumer() {
                        @Override
                        public final void accept(Object obj) {
                            OSourceConfig.setForceShowDownloadButtons(((Boolean) obj).booleanValue());
                        }
                    });
                    break;
                case 2:
                    toggleBooleanSettingAndRefresh(item, new Consumer() {
                        @Override
                        public final void accept(Object obj) {
                            OSourceConfig.setProbeUsingOtherAccounts(((Boolean) obj).booleanValue());
                        }
                    });
                    break;
                case 3:
                    toggleBooleanSettingAndRefresh(item, new Consumer() {
                        @Override
                        public final void accept(Object obj) {
                            OSourceConfig.setDisableHook(((Boolean) obj).booleanValue());
                        }
                    });
                    break;
                case 4:
                    toggleBooleanSettingAndRefresh(item, new Consumer() {
                        @Override
                        public final void accept(Object obj) {
                            OSourceConfig.setWalMode(((Boolean) obj).booleanValue());
                        }
                    });
                    break;
                case 5:
                    toggleBooleanSettingAndRefresh(item, new Consumer() {
                        @Override
                        public final void accept(Object obj) {
                            OSourceConfig.setShowScreenshot(((Boolean) obj).booleanValue());
                        }
                    });
                    break;
                case 6:
                    AndroidUtilities.addToClipboard(SharedConfig.pushString);
                    break;
                case 7:
                    AndroidUtilities.addToClipboard(SharedConfig.pushStringStatus);
                    break;
                case 8:
                    this.averageGetFilePathTime = 0.0d;
                    setAverageGetFilePathTime();
                    break;
                case 9:
                    OSourceConfig.setSawFirstLaunchAlert(false);
                    OSourceConfig.setSawExteraChatsAlert(false);
                    OSourceConfig.setSawLocalPremiumAlert(false);
                    OSourceConfig.setSawSaveAttachmentsAlert(false);
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Done~").show();
                    break;
            }
        }
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        initThreadRows();
        return true;
    }

    @Override
    public void onPause() {
        this.statsHandler.removeCallbacks(this.statsRunnable);
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        this.statsHandler.post(this.statsRunnable);
        getListView().adapter.update(false);
    }
}
