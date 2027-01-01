package com.kernel.osourcegram.database.dao.locked;

import com.kernel.osourcegram.database.OSourceDataLock;
import com.kernel.osourcegram.database.dao.EditedMessageDao;
import com.kernel.osourcegram.database.entities.EditedMessage;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;

public final class LockedEditedMessageDao implements EditedMessageDao {
    private final Supplier<EditedMessageDao> provider;

    public LockedEditedMessageDao(Supplier<EditedMessageDao> supplier) {
        this.provider = supplier;
    }

    @Override
    public void clearAllMediaPaths() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().clearAllMediaPaths();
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
    public void deleteMedia(long fakeId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().deleteMedia(fakeId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteMediaByPath(String path) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().deleteMediaByPath(path);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteRevision(long userId, long dialogId, long fakeId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().deleteRevision(userId, dialogId, fakeId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<EditedMessage> getAllRevisions(long userId, long dialogId, long messageId, int limit) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getAllRevisions(userId, dialogId, messageId, limit);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<EditedMessage> getAllRevisionsBefore(long userId, long dialogId, long messageId, int beforeDate, long beforeFakeId, int limit) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getAllRevisionsBefore(userId, dialogId, messageId, beforeDate, beforeFakeId, limit);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public EditedMessage getLastRevision(long userId, long dialogId, long messageId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getLastRevision(userId, dialogId, messageId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public EditedMessage getRevision(long userId, long dialogId, long fakeId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getRevision(userId, dialogId, fakeId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean hasAnyRevisions(long userId, long dialogId, long messageId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().hasAnyRevisions(userId, dialogId, messageId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void insert(EditedMessage revision) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().insert(revision);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void relocateMediaPath(String oldPath, String newPath) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().relocateMediaPath(oldPath, newPath);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void updateMediaPathForRevisionsBetweenDates(long userId, long dialogId, long messageId, String oldPath, String newPath) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().updateMediaPathForRevisionsBetweenDates(userId, dialogId, messageId, oldPath, newPath);
        } finally {
            lock.unlock();
        }
    }
}
