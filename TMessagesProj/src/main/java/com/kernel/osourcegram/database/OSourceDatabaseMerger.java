package com.kernel.osourcegram.database;

import android.database.Cursor;
import android.database.DatabaseErrorHandler;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import androidx.room.Room;
import androidx.sqlite.db.SimpleSQLiteQuery;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Callable;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;

public class OSourceDatabaseMerger {
    private static final String SOURCE = "source";
    private static final String DELETED_MESSAGE = "DeletedMessage";
    private static final String EDITED_MESSAGE = "EditedMessage";
    private static final String DELETED_MESSAGE_REACTION = "DeletedMessageReaction";
    private static final String DELETED_CANDIDATES = "osource_merge_deleted_candidates";
    private static final String DELETED_MAP = "osource_merge_deleted_map";
    private static final String EDITED_CANDIDATES = "osource_merge_edited_candidates";

    public interface ProgressCallback {
        void onProgress(int i, int i2);
    }

    public static Integer $r8$lambda$PIsCMtc8dIfcz29voF55Z4UwFSY(File file, ProgressCallback progressCallback) throws Exception {
        File fileMigrateSourceCopy = migrateSourceCopy(file);
        try {
            return Integer.valueOf(mergeInto(OSourceData.getDatabaseFile(), fileMigrateSourceCopy, progressCallback));
        } finally {
            deleteDatabaseFiles(fileMigrateSourceCopy);
        }
    }

    public static void $r8$lambda$ZsSCqTYkAmE8MAb87GTwapyfWR4(SQLiteDatabase sQLiteDatabase) {
    }

    private static void checkpointCopy(File file) {
        SQLiteDatabase sQLiteDatabaseOpenDatabase = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, 0);
        try {
            Cursor cursorRawQuery = sQLiteDatabaseOpenDatabase.rawQuery("PRAGMA wal_checkpoint(FULL)", null);
            try {
                cursorRawQuery.moveToFirst();
                cursorRawQuery.close();
                sQLiteDatabaseOpenDatabase.close();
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
        } catch (Throwable th3) {
            sQLiteDatabaseOpenDatabase.close();
            throw th3;
        }
    }

