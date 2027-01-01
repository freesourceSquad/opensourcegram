package com.kernel.osourcegram.database;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import androidx.room.migration.Migration;
import androidx.room.util.UUIDUtil;
import androidx.sqlite.db.SupportSQLiteDatabase;
import java.util.UUID;

public final class OSourceMigrations {
    static final Migration[] ALL;
    static final int CURRENT_VERSION = 39;
    private static final String DELETED_MESSAGE_DATE_INDEX_SQL = "CREATE INDEX IF NOT EXISTS `index_DeletedMessage_userId_dialogId_date` ON `DeletedMessage` (`userId`, `dialogId`, `date`)";
    private static final String DELETED_MESSAGE_DIALOG_GROUPED_INDEX_SQL = "CREATE INDEX IF NOT EXISTS `index_DeletedMessage_dialogId_groupedId` ON `DeletedMessage` (`dialogId`, `groupedId`)";
    private static final String DELETED_MESSAGE_GROUPED_MESSAGE_INDEX_SQL = "CREATE INDEX IF NOT EXISTS `index_DeletedMessage_userId_dialogId_groupedId_messageId` ON `DeletedMessage` (`userId`, `dialogId`, `groupedId`, `messageId`)";
    private static final String DELETED_MESSAGE_MESSAGE_FAKE_INDEX_SQL = "CREATE INDEX IF NOT EXISTS `index_DeletedMessage_userId_dialogId_messageId_fakeId` ON `DeletedMessage` (`userId`, `dialogId`, `messageId`, `fakeId`)";
    private static final String DELETED_MESSAGE_REACTION_INDEX_SQL = "CREATE INDEX IF NOT EXISTS `index_DeletedMessageReaction_deletedMessageId` ON `DeletedMessageReaction` (`deletedMessageId`)";
    private static final String DELETED_MESSAGE_TOPIC_GROUPED_MESSAGE_INDEX_SQL = "CREATE INDEX IF NOT EXISTS `index_DeletedMessage_userId_dialogId_topicId_groupedId_messageId` ON `DeletedMessage` (`userId`, `dialogId`, `topicId`, `groupedId`, `messageId`)";
    private static final String MESSAGE_COLUMNS_36 = "`fakeId`, `userId`, `dialogId`, `groupedId`, `peerId`, `fromId`, `topicId`, `messageId`, `date`, `flags`, `editDate`, `views`, `fwdFlags`, `fwdFromId`, `fwdName`, `fwdDate`, `fwdPostAuthor`, `postAuthor`, `replyFlags`, `replyMessageId`, `replyPeerId`, `replyTopId`, `replyForumTopic`, `replySerialized`, `replyMarkupSerialized`, `entityCreateDate`, `text`, `textEntities`, `mediaPath`, `hqThumbPath`, `documentType`, `documentSerialized`, `thumbsSerialized`, `documentAttributesSerialized`, `mimeType`";
    static final Migration MIGRATION_17_18;
    static final Migration MIGRATION_18_19;
    static final Migration MIGRATION_19_20;
    static final Migration MIGRATION_20_21;
    static final Migration MIGRATION_21_22;
    static final Migration MIGRATION_22_23;
    static final Migration MIGRATION_25_26;
    static final Migration MIGRATION_33_34;
    static final Migration MIGRATION_35_36;
    static final Migration MIGRATION_36_37;
    static final Migration MIGRATION_37_38;
    static final Migration MIGRATION_38_39;

