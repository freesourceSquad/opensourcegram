package com.kernel.osourcegram.database.dao;

import androidx.annotation.NonNull;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.RawQuery;
import androidx.room.Transaction;

import androidx.sqlite.db.SimpleSQLiteQuery;
import androidx.sqlite.db.SupportSQLiteQuery;
import com.kernel.osourcegram.database.entities.DeletedMessage;
import com.kernel.osourcegram.database.entities.DeletedMessageFull;
import com.kernel.osourcegram.database.entities.DeletedMessageReaction;
import com.kernel.osourcegram.database.other.CleanUpUnion;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Ref;

@Dao
public interface DeletedMessageDao {

    private static void getHistoryPage$addPage(List<Object> list, List<? extends Object> list2, List<String> list3, String str, Ref.ObjectRef<String> objectRef, String str2, String str3, List<? extends Object> list4) {
        list.addAll(list2);
        list.addAll(list4);
        list3.add("SELECT * FROM (SELECT fakeId, groupedId, messageId, date FROM deletedmessage" + str + " WHERE " + objectRef.element + " AND " + str3 + " ORDER BY " + str2 + " LIMIT 120)");
    }

    @Query("UPDATE deletedmessage SET mediaPath = NULL, documentType = CASE WHEN documentType = 2 THEN 2 ELSE 0 END WHERE mediaPath IS NOT NULL")
    void clearAllMediaPaths();

    @Query("DELETE FROM deletedmessage WHERE userId = :userId AND dialogId = :dialogId AND (:topicId IS NULL OR topicId = :topicId)")
    void clearForDialog(long userId, long dialogId, Long topicId);

    @Query("DELETE FROM deletedmessage WHERE userId = :userId AND dialogId = :dialogId AND messageId = :msgId")
    void delete(long userId, long dialogId, int msgId);

    @Query("DELETE FROM deletedmessage")
    void deleteAll();

    @Query("UPDATE deletedmessage SET mediaPath = NULL, documentType = CASE WHEN documentType = 2 THEN 2 ELSE 0 END WHERE fakeId = :fakeId")
    void deleteMedia(long fakeId);

    @Query("UPDATE deletedmessage SET mediaPath = NULL, documentType = CASE WHEN documentType = 2 THEN 2 ELSE 0 END WHERE mediaPath = :path")
    void deleteMediaByPath(String path);

    @Query("SELECT EXISTS(SELECT * FROM deletedmessage WHERE userId = :userId AND dialogId = :dialogId AND topicId = :topicId AND messageId = :msgId)")
    boolean exists(long userId, long dialogId, long topicId, int msgId);

    @Query("SELECT EXISTS(SELECT * FROM deletedmessage WHERE userId = :userId AND dialogId = :dialogId AND messageId = :msgId AND (mediaPath IS NULL OR mediaPath = '' OR mediaPath = '/'))")
    boolean existsWithoutMedia(long userId, long dialogId, int msgId);

    @Query("SELECT COUNT(*) FROM deletedmessage")
    int getDeletedCount();

    @Query("SELECT COUNT(*) FROM deletedmessage WHERE userId = :userId AND dialogId = :dialogId AND topicId = :topicId AND (:query = '' OR (text LIKE '%' || :query || '%')) AND ((text IS NOT NULL AND text != '') OR (documentSerialized IS NOT NULL AND length(documentSerialized) > 0) OR (richMessageSerialized IS NOT NULL AND length(richMessageSerialized) > 0) OR (mediaPath IS NOT NULL AND mediaPath != '' AND mediaPath != '/'))")
    int getDeletedCountForTopic(long userId, long dialogId, long topicId, String query);

    @Query("SELECT COUNT(*) FROM deletedmessage WHERE userId = :userId AND dialogId = :dialogId AND (:query = '' OR (text LIKE '%' || :query || '%')) AND ((text IS NOT NULL AND text != '') OR (documentSerialized IS NOT NULL AND length(documentSerialized) > 0) OR (richMessageSerialized IS NOT NULL AND length(richMessageSerialized) > 0) OR (mediaPath IS NOT NULL AND mediaPath != '' AND mediaPath != '/'))")
    int getDeletedCountTopicless(long userId, long dialogId, String query);

