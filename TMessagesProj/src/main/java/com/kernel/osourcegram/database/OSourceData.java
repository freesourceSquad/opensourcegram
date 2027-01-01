package com.kernel.osourcegram.database;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SimpleSQLiteQuery;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.exteragram.messenger.utils.chats.ChatUtils;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.database.dao.DeletedDialogDao;
import com.kernel.osourcegram.database.dao.DeletedMessageDao;
import com.kernel.osourcegram.database.dao.EditedMessageDao;
import com.kernel.osourcegram.database.dao.RegexFilterDao;
import com.kernel.osourcegram.database.dao.SpyDao;
import com.kernel.osourcegram.database.dao.locked.LockedDeletedDialogDao;
import com.kernel.osourcegram.database.dao.locked.LockedDeletedMessageDao;
import com.kernel.osourcegram.database.dao.locked.LockedEditedMessageDao;
import com.kernel.osourcegram.database.dao.locked.LockedRegexFilterDao;
import com.kernel.osourcegram.database.dao.locked.LockedSpyDao;
import com.kernel.osourcegram.utils.OSourceLog;
import java.io.File;
import java.util.concurrent.Callable;
import java.util.function.Supplier;
import kotlin.time.DurationKt;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.LaunchActivity;

public class OSourceData {
    private static volatile OSourceDatabase database;
    private static Runnable nextTidyUpAttachmentsRunnable;
    private static Runnable nextTidyUpDBRunnable;
    private static volatile SupportSQLiteDatabase openedDatabase;
    private static final EditedMessageDao editedMessageDao = new LockedEditedMessageDao(new Supplier() {
        @Override
        public final Object get() {
            return OSourceData.getDatabase().editedMessageDao();
        }
    });
    private static final DeletedMessageDao deletedMessageDao = new LockedDeletedMessageDao(new Supplier() {
        @Override
        public final Object get() {
            return OSourceData.getDatabase().deletedMessageDao();
        }
    });
    private static final DeletedDialogDao deletedDialogDao = new LockedDeletedDialogDao(new Supplier() {
        @Override
        public final Object get() {
            return OSourceData.getDatabase().deletedDialogDao();
        }
    });
    private static final RegexFilterDao regexFilterDao = new LockedRegexFilterDao(new Supplier() {
        @Override
        public final Object get() {
            return OSourceData.getDatabase().regexFilterDao();
        }
    });
    private static final SpyDao spyDao = new LockedSpyDao(new Supplier() {
        @Override
        public final Object get() {
            return OSourceData.getDatabase().spyDao();
        }
    });
    public static Boolean m2503$r8$lambda$EdiulsEyB3nPo3ZxZa30GC9v5Q(File file) {
        File databasePath = ApplicationLoader.applicationContext.getDatabasePath(OSourceConstants.OSOURCE_DATABASE);
        File file2 = new File(ApplicationLoader.applicationContext.getCacheDir(), "osource-database-backup-" + System.currentTimeMillis() + ".sqlite");
        try {
            OSourceDatabase osourceDatabase = database;
            if (osourceDatabase != null && osourceDatabase.isOpen()) {
                checkpointDatabase();
                database.close();
            }
            database = null;
            if (databasePath.exists() && !AndroidUtilities.copyFile(databasePath, file2)) {
                create();
                return Boolean.FALSE;
            }
            deleteDatabaseFiles();
            if (requiresMergedReplace(file)) {
                create();
                OSourceDatabaseMerger.merge(file, null);
            } else {
                if (!AndroidUtilities.copyFile(file, databasePath)) {
                    restoreBackup(file2, databasePath);
                    create();
                    return Boolean.FALSE;
                }
                create();
            }
            return Boolean.TRUE;
        } catch (Exception e) {
            OSourceLog.e(e);
            restoreBackup(file2, databasePath);
            create();
        } finally {
            file2.delete();
        }
        return Boolean.FALSE;
    }