    static {
        int i = 18;
        Migration migration = new Migration(17, i) {
            @Override
            public void migrate(SupportSQLiteDatabase supportSQLiteDatabase) {
                supportSQLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS `EditedMessage_new` (`fakeId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `dialogId` INTEGER NOT NULL, `groupedId` INTEGER NOT NULL, `peerId` INTEGER NOT NULL, `fromId` INTEGER NOT NULL, `topicId` INTEGER NOT NULL, `messageId` INTEGER NOT NULL, `date` INTEGER NOT NULL, `flags` INTEGER NOT NULL, `editDate` INTEGER NOT NULL, `editHide` INTEGER NOT NULL, `out` INTEGER NOT NULL, `entityCreateDate` INTEGER NOT NULL, `text` TEXT, `textEntities` BLOB, `mediaPath` TEXT, `documentType` INTEGER NOT NULL, `documentSerialized` BLOB, `documentAttributesSerialized` BLOB)");
                supportSQLiteDatabase.execSQL("INSERT INTO `EditedMessage_new` (`fakeId`, `userId`, `dialogId`, `groupedId`, `peerId`, `fromId`, `topicId`, `messageId`, `date`, `flags`, `editDate`, `editHide`, `out`, `entityCreateDate`, `text`, `textEntities`, `mediaPath`, `documentType`, `documentSerialized`, `documentAttributesSerialized`) SELECT `fakeId`, `userId`, `dialogId`, 0, 0, 0, 0, `messageId`, `editedDate`, 0, `editedDate`, 0, 0, `editedDate`, `text`, `textEntities`, `mediaPath`, `documentType`, NULL, NULL FROM `EditedMessage`");
                supportSQLiteDatabase.execSQL("DROP TABLE `EditedMessage`");
                supportSQLiteDatabase.execSQL("ALTER TABLE `EditedMessage_new` RENAME TO `EditedMessage`");
                supportSQLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS `DeletedMessage_new` (`fakeId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `dialogId` INTEGER NOT NULL, `groupedId` INTEGER NOT NULL, `peerId` INTEGER NOT NULL, `fromId` INTEGER NOT NULL, `topicId` INTEGER NOT NULL, `messageId` INTEGER NOT NULL, `date` INTEGER NOT NULL, `flags` INTEGER NOT NULL, `editDate` INTEGER NOT NULL, `editHide` INTEGER NOT NULL, `out` INTEGER NOT NULL, `entityCreateDate` INTEGER NOT NULL, `text` TEXT, `textEntities` BLOB, `mediaPath` TEXT, `documentType` INTEGER NOT NULL, `documentSerialized` BLOB, `documentAttributesSerialized` BLOB)");
                supportSQLiteDatabase.execSQL("INSERT INTO `DeletedMessage_new` (`fakeId`, `userId`, `dialogId`, `groupedId`, `peerId`, `fromId`, `topicId`, `messageId`, `date`, `flags`, `editDate`, `editHide`, `out`, `entityCreateDate`, `text`, `textEntities`, `mediaPath`, `documentType`, `documentSerialized`, `documentAttributesSerialized`) SELECT `fakeId`, `userId`, `dialogId`, `groupedId`, `peerId`, `fromId`, `topicId`, `messageId`, `date`, `flags`, `editDate`, `editHide`, `out`, `deletedDate`, `text`, `textEntities`, `mediaPath`, `documentType`, `documentSerialized`, NULL FROM `DeletedMessage`");
                supportSQLiteDatabase.execSQL("DROP TABLE `DeletedMessage`");
                supportSQLiteDatabase.execSQL("ALTER TABLE `DeletedMessage_new` RENAME TO `DeletedMessage`");
            }
        };
        MIGRATION_17_18 = migration;
        int i2 = 19;
        Migration migration2 = new Migration(i, i2) {
            @Override
            public void migrate(SupportSQLiteDatabase supportSQLiteDatabase) {
                supportSQLiteDatabase.execSQL("ALTER TABLE `EditedMessage` ADD COLUMN `thumbsSerialized` BLOB");
                supportSQLiteDatabase.execSQL("ALTER TABLE `EditedMessage` ADD COLUMN `mimeType` TEXT");
                supportSQLiteDatabase.execSQL("ALTER TABLE `DeletedMessage` ADD COLUMN `thumbsSerialized` BLOB");
                supportSQLiteDatabase.execSQL("ALTER TABLE `DeletedMessage` ADD COLUMN `mimeType` TEXT");
            }
        };
        MIGRATION_18_19 = migration2;
        int i3 = 20;
        Migration migration3 = new Migration(i2, i3) {
            @Override
            public void migrate(SupportSQLiteDatabase supportSQLiteDatabase) {
                OSourceMigrations.rebuild19To20(supportSQLiteDatabase, "EditedMessage");
                OSourceMigrations.rebuild19To20(supportSQLiteDatabase, "DeletedMessage");
            }
        };
        MIGRATION_19_20 = migration3;
        int i4 = 21;
        Migration migration4 = new Migration(i3, i4) {
            @Override
            public void migrate(SupportSQLiteDatabase supportSQLiteDatabase) {
                supportSQLiteDatabase.execSQL("ALTER TABLE `EditedMessage` ADD COLUMN `hqThumbPath` TEXT");
                supportSQLiteDatabase.execSQL("ALTER TABLE `DeletedMessage` ADD COLUMN `hqThumbPath` TEXT");
            }
        };
        MIGRATION_20_21 = migration4;
        int i5 = 22;
        Migration migration5 = new Migration(i4, i5) {
            @Override
            public void migrate(SupportSQLiteDatabase supportSQLiteDatabase) {
                supportSQLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS `DeletedDialog` (`fakeId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `dialogId` INTEGER NOT NULL, `peerId` INTEGER NOT NULL, `topMessage` INTEGER NOT NULL, `lastMessageDate` INTEGER NOT NULL, `flags` INTEGER NOT NULL, `entityCreateDate` INTEGER NOT NULL)");
            }
        };
        MIGRATION_21_22 = migration5;
        Migration migration6 = new Migration(i5, 23) {
            @Override
            public void migrate(SupportSQLiteDatabase supportSQLiteDatabase) {
            }
        };
        MIGRATION_22_23 = migration6;
        Migration migration7 = new Migration(25, 26) {
            @Override
            public void migrate(SupportSQLiteDatabase supportSQLiteDatabase) {
                supportSQLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS RegexFilter_new (id BLOB PRIMARY KEY NOT NULL, text TEXT, enabled INTEGER NOT NULL, caseInsensitive INTEGER NOT NULL, dialogId INTEGER)");
                Cursor cursorQuery = supportSQLiteDatabase.query("SELECT fakeId, text, enabled, caseInsensitive, dialogId FROM RegexFilter");
                try {
                    int columnIndexOrThrow = cursorQuery.getColumnIndexOrThrow("text");
                    int columnIndexOrThrow2 = cursorQuery.getColumnIndexOrThrow("enabled");
                    int columnIndexOrThrow3 = cursorQuery.getColumnIndexOrThrow("caseInsensitive");
                    int columnIndexOrThrow4 = cursorQuery.getColumnIndexOrThrow("dialogId");
                    while (cursorQuery.moveToNext()) {
                        String string = cursorQuery.getString(columnIndexOrThrow);
                        boolean z = cursorQuery.getInt(columnIndexOrThrow2) != 0;
                        boolean z2 = cursorQuery.getInt(columnIndexOrThrow3) != 0;
                        Long l = null;
                        Long lValueOf = cursorQuery.isNull(columnIndexOrThrow4) ? null : Long.valueOf(cursorQuery.getLong(columnIndexOrThrow4));
                        if (lValueOf == null || lValueOf.longValue() != 0) {
                            l = lValueOf;
                        }
                        supportSQLiteDatabase.execSQL("INSERT INTO RegexFilter_new (id, text, enabled, caseInsensitive, dialogId) VALUES (?, ?, ?, ?, ?)", new Object[]{UUIDUtil.convertUUIDToByte(UUID.randomUUID()), string, Boolean.valueOf(z), Boolean.valueOf(z2), l});
                    }
                    cursorQuery.close();
                    supportSQLiteDatabase.execSQL("DROP TABLE RegexFilter");
                    supportSQLiteDatabase.execSQL("ALTER TABLE RegexFilter_new RENAME TO RegexFilter");
                    supportSQLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS RegexFilterGlobalExclusion (fakeId INTEGER PRIMARY KEY NOT NULL, dialogId INTEGER NOT NULL, filterId BLOB)");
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
            }
        };
        MIGRATION_25_26 = migration7;
        Migration migration8 = new Migration(33, 34) {
            @Override
            public void migrate(SupportSQLiteDatabase supportSQLiteDatabase) {
                supportSQLiteDatabase.execSQL("DROP INDEX IF EXISTS `index_DeletedMessage_groupedId`");
                supportSQLiteDatabase.execSQL(OSourceMigrations.DELETED_MESSAGE_DIALOG_GROUPED_INDEX_SQL);
            }
        };
        MIGRATION_33_34 = migration8;
        int i6 = 36;
        Migration migration9 = new Migration(35, i6) {
            @Override
            public void migrate(SupportSQLiteDatabase supportSQLiteDatabase) {
                supportSQLiteDatabase.execSQL(OSourceMigrations.DELETED_MESSAGE_TOPIC_GROUPED_MESSAGE_INDEX_SQL);
                supportSQLiteDatabase.execSQL(OSourceMigrations.DELETED_MESSAGE_MESSAGE_FAKE_INDEX_SQL);
                supportSQLiteDatabase.execSQL(OSourceMigrations.DELETED_MESSAGE_GROUPED_MESSAGE_INDEX_SQL);
                supportSQLiteDatabase.execSQL("DROP INDEX IF EXISTS `index_DeletedMessage_dialogId_groupedId`");
                supportSQLiteDatabase.execSQL("DROP INDEX IF EXISTS `index_EditedMessage_userId_dialogId_messageId_fakeId`");
                supportSQLiteDatabase.execSQL("DROP INDEX IF EXISTS `index_EditedMessage_userId_dialogId_messageId`");
            }
        };
        MIGRATION_35_36 = migration9;
        int i7 = 37;
        Migration migration10 = new Migration(i6, i7) {
            @Override
            public void migrate(SupportSQLiteDatabase supportSQLiteDatabase) {
                supportSQLiteDatabase.execSQL("ALTER TABLE `EditedMessage` ADD COLUMN `richMessageSerialized` BLOB");
                supportSQLiteDatabase.execSQL("ALTER TABLE `DeletedMessage` ADD COLUMN `richMessageSerialized` BLOB");
                supportSQLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS `DeletedMessageReaction_new` (`fakeReactionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `deletedMessageId` INTEGER NOT NULL, `emoticon` TEXT, `documentId` INTEGER NOT NULL, `isCustom` INTEGER NOT NULL, `isPaid` INTEGER NOT NULL DEFAULT false, `count` INTEGER NOT NULL, `selfSelected` INTEGER NOT NULL, FOREIGN KEY(`deletedMessageId`) REFERENCES `DeletedMessage`(`fakeId`) ON UPDATE NO ACTION ON DELETE CASCADE )");
                supportSQLiteDatabase.execSQL("INSERT INTO `DeletedMessageReaction_new` (`fakeReactionId`, `deletedMessageId`, `emoticon`, `documentId`, `isCustom`, `isPaid`, `count`, `selfSelected`) SELECT `fakeReactionId`, `deletedMessageId`, `emoticon`, `documentId`, `isCustom`, `isPaid`, `count`, `selfSelected` FROM `DeletedMessageReaction` WHERE `deletedMessageId` IN (SELECT `fakeId` FROM `DeletedMessage`)");
                supportSQLiteDatabase.execSQL("DROP TABLE `DeletedMessageReaction`");
                supportSQLiteDatabase.execSQL("ALTER TABLE `DeletedMessageReaction_new` RENAME TO `DeletedMessageReaction`");
                supportSQLiteDatabase.execSQL(OSourceMigrations.DELETED_MESSAGE_REACTION_INDEX_SQL);
            }
        };
        MIGRATION_36_37 = migration10;
        int i8 = 38;
        Migration migration11 = new Migration(i7, i8) {
            @Override
            public void migrate(SupportSQLiteDatabase supportSQLiteDatabase) {
                supportSQLiteDatabase.execSQL(OSourceMigrations.DELETED_MESSAGE_DATE_INDEX_SQL);
            }
        };
        MIGRATION_37_38 = migration11;
        Migration migration12 = new Migration(i8, 39) {
            @Override
            public void migrate(SupportSQLiteDatabase supportSQLiteDatabase) {
                supportSQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS `index_DeletedMessage_userId_dialogId_date_messageId` ON `DeletedMessage` (`userId`, `dialogId`, `date`, `messageId`)");
                supportSQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS `index_DeletedMessage_userId_dialogId_topicId_date_messageId` ON `DeletedMessage` (`userId`, `dialogId`, `topicId`, `date`, `messageId`)");
                supportSQLiteDatabase.execSQL("DROP INDEX IF EXISTS `index_DeletedMessage_userId_dialogId_date`");
            }
        };
        MIGRATION_38_39 = migration12;
        ALL = new Migration[]{migration, migration2, migration3, migration4, migration5, migration6, migration7, migration8, migration9, migration10, migration11, migration12};
    }

