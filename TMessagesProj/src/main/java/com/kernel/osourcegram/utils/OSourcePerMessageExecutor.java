package com.kernel.osourcegram.utils;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.concurrent.Executor;

public final class OSourcePerMessageExecutor {
    private final Executor executor;
    private final HashMap<OSourceMessageKey, ArrayDeque<Runnable>> queues = new HashMap<>();

    public OSourcePerMessageExecutor(Executor executor) {
        this.executor = executor;
    }
    public void onExecute0(OSourceMessageKey osourceMessageKey) {
        Runnable runnablePoll;
        while (true) {
            synchronized (this) {
                try {
                    runnablePoll = this.queues.get(osourceMessageKey).poll();
                    if (runnablePoll == null) {
                        this.queues.remove(osourceMessageKey);
                        return;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            try {
                runnablePoll.run();
            } catch (Throwable th2) {
                Thread.currentThread().getUncaughtExceptionHandler().uncaughtException(Thread.currentThread(), th2);
            }
        }
    }

    public synchronized void execute(final OSourceMessageKey osourceMessageKey, Runnable runnable) {
        ArrayDeque<Runnable> arrayDeque = this.queues.get(osourceMessageKey);
        if (arrayDeque != null) {
            arrayDeque.add(runnable);
            return;
        }
        ArrayDeque<Runnable> arrayDeque2 = new ArrayDeque<>();
        arrayDeque2.add(runnable);
        this.queues.put(osourceMessageKey, arrayDeque2);
        try {
            this.executor.execute(new Runnable() {
                @Override
                public final void run() {
                    OSourcePerMessageExecutor.this.onExecute0(osourceMessageKey);
                }
            });
        } catch (RuntimeException e) {
            this.queues.remove(osourceMessageKey);
            throw e;
        }
    }
}