    public static File $r8$lambda$eX9dcvi1jxVyfpupxOCh5fRFHPo() throws Exception {
        SQLiteDatabase sQLiteDatabaseOpenDatabase;
        OSourceDatabase osourceDatabase = database;
        if (osourceDatabase == null || !osourceDatabase.isOpen()) {
            create();
        }
        File cacheDir = ApplicationLoader.applicationContext.getCacheDir();
        StringBuilder sb = new StringBuilder();
        sb.append("osource-export-");
        sb.append(System.currentTimeMillis());
        String string = ".sqlite";
        sb.append(string);
        File file = new File(cacheDir, sb.toString());
        if (file.exists()) {
            file.delete();
        }
        checkpointDatabase();
        try (SQLiteDatabase source = SQLiteDatabase.openDatabase(getDatabaseFile().getAbsolutePath(), null, 0)) {
            applyLowMemoryPragmas(source);
            source.execSQL("VACUUM INTO ?", new Object[]{file.getAbsolutePath()});
            return file;
        } catch (Exception e) {
            OSourceLog.e(e);
            if (file.exists()) {
                file.delete();
            }
        }
        // VACUUM INTO is unavailable: close the database and copy the file instead.
        if (database != null && database.isOpen()) {
            checkpointDatabase();
            database.close();
        }
        database = null;
        boolean copied;
        try {
            File databaseFile = getDatabaseFile();
            copied = databaseFile.exists() && AndroidUtilities.copyFile(databaseFile, file);
        } finally {
            create();
        }
        if (copied) {
            return file;
        }
        file.delete();
        throw new Exception("Failed to copy database for export");
    }

    public static Object $r8$lambda$sPBBscBZzij_l2Q2Oud7NyyNRLQ(Callable callable) throws Exception {
        OSourceDatabase osourceDatabase = database;
        if (osourceDatabase != null && osourceDatabase.isOpen()) {
            checkpointDatabase();
            database.close();
        }
        database = null;
        try {
            return callable.call();
        } finally {
            create();
        }
    }

    static {
        create();
    }