    @Query("SELECT entityCreateDate FROM deletedmessage WHERE userId = :userId AND dialogId = :dialogId AND messageId = :messageId ORDER BY fakeId LIMIT 1")
    Integer getDeletionDate(long userId, long dialogId, int messageId);

    default List<DeletedMessageFull> getHistoryPage(long userId, long dialogId, Long topicId, int startId, int endId, int startDate, int endDate, boolean byDate, boolean ascending, boolean hasCursor, int cursorId, int cursorDate, long cursorFakeId) {
        String str;
        String str2;
        String str3;
        String string;
        String str4;
        List list;
        String str5;
        ArrayList arrayList;
        List list2;
        List listMutableListOf = CollectionsKt.mutableListOf(Long.valueOf(userId), Long.valueOf(dialogId));
        Ref.ObjectRef objectRef = new Ref.ObjectRef();
        objectRef.element = "userId = ? AND dialogId = ?";
        if (topicId != null) {
            objectRef.element = ((String) objectRef.element) + " AND topicId = ?";
            listMutableListOf.add(topicId);
        }
        List list3 = CollectionsKt.toList(listMutableListOf);
        listMutableListOf.add(Integer.valueOf(startId));
        listMutableListOf.add(Integer.valueOf(endId));
        if (byDate) {
            listMutableListOf.add(Integer.valueOf(startDate));
            listMutableListOf.add(Integer.valueOf(endDate));
            str = "messageId BETWEEN ? AND ? AND date BETWEEN ? AND ?";
        } else {
            str = "messageId BETWEEN ? AND ?";
        }
        String str6 = ascending ? "ASC" : "DESC";
        StringBuilder sb = new StringBuilder();
        String str7 = ", ";
        String str8 = "";
        if (byDate) {
            str2 = "date " + str6 + ", ";
        } else {
            str2 = "";
        }
        sb.append(str2);
        sb.append("messageId ");
        sb.append(str6);
        sb.append(", fakeId DESC");
        String string2 = sb.toString();
        String str9 = "SELECT fakeId, groupedId, messageId, date FROM deletedmessage WHERE " + ((String) objectRef.element) + " AND " + str;
        String str10 = "dm.messageId ";
        if (!hasCursor) {
            String str11 = str6;
            String str12 = str9 + " ORDER BY " + string2 + " LIMIT 120";
            listMutableListOf.addAll(list3);
            listMutableListOf.add(Integer.valueOf(startId));
            listMutableListOf.add(Integer.valueOf(endId));
            if (byDate) {
                listMutableListOf.add(Integer.valueOf(startDate));
                listMutableListOf.add(Integer.valueOf(endDate));
                str3 = " OR date < ? OR date > ?";
            } else {
                str3 = "";
            }
            StringBuilder sb2 = new StringBuilder("\n            WITH base AS (");
            sb2.append(str12);
            sb2.append("), expanded AS (\n                SELECT fakeId FROM base\n                UNION\n                SELECT fakeId FROM deletedmessage\n                WHERE ");
            sb2.append((String) objectRef.element);
            sb2.append(" AND groupedId != 0 AND groupedId IN (SELECT groupedId FROM base WHERE groupedId != 0)\n                  AND (messageId < ? OR messageId > ?");
            sb2.append(str3);
            sb2.append(")\n            )\n            SELECT dm.* FROM expanded JOIN deletedmessage dm ON dm.fakeId = expanded.fakeId\n            ORDER BY ");
            if (byDate) {
                str8 = "dm.date " + str11 + ", ";
            }
            sb2.append(str8);
            sb2.append("dm.messageId ");
            sb2.append(str11);
            sb2.append(", dm.fakeId DESC\n            LIMIT 130\n        ");
            return queryHistoryPage(new SimpleSQLiteQuery(sb2.toString(), listMutableListOf.toArray(new Object[0])));
        }
        listMutableListOf.clear();
        ArrayList arrayList2 = new ArrayList();
        if (byDate) {
            StringBuilder sb3 = new StringBuilder(" INDEXED BY index_DeletedMessage_userId_dialogId_");
            sb3.append(topicId != null ? "topicId_" : "");
            sb3.append("date_messageId");
            string = sb3.toString();
        } else {
            string = "";
        }
        String str13 = string;
        long jMax = ascending ? Math.max(startId, ((long) cursorId) + 1) : startId;
        long jMin = endId;
        if (!ascending) {
            jMin = Math.min(jMin, ((long) cursorId) - 1);
        }
        long j = jMin;
        if (!byDate || (startDate <= cursorDate && cursorDate <= endDate)) {
            String str14 = byDate ? "date = ? AND " : "";
            List listListOf = byDate ? CollectionsKt.listOf(Integer.valueOf(cursorDate)) : CollectionsKt.emptyList();
            if (startId > cursorId || cursorId > endId) {
                str4 = str13;
                list = list3;
                str5 = str6;
                arrayList = arrayList2;
                list2 = listMutableListOf;
            } else {
                str5 = str6;
                str4 = str13;
                arrayList = arrayList2;
                list2 = listMutableListOf;
                list = list3;
                getHistoryPage$addPage(list2, list, arrayList, str4, objectRef, string2, str14.concat("messageId = ? AND fakeId < ?"), CollectionsKt.plus((Collection) listListOf, (Iterable) CollectionsKt.listOf(Integer.valueOf(cursorId), Long.valueOf(cursorFakeId))));
            }
            if (jMax <= j) {
                list2 = list2;
                getHistoryPage$addPage(list2, list, arrayList, str4, objectRef, string2, str14.concat("messageId BETWEEN ? AND ?"), CollectionsKt.plus((Collection) listListOf, (Iterable) CollectionsKt.listOf((Object[]) new Long[]{Long.valueOf(jMax), Long.valueOf(j)})));
            }
        } else {
            list2 = listMutableListOf;
            str4 = str13;
            list = list3;
            str7 = ", ";
            str5 = str6;
            arrayList = arrayList2;
            str10 = str10;
        }
        if (byDate) {
            List list4 = list2;
            long jMax2 = ascending ? Math.max(startDate, ((long) cursorDate) + 1) : startDate;
            long jMin2 = endDate;
            if (!ascending) {
                jMin2 = Math.min(jMin2, ((long) cursorDate) - 1);
            }
            if (jMax2 <= jMin2) {
                getHistoryPage$addPage(list4, list, arrayList, str4, objectRef, string2, "messageId BETWEEN ? AND ? AND date BETWEEN ? AND ?", CollectionsKt.listOf(Integer.valueOf(startId), Integer.valueOf(endId), Long.valueOf(jMax2), Long.valueOf(jMin2)));
            }
            list2 = list4;
            arrayList = arrayList;
        }
        if (arrayList.isEmpty()) {
            return CollectionsKt.emptyList();
        }
        String str15 = String.join(" UNION ALL ", arrayList) + " ORDER BY " + string2 + " LIMIT 120";
        StringBuilder sb4 = new StringBuilder("SELECT dm.* FROM (");
        sb4.append(str15);
        sb4.append(") page JOIN deletedmessage dm ON dm.fakeId = page.fakeId ORDER BY ");
        if (byDate) {
            str8 = "dm.date " + str5 + str7;
        }
        sb4.append(str8);
        sb4.append(str10);
        sb4.append(str5);
        sb4.append(", dm.fakeId DESC");
        return queryHistoryPage(new SimpleSQLiteQuery(sb4.toString(), list2.toArray(new Object[0])));
    }

