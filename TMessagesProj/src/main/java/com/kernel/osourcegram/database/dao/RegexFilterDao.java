package com.kernel.osourcegram.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.exteragram.messenger.plugins.PluginsConstants;
import com.kernel.osourcegram.database.entities.RegexFilter;
import com.kernel.osourcegram.database.entities.RegexFilterGlobalExclusion;
import java.util.List;
import java.util.UUID;

@Dao
public interface RegexFilterDao {
    @Query("DELETE FROM regexfilter WHERE id = :id")
    void delete(UUID id);

    @Query("DELETE FROM regexfilterglobalexclusion")
    void deleteAllExclusions();

    @Query("DELETE FROM regexfilter")
    void deleteAllFilters();

    @Query("DELETE FROM regexfilterglobalexclusion WHERE dialogId = :dialogId AND filterId = :filterId")
    void deleteExclusion(long dialogId, UUID filterId);

    @Query("DELETE FROM regexfilterglobalexclusion WHERE filterId = :filterId")
    void deleteExclusionsByFilterId(UUID filterId);

    @Query("SELECT * FROM regexfilter")
    List<RegexFilter> getAll();

    @Query("SELECT * FROM regexfilterglobalexclusion")
    List<RegexFilterGlobalExclusion> getAllExclusions();

    @Query("SELECT * FROM regexfilter WHERE dialogId = :dialogId")
    List<RegexFilter> getByDialogId(long dialogId);

    @Query("SELECT * FROM regexfilter WHERE id = :id")
    RegexFilter getById(UUID id);

    @Query("SELECT COUNT(*) FROM regexfilter")
    int getCount();

    @Query("SELECT * FROM regexfilter WHERE id IN (SELECT filterId FROM regexfilterglobalexclusion WHERE dialogId = :dialogId)")
    List<RegexFilter> getExcludedByDialogId(long dialogId);

    @Query("SELECT * FROM regexfilter WHERE dialogId IS null")
    List<RegexFilter> getShared();

    @Insert
    void insert(RegexFilter filter);

    @Insert
    void insertExclusion(RegexFilterGlobalExclusion exclusion);

    @Update
    void update(RegexFilter filter);
}
