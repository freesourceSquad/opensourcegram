package com.kernel.osourcegram.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.kernel.osourcegram.database.entities.EditedMessage;
import java.util.List;

@Dao
public interface EditedMessageDao {
    @Query("UPDATE editedmessage SET mediaPath = NULL, documentType = 0 WHERE mediaPath IS NOT NULL")
    void clearAllMediaPaths();

    @Query("DELETE FROM editedmessage")
    void deleteAll();

    @Query("UPDATE editedmessage SET mediaPath = NULL, documentType = 0 WHERE fakeId = :fakeId")
    void deleteMedia(long fakeId);

    @Query("UPDATE editedmessage SET mediaPath = NULL, documentType = 0 WHERE mediaPath = :path")
    void deleteMediaByPath(String path);

    @Query("DELETE FROM editedmessage WHERE userId = :userId AND dialogId = :dialogId AND fakeId = :fakeId")
    void deleteRevision(long userId, long dialogId, long fakeId);

    @Query(""
            + "SELECT * "
            + "FROM editedmessage INDEXED BY index_EditedMessage_userId_dialogId_messageId_entityCreateDate "
            + "WHERE userId = :userId "
            + "  AND dialogId = :dialogId "
            + "  AND messageId = :messageId "
            + "ORDER BY entityCreateDate DESC, fakeId DESC "
            + "LIMIT :limit ")
    List<EditedMessage> getAllRevisions(long userId, long dialogId, long messageId, int limit);

    @Query(""
            + "SELECT * "
            + "FROM editedmessage INDEXED BY index_EditedMessage_userId_dialogId_messageId_entityCreateDate "
            + "WHERE userId = :userId "
            + "  AND dialogId = :dialogId "
            + "  AND messageId = :messageId "
            + "  AND (entityCreateDate, fakeId) < (:beforeDate, :beforeFakeId) "
            + "ORDER BY entityCreateDate DESC, fakeId DESC "
            + "LIMIT :limit ")
    List<EditedMessage> getAllRevisionsBefore(long userId, long dialogId, long messageId, int beforeDate, long beforeFakeId, int limit);

    @Query("SELECT * FROM editedmessage INDEXED BY index_EditedMessage_userId_dialogId_messageId_entityCreateDate WHERE userId = :userId AND dialogId = :dialogId AND messageId = :messageId ORDER BY entityCreateDate DESC, fakeId DESC LIMIT 1")
    EditedMessage getLastRevision(long userId, long dialogId, long messageId);

    @Query("SELECT * FROM editedmessage WHERE userId = :userId AND dialogId = :dialogId AND fakeId = :fakeId LIMIT 1")
    EditedMessage getRevision(long userId, long dialogId, long fakeId);

    @Query("SELECT EXISTS(SELECT * FROM editedmessage WHERE userId = :userId AND dialogId = :dialogId AND messageId = :messageId)")
    boolean hasAnyRevisions(long userId, long dialogId, long messageId);

    @Insert
    void insert(EditedMessage revision);

    @Query("UPDATE editedmessage SET mediaPath = :newPath WHERE mediaPath = :oldPath")
    void relocateMediaPath(String oldPath, String newPath);

    @Query("UPDATE editedmessage SET mediaPath = :newPath WHERE userId = :userId AND dialogId = :dialogId AND messageId = :messageId AND mediaPath = :oldPath")
    void updateMediaPathForRevisionsBetweenDates(long userId, long dialogId, long messageId, String oldPath, String newPath);
}