    @Transaction
    @Query(""
            + "SELECT t.* "
            + "FROM deletedmessage t "
            + "JOIN ( "
            + "  SELECT dialogId, topicId, "
            + "         CASE WHEN dialogId > 0 AND (dialogId & 4611686018427387904) != 0 "
            + "              THEN MIN(messageId) ELSE MAX(messageId) END AS max_messageId "
            + "  FROM deletedmessage "
            + "  WHERE userId = :userId "
            + "  GROUP BY dialogId, topicId "
            + ") m "
            + "ON t.dialogId = m.dialogId AND t.topicId = m.topicId AND t.messageId = m.max_messageId AND t.userId = :userId; ")
    List<DeletedMessageFull> getLastMessages(long userId);

    @Query("SELECT mediaPath FROM deletedmessage WHERE userId = :userId AND dialogId = :dialogId AND (:topicId IS NULL OR topicId = :topicId) AND mediaPath IS NOT NULL")
    List<String> getMediaPathsForDialog(long userId, long dialogId, Long topicId);

    @Transaction
    @Query("SELECT * FROM deletedmessage WHERE userId = :userId AND dialogId = :dialogId AND messageId = :messageId ORDER BY fakeId LIMIT 1")
    DeletedMessageFull getMessage(long userId, long dialogId, int messageId);

