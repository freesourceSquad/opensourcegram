package com.kernel.osourcegram.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.kernel.osourcegram.database.entities.DeletedDialog;
import java.util.List;

@Dao
public interface DeletedDialogDao {
    @Query("DELETE FROM deleteddialog WHERE dialogId = :dialogId and userId = :userId")
    void delete(long userId, long dialogId);

    @Delete
    void delete(DeletedDialog existing);

    @Query("DELETE FROM deleteddialog")
    void deleteAll();

    @Query("DELETE FROM deleteddialog WHERE userId = :userId AND dialogId IN (:dialogIds)")
    void deleteExisting(long userId, List<Long> dialogIds);

    @Query("SELECT * FROM deleteddialog WHERE userId = :userId AND dialogId = :dialogId")
    DeletedDialog get(long userId, long dialogId);

    @Query("SELECT * FROM deleteddialog WHERE userId = :userId")
    List<DeletedDialog> getAll(long userId);

    @Query("SELECT COUNT(*) FROM deleteddialog")
    int getDeletedCount();

    @Insert
    long insert(DeletedDialog msg);

    @Query("UPDATE deleteddialog SET folderId = :folderId WHERE userId = :userId AND dialogId IN (:dialogIds)")
    void updateDialogsFolder(long userId, List<Long> dialogIds, int folderId);
}
