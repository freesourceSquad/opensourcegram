package com.kernel.osourcegram.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.kernel.osourcegram.database.dao.DeletedDialogDao;
import com.kernel.osourcegram.database.dao.DeletedMessageDao;
import com.kernel.osourcegram.database.dao.EditedMessageDao;
import com.kernel.osourcegram.database.dao.RegexFilterDao;
import com.kernel.osourcegram.database.dao.SpyDao;
import com.kernel.osourcegram.database.entities.EditedMessage;
import com.kernel.osourcegram.database.entities.DeletedMessage;
import com.kernel.osourcegram.database.entities.DeletedMessageReaction;
import com.kernel.osourcegram.database.entities.DeletedDialog;
import com.kernel.osourcegram.database.entities.RegexFilter;
import com.kernel.osourcegram.database.entities.RegexFilterGlobalExclusion;
import com.kernel.osourcegram.database.entities.SpyMessageRead;
import com.kernel.osourcegram.database.entities.SpyMessageContentsRead;
import com.kernel.osourcegram.database.entities.SpyLastSeen;

@Database(entities = {
        EditedMessage.class,
        DeletedMessage.class,
        DeletedMessageReaction.class,
        DeletedDialog.class,
        RegexFilter.class,
        RegexFilterGlobalExclusion.class,
        SpyMessageRead.class,
        SpyMessageContentsRead.class,
        SpyLastSeen.class
}, version = OSourceMigrations.CURRENT_VERSION)
public abstract class OSourceDatabase extends RoomDatabase {
    public abstract DeletedDialogDao deletedDialogDao();

    public abstract DeletedMessageDao deletedMessageDao();

    public abstract EditedMessageDao editedMessageDao();

    public abstract RegexFilterDao regexFilterDao();

    public abstract SpyDao spyDao();
}
