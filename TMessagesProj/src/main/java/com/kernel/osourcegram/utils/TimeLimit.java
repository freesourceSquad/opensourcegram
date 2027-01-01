/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/


package com.kernel.osourcegram.utils;

import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.messenger.FileLog;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

/**
 * Runs a regular expression over somebody's text without letting it stop the one who asks. A running expression can't be
 * interrupted, so a slow one goes on in its own thread: nobody waits in a queue behind it, and the same work isn't started again.
 */
public final class TimeLimit {

    private static final int MAX_THREADS = 16, MAX_SLOW = 256, MAX_SLOW_IN_GROUP = 3;

    private static final ThreadPoolExecutor executor = new ThreadPoolExecutor(0, MAX_THREADS, 15, TimeUnit.SECONDS,
        new SynchronousQueue<>(), runnable -> {
            final Thread thread = new Thread(runnable, "TimeLimit");
            thread.setDaemon(true);
            return thread;
        });

    /** What did not fit into its time, with its group. */
    private static final LinkedHashMap<Object, Object> slow = new LinkedHashMap<Object, Object>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Object, Object> eldest) {
            return size() > MAX_SLOW;
        }
    };

    private TimeLimit() {
    }

    /**
     * @param key   the work itself: what was too slow once is not tried again
     * @param group what the work shares with others, e.g. the expression: given up after a few slow ones; may be null
     * @return null when there is no answer in time
     */
    @Nullable
    public static Boolean run(@NonNull Object key, @Nullable Object group, int timeout, @NonNull BooleanSupplier work) {
        synchronized (slow) {
            if (slow.containsKey(key) || group != null && isSlow(group)) {
                return null;
            }
        }
        final CountDownLatch latch = new CountDownLatch(1);
        final boolean[] result = new boolean[1];
        final boolean[] done = new boolean[1];
        try {
            executor.execute(() -> {
                final long start = SystemClock.currentThreadTimeMillis();
                try {
                    result[0] = work.getAsBoolean();
                } catch (Throwable e) { // a deep expression may also overflow the stack
                    FileLog.e(e);
                }
                synchronized (slow) {
                    done[0] = true;
                    if (SystemClock.currentThreadTimeMillis() - start < timeout) {
                        slow.remove(key); // it was the phone that was busy
                    }
                }
                latch.countDown();
            });
        } catch (RejectedExecutionException e) {
            return null; // all the threads are stuck already
        }
        try {
            if (latch.await(timeout, TimeUnit.MILLISECONDS)) {
                return result[0];
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
        synchronized (slow) {
            if (!done[0]) {
                slow.put(key, group);
            }
        }
        return null;
    }

    private static boolean isSlow(Object group) {
        int count = 0;
        for (Object other : slow.values()) {
            if (group.equals(other) && ++count >= MAX_SLOW_IN_GROUP) {
                return true;
            }
        }
        return false;
    }
}
