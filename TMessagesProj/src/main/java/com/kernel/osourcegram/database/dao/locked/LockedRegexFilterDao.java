package com.kernel.osourcegram.database.dao.locked;

import com.exteragram.messenger.plugins.PluginsConstants;
import com.kernel.osourcegram.database.OSourceDataLock;
import com.kernel.osourcegram.database.dao.RegexFilterDao;
import com.kernel.osourcegram.database.entities.RegexFilter;
import com.kernel.osourcegram.database.entities.RegexFilterGlobalExclusion;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Supplier;

public final class LockedRegexFilterDao implements RegexFilterDao {
    private final Supplier<RegexFilterDao> provider;

    public LockedRegexFilterDao(Supplier<RegexFilterDao> supplier) {
        this.provider = supplier;
    }

    @Override
    public void delete(UUID id) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().delete(id);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteAllExclusions() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().deleteAllExclusions();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteAllFilters() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().deleteAllFilters();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteExclusion(long dialogId, UUID filterId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().deleteExclusion(dialogId, filterId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteExclusionsByFilterId(UUID filterId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().deleteExclusionsByFilterId(filterId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<RegexFilter> getAll() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getAll();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<RegexFilterGlobalExclusion> getAllExclusions() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getAllExclusions();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<RegexFilter> getByDialogId(long dialogId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getByDialogId(dialogId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public RegexFilter getById(UUID id) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getById(id);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int getCount() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getCount();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<RegexFilter> getExcludedByDialogId(long dialogId) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getExcludedByDialogId(dialogId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<RegexFilter> getShared() {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            return this.provider.get().getShared();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void insert(RegexFilter filter) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().insert(filter);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void insertExclusion(RegexFilterGlobalExclusion exclusion) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().insertExclusion(exclusion);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void update(RegexFilter filter) {
        ReentrantReadWriteLock.ReadLock lock = OSourceDataLock.LOCK.readLock();
        lock.lock();
        try {
            this.provider.get().update(filter);
        } finally {
            lock.unlock();
        }
    }
}
