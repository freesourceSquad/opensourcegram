package com.kernel.osourcegram.database.dao.locked;

import androidx.sqlite.db.SupportSQLiteQuery;
import com.kernel.osourcegram.database.OSourceDataLock;
import com.kernel.osourcegram.database.dao.DeletedMessageDao;
import com.kernel.osourcegram.database.entities.DeletedMessage;
import com.kernel.osourcegram.database.entities.DeletedMessageFull;
import com.kernel.osourcegram.database.entities.DeletedMessageReaction;
import com.kernel.osourcegram.database.other.CleanUpUnion;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;

public final class LockedDeletedMessageDao implements DeletedMessageDao {
    private final Supplier<DeletedMessageDao> provider;

    public LockedDeletedMessageDao(Supplier<DeletedMessageDao> supplier) {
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
    public void clearForDialog(long userId, long dialogId, Long topicId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().clearForDialog(userId, dialogId, topicId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void delete(long userId, long dialogId, int msgId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().delete(userId, dialogId, msgId);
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
    public boolean exists(long userId, long dialogId, long topicId, int msgId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().exists(userId, dialogId, topicId, msgId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean existsWithoutMedia(long userId, long dialogId, int msgId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().existsWithoutMedia(userId, dialogId, msgId);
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
    public int getDeletedCountForTopic(long userId, long dialogId, long topicId, String query) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getDeletedCountForTopic(userId, dialogId, topicId, query);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int getDeletedCountTopicless(long userId, long dialogId, String query) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getDeletedCountTopicless(userId, dialogId, query);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Integer getDeletionDate(long userId, long dialogId, int messageId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getDeletionDate(userId, dialogId, messageId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<DeletedMessageFull> getHistoryPage(long j, long j2, Long l, int i, int i2, int i3, int i4, boolean z, boolean z2, boolean z3, int i5, int i6, long j3) {
        return DeletedMessageDao.super.getHistoryPage(j, j2, l, i, i2, i3, i4, z, z2, z3, i5, i6, j3);
    }

    @Override
    public List<DeletedMessageFull> getLastMessages(long userId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getLastMessages(userId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<String> getMediaPathsForDialog(long userId, long dialogId, Long topicId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMediaPathsForDialog(userId, dialogId, topicId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public DeletedMessageFull getMessage(long userId, long dialogId, int messageId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessage(userId, dialogId, messageId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Integer getMessageDate(long userId, long dialogId, int messageId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessageDate(userId, dialogId, messageId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<DeletedMessageFull> getMessagesByIds(long userId, long dialogId, List<Integer> messageIds) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessagesByIds(userId, dialogId, messageIds);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<CleanUpUnion> getMessagesForCleanUp() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessagesForCleanUp();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<DeletedMessageFull> getMessagesForMedia(long userId, long dialogId, Long topicId, int startId, int endId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessagesForMedia(userId, dialogId, topicId, startId, endId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<DeletedMessageFull> getMessagesForScrollForTopic(long userId, long dialogId, long topicId, String query, int beforeId, int limit) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessagesForScrollForTopic(userId, dialogId, topicId, query, beforeId, limit);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<DeletedMessageFull> getMessagesForScrollTopicless(long userId, long dialogId, String query, int beforeId, int limit) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessagesForScrollTopicless(userId, dialogId, query, beforeId, limit);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<DeletedMessageFull> getMessagesForTopic(long userId, long dialogId, long topicId, int startId, int endId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessagesForTopic(userId, dialogId, topicId, startId, endId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<DeletedMessageFull> getMessagesForTopicByDate(long userId, long dialogId, long topicId, int startDate, int endDate) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessagesForTopicByDate(userId, dialogId, topicId, startDate, endDate);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<DeletedMessageFull> getMessagesTopicless(long userId, long dialogId, int startId, int endId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessagesTopicless(userId, dialogId, startId, endId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<DeletedMessageFull> getMessagesTopiclessByDate(long userId, long dialogId, int startDate, int endDate) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getMessagesTopiclessByDate(userId, dialogId, startDate, endDate);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean hasMediaReference(String path) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().hasMediaReference(path);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public long insert(DeletedMessage msg) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().insert(msg);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void insertReaction(DeletedMessageReaction reaction) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().insertReaction(reaction);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<DeletedMessageFull> queryHistoryPage(SupportSQLiteQuery query) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().queryHistoryPage(query);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void updateMediaPath(long userId, long dialogId, long messageId, String path) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().updateMediaPath(userId, dialogId, messageId, path);
        } finally {
            lock.unlock();
        }
    }
}