    private static String columnList(List<String> list) {
        ArrayList arrayList = new ArrayList(list.size());
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            arrayList.add("`" + it.next() + "`");
        }
        return String.join(", ", arrayList);
    }

    private static List<String> columns(SQLiteDatabase sQLiteDatabase, String str, String str2, String str3) {
        ArrayList arrayList = new ArrayList();
        Cursor cursorRawQuery = sQLiteDatabase.rawQuery("PRAGMA " + str + ".table_info('" + str2 + "')", null);
        try {
            int columnIndex = cursorRawQuery.getColumnIndex("name");
            while (cursorRawQuery.moveToNext()) {
                String string = cursorRawQuery.getString(columnIndex);
                if (!string.equals(str3)) {
                    arrayList.add(string);
                }
            }
            cursorRawQuery.close();
            return arrayList;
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

    private static int count(SQLiteDatabase sQLiteDatabase, String str, String str2) {
        Cursor cursorRawQuery = sQLiteDatabase.rawQuery("SELECT COUNT(*) FROM " + str + ".`" + str2 + "`", null);
        try {
            int i = cursorRawQuery.moveToFirst() ? cursorRawQuery.getInt(0) : 0;
            cursorRawQuery.close();
            return i;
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

    private static void createDeletedIdMap(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("DROP TABLE IF EXISTS temp.osource_merge_deleted_map");
        sQLiteDatabase.execSQL("CREATE TEMP TABLE osource_merge_deleted_map AS SELECT c.sourceFakeId, d.fakeId AS targetFakeId FROM temp.osource_merge_deleted_candidates c JOIN main.DeletedMessage d ON d.userId = c.userId AND d.dialogId = c.dialogId AND d.topicId = c.topicId AND d.messageId = c.messageId");
    }

    private static void deleteDatabaseFiles(File file) {
        ApplicationLoader.applicationContext.deleteDatabase(file.getName());
        new File(file.getAbsolutePath() + "-shm").delete();
        new File(file.getAbsolutePath() + "-wal").delete();
        file.delete();
    }

    private static void dropTempTables(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("DROP TABLE IF EXISTS temp.osource_merge_deleted_candidates");
        sQLiteDatabase.execSQL("DROP TABLE IF EXISTS temp.osource_merge_deleted_map");
        sQLiteDatabase.execSQL("DROP TABLE IF EXISTS temp.osource_merge_edited_candidates");
    }

    private static void emitProgress(ProgressCallback progressCallback, int i, int i2) {
        if (progressCallback != null) {
            progressCallback.onProgress(i, i2);
        }
    }

    private static void insertFromSource(SQLiteDatabase sQLiteDatabase, String str, String str2, List<String> list) {
        sQLiteDatabase.execSQL("INSERT INTO main." + str + " (" + columnList(list) + ") SELECT " + prefixedColumnList("s", list) + " FROM temp." + str2 + " c JOIN source." + str + " s ON s.fakeId = c.sourceFakeId ORDER BY c.rowid");
    }

    public static int merge(final File file, final ProgressCallback progressCallback) {
        if (file != null && file.exists()) {
            return ((Integer) OSourceData.withClosedDatabase(new Callable() {
                @Override
                public final Object call() throws Exception {
                    return OSourceDatabaseMerger.$r8$lambda$PIsCMtc8dIfcz29voF55Z4UwFSY(file, progressCallback);
                }
            })).intValue();
        }
        throw new IllegalStateException("Source database does not exist");
    }

    private static int mergeAttached(SQLiteDatabase sQLiteDatabase, ProgressCallback progressCallback) {
        int iCount = count(sQLiteDatabase, "source", "DeletedMessage");
        int iCount2 = count(sQLiteDatabase, "source", "EditedMessage");
        int i = iCount + iCount2;
        int iMergeDeletedMessages = 0;
        emitProgress(progressCallback, 0, i);
        if (i == 0) {
            return 0;
        }
        sQLiteDatabase.beginTransaction();
        if (iCount > 0) {
            try {
                iMergeDeletedMessages = mergeDeletedMessages(sQLiteDatabase);
                emitProgress(progressCallback, iCount, i);
            } finally {
                sQLiteDatabase.endTransaction();
            }
        }
        if (iCount2 > 0) {
            iMergeDeletedMessages += mergeEditedMessages(sQLiteDatabase);
            emitProgress(progressCallback, i, i);
        }
        dropTempTables(sQLiteDatabase);
        sQLiteDatabase.setTransactionSuccessful();
        return iMergeDeletedMessages;
    }

    private static void mergeDeletedMessageReactions(SQLiteDatabase sQLiteDatabase) {
        List<String> listColumns = columns(sQLiteDatabase, "main", "DeletedMessageReaction", "fakeReactionId");
        if (listColumns.isEmpty()) {
            return;
        }
        sQLiteDatabase.execSQL("INSERT INTO main.DeletedMessageReaction (" + columnList(listColumns) + ") SELECT " + reactionSelectList(listColumns) + " FROM source." + "DeletedMessageReaction" + " r JOIN temp." + "osource_merge_deleted_map" + " m ON m.sourceFakeId = r.deletedMessageId");
    }

    private static int mergeDeletedMessages(SQLiteDatabase sQLiteDatabase) {
        List<String> listColumns = columns(sQLiteDatabase, "main", "DeletedMessage", "fakeId");
        if (listColumns.isEmpty()) {
            return 0;
        }
        sQLiteDatabase.execSQL("DROP TABLE IF EXISTS temp.osource_merge_deleted_candidates");
        sQLiteDatabase.execSQL("CREATE TEMP TABLE osource_merge_deleted_candidates AS SELECT s.fakeId AS sourceFakeId, s.userId, s.dialogId, s.topicId, s.messageId FROM source.DeletedMessage s WHERE NOT EXISTS (SELECT 1 FROM main.DeletedMessage d WHERE d.userId = s.userId AND d.dialogId = s.dialogId AND d.topicId = s.topicId AND d.messageId = s.messageId) GROUP BY s.userId, s.dialogId, s.topicId, s.messageId");
        int iCount = count(sQLiteDatabase, "temp", "osource_merge_deleted_candidates");
        if (iCount == 0) {
            return 0;
        }
        insertFromSource(sQLiteDatabase, "DeletedMessage", "osource_merge_deleted_candidates", listColumns);
        createDeletedIdMap(sQLiteDatabase);
        mergeDeletedMessageReactions(sQLiteDatabase);
        return iCount;
    }

    private static int mergeEditedMessages(SQLiteDatabase sQLiteDatabase) {
        List<String> listColumns = columns(sQLiteDatabase, "main", "EditedMessage", "fakeId");
        if (listColumns.isEmpty()) {
            return 0;
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (String str : listColumns) {
            arrayList.add("e.`" + str + "` IS s.`" + str + "`");
            arrayList2.add("p.`" + str + "` IS s.`" + str + "`");
        }
        sQLiteDatabase.execSQL("DROP TABLE IF EXISTS temp.osource_merge_edited_candidates");
        sQLiteDatabase.execSQL("CREATE TEMP TABLE osource_merge_edited_candidates AS SELECT s.fakeId AS sourceFakeId FROM source.EditedMessage s WHERE (SELECT COUNT(*) FROM main.EditedMessage e WHERE " + String.join(" AND ", arrayList) + ") < (SELECT COUNT(*) FROM source." + "EditedMessage" + " p WHERE p.fakeId <= s.fakeId AND " + String.join(" AND ", arrayList2) + ") ORDER BY s.fakeId");
        int iCount = count(sQLiteDatabase, "temp", "osource_merge_edited_candidates");
        if (iCount == 0) {
            return 0;
        }
        insertFromSource(sQLiteDatabase, "EditedMessage", "osource_merge_edited_candidates", listColumns);
        return iCount;
    }

    private static int mergeInto(File file, File file2, ProgressCallback progressCallback) {
        SQLiteDatabase sQLiteDatabaseOpenDatabase = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, 0, new DatabaseErrorHandler() {
            @Override
            public final void onCorruption(SQLiteDatabase sQLiteDatabase) {
                OSourceDatabaseMerger.$r8$lambda$ZsSCqTYkAmE8MAb87GTwapyfWR4(sQLiteDatabase);
            }
        });
        try {
            sQLiteDatabaseOpenDatabase.execSQL("ATTACH DATABASE " + DatabaseUtils.sqlEscapeString(file2.getAbsolutePath()) + " AS " + "source");
            long j = -10941091961303L;
            return mergeAttached(sQLiteDatabaseOpenDatabase, progressCallback);
        } finally {
            try {
                sQLiteDatabaseOpenDatabase.execSQL("DETACH DATABASE source");
            } catch (Exception unused) {
            }
            sQLiteDatabaseOpenDatabase.close();
        }
    }

    /** Opening the copy through Room runs the schema migrations on it. */
    private static void migrateOlderCopy(String name) {
        OSourceDatabase database = Room.databaseBuilder(ApplicationLoader.applicationContext, OSourceDatabase.class, name).addMigrations(OSourceMigrations.ALL).addMigrations(OSourceSchemaMigrations.ALL).allowMainThreadQueries().build();
        try {
            for (String query : new String[]{"SELECT 1", "PRAGMA wal_checkpoint(FULL)"}) {
                try (Cursor cursor = database.query(new SimpleSQLiteQuery(query))) {
                    cursor.moveToFirst();
                }
            }
        } finally {
            if (database.isOpen()) {
                database.close();
            }
        }
    }

    private static File migrateSourceCopy(File file) throws Exception {
        String str = "osource-merge-source-" + System.currentTimeMillis() + ".sqlite";
        File databasePath = ApplicationLoader.applicationContext.getDatabasePath(str);
        deleteDatabaseFiles(databasePath);
        if (!AndroidUtilities.copyFile(file, databasePath)) {
            throw new IllegalStateException("Failed to copy source database");
        }
        try {
            if (sourceVersion(databasePath) < 39) {
                migrateOlderCopy(str);
                return databasePath;
            }
            checkpointCopy(databasePath);
            return databasePath;
        } catch (Exception e) {
            deleteDatabaseFiles(databasePath);
            throw e;
        }
    }

    private static String prefixedColumnList(String str, List<String> list) {
        ArrayList arrayList = new ArrayList(list.size());
        Iterator<String> it = list.iterator();
        while (it.hasNext()) {
            arrayList.add(str + ".`" + it.next() + "`");
        }
        return String.join(", ", arrayList);
    }

    private static String reactionSelectList(List<String> list) {
        ArrayList arrayList = new ArrayList(list.size());
        for (String str : list) {
            arrayList.add(str.equals("deletedMessageId") ? "m.targetFakeId" : "r.`" + str + "`");
        }
        return String.join(", ", arrayList);
    }

    private static int sourceVersion(File file) {
        SQLiteDatabase sQLiteDatabaseOpenDatabase = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null, 1);
        try {
            return sQLiteDatabaseOpenDatabase.getVersion();
        } finally {
            sQLiteDatabaseOpenDatabase.close();
        }
    }
}