    private static void applyLowMemoryPragmas(SQLiteDatabase sQLiteDatabase) {
        try {
            Cursor cursorRawQuery = sQLiteDatabase.rawQuery("PRAGMA mmap_size=0", null);
            try {
                cursorRawQuery.moveToFirst();
                cursorRawQuery.close();
                sQLiteDatabase.execSQL("PRAGMA cache_size=-2000");
                sQLiteDatabase.execSQL("PRAGMA temp_store=FILE");
            } catch (Throwable th) {
                if (cursorRawQuery != null) {
                    try {
                        cursorRawQuery.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (Exception e) {
            OSourceLog.e(e);
        }
    }

    public static boolean canImportDatabase() {
        File file = new File(OSourceConfig.getSavePathJava(), "database-export.sqlite");
        return file.exists() && file.isFile();
    }

    private static void checkpointDatabase() {
        try {
            Cursor cursorQuery = database.query(new SimpleSQLiteQuery("PRAGMA wal_checkpoint(FULL)"));
            try {
                cursorQuery.moveToFirst();
                cursorQuery.close();
            } catch (Throwable th) {
                if (cursorQuery != null) {
                    try {
                        cursorQuery.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (Exception e) {
            OSourceLog.e(e);
        }
    }

    public static void clearMessageDatabase() {
        deletedDialogDao.deleteAll();
        deletedMessageDao.deleteAll();
        editedMessageDao.deleteAll();
        tidyUpDB(true);
    }

    public static void clearRegexFilterDatabase() {
        RegexFilterDao regexFilterDao2 = regexFilterDao;
        regexFilterDao2.deleteAllFilters();
        regexFilterDao2.deleteAllExclusions();
    }

    public static void create() {
        if (database != null) {
            return;
        }
        openedDatabase = null;
        database = (OSourceDatabase) Room.databaseBuilder(ApplicationLoader.applicationContext, OSourceDatabase.class, OSourceConstants.OSOURCE_DATABASE).addMigrations(OSourceMigrations.ALL).addMigrations(OSourceSchemaMigrations.ALL).allowMainThreadQueries().fallbackToDestructiveMigration().addCallback(new RoomDatabase.Callback() {
            @Override
            public void onOpen(SupportSQLiteDatabase supportSQLiteDatabase) {
                OSourceData.openedDatabase = supportSQLiteDatabase;
            }
        }).build();
        // never here: the first one to touch the database may be the UI thread, and compacting it takes seconds
        ChatUtils.utilsQueue.postRunnable(OSourceData::tidyUpDB, 30_000);
        ChatUtils.utilsQueue.postRunnable(OSourceData::tidyUpAttachments, 30_000);
    }

    private static File createRawExportCopy() {
        return (File) OSourceDataLock.callWriteLocked(new Callable() {
            @Override
            public final Object call() throws Exception {
                return OSourceData.$r8$lambda$eX9dcvi1jxVyfpupxOCh5fRFHPo();
            }
        });
    }

    private static void deleteDatabaseFiles() {
        File databasePath = ApplicationLoader.applicationContext.getDatabasePath(OSourceConstants.OSOURCE_DATABASE);
        File file = new File(databasePath.getAbsolutePath() + "-shm");
        File file2 = new File(databasePath.getAbsolutePath() + "-wal");
        ApplicationLoader.applicationContext.deleteDatabase(OSourceConstants.OSOURCE_DATABASE);
        if (databasePath.exists()) {
            databasePath.delete();
        }
        if (file.exists()) {
            file.delete();
        }
        if (file2.exists()) {
            file2.delete();
        }
    }

    public static boolean exportDatabase() {
        File file = new File(OSourceConfig.getSavePathJava(), "database-export.sqlite");
        File fileExportToTemp = null;
        try {
            fileExportToTemp = exportToTemp(OSourceDatabaseCompat.CURRENT);
            return AndroidUtilities.copyFile(fileExportToTemp, file);
        } catch (Exception e) {
            OSourceLog.e(e);
        } finally {
            if (fileExportToTemp != null) {
                fileExportToTemp.delete();
            }
        }
        return false;
    }

    public static File exportToTemp(OSourceDatabaseCompat.Entry entry) {
        if (entry == null) {
            entry = OSourceDatabaseCompat.CURRENT;
        }
        File fileCreateRawExportCopy = createRawExportCopy();
        if (entry.current) {
            return fileCreateRawExportCopy;
        }
        SQLiteDatabase sQLiteDatabaseOpenDatabase = SQLiteDatabase.openDatabase(fileCreateRawExportCopy.getAbsolutePath(), null, 0);
        try {
            applyLowMemoryPragmas(sQLiteDatabaseOpenDatabase);
            OSourceMigrations.downgradeExportCopy(sQLiteDatabaseOpenDatabase, entry.dbVersion);
            sQLiteDatabaseOpenDatabase.execSQL("UPDATE room_master_table SET identity_hash = ? WHERE id = 42", new Object[]{entry.identityHash});
            sQLiteDatabaseOpenDatabase.execSQL("VACUUM");
            return fileCreateRawExportCopy;
        } finally {
            sQLiteDatabaseOpenDatabase.close();
        }
    }

    public static long getOSourceDatabaseSize() {
        File databasePath = ApplicationLoader.applicationContext.getDatabasePath(OSourceConstants.OSOURCE_DATABASE);
        File file = new File(databasePath.getAbsolutePath() + "-shm");
        File file2 = new File(databasePath.getAbsolutePath() + "-wal");
        long length = databasePath.exists() ? databasePath.length() : 0L;
        if (file.exists()) {
            length += file.length();
        }
        return file2.exists() ? length + file2.length() : length;
    }

    private static OSourceDatabase getDatabase() {
        SupportSQLiteDatabase supportSQLiteDatabase = openedDatabase;
        if (supportSQLiteDatabase != null && !supportSQLiteDatabase.isOpen()) {
            synchronized (OSourceData.class) {
                if (openedDatabase == supportSQLiteDatabase) {
                    OSourceLog.w("OSourceData: database connection was closed, recreating");
                    try {
                        database.close();
                    } catch (Exception e) {
                        OSourceLog.e(e);
                    }
                    database = null;
                    create();
                }
            }
        }
        return database;
    }

    public static File getDatabaseFile() {
        return ApplicationLoader.applicationContext.getDatabasePath(OSourceConstants.OSOURCE_DATABASE);
    }

    private static int getDatabaseVersion(File file) {
        SQLiteDatabase sQLiteDatabaseOpenDatabase = null;
        try {
            try {
                sQLiteDatabaseOpenDatabase = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, 1);
                int version = sQLiteDatabaseOpenDatabase.getVersion();
                sQLiteDatabaseOpenDatabase.close();
                return version;
            } catch (Exception e) {
                OSourceLog.e(e);
                if (sQLiteDatabaseOpenDatabase == null) {
                    return 0;
                }
                sQLiteDatabaseOpenDatabase.close();
                return 0;
            }
        } catch (Throwable th) {
            if (sQLiteDatabaseOpenDatabase != null) {
                sQLiteDatabaseOpenDatabase.close();
            }
            throw th;
        }
    }

    public static DeletedDialogDao getDeletedDialogDao() {
        return deletedDialogDao;
    }

    public static DeletedMessageDao getDeletedMessageDao() {
        return deletedMessageDao;
    }

    public static EditedMessageDao getEditedMessageDao() {
        return editedMessageDao;
    }

    public static RegexFilterDao getRegexFilterDao() {
        return regexFilterDao;
    }

    public static SpyDao getSpyDao() {
        return spyDao;
    }

    private static boolean hasImportableMessageTables(File file) {
        SQLiteDatabase sQLiteDatabaseOpenDatabase = null;
        try {
            try {
                sQLiteDatabaseOpenDatabase = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, 1);
                return hasTable(sQLiteDatabaseOpenDatabase, "DeletedMessage") || hasTable(sQLiteDatabaseOpenDatabase, "EditedMessage");
            } catch (Exception e) {
                OSourceLog.e(e);
                return false;
            }
        } finally {
            if (sQLiteDatabaseOpenDatabase != null) {
                sQLiteDatabaseOpenDatabase.close();
            }
        }
    }

    private static boolean hasTable(SQLiteDatabase sQLiteDatabase, String str) {
        Cursor cursorRawQuery = sQLiteDatabase.rawQuery("SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?", new String[]{str});
        try {
            boolean zMoveToFirst = cursorRawQuery.moveToFirst();
            cursorRawQuery.close();
            return zMoveToFirst;
        } catch (Throwable th) {
            if (cursorRawQuery != null) {
                try {
                    cursorRawQuery.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static boolean importDatabase() {
        if (canImportDatabase()) {
            return replaceFromFile(new File(OSourceConfig.getSavePathJava(), "database-export.sqlite"));
        }
        return false;
    }

    public static boolean replaceFromFile(final File file) {
        if (file == null || !file.exists()) {
            return false;
        }
        return ((Boolean) OSourceDataLock.supplyWriteLocked(new Supplier() {
            @Override
            public final Object get() {
                return OSourceData.m2503$r8$lambda$EdiulsEyB3nPo3ZxZa30GC9v5Q(file);
            }
        })).booleanValue();
    }

    private static boolean requiresMergedReplace(File file) {
        return hasImportableMessageTables(file) && getDatabaseVersion(file) > 39;
    }

    private static void restoreBackup(File file, File file2) {
        OSourceDatabase osourceDatabase = database;
        if (osourceDatabase != null && osourceDatabase.isOpen()) {
            database.close();
            database = null;
        }
        deleteDatabaseFiles();
        if (file.exists()) {
            try {
                AndroidUtilities.copyFile(file, file2);
            } catch (Exception e) {
                OSourceLog.e(e);
            }
        }
    }

    public static void tidyUpAttachments() {
        if (!LaunchActivity.isActive || (System.currentTimeMillis() / 1000) - ((long) OSourceConfig.getPreferences().getInt("last_attachments_tidyup", 0)) < 86400) {
            if (nextTidyUpAttachmentsRunnable != null) {
                ChatUtils.utilsQueue.cancelRunnable(nextTidyUpAttachmentsRunnable);
            }
            nextTidyUpAttachmentsRunnable = new Runnable() {
                @Override
                public final void run() {
                    OSourceData.tidyUpAttachments();
                }
            };
            ChatUtils.utilsQueue.postRunnable(nextTidyUpAttachmentsRunnable, DurationKt.MILLIS_IN_HOUR);
            return;
        }
        OSourceConfig.getPreferences().edit().putInt("last_attachments_tidyup", (int) (System.currentTimeMillis() / 1000)).apply();
        if (OSourceConfig.getSaveMediaMaxCacheSize() == Integer.MAX_VALUE) {
            return;
        }
        OSourceMessagesController.onAttachmentsCleanUp();
    }

    public static void tidyUpDB() {
        tidyUpDB(false);
    }

    public static void tidyUpDB(boolean force) {
        if (nextTidyUpDBRunnable != null) {
            ChatUtils.utilsQueue.cancelRunnable(nextTidyUpDBRunnable);
            nextTidyUpDBRunnable = null;
        }
        final long now = System.currentTimeMillis() / 1000;
        if (!force) {
            final boolean early = now - OSourceConfig.getPreferences().getInt("last_db_tidyup", 0) < 86400;
            // writes wait for it, so only while nobody looks at the app
            if (early || !ApplicationLoader.mainInterfacePaused) {
                nextTidyUpDBRunnable = () -> tidyUpDB(false);
                ChatUtils.utilsQueue.postRunnable(nextTidyUpDBRunnable, early ? DurationKt.MILLIS_IN_HOUR : 10 * 60 * 1000);
                return;
            }
        }
        OSourceConfig.getPreferences().edit().putInt("last_db_tidyup", (int) now).apply();
        try {
            getSpyDao().deleteOldReads();
            getSpyDao().deleteOldContentsRead();
            getSpyDao().deleteOldLastSeen();
            if (force || hasManyFreePages()) {
                getSpyDao().vacuum(new SimpleSQLiteQuery("VACUUM"));
            }
        } catch (Exception e) {
            OSourceLog.e(e);
        }
        if (!force) {
            nextTidyUpDBRunnable = () -> tidyUpDB(false);
            ChatUtils.utilsQueue.postRunnable(nextTidyUpDBRunnable, DurationKt.MILLIS_IN_HOUR);
        }
    }

    /** Compacting rewrites the whole file, it is worth it when a quarter of it is empty. */
    private static boolean hasManyFreePages() {
        final long free = queryPragma("PRAGMA freelist_count");
        return free > 256 && free * 4 > queryPragma("PRAGMA page_count");
    }

    private static long queryPragma(String pragma) {
        final SupportSQLiteDatabase db = openedDatabase;
        if (db == null || !db.isOpen()) {
            return 0;
        }
        try (Cursor cursor = db.query(pragma)) {
            return cursor.moveToFirst() ? cursor.getLong(0) : 0;
        }
    }

    public static <T> T withClosedDatabase(final Callable<T> callable) {
        return (T) OSourceDataLock.callWriteLocked(new Callable() {
            @Override
            public final Object call() throws Exception {
                return OSourceData.$r8$lambda$sPBBscBZzij_l2Q2Oud7NyyNRLQ(callable);
            }
        });
    }
}