    @Query("SELECT date FROM deletedmessage WHERE userId = :userId AND dialogId = :dialogId AND messageId = :messageId ORDER BY fakeId LIMIT 1")
    Integer getMessageDate(long userId, long dialogId, int messageId);

    @Transaction
    @Query("SELECT * FROM deletedmessage WHERE userId = :userId AND dialogId = :dialogId AND messageId IN (:messageIds)")
    List<DeletedMessageFull> getMessagesByIds(long userId, long dialogId, List<Integer> messageIds);

    @Query(""
            + "SELECT fakeId, "
            + "       mediaPath, "
            + "       entityCreateDate, "
            + "       'deleted' AS msgType "
            + "FROM deletedmessage "
            + "WHERE mediaPath IS NOT NULL "
            + "UNION ALL "
            + "SELECT fakeId, "
            + "       mediaPath, "
            + "       entityCreateDate, "
            + "       'edited' AS msgType "
            + "FROM editedmessage "
            + "WHERE mediaPath IS NOT NULL "
            + "ORDER BY entityCreateDate "
            + "LIMIT 20; ")
    List<CleanUpUnion> getMessagesForCleanUp();

    @Transaction
    @Query(""
            + "SELECT * FROM deletedmessage "
            + "WHERE userId = :userId AND dialogId = :dialogId "
            + "  AND (:topicId IS NULL OR topicId = :topicId) "
            + "  AND messageId BETWEEN :startId AND :endId "
            + "  AND (documentType != 0 OR (textEntities IS NOT NULL AND length(textEntities) > 0)) "
            + "ORDER BY messageId DESC, fakeId DESC ")
    List<DeletedMessageFull> getMessagesForMedia(long userId, long dialogId, Long topicId, int startId, int endId);

    @Transaction
    @Query(""
            + "WITH filtered AS ( "
            + "  SELECT fakeId, groupedId "
            + "  FROM deletedmessage "
            + "  WHERE userId = :userId "
            + "    AND dialogId = :dialogId "
            + "    AND topicId = :topicId "
            + "    AND messageId < :beforeId "
            + "    AND (:query = '' OR text LIKE '%' || :query || '%') "
            + "  ORDER BY messageId DESC, fakeId DESC "
            + "  LIMIT :limit "
            + "), "
            + "grouped AS ( "
            + "  SELECT DISTINCT groupedId "
            + "  FROM filtered "
            + "  WHERE groupedId <> 0 "
            + "), "
            + "ids AS ( "
            + "  SELECT fakeId "
            + "  FROM filtered "
            + "  UNION "
            + "  SELECT dm.fakeId "
            + "  FROM deletedmessage dm "
            + "  WHERE dm.userId = :userId "
            + "    AND dm.dialogId = :dialogId "
            + "    AND dm.topicId = :topicId "
            + "    AND dm.groupedId <> 0 "
            + "    AND dm.groupedId IN (SELECT groupedId FROM grouped) "
            + "    AND (:query = '' OR dm.text LIKE '%' || :query || '%') "
            + ") "
            + "SELECT dm.* "
            + "FROM deletedmessage dm "
            + "JOIN ids ON ids.fakeId = dm.fakeId "
            + "ORDER BY dm.messageId DESC, dm.fakeId DESC ")
    List<DeletedMessageFull> getMessagesForScrollForTopic(long userId, long dialogId, long topicId, String query, int beforeId, int limit);

