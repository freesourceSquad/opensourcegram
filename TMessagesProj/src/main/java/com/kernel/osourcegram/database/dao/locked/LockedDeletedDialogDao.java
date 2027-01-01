package com.kernel.osourcegram.database.dao.locked;

import com.kernel.osourcegram.database.OSourceDataLock;
import com.kernel.osourcegram.database.dao.DeletedDialogDao;
import com.kernel.osourcegram.database.entities.DeletedDialog;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;

public final class LockedDeletedDialogDao implements DeletedDialogDao {
    private final Supplier<DeletedDialogDao> provider;

    public LockedDeletedDialogDao(Supplier<DeletedDialogDao> supplier) {
        this.provider = supplier;
    }

    @Override
    public void delete(long userId, long dialogId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().delete(userId, dialogId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void delete(DeletedDialog existing) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().delete(existing);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteAll() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().deleteAll();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteExisting(long userId, List<Long> dialogIds) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().deleteExisting(userId, dialogIds);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public DeletedDialog get(long userId, long dialogId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().get(userId, dialogId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<DeletedDialog> getAll(long userId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getAll(userId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int getDeletedCount() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getDeletedCount();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public long insert(DeletedDialog msg) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().insert(msg);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void updateDialogsFolder(long userId, List<Long> dialogIds, int folderId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().updateDialogsFolder(userId, dialogIds, folderId);
        } finally {
            lock.unlock();
        }
    }
}
