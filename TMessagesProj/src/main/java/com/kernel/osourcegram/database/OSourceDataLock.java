package com.kernel.osourcegram.database;

import java.util.concurrent.Callable;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;

public final class OSourceDataLock {
    public static final ReentrantReadWriteLock LOCK = new ReentrantReadWriteLock(true);

    private OSourceDataLock() {
    }

    public static <T> T callWriteLocked(Callable<T> callable) {
        LOCK.writeLock().lock();
        try {
            return callable.call();
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        } finally {
            LOCK.writeLock().unlock();
        }
    }

    public static <T> T supplyWriteLocked(Supplier<T> supplier) {
        LOCK.writeLock().lock();
        try {
            return supplier.get();
        } finally {
            LOCK.writeLock().unlock();
        }
    }
}