    @Transaction
    @Query(""
            + "WITH filtered AS ( "
            + "  SELECT fakeId, groupedId "
            + "  FROM deletedmessage "
            + "  WHERE userId = :userId "
            + "    AND dialogId = :dialogId "
            + "    AND messageId < :beforeId "
            + "    AND (:query = '' OR text LIKE '%' || :query || '%') "
            + "  ORDER BY messageId DESC, fakeId DESC "
            + "  LIMIT :limit "
            + "), "
            + "grouped AS ( "
            + "  SELECT DISTINCT groupedId "
            + "  FROM filtered "
            + "  WHERE groupedId <> 0 "
            + "), "
            + "ids AS ( "
            + "  SELECT fakeId "
            + "  FROM filtered "
            + "  UNION "
            + "  SELECT dm.fakeId "
            + "  FROM deletedmessage dm "
            + "  WHERE dm.userId = :userId "
            + "    AND dm.dialogId = :dialogId "
            + "    AND dm.groupedId <> 0 "
            + "    AND dm.groupedId IN (SELECT groupedId FROM grouped) "
            + "    AND (:query = '' OR dm.text LIKE '%' || :query || '%') "
            + ") "
            + "SELECT dm.* "
            + "FROM deletedmessage dm "
            + "JOIN ids ON ids.fakeId = dm.fakeId "
            + "ORDER BY dm.messageId DESC, dm.fakeId DESC ")
    List<DeletedMessageFull> getMessagesForScrollTopicless(long userId, long dialogId, String query, int beforeId, int limit);

    @Transaction
    @Query(""
            + "WITH base AS ( "
            + "    SELECT dm.fakeId, dm.groupedId "
            + "    FROM deletedmessage dm "
            + "    WHERE dm.userId = :userId "
            + "        AND dm.dialogId = :dialogId "
            + "        AND dm.topicId = :topicId "
            + "        AND dm.messageId BETWEEN :startId AND :endId "
            + "    ORDER BY dm.messageId DESC, dm.fakeId DESC "
            + "    LIMIT 120 "
            + "), "
            + "groups AS ( "
            + "    SELECT DISTINCT groupedId "
            + "    FROM base "
            + "    WHERE groupedId <> 0 "
            + "), "
            + "ids AS ( "
            + "    SELECT fakeId "
            + "    FROM base "
            + "    UNION "
            + "    SELECT dm.fakeId "
            + "    FROM deletedmessage dm "
            + "    WHERE dm.userId = :userId "
            + "        AND dm.dialogId = :dialogId "
            + "        AND dm.topicId = :topicId "
            + "        AND dm.groupedId <> 0 "
            + "        AND dm.groupedId IN (SELECT groupedId FROM groups) "
            + ") "
            + "SELECT dm.* "
            + "FROM deletedmessage dm "
            + "JOIN ids ON ids.fakeId = dm.fakeId "
            + "ORDER BY dm.messageId DESC, dm.fakeId DESC ")
    List<DeletedMessageFull> getMessagesForTopic(long userId, long dialogId, long topicId, int startId, int endId);

    @Transaction
    @Query(""
            + "WITH base AS ( "
            + "    SELECT dm.fakeId, dm.groupedId "
            + "    FROM deletedmessage dm "
            + "    WHERE dm.userId = :userId "
            + "        AND dm.dialogId = :dialogId "
            + "        AND dm.topicId = :topicId "
            + "        AND dm.date BETWEEN :startDate AND :endDate "
            + "    ORDER BY dm.date DESC, dm.messageId DESC, dm.fakeId DESC "
            + "    LIMIT 120 "
            + "), "
            + "groups AS ( "
            + "    SELECT DISTINCT groupedId "
            + "    FROM base "
            + "    WHERE groupedId <> 0 "
            + "), "
            + "ids AS ( "
            + "    SELECT fakeId "
            + "    FROM base "
            + "    UNION "
            + "    SELECT dm.fakeId "
            + "    FROM deletedmessage dm "
            + "    WHERE dm.userId = :userId "
            + "        AND dm.dialogId = :dialogId "
            + "        AND dm.topicId = :topicId "
            + "        AND dm.groupedId <> 0 "
            + "        AND dm.groupedId IN (SELECT groupedId FROM groups) "
            + ") "
            + "SELECT dm.* "
            + "FROM deletedmessage dm "
            + "JOIN ids ON ids.fakeId = dm.fakeId "
            + "ORDER BY dm.date DESC, dm.messageId DESC, dm.fakeId DESC ")
    List<DeletedMessageFull> getMessagesForTopicByDate(long userId, long dialogId, long topicId, int startDate, int endDate);

