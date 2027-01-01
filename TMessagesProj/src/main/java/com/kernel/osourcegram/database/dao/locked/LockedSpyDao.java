package com.kernel.osourcegram.database.dao.locked;

import androidx.sqlite.db.SupportSQLiteQuery;
import com.kernel.osourcegram.database.OSourceDataLock;
import com.kernel.osourcegram.database.dao.SpyDao;
import com.kernel.osourcegram.database.entities.SpyLastSeen;
import com.kernel.osourcegram.database.entities.SpyMessageContentsRead;
import com.kernel.osourcegram.database.entities.SpyMessageRead;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;

public final class LockedSpyDao implements SpyDao {
    private final Supplier<SpyDao> provider;

    public LockedSpyDao(Supplier<SpyDao> supplier) {
        this.provider = supplier;
    }

    @Override
    public void deleteOldContentsRead() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().deleteOldContentsRead();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteOldLastSeen() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().deleteOldLastSeen();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteOldReads() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().deleteOldReads();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public SpyLastSeen getLastSeen(long userId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getLastSeen(userId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int getLastSeenCount() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getLastSeenCount();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public SpyMessageContentsRead getMessageContentsRead(long userId, long dialogId, int messageId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessageContentsRead(userId, dialogId, messageId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public SpyMessageRead getMessageRead(long userId, long dialogId, int messageId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessageRead(userId, dialogId, messageId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void insert(SpyLastSeen spiedData) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().insert(spiedData);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void insert(SpyMessageContentsRead spiedData) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().insert(spiedData);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void insert(SpyMessageRead spiedData) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().insert(spiedData);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int vacuum(SupportSQLiteQuery supportSQLiteQuery) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().vacuum(supportSQLiteQuery);
        } finally {
            lock.unlock();
        }
    }
}
