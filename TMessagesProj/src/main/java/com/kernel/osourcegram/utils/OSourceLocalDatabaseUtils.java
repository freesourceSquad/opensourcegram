package com.kernel.osourcegram.utils;

import android.text.TextUtils;
import android.util.Pair;
import androidx.collection.LongSparseArray;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import org.telegram.SQLite.SQLiteCursor;
import org.telegram.SQLite.SQLiteDatabase;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.NativeByteBuffer;
import org.telegram.tgnet.TLRPC;

public abstract class OSourceLocalDatabaseUtils {

    public interface StorageQuery<T> {
        T run();
    }

    public static void $r8$lambda$pXZOiKF5ho6ROoPr_Dj5yfZKxJA(AtomicReference atomicReference, StorageQuery storageQuery, CountDownLatch countDownLatch) {
        try {
            atomicReference.set((Pair) storageQuery.run());
        } finally {
            countDownLatch.countDown();
        }
    }

    public static Pair $r8$lambda$siFGyTfU0JJYA1rSwg3cpMCMAyE(long j, MessagesStorage messagesStorage, long j2) {
        return j != 0 ? getMinAndMaxForTopicInternal(messagesStorage, j2, j) : getMinAndMaxForDialogInternal(messagesStorage, j2);
    }

    public static LongSparseArray<ArrayList<Integer>> getMessageIdsByRandomIdsInternal(int i, ArrayList<Long> arrayList) {
        if (arrayList.isEmpty()) {
            return new LongSparseArray<>();
        }
        MessagesStorage messagesStorage = MessagesStorage.getInstance(i);
        SQLiteCursor sQLiteCursorQueryFinalized = null;
        if (Thread.currentThread() != messagesStorage.getStorageQueue()) {
            throw new IllegalStateException("Random message ids must be read on storageQueue");
        }
        SQLiteDatabase database = messagesStorage.getDatabase();
        try {
            try {
                sQLiteCursorQueryFinalized = database.queryFinalized(String.format(Locale.US, "SELECT mid, uid FROM randoms_v2 WHERE random_id IN(%s)", TextUtils.join(",", arrayList)), new Object[0]);
                LongSparseArray<ArrayList<Integer>> longSparseArray = new LongSparseArray<>();
                while (sQLiteCursorQueryFinalized.next()) {
                    long jLongValue = sQLiteCursorQueryFinalized.longValue(1);
                    ArrayList<Integer> arrayList2 = longSparseArray.get(jLongValue);
                    if (arrayList2 == null) {
                        arrayList2 = new ArrayList<>();
                        longSparseArray.put(jLongValue, arrayList2);
                    }
                    arrayList2.add(Integer.valueOf(sQLiteCursorQueryFinalized.intValue(0)));
                }
                sQLiteCursorQueryFinalized.dispose();
                return longSparseArray;
            } catch (Exception e) {
                messagesStorage.checkSQLException(e);
                if (sQLiteCursorQueryFinalized != null) {
                    sQLiteCursorQueryFinalized.dispose();
                }
                return new LongSparseArray<>();
            }
        } catch (Throwable th) {
            if (sQLiteCursorQueryFinalized != null) {
                sQLiteCursorQueryFinalized.dispose();
            }
            throw th;
        }
    }

    public static Pair<Integer, Integer> getMinAndMaxForDialog(int i, final long j) {
        final MessagesStorage messagesStorage = MessagesStorage.getInstance(i);
        return runOnStorageQueue(messagesStorage, new StorageQuery() {
            @Override
            public final Object run() {
                return OSourceLocalDatabaseUtils.getMinAndMaxForDialogInternal(messagesStorage, j);
            }
        });
    }

