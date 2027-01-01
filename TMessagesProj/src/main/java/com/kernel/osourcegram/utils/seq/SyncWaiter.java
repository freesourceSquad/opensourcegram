package com.kernel.osourcegram.utils.seq;

import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.NotificationCenter;

public abstract class SyncWaiter implements NotificationCenter.NotificationCenterDelegate {
    protected final int currentAccount;
    private boolean subscribed;
    private boolean unsubscribed;
    private final Object subscriptionLock = new Object();
    protected final ArrayList<Integer> notifications = new ArrayList<>();
    protected final CountDownLatch latch = new CountDownLatch(1);

    public SyncWaiter(int i) {
        this.currentAccount = i;
    }
    public void onSubscribe0(CountDownLatch countDownLatch) {
        synchronized (this.subscriptionLock) {
            try {
                if (this.unsubscribed) {
                    countDownLatch.countDown();
                    return;
                }
                ArrayList<Integer> arrayList = this.notifications;
                int size = arrayList.size();
                int i = 0;
                while (i < size) {
                    Integer num = arrayList.get(i);
                    i++;
                    NotificationCenter.getInstance(this.currentAccount).addObserver(this, num.intValue());
                }
                countDownLatch.countDown();
            } catch (Throwable th) {
                throw th;
            }
        }
    }
    public void removeObservers() {
        ArrayList<Integer> arrayList = this.notifications;
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Integer num = arrayList.get(i);
            i++;
            NotificationCenter.getInstance(this.currentAccount).removeObserver(this, num.intValue());
        }
    }

    public boolean await() {
        try {
            boolean zAwait = this.latch.await(300L, TimeUnit.SECONDS);
            if (!zAwait) {
                unsubscribe();
            }
            return zAwait;
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
            unsubscribe();
            return false;
        }
    }

    public void subscribe() {
        if (this.notifications.isEmpty()) {
            throw new IllegalStateException("NO NOTIFICATIONS SPECIFIED");
        }
        synchronized (this.subscriptionLock) {
            if (this.subscribed || this.unsubscribed) {
                return;
            }
            this.subscribed = true;
        }
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        if (Thread.currentThread() == ApplicationLoader.applicationHandler.getLooper().getThread()) {
            onSubscribe0(countDownLatch);
            return;
        }
        AndroidUtilities.runOnUIThread(() -> onSubscribe0(countDownLatch));
        try {
            // without the lock: the UI thread takes it to add the observers
            countDownLatch.await(30L, TimeUnit.SECONDS);
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
            unsubscribe();
        }
    }

    public void unsubscribe() {
        synchronized (this.subscriptionLock) {
            try {
                if (this.unsubscribed) {
                    this.latch.countDown();
                    return;
                }
                this.unsubscribed = true;
                if (this.subscribed) {
                    if (Thread.currentThread() != ApplicationLoader.applicationHandler.getLooper().getThread()) {
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public final void run() {
                                SyncWaiter.this.removeObservers();
                            }
                        });
                    } else {
                        removeObservers();
                    }
                }
                this.latch.countDown();
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
