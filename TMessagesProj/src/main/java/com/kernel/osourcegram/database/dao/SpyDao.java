package com.kernel.osourcegram.database.dao;

import androidx.annotation.NonNull;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.RawQuery;

import androidx.sqlite.db.SupportSQLiteQuery;
import com.kernel.osourcegram.database.entities.SpyLastSeen;
import com.kernel.osourcegram.database.entities.SpyMessageContentsRead;
import com.kernel.osourcegram.database.entities.SpyMessageRead;

@Dao
public interface SpyDao {
    @Query("DELETE FROM spymessagecontentsread WHERE entityCreateDate < strftime('%s', 'now') - 604800")
    void deleteOldContentsRead();

    @Query("DELETE FROM spylastseen WHERE lastSeenDate < strftime('%s', 'now') - 1209600")
    void deleteOldLastSeen();

    @Query("DELETE FROM spymessageread WHERE entityCreateDate < strftime('%s', 'now') - 604800")
    void deleteOldReads();

    @Query("SELECT * FROM spylastseen WHERE userId = :userId")
    SpyLastSeen getLastSeen(long userId);

    @Query("SELECT COUNT(*) FROM spylastseen")
    int getLastSeenCount();

    @Query("SELECT * FROM spymessagecontentsread WHERE userId = :userId AND dialogId = :dialogId AND messageId = :messageId")
    SpyMessageContentsRead getMessageContentsRead(long userId, long dialogId, int messageId);

    @Query("SELECT * FROM spymessageread WHERE userId = :userId AND dialogId = :dialogId AND messageId = :messageId")
    SpyMessageRead getMessageRead(long userId, long dialogId, int messageId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(SpyLastSeen spiedData);

    @Insert
    void insert(SpyMessageContentsRead spiedData);

    @Insert
    void insert(SpyMessageRead spiedData);

    @RawQuery
    int vacuum(@NonNull SupportSQLiteQuery supportSQLiteQuery);
}
