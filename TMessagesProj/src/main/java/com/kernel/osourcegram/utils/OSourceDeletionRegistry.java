package com.kernel.osourcegram.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.LongSupplier;
import java.util.function.Predicate;

public final class OSourceDeletionRegistry<T> {
    private final LongSupplier clock;
    private final HashMap<OSourceMessageKey, Entry<T>> entries = new HashMap<>();
    private final long retentionMillis;

    public record Deletion<T>(OSourceMessageKey key, Intent intent, T snapshot, boolean first) {}

    public static final class Entry<T> {
        final boolean channel;
        boolean consumed;
        final long createdAt;
        final Intent intent;
        T snapshot;

        public Entry(Intent intent, boolean z, T t, long j) {
            this.intent = intent;
            this.channel = z;
            this.snapshot = t;
            this.createdAt = j;
        }
    }

    public enum Intent {
        SAVE,
        PURGE
    }

    public OSourceDeletionRegistry(LongSupplier longSupplier, long j) {
        this.clock = longSupplier;
        this.retentionMillis = j;
    }
    public boolean onCleanup0(long j, Entry entry) {
        return j - entry.createdAt >= this.retentionMillis;
    }

    public synchronized void cleanup() {
        final long asLong = this.clock.getAsLong();
        this.entries.values().removeIf(new Predicate() {
            @Override
            public final boolean test(Object obj) {
                return OSourceDeletionRegistry.this.onCleanup0(asLong, (OSourceDeletionRegistry.Entry) obj);
            }
        });
    }

    public synchronized boolean isPurge(OSourceMessageKey osourceMessageKey) {
        Entry<T> entry;
        cleanup();
        entry = this.entries.get(osourceMessageKey);
        return entry != null && entry.intent == Intent.PURGE;
    }

    public synchronized void register(OSourceMessageKey osourceMessageKey, boolean z, Intent intent, T t) {
        cleanup();
        this.entries.put(osourceMessageKey, new Entry<>(intent, z, t, this.clock.getAsLong()));
    }

    public synchronized void remove(OSourceMessageKey osourceMessageKey) {
        this.entries.remove(osourceMessageKey);
    }

    public synchronized boolean suppressServer(int i, long j, int i2) {
        cleanup();
        HashMap<OSourceMessageKey, Entry<T>> map = this.entries;
        if (j != 0) {
            return map.containsKey(new OSourceMessageKey(i, j, i2));
        }
        for (Map.Entry<OSourceMessageKey, Entry<T>> entry : map.entrySet()) {
            OSourceMessageKey key = entry.getKey();
            if (key.accountId() == i && key.messageId() == i2 && !entry.getValue().channel) {
                return true;
            }
        }
        return false;
    }

    public synchronized Deletion<T> takeLocal(OSourceMessageKey osourceMessageKey) {
        cleanup();
        Entry<T> value = this.entries.get(osourceMessageKey);
        if (value == null && osourceMessageKey.dialogId() == 0) {
            OSourceMessageKey osourceMessageKey2 = null;
            for (Map.Entry<OSourceMessageKey, Entry<T>> entry : this.entries.entrySet()) {
                OSourceMessageKey key = entry.getKey();
                if (key.accountId() == osourceMessageKey.accountId() && key.messageId() == osourceMessageKey.messageId() && !entry.getValue().channel) {
                    if (osourceMessageKey2 != null) {
                        return null;
                    }
                    value = entry.getValue();
                    osourceMessageKey2 = key;
                }
            }
            if (osourceMessageKey2 != null) {
                osourceMessageKey = osourceMessageKey2;
            }
        }
        if (value == null) {
            return null;
        }
        Deletion<T> deletion = new Deletion<>(osourceMessageKey, value.intent, value.snapshot, !value.consumed);
        value.snapshot = null;
        value.consumed = true;
        return deletion;
    }

    public synchronized Deletion<T> takeLocalOrRegister(OSourceMessageKey osourceMessageKey, boolean z, T t) {
        cleanup();
        this.entries.putIfAbsent(osourceMessageKey, new Entry<>(Intent.SAVE, z, t, this.clock.getAsLong()));
        return takeLocal(osourceMessageKey);
    }
}