    private OSourceMigrations() {
    }

    private static void downgrade33to32(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("DROP TABLE IF EXISTS `SpyLastSeen`");
    }

    private static void downgrade34to33(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("DROP INDEX IF EXISTS `index_DeletedMessage_dialogId_groupedId`");
        sQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS `index_DeletedMessage_groupedId` ON `DeletedMessage` (`groupedId`)");
    }

    private static void downgrade35to34(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS `DeletedMessageReaction_old` (`fakeReactionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `deletedMessageId` INTEGER NOT NULL, `emoticon` TEXT, `documentId` INTEGER NOT NULL, `isCustom` INTEGER NOT NULL, `count` INTEGER NOT NULL, `selfSelected` INTEGER NOT NULL)");
        sQLiteDatabase.execSQL("INSERT INTO `DeletedMessageReaction_old` (`fakeReactionId`, `deletedMessageId`, `emoticon`, `documentId`, `isCustom`, `count`, `selfSelected`) SELECT `fakeReactionId`, `deletedMessageId`, `emoticon`, `documentId`, `isCustom`, `count`, `selfSelected` FROM `DeletedMessageReaction`");
        sQLiteDatabase.execSQL("DROP TABLE `DeletedMessageReaction`");
        sQLiteDatabase.execSQL("ALTER TABLE `DeletedMessageReaction_old` RENAME TO `DeletedMessageReaction`");
        sQLiteDatabase.execSQL(DELETED_MESSAGE_REACTION_INDEX_SQL);
    }

    private static void downgrade36to35(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("DROP INDEX IF EXISTS `index_DeletedMessage_userId_dialogId_topicId_groupedId_messageId`");
        sQLiteDatabase.execSQL("DROP INDEX IF EXISTS `index_DeletedMessage_userId_dialogId_messageId_fakeId`");
        sQLiteDatabase.execSQL("DROP INDEX IF EXISTS `index_DeletedMessage_userId_dialogId_groupedId_messageId`");
        sQLiteDatabase.execSQL(DELETED_MESSAGE_DIALOG_GROUPED_INDEX_SQL);
        sQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS `index_EditedMessage_userId_dialogId_messageId` ON `EditedMessage` (`userId`, `dialogId`, `messageId`)");
        sQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS `index_EditedMessage_userId_dialogId_messageId_fakeId` ON `EditedMessage` (`userId`, `dialogId`, `messageId`, `fakeId`)");
    }

    private static void downgrade37to36(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS `EditedMessage_new` (`fakeId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `dialogId` INTEGER NOT NULL, `groupedId` INTEGER NOT NULL, `peerId` INTEGER NOT NULL, `fromId` INTEGER NOT NULL, `topicId` INTEGER NOT NULL, `messageId` INTEGER NOT NULL, `date` INTEGER NOT NULL, `flags` INTEGER NOT NULL, `editDate` INTEGER NOT NULL, `views` INTEGER NOT NULL, `fwdFlags` INTEGER NOT NULL, `fwdFromId` INTEGER NOT NULL, `fwdName` TEXT, `fwdDate` INTEGER NOT NULL, `fwdPostAuthor` TEXT, `postAuthor` TEXT, `replyFlags` INTEGER NOT NULL, `replyMessageId` INTEGER NOT NULL, `replyPeerId` INTEGER NOT NULL, `replyTopId` INTEGER NOT NULL, `replyForumTopic` INTEGER NOT NULL, `replySerialized` BLOB, `replyMarkupSerialized` BLOB, `entityCreateDate` INTEGER NOT NULL, `text` TEXT, `textEntities` BLOB, `mediaPath` TEXT, `hqThumbPath` TEXT, `documentType` INTEGER NOT NULL, `documentSerialized` BLOB, `thumbsSerialized` BLOB, `documentAttributesSerialized` BLOB, `mimeType` TEXT)");
        sQLiteDatabase.execSQL("INSERT INTO `EditedMessage_new` (`fakeId`, `userId`, `dialogId`, `groupedId`, `peerId`, `fromId`, `topicId`, `messageId`, `date`, `flags`, `editDate`, `views`, `fwdFlags`, `fwdFromId`, `fwdName`, `fwdDate`, `fwdPostAuthor`, `postAuthor`, `replyFlags`, `replyMessageId`, `replyPeerId`, `replyTopId`, `replyForumTopic`, `replySerialized`, `replyMarkupSerialized`, `entityCreateDate`, `text`, `textEntities`, `mediaPath`, `hqThumbPath`, `documentType`, `documentSerialized`, `thumbsSerialized`, `documentAttributesSerialized`, `mimeType`) SELECT `fakeId`, `userId`, `dialogId`, `groupedId`, `peerId`, `fromId`, `topicId`, `messageId`, `date`, `flags`, `editDate`, `views`, `fwdFlags`, `fwdFromId`, `fwdName`, `fwdDate`, `fwdPostAuthor`, `postAuthor`, `replyFlags`, `replyMessageId`, `replyPeerId`, `replyTopId`, `replyForumTopic`, `replySerialized`, `replyMarkupSerialized`, `entityCreateDate`, `text`, `textEntities`, `mediaPath`, `hqThumbPath`, `documentType`, `documentSerialized`, `thumbsSerialized`, `documentAttributesSerialized`, `mimeType` FROM `EditedMessage`");
        sQLiteDatabase.execSQL("DROP TABLE `EditedMessage`");
        sQLiteDatabase.execSQL("ALTER TABLE `EditedMessage_new` RENAME TO `EditedMessage`");
        sQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS `index_EditedMessage_userId_dialogId_messageId_mediaPath` ON `EditedMessage` (`userId`, `dialogId`, `messageId`, `mediaPath`)");
        sQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS `index_EditedMessage_userId_dialogId_messageId_entityCreateDate` ON `EditedMessage` (`userId`, `dialogId`, `messageId`, `entityCreateDate`)");
        sQLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS `DeletedMessage_new` (`fakeId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `dialogId` INTEGER NOT NULL, `groupedId` INTEGER NOT NULL, `peerId` INTEGER NOT NULL, `fromId` INTEGER NOT NULL, `topicId` INTEGER NOT NULL, `messageId` INTEGER NOT NULL, `date` INTEGER NOT NULL, `flags` INTEGER NOT NULL, `editDate` INTEGER NOT NULL, `views` INTEGER NOT NULL, `fwdFlags` INTEGER NOT NULL, `fwdFromId` INTEGER NOT NULL, `fwdName` TEXT, `fwdDate` INTEGER NOT NULL, `fwdPostAuthor` TEXT, `postAuthor` TEXT, `replyFlags` INTEGER NOT NULL, `replyMessageId` INTEGER NOT NULL, `replyPeerId` INTEGER NOT NULL, `replyTopId` INTEGER NOT NULL, `replyForumTopic` INTEGER NOT NULL, `replySerialized` BLOB, `replyMarkupSerialized` BLOB, `entityCreateDate` INTEGER NOT NULL, `text` TEXT, `textEntities` BLOB, `mediaPath` TEXT, `hqThumbPath` TEXT, `documentType` INTEGER NOT NULL, `documentSerialized` BLOB, `thumbsSerialized` BLOB, `documentAttributesSerialized` BLOB, `mimeType` TEXT)");
        sQLiteDatabase.execSQL("INSERT INTO `DeletedMessage_new` (`fakeId`, `userId`, `dialogId`, `groupedId`, `peerId`, `fromId`, `topicId`, `messageId`, `date`, `flags`, `editDate`, `views`, `fwdFlags`, `fwdFromId`, `fwdName`, `fwdDate`, `fwdPostAuthor`, `postAuthor`, `replyFlags`, `replyMessageId`, `replyPeerId`, `replyTopId`, `replyForumTopic`, `replySerialized`, `replyMarkupSerialized`, `entityCreateDate`, `text`, `textEntities`, `mediaPath`, `hqThumbPath`, `documentType`, `documentSerialized`, `thumbsSerialized`, `documentAttributesSerialized`, `mimeType`) SELECT `fakeId`, `userId`, `dialogId`, `groupedId`, `peerId`, `fromId`, `topicId`, `messageId`, `date`, `flags`, `editDate`, `views`, `fwdFlags`, `fwdFromId`, `fwdName`, `fwdDate`, `fwdPostAuthor`, `postAuthor`, `replyFlags`, `replyMessageId`, `replyPeerId`, `replyTopId`, `replyForumTopic`, `replySerialized`, `replyMarkupSerialized`, `entityCreateDate`, `text`, `textEntities`, `mediaPath`, `hqThumbPath`, `documentType`, `documentSerialized`, `thumbsSerialized`, `documentAttributesSerialized`, `mimeType` FROM `DeletedMessage`");
        sQLiteDatabase.execSQL("DROP TABLE `DeletedMessage`");
        sQLiteDatabase.execSQL("ALTER TABLE `DeletedMessage_new` RENAME TO `DeletedMessage`");
        sQLiteDatabase.execSQL("CREATE INDEX IF NOT EXISTS `index_DeletedMessage_userId_dialogId_topicId_messageId` ON `DeletedMessage` (`userId`, `dialogId`, `topicId`, `messageId`)");
        sQLiteDatabase.execSQL(DELETED_MESSAGE_TOPIC_GROUPED_MESSAGE_INDEX_SQL);
        sQLiteDatabase.execSQL(DELETED_MESSAGE_MESSAGE_FAKE_INDEX_SQL);
        sQLiteDatabase.execSQL(DELETED_MESSAGE_GROUPED_MESSAGE_INDEX_SQL);
        sQLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS `DeletedMessageReaction_old` (`fakeReactionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `deletedMessageId` INTEGER NOT NULL, `emoticon` TEXT, `documentId` INTEGER NOT NULL, `isCustom` INTEGER NOT NULL, `isPaid` INTEGER NOT NULL DEFAULT false, `count` INTEGER NOT NULL, `selfSelected` INTEGER NOT NULL)");
        sQLiteDatabase.execSQL("INSERT INTO `DeletedMessageReaction_old` (`fakeReactionId`, `deletedMessageId`, `emoticon`, `documentId`, `isCustom`, `isPaid`, `count`, `selfSelected`) SELECT `fakeReactionId`, `deletedMessageId`, `emoticon`, `documentId`, `isCustom`, `isPaid`, `count`, `selfSelected` FROM `DeletedMessageReaction`");
        sQLiteDatabase.execSQL("DROP TABLE `DeletedMessageReaction`");
        sQLiteDatabase.execSQL("ALTER TABLE `DeletedMessageReaction_old` RENAME TO `DeletedMessageReaction`");
        sQLiteDatabase.execSQL(DELETED_MESSAGE_REACTION_INDEX_SQL);
    }