    @Transaction
    @Query(""
            + "WITH base AS ( "
            + "    SELECT dm.fakeId, dm.groupedId "
            + "    FROM deletedmessage dm "
            + "    WHERE dm.userId = :userId "
            + "        AND dm.dialogId = :dialogId "
            + "        AND dm.messageId BETWEEN :startId AND :endId "
            + "    ORDER BY dm.messageId DESC, dm.fakeId DESC "
            + "    LIMIT 120 "
            + "), "
            + "groups AS ( "
            + "    SELECT DISTINCT groupedId "
            + "    FROM base "
            + "    WHERE groupedId <> 0 "
            + "), "
            + "ids AS ( "
            + "    SELECT fakeId "
            + "    FROM base "
            + "    UNION "
            + "    SELECT dm.fakeId "
            + "    FROM deletedmessage dm "
            + "    WHERE dm.userId = :userId "
            + "        AND dm.dialogId = :dialogId "
            + "        AND dm.groupedId <> 0 "
            + "        AND dm.groupedId IN (SELECT groupedId FROM groups) "
            + ") "
            + "SELECT dm.* "
            + "FROM deletedmessage dm "
            + "JOIN ids ON ids.fakeId = dm.fakeId "
            + "ORDER BY dm.messageId DESC, dm.fakeId DESC ")
    List<DeletedMessageFull> getMessagesTopicless(long userId, long dialogId, int startId, int endId);

    @Transaction
    @Query(""
            + "WITH base AS ( "
            + "    SELECT dm.fakeId, dm.groupedId "
            + "    FROM deletedmessage dm "
            + "    WHERE dm.userId = :userId "
            + "        AND dm.dialogId = :dialogId "
            + "        AND dm.date BETWEEN :startDate AND :endDate "
            + "    ORDER BY dm.date DESC, dm.messageId DESC, dm.fakeId DESC "
            + "    LIMIT 120 "
            + "), "
            + "groups AS ( "
            + "    SELECT DISTINCT groupedId "
            + "    FROM base "
            + "    WHERE groupedId <> 0 "
            + "), "
            + "ids AS ( "
            + "    SELECT fakeId "
            + "    FROM base "
            + "    UNION "
            + "    SELECT dm.fakeId "
            + "    FROM deletedmessage dm "
            + "    WHERE dm.userId = :userId "
            + "        AND dm.dialogId = :dialogId "
            + "        AND dm.groupedId <> 0 "
            + "        AND dm.groupedId IN (SELECT groupedId FROM groups) "
            + ") "
            + "SELECT dm.* "
            + "FROM deletedmessage dm "
            + "JOIN ids ON ids.fakeId = dm.fakeId "
            + "ORDER BY dm.date DESC, dm.messageId DESC, dm.fakeId DESC ")
    List<DeletedMessageFull> getMessagesTopiclessByDate(long userId, long dialogId, int startDate, int endDate);

    @Query("SELECT EXISTS(SELECT 1 FROM deletedmessage WHERE mediaPath = :path OR hqThumbPath = :path UNION ALL SELECT 1 FROM editedmessage WHERE mediaPath = :path OR hqThumbPath = :path)")
    boolean hasMediaReference(String path);

    @Insert
    long insert(DeletedMessage msg);

    @Insert
    void insertReaction(DeletedMessageReaction reaction);

    @Transaction
    @RawQuery
    List<DeletedMessageFull> queryHistoryPage(@NonNull SupportSQLiteQuery query);

    @Query("UPDATE deletedmessage SET mediaPath = :path WHERE userId = :userId AND dialogId = :dialogId AND messageId = :messageId")
    void updateMediaPath(long userId, long dialogId, long messageId, String path);
}
