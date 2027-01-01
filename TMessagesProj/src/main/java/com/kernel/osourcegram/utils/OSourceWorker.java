package com.kernel.osourcegram.utils;

import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.controllers.OSourceGhostController;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;

public class OSourceWorker {
    private static final long LAST_SEEN_FETCH_DELAY_MS = 100;
    private static ScheduledFuture<?> scheduledTask;
    private static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private static final ConcurrentHashMap<Integer, AtomicBoolean> needOffline = new ConcurrentHashMap<>();

    public static void $r8$lambda$bAwT0T4kyl9Twq29_YuiYkUbX20(Runnable runnable, TLObject tLObject, TLRPC.TL_error tL_error) {
        if (runnable != null) {
            runnable.run();
        }
    }

    static {
        for (int i = 0; i < 16; i++) {
            needOffline.put(Integer.valueOf(i), new AtomicBoolean(false));
        }
    }
    public static void notifyLastSeenPillFetch(final int i) {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                NotificationCenter.getGlobalInstance().postNotificationName(OSourceConstants.LAST_SEEN_PILL_FETCH, Integer.valueOf(i));
            }
        }, LAST_SEEN_FETCH_DELAY_MS);
    }

    private static void notifyLastSeenPillUpdate(int i) {
        NotificationCenter.getGlobalInstance().postNotificationNameOnUIThread(OSourceConstants.LAST_SEEN_PILL_UPDATE, Integer.valueOf(i), Boolean.FALSE);
    }

    public static void requestLastSeenUpdate(final int i) {
        if (!OSourceGhostController.getInstance(i).isSendOfflinePacketAfterOnline()) {
            notifyLastSeenPillFetch(i);
        } else if (shouldSendOffline(i)) {
            sendOffline(i, new Runnable() {
                @Override
                public final void run() {
                    OSourceWorker.notifyLastSeenPillFetch(i);
                }
            });
        } else {
            notifyLastSeenPillFetch(i);
        }
    }

    public static synchronized void run() {
        try {
            ScheduledFuture<?> scheduledFuture = scheduledTask;
            if (scheduledFuture != null && !scheduledFuture.isDone()) {
                scheduledTask.cancel(false);
            }
            scheduledTask = scheduler.scheduleWithFixedDelay(new Runnable() {
                @Override
                public final void run() {
                    try {
                        OSourceWorker.runOnce();
                    } catch (Throwable e) {
                        // an exception would stop the schedule for good
                        OSourceLog.e(e);
                    }
                }
            }, 1500L, 3000L, TimeUnit.MILLISECONDS);
        } catch (Throwable th) {
            throw th;
        }
    }
    public static void runOnce() {
        for (int account = 0; account < 16; account++) {
            final int i = account;
            if (UserConfig.getInstance(i).isClientActivated() && shouldSendOffline(i)) {
                sendOffline(i, new Runnable() {
                    @Override
                    public final void run() {
                        OSourceWorker.notifyLastSeenPillFetch(i);
                    }
                });
            }
        }
    }

    private static void sendOffline(int i, final Runnable runnable) {
        TLMethod_account_updateStatus updatestatus = new TLMethod_account_updateStatus();
        updatestatus.offline = true;
        ConnectionsManager.getInstance(i).sendRequest(updatestatus, new RequestDelegate() {
            @Override
            public final void run(TLObject tLObject, TLRPC.TL_error tL_error) {
                OSourceWorker.$r8$lambda$bAwT0T4kyl9Twq29_YuiYkUbX20(runnable, tLObject, tL_error);
            }
        });
    }

    public static synchronized void setOnline(int i, boolean z) {
        try {
            AtomicBoolean atomicBoolean = needOffline.get(Integer.valueOf(i));
            if (atomicBoolean != null) {
                atomicBoolean.set(z);
            }
            if (OSourceGhostController.getInstance(i).isSendOfflinePacketAfterOnline()) {
                run();
            }
            notifyLastSeenPillUpdate(i);
        } catch (Throwable th) {
            throw th;
        }
    }

    private static boolean shouldSendOffline(int i) {
        AtomicBoolean atomicBoolean;
        return OSourceGhostController.getInstance(i).isSendOfflinePacketAfterOnline() && (atomicBoolean = needOffline.get(Integer.valueOf(i))) != null && atomicBoolean.getAndSet(false);
    }

    public static void shutdown() {
        scheduler.shutdown();
    }
}