    public static Pair<Integer, Integer> getMinAndMaxForDialog(int i, final long j, final long j2) {
        final MessagesStorage messagesStorage = MessagesStorage.getInstance(i);
        return runOnStorageQueue(messagesStorage, new StorageQuery() {
            @Override
            public final Object run() {
                return OSourceLocalDatabaseUtils.$r8$lambda$siFGyTfU0JJYA1rSwg3cpMCMAyE(j2, messagesStorage, j);
            }
        });
    }
    public static Pair<Integer, Integer> getMinAndMaxForDialogInternal(MessagesStorage messagesStorage, long j) {
        SQLiteCursor sQLiteCursorQueryFinalized = null;
        try {
            try {
                sQLiteCursorQueryFinalized = messagesStorage.getDatabase().queryFinalized(String.format(Locale.US, "SELECT (SELECT MIN(mid) FROM messages_v2 WHERE uid = %d), (SELECT MAX(mid) FROM messages_v2 WHERE uid = %d)", Long.valueOf(j), Long.valueOf(j)), new Object[0]);
                if (sQLiteCursorQueryFinalized.next()) {
                    Pair<Integer, Integer> pair = new Pair<>(Integer.valueOf(sQLiteCursorQueryFinalized.intValue(0)), Integer.valueOf(sQLiteCursorQueryFinalized.intValue(1)));
                    sQLiteCursorQueryFinalized.dispose();
                    return pair;
                }
            } catch (Exception e) {
                messagesStorage.checkSQLException(e);
                if (sQLiteCursorQueryFinalized != null) {
                    sQLiteCursorQueryFinalized.dispose();
                    sQLiteCursorQueryFinalized = null;
                }
                return new Pair<>(0, 0);
            }
            sQLiteCursorQueryFinalized.dispose();
            return new Pair<>(0, 0);
        } catch (Throwable th) {
            if (sQLiteCursorQueryFinalized != null) {
                sQLiteCursorQueryFinalized.dispose();
            }
            throw th;
        }
    }

    private static Pair<Integer, Integer> getMinAndMaxForTopicInternal(MessagesStorage messagesStorage, long j, long j2) {
        SQLiteCursor sQLiteCursorQueryFinalized = null;
        try {
            try {
                sQLiteCursorQueryFinalized = messagesStorage.getDatabase().queryFinalized(String.format(Locale.US, "SELECT (SELECT MIN(mid) FROM messages_topics WHERE uid = %d AND topic_id = %d), (SELECT MAX(mid) FROM messages_topics WHERE uid = %d AND topic_id = %d)", Long.valueOf(j), Long.valueOf(j2), Long.valueOf(j), Long.valueOf(j2)), new Object[0]);
                if (sQLiteCursorQueryFinalized.next()) {
                    Pair<Integer, Integer> pair = new Pair<>(Integer.valueOf(sQLiteCursorQueryFinalized.intValue(0)), Integer.valueOf(sQLiteCursorQueryFinalized.intValue(1)));
                    sQLiteCursorQueryFinalized.dispose();
                    return pair;
                }
            } catch (Exception e) {
                messagesStorage.checkSQLException(e);
                if (sQLiteCursorQueryFinalized != null) {
                    sQLiteCursorQueryFinalized.dispose();
                    sQLiteCursorQueryFinalized = null;
                }
                return new Pair<>(0, 0);
            }
            sQLiteCursorQueryFinalized.dispose();
            return new Pair<>(0, 0);
        } catch (Throwable th) {
            if (sQLiteCursorQueryFinalized != null) {
                sQLiteCursorQueryFinalized.dispose();
            }
            throw th;
        }
    }

    public static Iterator<Integer> iterateThroughMessageIds(int i, String str) {
        return new Iterator<Integer>() {
            private SQLiteCursor cursor;
            private Integer nextMessageId = null;
            
            {
                this.cursor = null;
                try {
                    MessagesStorage messagesStorage = MessagesStorage.getInstance(i);
                    if (Thread.currentThread() != messagesStorage.getStorageQueue()) {
                        throw new IllegalStateException("Message iterators belong to storageQueue");
                    }
                    this.cursor = messagesStorage.getDatabase().queryFinalized(str, new Object[0]);
                    advanceCursor();
                } catch (Exception e) {
                    handleException(e);
                }
            }

            private void advanceCursor() {
                try {
                    SQLiteCursor sQLiteCursor = this.cursor;
                    if (sQLiteCursor == null || !sQLiteCursor.next()) {
                        disposeCursor();
                    } else {
                        this.nextMessageId = Integer.valueOf(this.cursor.intValue(0));
                    }
                } catch (Exception e) {
                    handleException(e);
                }
            }

            private void disposeCursor() {
                SQLiteCursor sQLiteCursor = this.cursor;
                if (sQLiteCursor != null) {
                    sQLiteCursor.dispose();
                    this.cursor = null;
                }
            }

            private void handleException(Exception exc) {
                MessagesStorage.getInstance(i).checkSQLException(exc);
                disposeCursor();
            }

            @Override
            public boolean hasNext() {
                return this.nextMessageId != null;
            }

            @Override
            public Integer next() {
                Integer num = this.nextMessageId;
                this.nextMessageId = null;
                advanceCursor();
                return num;
            }
        };
    }