    private static void downgrade38to37(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("DROP INDEX IF EXISTS `index_DeletedMessage_userId_dialogId_date`");
    }

    private static void downgrade39to38(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("DROP INDEX IF EXISTS `index_DeletedMessage_userId_dialogId_date_messageId`");
        sQLiteDatabase.execSQL("DROP INDEX IF EXISTS `index_DeletedMessage_userId_dialogId_topicId_date_messageId`");
        sQLiteDatabase.execSQL(DELETED_MESSAGE_DATE_INDEX_SQL);
    }

    public static void downgradeExportCopy(SQLiteDatabase sQLiteDatabase, int i) {
        if (i >= 39) {
            return;
        }
        sQLiteDatabase.beginTransaction();
        for (int i2 = 39; i2 > i; i2--) {
            switch (i2) {
                case 33:
                    downgrade33to32(sQLiteDatabase);
                    break;
                case 34:
                    downgrade34to33(sQLiteDatabase);
                    break;
                case 35:
                    downgrade35to34(sQLiteDatabase);
                    break;
                case 36:
                    downgrade36to35(sQLiteDatabase);
                    break;
                case 37:
                    downgrade37to36(sQLiteDatabase);
                    break;
                case 38:
                    downgrade38to37(sQLiteDatabase);
                    break;
                case 39:
                    try {
                        downgrade39to38(sQLiteDatabase);
                    } catch (Throwable th) {
                        sQLiteDatabase.endTransaction();
                        throw th;
                    }
                    break;
                default:
                    throw new IllegalStateException("No export downgrade path from version " + i2);
            }
        }
        sQLiteDatabase.setVersion(i);
        sQLiteDatabase.setTransactionSuccessful();
        sQLiteDatabase.endTransaction();
    }
    public static void rebuild19To20(SupportSQLiteDatabase supportSQLiteDatabase, String str) {
        supportSQLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS `" + str + "_new` (`fakeId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `dialogId` INTEGER NOT NULL, `groupedId` INTEGER NOT NULL, `peerId` INTEGER NOT NULL, `fromId` INTEGER NOT NULL, `topicId` INTEGER NOT NULL, `messageId` INTEGER NOT NULL, `date` INTEGER NOT NULL, `flags` INTEGER NOT NULL, `editDate` INTEGER NOT NULL, `views` INTEGER NOT NULL, `fwdFlags` INTEGER NOT NULL, `fwdFromId` INTEGER NOT NULL, `fwdName` TEXT, `fwdDate` INTEGER NOT NULL, `fwdPostAuthor` TEXT, `replyFlags` INTEGER NOT NULL, `replyMessageId` INTEGER NOT NULL, `replyPeerId` INTEGER NOT NULL, `replyTopId` INTEGER NOT NULL, `replyForumTopic` INTEGER NOT NULL, `entityCreateDate` INTEGER NOT NULL, `text` TEXT, `textEntities` BLOB, `mediaPath` TEXT, `documentType` INTEGER NOT NULL, `documentSerialized` BLOB, `thumbsSerialized` BLOB, `documentAttributesSerialized` BLOB, `mimeType` TEXT)");
        supportSQLiteDatabase.execSQL("INSERT INTO `" + str + "_new` (`fakeId`, `userId`, `dialogId`, `groupedId`, `peerId`, `fromId`, `topicId`, `messageId`, `date`, `flags`, `editDate`, `views`, `fwdFlags`, `fwdFromId`, `fwdName`, `fwdDate`, `fwdPostAuthor`, `replyFlags`, `replyMessageId`, `replyPeerId`, `replyTopId`, `replyForumTopic`, `entityCreateDate`, `text`, `textEntities`, `mediaPath`, `documentType`, `documentSerialized`, `thumbsSerialized`, `documentAttributesSerialized`, `mimeType`) SELECT `fakeId`, `userId`, `dialogId`, `groupedId`, `peerId`, `fromId`, `topicId`, `messageId`, `date`, `flags`, `editDate`, 0, 0, 0, NULL, 0, NULL, 0, 0, 0, 0, 0, `entityCreateDate`, `text`, `textEntities`, `mediaPath`, `documentType`, `documentSerialized`, `thumbsSerialized`, `documentAttributesSerialized`, `mimeType` FROM `" + str + "`");
        StringBuilder sb = new StringBuilder("DROP TABLE `");
        sb.append(str);
        sb.append("`");
        supportSQLiteDatabase.execSQL(sb.toString());
        supportSQLiteDatabase.execSQL("ALTER TABLE `" + str + "_new` RENAME TO `" + str + "`");
    }
}