    public static Iterator<TLRPC.Message> iterateThroughMessages(int i, String str) {
        return new Iterator<TLRPC.Message>() {
            private SQLiteCursor cursor;
            private TLRPC.Message nextMessage = null;
            
            {
                this.cursor = null;
                try {
                    MessagesStorage messagesStorage = MessagesStorage.getInstance(i);
                    if (Thread.currentThread() != messagesStorage.getStorageQueue()) {
                        throw new IllegalStateException("Message iterators belong to storageQueue");
                    }
                    this.cursor = messagesStorage.getDatabase().queryFinalized(str, new Object[0]);
                    advanceCursor();
                } catch (Exception e) {
                    handleException(e);
                }
            }

            private void advanceCursor() {
                TLRPC.Message messageTLdeserialize;
                while (true) {
                    try {
                        SQLiteCursor sQLiteCursor = this.cursor;
                        if (sQLiteCursor == null || !sQLiteCursor.next()) {
                            break;
                        }
                        NativeByteBuffer nativeByteBufferByteBufferValue = this.cursor.byteBufferValue(0);
                        if (nativeByteBufferByteBufferValue != null && (messageTLdeserialize = TLRPC.Message.TLdeserialize(nativeByteBufferByteBufferValue, nativeByteBufferByteBufferValue.readInt32(false), false)) != null) {
                            messageTLdeserialize.readAttachPath(nativeByteBufferByteBufferValue, UserConfig.getInstance(i).clientUserId);
                            nativeByteBufferByteBufferValue.reuse();
                            this.nextMessage = messageTLdeserialize;
                            return;
                        }
                    } catch (Exception e) {
                        handleException(e);
                        return;
                    }
                }
                disposeCursor();
            }

            private void disposeCursor() {
                SQLiteCursor sQLiteCursor = this.cursor;
                if (sQLiteCursor != null) {
                    sQLiteCursor.dispose();
                    this.cursor = null;
                }
            }

            private void handleException(Exception exc) {
                MessagesStorage.getInstance(i).checkSQLException(exc);
                disposeCursor();
            }

            @Override
            public boolean hasNext() {
                return this.nextMessage != null;
            }

            @Override
            public TLRPC.Message next() {
                TLRPC.Message message = this.nextMessage;
                this.nextMessage = null;
                advanceCursor();
                return message;
            }
        };
    }

    /** The screen waits for the storage only for a while, it may be busy with the updates of the whole night. */
    static void awaitStorage(CountDownLatch latch) throws InterruptedException {
        if (Thread.currentThread() != ApplicationLoader.applicationHandler.getLooper().getThread()) {
            latch.await();
        } else if (!latch.await(2, java.util.concurrent.TimeUnit.SECONDS)) {
            OSourceLog.w("the storage is busy, went on without it");
        }
    }

    private static Pair<Integer, Integer> runOnStorageQueue(MessagesStorage messagesStorage, final StorageQuery<Pair<Integer, Integer>> storageQuery) {
        if (Thread.currentThread() == messagesStorage.getStorageQueue()) {
            return storageQuery.run();
        }
        final AtomicReference atomicReference = new AtomicReference(new Pair(0, 0));
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        messagesStorage.getStorageQueue().postRunnable(new Runnable() {
            @Override
            public final void run() {
                OSourceLocalDatabaseUtils.$r8$lambda$pXZOiKF5ho6ROoPr_Dj5yfZKxJA(atomicReference, storageQuery, countDownLatch);
            }
        });
        try {
            awaitStorage(countDownLatch);
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
        }
        return (Pair) atomicReference.get();
    }
}
