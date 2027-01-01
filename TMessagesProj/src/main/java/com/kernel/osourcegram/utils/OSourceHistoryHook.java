package com.kernel.osourcegram.utils;

import android.text.TextUtils;
import android.util.SparseArray;
import androidx.collection.LongSparseArray;
import androidx.core.util.Pair;
import com.exteragram.messenger.badges.BadgesController;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.controllers.OSourceMapper;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.controllers.messages.SaveMessageRequest;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.dao.DeletedMessageDao;
import com.kernel.osourcegram.database.entities.OSourceMessageBase;
import com.kernel.osourcegram.database.entities.DeletedMessage;
import com.kernel.osourcegram.database.entities.DeletedMessageFull;
import com.kernel.osourcegram.database.entities.DeletedMessageReaction;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ChatActivity;

public abstract class OSourceHistoryHook {
    private static final SparseArray<WeakReference<ChatActivity>> instances = new SparseArray<>();

    public static final class DateRange {
        final int max;
        final int min;
        final boolean valid;

        public DateRange(int i, int i2, boolean z) {
            this.min = i;
            this.max = i2;
            this.valid = z;
        }
    }

    public static final class IdRange {
        final int max;
        final int min;
        final boolean valid;

        public IdRange(int i, int i2, boolean z) {
            this.min = i;
            this.max = i2;
            this.valid = z;
        }
    }

    public static final class MessageKey {
        final long dialogId;
        final int messageId;

        public MessageKey(long j, int i) {
            this.dialogId = j;
            this.messageId = i;
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj instanceof MessageKey) {
                MessageKey messageKey = (MessageKey) obj;
                if (this.dialogId == messageKey.dialogId && this.messageId == messageKey.messageId) {
                    return true;
                }
            }
            return false;
        }

        public int hashCode() {
            return (Long.hashCode(this.dialogId) * 31) + this.messageId;
        }

        public boolean matches(MessageObject messageObject) {
            return messageObject != null && messageObject.getId() == this.messageId && messageObject.getDialogId() == this.dialogId;
        }
    }

    public static class QuadroResult {
        private final ArrayList<TLGen_Chat> chats;
        private LongSparseArray<TLGen_Chat> chatsDict;
        private final ArrayList<TLRPC.Document> emoji;
        private final ArrayList<TLGen_User> users;
        private LongSparseArray<TLGen_User> usersDict;

        public QuadroResult(ArrayList<TLGen_User> arrayList, ArrayList<TLGen_Chat> arrayList2, ArrayList<TLRPC.Document> arrayList3) {
            this.users = arrayList == null ? new ArrayList<>() : arrayList;
            this.chats = arrayList2 == null ? new ArrayList<>() : arrayList2;
            this.emoji = arrayList3 == null ? new ArrayList<>() : arrayList3;
        }

        public ArrayList<TLGen_Chat> getChats() {
            return this.chats;
        }

        public Pair<LongSparseArray<TLGen_User>, LongSparseArray<TLGen_Chat>> getDicts() {
            if (this.usersDict == null && this.chatsDict == null) {
                this.usersDict = new LongSparseArray<>();
                this.chatsDict = new LongSparseArray<>();
                ArrayList<TLGen_User> arrayList = this.users;
                int size = arrayList.size();
                int i = 0;
                int i2 = 0;
                while (i2 < size) {
                    TLGen_User user = arrayList.get(i2);
                    i2++;
                    TLGen_User user2 = user;
                    this.usersDict.put(user2.id, user2);
                }
                ArrayList<TLGen_Chat> arrayList2 = this.chats;
                int size2 = arrayList2.size();
                while (i < size2) {
                    TLGen_Chat chat = arrayList2.get(i);
                    i++;
                    TLGen_Chat chat2 = chat;
                    this.chatsDict.put(chat2.id, chat2);
                }
            }
            return new Pair<>(this.usersDict, this.chatsDict);
        }

        public ArrayList<TLRPC.Document> getEmoji() {
            return this.emoji;
        }

        public ArrayList<TLGen_User> getUsers() {
            return this.users;
        }
    }

    public static ArrayList $r8$lambda$61gOJh7buM6n1hXsLIIq1SID8Cw(MessageKey messageKey) {
        return new ArrayList();
    }
    public static ArrayList m2737$r8$lambda$UXzjn1d5a3Csz1jRwBq4MXitUI(Long l) {
        return new ArrayList();
    }
    public static void m2738$r8$lambda$i6u6w7_s0lX3i2cKRoVFf0w5wI(int i, ArrayList arrayList, ArrayList arrayList2) {
        MessagesController messagesController = MessagesController.getInstance(i);
        if (!arrayList.isEmpty()) {
            messagesController.putUsers(arrayList, true);
        }
        if (arrayList2.isEmpty()) {
            return;
        }
        messagesController.putChats(arrayList2, true);
    }

    public static void $r8$lambda$jN1ggLQsazAv2FIFc1OVb09_UdQ(AtomicReference atomicReference, MessagesStorage messagesStorage, Set set, CountDownLatch countDownLatch) {
        try {
            atomicReference.set(loadCachedReplyMessagesInternal(messagesStorage, set));
        } finally {
            countDownLatch.countDown();
        }
    }

    public static void $r8$lambda$oGdnPg_dkzv07cMRVe6mn2P8nrM(AtomicReference atomicReference, MessagesStorage messagesStorage, ArrayList arrayList, ArrayList arrayList2, ArrayList arrayList3, CountDownLatch countDownLatch) {
        try {
            atomicReference.set(getEntitiesInternal(messagesStorage, arrayList, arrayList2, arrayList3));
        } finally {
            countDownLatch.countDown();
        }
    }

    private static void appendChats(ArrayList<TLGen_Chat> arrayList, ArrayList<TLGen_Chat> arrayList2) {
        HashSet hashSet = new HashSet();
        int size = arrayList.size();
        int i = 0;
        int i2 = 0;
        while (i2 < size) {
            TLGen_Chat chat = arrayList.get(i2);
            i2++;
            TLGen_Chat chat2 = chat;
            if (chat2 != null) {
                hashSet.add(Long.valueOf(chat2.id));
            }
        }
        int size2 = arrayList2.size();
        while (i < size2) {
            TLGen_Chat chat3 = arrayList2.get(i);
            i++;
            TLGen_Chat chat4 = chat3;
            if (chat4 != null && hashSet.add(Long.valueOf(chat4.id))) {
                arrayList.add(chat4);
            }
        }
    }

    public static void appendDeletedMessages(int i, ArrayList<MessageObject> arrayList, TLGen_messages_Messages messages_messages, SparseArray<MessageObject>[] sparseArrayArr, List<DeletedMessageFull> list, boolean z) {
        OSourceMessagesController osourceMessagesController = OSourceMessagesController.getInstance(i);
        if (list.isEmpty()) {
            return;
        }
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        ArrayList arrayList4 = new ArrayList();
        ArrayList arrayList5 = new ArrayList();
        Set<MessageKey> setBuildMessageKeySet = buildMessageKeySet(arrayList);
        HashSet hashSet = new HashSet();
        for (DeletedMessageFull deletedMessageFull : list) {
            DeletedMessage deletedMessage = deletedMessageFull.message;
            if (deletedMessage != null) {
                MessageKey messageKey = new MessageKey(deletedMessage.dialogId, deletedMessage.messageId);
                if (!setBuildMessageKeySet.contains(messageKey) && !containsMessage(sparseArrayArr, messageKey) && !hashSet.contains(messageKey) && !isEmpty(deletedMessage)) {
                    try {
                        TLRPC.TL_message map = map(deletedMessageFull, i);
                        if (hashSet.add(messageKey)) {
                            arrayList2.add(map);
                            MessagesStorage.addUsersAndChatsFromMessage(map, arrayList3, arrayList4, arrayList5);
                        }
                    } catch (Throwable th) {
                        OSourceLog.e("OSourceHistoryHook.mapDeletedMessage", th);
                    }
                }
            }
        }
        int i2 = i;
        if (arrayList2.isEmpty()) {
            return;
        }
        MessagesStorage messagesStorage = MessagesStorage.getInstance(i2);
        QuadroResult entities = getEntities(messagesStorage, arrayList3, arrayList4, arrayList5);
        Pair<LongSparseArray<TLGen_User>, LongSparseArray<TLGen_Chat>> dicts = entities.getDicts();
        appendEntitiesToMessagesRes(messages_messages, entities);
        ArrayList arrayList6 = new ArrayList();
        int size = arrayList2.size();
        int i3 = 0;
        while (i3 < size) {
            int i4 = i3 + 1;
            TLRPC.Message message = (TLRPC.Message) arrayList2.get(i3);
            TLGen_Peer peer = message.from_id;
            if ((peer instanceof TLGen_Peer_peerChat) && ChatObject.isChannel(dicts.second.get(peer.chat_id))) {
                long j = message.from_id.chat_id;
                TLGen_Peer_peerChannel tL_peerChannel = new TLGen_Peer_peerChannel();
                message.from_id = tL_peerChannel;
                tL_peerChannel.channel_id = j;
            }
            try {
                MessageObject messageObject = new MessageObject(i2, message, dicts.first, dicts.second, true, true, false);
                messageObject.createStrippedThumb();
                arrayList6.add(messageObject);
            } catch (Throwable th2) {
                OSourceLog.e("OSourceHistoryHook.createFakeMessageObject", th2);
            }
            i2 = i;
            i3 = i4;
        }
        if (arrayList6.isEmpty()) {
            return;
        }
        merge(arrayList6, arrayList, z, true);
        fixReplies(i, arrayList, sparseArrayArr, osourceMessagesController, dicts, messagesStorage);
    }

    private static void appendDocuments(ArrayList<TLRPC.Document> arrayList, ArrayList<TLRPC.Document> arrayList2) {
        HashSet hashSet = new HashSet();
        int size = arrayList.size();
        int i = 0;
        int i2 = 0;
        while (i2 < size) {
            TLRPC.Document document = arrayList.get(i2);
            i2++;
            TLRPC.Document document2 = document;
            if (document2 != null) {
                hashSet.add(Long.valueOf(document2.id));
            }
        }
        int size2 = arrayList2.size();
        while (i < size2) {
            TLRPC.Document document3 = arrayList2.get(i);
            i++;
            TLRPC.Document document4 = document3;
            if (document4 != null && hashSet.add(Long.valueOf(document4.id))) {
                arrayList.add(document4);
            }
        }
    }

    private static void appendEntitiesToMessagesRes(TLGen_messages_Messages messages_messages, QuadroResult quadroResult) {
        if (messages_messages == null || quadroResult == null) {
            return;
        }
        if (messages_messages.users == null) {
            messages_messages.users = new ArrayList<>();
        }
        if (messages_messages.chats == null) {
            messages_messages.chats = new ArrayList<>();
        }
        if (messages_messages.animatedEmoji == null && !quadroResult.getEmoji().isEmpty()) {
            messages_messages.animatedEmoji = new ArrayList<>();
        }
        appendUsers(messages_messages.users, quadroResult.getUsers());
        appendChats(messages_messages.chats, quadroResult.getChats());
        ArrayList<TLRPC.Document> arrayList = messages_messages.animatedEmoji;
        if (arrayList != null) {
            appendDocuments(arrayList, quadroResult.getEmoji());
        }
    }

    private static void appendUsers(ArrayList<TLGen_User> arrayList, ArrayList<TLGen_User> arrayList2) {
        HashSet hashSet = new HashSet();
        int size = arrayList.size();
        int i = 0;
        int i2 = 0;
        while (i2 < size) {
            TLGen_User user = arrayList.get(i2);
            i2++;
            TLGen_User user2 = user;
            if (user2 != null) {
                hashSet.add(Long.valueOf(user2.id));
            }
        }
        int size2 = arrayList2.size();
        while (i < size2) {
            TLGen_User user3 = arrayList2.get(i);
            i++;
            TLGen_User user4 = user3;
            if (user4 != null && hashSet.add(Long.valueOf(user4.id))) {
                arrayList.add(user4);
            }
        }
    }

    private static void attachReply(MessageObject messageObject, MessageObject messageObject2) {
        TLRPC.Message message;
        TLRPC.MessageReplyHeader messageReplyHeader;
        if (messageObject == null || (message = messageObject.messageOwner) == null || (messageReplyHeader = message.reply_to) == null || messageObject2 == null) {
            return;
        }
        TLRPC.Message message2 = messageObject2.messageOwner;
        message.replyMessage = message2;
        if (messageReplyHeader.reply_to_peer_id == null) {
            messageReplyHeader.reply_to_peer_id = message2.peer_id;
        }
        messageObject.replyMessageObject = messageObject2;
        messageObject.applyTimestampsHighlightForReplyMsg();
        regenerateReplyDependentActionText(messageObject);
    }

    private static Set<MessageKey> buildMessageKeySet(List<MessageObject> list) {
        TLRPC.Message message;
        HashSet hashSet = new HashSet();
        if (list != null) {
            for (MessageObject messageObject : list) {
                if (messageObject != null && (message = messageObject.messageOwner) != null && !(message.action instanceof TLGen_MessageAction_messageActionHistoryClear)) {
                    hashSet.add(new MessageKey(messageObject.getDialogId(), messageObject.getId()));
                }
            }
        }
        return hashSet;
    }

    private static Map<MessageKey, MessageObject> buildReplyObjects(int i, Map<MessageKey, TLRPC.Message> map, Pair<LongSparseArray<TLGen_User>, LongSparseArray<TLGen_Chat>> pair, MessagesStorage messagesStorage) {
        HashMap map2 = new HashMap();
        if (map != null && !map.isEmpty()) {
            ArrayList arrayList = new ArrayList();
            ArrayList arrayList2 = new ArrayList();
            ArrayList arrayList3 = new ArrayList();
            Iterator<TLRPC.Message> it = map.values().iterator();
            while (it.hasNext()) {
                MessagesStorage.addUsersAndChatsFromMessage(it.next(), arrayList, arrayList2, arrayList3);
            }
            QuadroResult entities = getEntities(messagesStorage, arrayList, arrayList2, arrayList3);
            LongSparseArray<TLGen_User> longSparseArrayCopyUsers = copyUsers(pair == null ? null : pair.first);
            LongSparseArray<TLGen_Chat> longSparseArrayCopyChats = copyChats(pair != null ? pair.second : null);
            ArrayList<TLGen_User> users = entities.getUsers();
            int size = users.size();
            int i3 = 0;
            int i4 = 0;
            while (i4 < size) {
                TLGen_User user = users.get(i4);
                i4++;
                TLGen_User user2 = user;
                longSparseArrayCopyUsers.put(user2.id, user2);
            }
            ArrayList<TLGen_Chat> chats = entities.getChats();
            int size2 = chats.size();
            while (i3 < size2) {
                TLGen_Chat chat = chats.get(i3);
                i3++;
                TLGen_Chat chat2 = chat;
                longSparseArrayCopyChats.put(chat2.id, chat2);
            }
            for (Map.Entry<MessageKey, TLRPC.Message> entry : map.entrySet()) {
                try {
                        MessageObject messageObject = new MessageObject(i, entry.getValue(), longSparseArrayCopyUsers, longSparseArrayCopyChats, true, true);
                        messageObject.createStrippedThumb();
                        map2.put(entry.getKey(), messageObject);
                } catch (Throwable th) {
                        OSourceLog.e("OSourceHistoryHook.buildReplyObject", th);
                }
            }
        }
        return map2;
    }

    public static boolean canShowDeletedPreview(MessageObject messageObject, long j) {
        if (messageObject == null || messageObject.messageOwner == null || OSourceConfig.getDisableHook()) {
            return false;
        }
        TLRPC.Message message = messageObject.messageOwner;
        if (!(message instanceof TLRPC.TL_messageService) && !(message instanceof TLRPC.TL_messageEmpty)) {
            return needHook(messageObject.getDialogId(), j);
        }
        return false;
    }

    private static Map<MessageKey, MessageObject> collectLocalReplyObjects(List<MessageObject> list) {
        HashMap map = new HashMap();
        if (list != null) {
            Iterator<MessageObject> it = list.iterator();
            while (it.hasNext()) {
                putReplyCandidate(map, it.next());
            }
        }
        return map;
    }
    public static int compareMediaDescending(MessageObject messageObject, MessageObject messageObject2) {
        TLRPC.Message message = messageObject.messageOwner;
        int i = message == null ? 0 : message.date;
        TLRPC.Message message2 = messageObject2.messageOwner;
        int iCompare = Integer.compare(message2 != null ? message2.date : 0, i);
        return iCompare != 0 ? iCompare : Integer.compare(messageObject2.getId(), messageObject.getId());
    }

    public static int compareMessages(MessageObject messageObject, MessageObject messageObject2, boolean z) {
        if (messageObject == messageObject2) {
            return 0;
        }
        if (messageObject == null) {
            return 1;
        }
        if (messageObject2 == null) {
            return -1;
        }
        int id = messageObject.getId();
        int id2 = messageObject2.getId();
        if (z) {
            return Integer.compare(id, id2);
        }
        long dialogId = messageObject.getDialogId();
        long dialogId2 = messageObject2.getDialogId();
        if (id > 0 && id2 > 0 && dialogId == dialogId2 && !MessageObject.isEphemeralMessageId(id) && !MessageObject.isEphemeralMessageId(id2)) {
            return Integer.compare(id2, id);
        }
        TLRPC.Message message = messageObject.messageOwner;
        int i = message == null ? 0 : message.date;
        TLRPC.Message message2 = messageObject2.messageOwner;
        int iCompare = Integer.compare(message2 != null ? message2.date : 0, i);
        return iCompare != 0 ? iCompare : Integer.compare(id2, id);
    }

    private static boolean containsMessage(SparseArray<MessageObject>[] sparseArrayArr, MessageKey messageKey) {
        return findMessage(sparseArrayArr, messageKey) != null;
    }

    private static LongSparseArray<TLGen_Chat> copyChats(LongSparseArray<TLGen_Chat> longSparseArray) {
        LongSparseArray<TLGen_Chat> longSparseArray2 = new LongSparseArray<>();
        if (longSparseArray != null) {
            for (int i = 0; i < longSparseArray.size(); i++) {
                longSparseArray2.put(longSparseArray.keyAt(i), longSparseArray.valueAt(i));
            }
        }
        return longSparseArray2;
    }

    private static LongSparseArray<TLGen_User> copyUsers(LongSparseArray<TLGen_User> longSparseArray) {
        LongSparseArray<TLGen_User> longSparseArray2 = new LongSparseArray<>();
        if (longSparseArray != null) {
            for (int i = 0; i < longSparseArray.size(); i++) {
                longSparseArray2.put(longSparseArray.keyAt(i), longSparseArray.valueAt(i));
            }
        }
        return longSparseArray2;
    }

    /* JADX WARN: Code duplicated, block: B:95:0x0154 A[PHI: r44
      0x0154: PHI (r44v4 int) = (r44v3 int), (r44v5 int) binds: [B:94:0x0152, B:89:0x0145] A[DONT_GENERATE, DONT_INLINE]] */
    public static OSourceHistoryPage doHook(int i, ArrayList<MessageObject> arrayList, TLGen_messages_Messages messages_messages, int i2, long j, long j2, int i3, int i4, int i5, boolean z, int i6, int i7, int i8, int i9, int i10, int i11, boolean z2, int i12, long j3, int i13, boolean z3, int i14, boolean z4, boolean z5) {
        ChatActivity activity;
        boolean z6;
        ArrayList<MessageObject> arrayList2;
        int iMin;
        int iMax;
        int iMin2;
        long j5;
        int i15;
        if (OSourceConfig.getDisableHook() || !z4 || !isSupportedMode(i12) || (activity = getActivity(i6)) == null) {
            return null;
        }
        long dialogId = activity.getDialogId();
        long mergeDialogId = activity.getMergeDialogId();
        boolean z7 = dialogId == j;
        boolean z8 = mergeDialogId != 0 && mergeDialogId == j;
        if ((!z7 && !z8) || activity.getChatMode() != i12 || activity.isTopic != z5 || activity.isComments || (!z5 && activity.isThreadChat())) {
            return null;
        }
        long osourceDeletedMessagesTopicId = z8 ? 0L : activity.getOSourceDeletedMessagesTopicId();
        long j6 = z8 ? 0L : j2;
        if (!needHook(j, osourceDeletedMessagesTopicId)) {
            return null;
        }
        SparseArray<MessageObject>[] sparseArrayArr = activity.willClearMessagesOnLoad(i13) ? null : activity.messagesDict;
        if (sparseArrayArr == null) {
            arrayList2 = new ArrayList<>();
            z6 = true;
        } else {
            z6 = true;
            arrayList2 = activity.messages;
        }
        boolean z9 = z8;
        boolean zIsSecretChat = activity.isSecretChat();
        int i16 = zIsSecretChat ? Integer.MAX_VALUE : 0;
        int iEphemeralMessageIdPack = zIsSecretChat ? Integer.MIN_VALUE : MessageObject.ephemeralMessageIdPack(0) - 1;
        SparseArray<MessageObject>[] sparseArrayArr2 = sparseArrayArr;
        IdRange minAndMaxIds = getMinAndMaxIds(arrayList, z6);
        DateRange dateRange = getDateRange(arrayList);
        if (DialogObject.isEncryptedDialog(j)) {
            j6 = j6;
            zIsSecretChat = zIsSecretChat;
            if (arrayList.isEmpty()) {
                iMin2 = (i11 != 1 || i4 >= 0) ? i16 : i4;
                if (i11 == 0 && i4 < 0) {
                    iEphemeralMessageIdPack = i4;
                }
                iMax = iEphemeralMessageIdPack;
                iMin = iMin2;
            } else {
                android.util.Pair<Integer, Integer> minAndMaxForDialog = OSourceLocalDatabaseUtils.getMinAndMaxForDialog(i, j);
                int iIntValue = ((Integer) minAndMaxForDialog.second).intValue();
                int iIntValue2 = ((Integer) minAndMaxForDialog.first).intValue();
                if (!minAndMaxIds.valid) {
                    return null;
                }
                iMin = minAndMaxIds.max;
                iMax = minAndMaxIds.min;
                IdRange minAndMaxIds2 = getMinAndMaxIds(arrayList, false);
                boolean z10 = minAndMaxIds2.valid;
                int i17 = z10 ? minAndMaxIds2.max : iMin;
                int i18 = z10 ? minAndMaxIds2.min : iMax;
                if (Math.abs(iIntValue - iIntValue2) == 1 || ((iIntValue == iMin && iIntValue2 == iMax) || ((iIntValue == i17 && iIntValue2 == i18) || ((iIntValue == iMin && iIntValue2 == i18) || (iIntValue == i17 && iIntValue2 == iMax))))) {
                    iMin = i16;
                    iMax = iEphemeralMessageIdPack;
                } else if (iIntValue == iMin) {
                    iMin = i16;
                } else if (iIntValue2 == iMax) {
                    iMax = iEphemeralMessageIdPack;
                }
            }
        } else {
            if (arrayList.isEmpty()) {
                j6 = j6;
                zIsSecretChat = zIsSecretChat;
                if (i11 != 1 || i4 <= 0) {
                    if (i11 == 0 && i4 > 0) {
                        iEphemeralMessageIdPack = i4;
                    } else if (!arrayList2.isEmpty() && i11 == 0) {
                        iEphemeralMessageIdPack = OSourceMessageUtils.getMinRealId(arrayList2);
                    } else if (i11 != 2 && i11 != 3 && (i11 != 0 || !arrayList2.isEmpty())) {
                        iEphemeralMessageIdPack = i16;
                        iMin2 = iEphemeralMessageIdPack;
                    }
                    iMin2 = i16;
                } else {
                    iMin2 = i4;
                }
                if (z) {
                    // nothing in the cache yet: wait for the answer from the server
                    return null;
                }
            } else {
                if (!minAndMaxIds.valid) {
                    return null;
                }
                int i19 = minAndMaxIds.min;
                int i20 = minAndMaxIds.max;
                iMin2 = Math.min(i19, i20);
                int iMax2 = Math.max(i19, i20);
                TLGen_Dialog dialog = activity.getMessagesController().getDialog(j);
                TLRPC.TL_forumTopic tL_forumTopicFindTopic = (!z5 || z9) ? null : activity.getMessagesController().getTopicsController().findTopic(Math.abs(j), osourceDeletedMessagesTopicId);
                boolean z11 = (dialog != null && dialog.top_message == iMax2) || (tL_forumTopicFindTopic != null && tL_forumTopicFindTopic.top_message == iMax2);
                int size = arrayList.size();
                boolean z12 = z11;
                int i21 = 0;
                while (i21 < size) {
                    MessageObject messageObject = arrayList.get(i21);
                    int i22 = i21 + 1;
                    MessageObject messageObject2 = messageObject;
                    if (MessageObject.isEphemeralMessageId(messageObject2.getId())) {
                        if (dialog != null) {
                            i15 = size;
                            if (dialog.top_message == messageObject2.getId()) {
                                z12 = true;
                            }
                        } else {
                            i15 = size;
                        }
                        if (tL_forumTopicFindTopic != null && tL_forumTopicFindTopic.top_message == messageObject2.getId()) {
                            z12 = true;
                        }
                    } else {
                        i15 = size;
                    }
                    i21 = i22;
                    size = i15;
                }
                if (!z12 && dialog != null && dialog.top_message <= iMax2) {
                    z12 = ((Integer) OSourceLocalDatabaseUtils.getMinAndMaxForDialog(i, j, osourceDeletedMessagesTopicId).second).intValue() == iMax2;
                }
                if (z12) {
                    iMax2 = iEphemeralMessageIdPack;
                } else if (!z && arrayList.size() == 1 && (arrayList.get(0).messageOwner instanceof TLRPC.TL_messageService) && arrayList2.isEmpty()) {
                    iMin2 = i16;
                    iMax2 = iEphemeralMessageIdPack;
                } else if (!z && arrayList.size() == 1 && (arrayList.get(0).messageOwner instanceof TLRPC.TL_messageService) && i11 != 1) {
                    iMax2 = OSourceMessageUtils.getMinRealId(arrayList2);
                    iMin2 = i16;
                }
                if (arrayList.size() < i3 && !z && (i11 == 0 || (i11 == 2 && i4 == 0))) {
                    iMin2 = i16;
                }
                if (z || (((i11 != 0 && i11 != 2) || i4 != 0 || i5 != 0) && (i11 != 1 || arrayList.size() >= i3))) {
                    iEphemeralMessageIdPack = iMax2;
                }
            }
            iMax = iEphemeralMessageIdPack;
            iMin = iMin2;
        }
        if (iMin > iMax) {
            int i23 = iMax;
            iMax = iMin;
            iMin = i23;
        }
        if (!arrayList.isEmpty() && (!zIsSecretChat ? i4 > 0 : i4 < 0)) {
            if (i11 == 0) {
                if (zIsSecretChat) {
                    iMin = Math.min(iMin, i4);
                } else {
                    iMax = Math.max(iMax, i4);
                }
            } else if (i11 == 1) {
                if (zIsSecretChat) {
                    iMax = Math.max(iMax, i4);
                } else {
                    iMin = Math.min(iMin, i4);
                }
            }
        }
        if (iMin == i16 && iMax == i16) {
            return null;
        }
        boolean z13 = dateRange.valid;
        int i24 = z13 ? dateRange.min : 0;
        int i25 = z13 ? dateRange.max : 0;
        j5 = j6 != 0 && j6 != j && !zIsSecretChat && needHook(j6, 0L) ? j6 : 0L;
        return OSourceHistoryPage.create(i, arrayList, messages_messages, sparseArrayArr2, iMin, iMax, i24, i25, j, osourceDeletedMessagesTopicId, zIsSecretChat, j5, i11, i4);
    }

    private static MessageObject findAvailableReplyObject(Map<MessageKey, MessageObject> map, SparseArray<MessageObject>[] sparseArrayArr, MessageKey messageKey) {
        MessageObject messageObjectFindMessage = findMessage(sparseArrayArr, messageKey);
        return messageObjectFindMessage != null ? messageObjectFindMessage : normalizeReplyCandidate(map.get(messageKey), messageKey);
    }

    private static MessageObject findMessage(SparseArray<MessageObject>[] sparseArrayArr, MessageKey messageKey) {
        if (sparseArrayArr != null && messageKey != null) {
            for (SparseArray<MessageObject> sparseArray : sparseArrayArr) {
                if (sparseArray != null) {
                    MessageObject messageObject = sparseArray.get(messageKey.messageId);
                    if (messageKey.matches(messageObject)) {
                        return messageObject;
                    }
                }
            }
        }
        return null;
    }

    public static void fixReplies(int i, List<MessageObject> list, SparseArray<MessageObject>[] sparseArrayArr, OSourceMessagesController osourceMessagesController, Pair<LongSparseArray<TLGen_User>, LongSparseArray<TLGen_Chat>> pair, MessagesStorage messagesStorage) {
        TLRPC.Message message;
        TLRPC.MessageReplyHeader messageReplyHeader;
        Map<MessageKey, MessageObject> mapCollectLocalReplyObjects = collectLocalReplyObjects(list);
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        for (MessageObject messageObject : list) {
            if (messageObject != null && (message = messageObject.messageOwner) != null && (messageReplyHeader = message.reply_to) != null && messageReplyHeader.reply_to_msg_id > 0 && messageReplyHeader.story_id == 0 && (message.replyMessage == null || messageObject.replyMessageObject == null)) {
                if (!messageObject.isReplyToStory()) {
                    long replyToDialogId = MessageObject.getReplyToDialogId(messageObject.messageOwner);
                    if (replyToDialogId == 0) {
                        replyToDialogId = MessageObject.getDialogId(messageObject.messageOwner);
                    }
                    MessageKey messageKey = new MessageKey(replyToDialogId, messageReplyHeader.reply_to_msg_id);
                    MessageObject messageObjectFindAvailableReplyObject = findAvailableReplyObject(mapCollectLocalReplyObjects, sparseArrayArr, messageKey);
                    if (messageObjectFindAvailableReplyObject != null) {
                        attachReply(messageObject, messageObjectFindAvailableReplyObject);
                    } else {
                        ((ArrayList) map.computeIfAbsent(messageKey, new Function() {
                            @Override
                            public final Object apply(Object obj) {
                                return OSourceHistoryHook.$r8$lambda$61gOJh7buM6n1hXsLIIq1SID8Cw((OSourceHistoryHook.MessageKey) obj);
                            }
                        })).add(messageObject);
                    }
                }
            }
        }
        if (!map.isEmpty()) {
            map2.putAll(buildReplyObjects(i, loadDeletedReplyMessages(i, osourceMessagesController, map.keySet()), pair, messagesStorage));
        }
        if (map2.size() < map.size()) {
            HashSet hashSet = new HashSet();
            for (MessageKey messageKey2 : (Set<MessageKey>) map.keySet()) {
                if (!map2.containsKey(messageKey2)) {
                    hashSet.add(messageKey2);
                }
            }
            map2.putAll(buildReplyObjects(i, loadCachedReplyMessages(messagesStorage, hashSet), pair, messagesStorage));
        }
        for (Map.Entry entry : (Set<Map.Entry>) map.entrySet()) {
            MessageObject messageObjectNormalizeReplyCandidate = normalizeReplyCandidate((MessageObject) map2.get(entry.getKey()), (MessageKey) entry.getKey());
            if (messageObjectNormalizeReplyCandidate != null) {
                ArrayList arrayList = (ArrayList) entry.getValue();
                int size = arrayList.size();
                int i2 = 0;
                while (i2 < size) {
                    Object obj = arrayList.get(i2);
                    i2++;
                    attachReply((MessageObject) obj, messageObjectNormalizeReplyCandidate);
                }
            }
        }
    }

    public static synchronized ChatActivity getActivity(int i) {
        WeakReference<ChatActivity> weakReference;
        weakReference = instances.get(i);
        return weakReference == null ? null : weakReference.get();
    }

    private static DateRange getDateRange(List<MessageObject> list) {
        TLRPC.Message message;
        int i;
        int i2 = Integer.MAX_VALUE;
        int i3 = Integer.MIN_VALUE;
        boolean z = false;
        if (list == null) {
            return new DateRange(Integer.MAX_VALUE, Integer.MIN_VALUE, false);
        }
        for (MessageObject messageObject : list) {
            if (messageObject != null && (message = messageObject.messageOwner) != null && (i = message.date) > 0) {
                if (i < i2) {
                    i2 = i;
                }
                if (i > i3) {
                    i3 = i;
                }
                z = true;
            }
        }
        return new DateRange(i2, i3, z);
    }

    public static QuadroResult getEntities(MessagesStorage messagesStorage, ArrayList<Long> arrayList, ArrayList<Long> arrayList2) {
        return getEntities(messagesStorage, arrayList, arrayList2, null);
    }

    public static QuadroResult getEntities(final MessagesStorage messagesStorage, final ArrayList<Long> arrayList, final ArrayList<Long> arrayList2, final ArrayList<Long> arrayList3) {
        if (Thread.currentThread() == messagesStorage.getStorageQueue()) {
            return getEntitiesInternal(messagesStorage, arrayList, arrayList2, arrayList3);
        }
        final AtomicReference atomicReference = new AtomicReference();
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        messagesStorage.getStorageQueue().postRunnable(new Runnable() {
            @Override
            public final void run() {
                OSourceHistoryHook.$r8$lambda$oGdnPg_dkzv07cMRVe6mn2P8nrM(atomicReference, messagesStorage, arrayList, arrayList2, arrayList3, countDownLatch);
            }
        });
        try {
            OSourceLocalDatabaseUtils.awaitStorage(countDownLatch);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            OSourceLog.e("OSourceHistoryHook.getEntities.await", e);
        }
        QuadroResult quadroResult = (QuadroResult) atomicReference.get();
        return quadroResult == null ? new QuadroResult(new ArrayList(), new ArrayList(), new ArrayList()) : quadroResult;
    }

    private static QuadroResult getEntitiesInternal(MessagesStorage messagesStorage, ArrayList<Long> arrayList, ArrayList<Long> arrayList2, ArrayList<Long> arrayList3) {
        ArrayList<TLGen_User> arrayList4 = new ArrayList<>();
        ArrayList<TLGen_Chat> arrayList5 = new ArrayList<>();
        ArrayList<TLRPC.Document> arrayList6 = new ArrayList<>();
        if (arrayList != null) {
            try {
                if (!arrayList.isEmpty()) {
                    messagesStorage.getUsersInternal(arrayList, arrayList4);
                }
            } catch (Throwable th) {
                OSourceLog.e("OSourceHistoryHook.getUsersInternal", th);
            }
        }
        if (arrayList2 != null) {
            try {
                if (!arrayList2.isEmpty()) {
                    messagesStorage.getChatsInternal(TextUtils.join(",", arrayList2), arrayList5);
                }
            } catch (Throwable th2) {
                OSourceLog.e("OSourceHistoryHook.getChatsInternal", th2);
            }
        }
        if (arrayList3 != null) {
            try {
                if (!arrayList3.isEmpty()) {
                    messagesStorage.getAnimatedEmoji(TextUtils.join(",", arrayList3), arrayList6);
                }
            } catch (Throwable th3) {
                OSourceLog.e("OSourceHistoryHook.getAnimatedEmoji", th3);
            }
        }
        return new QuadroResult(arrayList4, arrayList5, arrayList6);
    }

    private static IdRange getMinAndMaxIds(ArrayList<MessageObject> arrayList, boolean z) {
        int size = arrayList.size();
        int i = Integer.MAX_VALUE;
        int i2 = Integer.MIN_VALUE;
        boolean z2 = false;
        int i3 = 0;
        while (i3 < size) {
            MessageObject messageObject = arrayList.get(i3);
            i3++;
            MessageObject messageObject2 = messageObject;
            if (messageObject2 != null && messageObject2.isSent() && messageObject2.getId() != 0 && (messageObject2.getId() >= 0 || DialogObject.isEncryptedDialog(messageObject2.getDialogId()))) {
                if (!MessageObject.isEphemeralMessageId(messageObject2.getId())) {
                    TLRPC.Message message = messageObject2.messageOwner;
                    if (!(message instanceof TLRPC.TL_messageEmpty) && (z || !(message instanceof TLRPC.TL_messageService))) {
                        int id = messageObject2.getId();
                        if (id < i) {
                            i = id;
                        }
                        if (id > i2) {
                            i2 = id;
                        }
                        z2 = true;
                    }
                }
            }
        }
        return new IdRange(i, i2, z2);
    }

    /** Adds deleted messages to a page of the shared media of a chat. {@code endReached}: there are no older media. */
    public static void injectDeletedMedia(int account, long dialogId, long topicId, int type, TLGen_messages_Messages res, ArrayList<MessageObject> objects, int maxId, int minId, boolean endReached) {
        if (OSourceConfig.getDisableHook() || DialogObject.isEncryptedDialog(dialogId) || !needHook(dialogId, topicId)) {
            return;
        }
        final HashSet<Integer> knownIds = new HashSet<>();
        int newest = Integer.MIN_VALUE;
        int oldest = Integer.MAX_VALUE;
        for (int i = 0; i < objects.size(); i++) {
            final int id = objects.get(i).getId();
            knownIds.add(id);
            if (id > 0) {
                oldest = Math.min(oldest, id);
                newest = Math.max(newest, id);
            }
        }
        final boolean hasMessages = newest >= oldest;
        final int from;
        final int to;
        if (minId == 0) {
            to = maxId != 0 ? maxId - 1 : Integer.MAX_VALUE;
            if (endReached) {
                from = 1;
            } else if (hasMessages) {
                from = oldest;
            } else {
                return;
            }
        } else if (minId != Integer.MAX_VALUE) {
            from = minId + 1;
            to = hasMessages ? newest : Integer.MAX_VALUE;
        } else {
            return;
        }
        if (from > to) {
            return;
        }
        try {
            final List<DeletedMessageFull> deleted = OSourceData.getDeletedMessageDao().getMessagesForMedia(OSourceMessagesController.getInstance(account).getUserId(), dialogId, topicId == 0 ? null : Long.valueOf(topicId), from, to);
            if (deleted == null || deleted.isEmpty()) {
                return;
            }
            final ArrayList<TLRPC.Message> messages = new ArrayList<>();
            final ArrayList<Long> userIds = new ArrayList<>();
            final ArrayList<Long> chatIds = new ArrayList<>();
            final ArrayList<Long> emojiIds = new ArrayList<>();
            for (DeletedMessageFull full : deleted) {
                if (full == null || isEmpty(full.message)) {
                    continue;
                }
                try {
                    final TLRPC.TL_message message = map(full, account);
                    if (message.dialog_id == 0) {
                        message.dialog_id = dialogId;
                    }
                    if (message.id < from || message.id > to || !knownIds.add(message.id) || !MediaDataController.canAddMessageToMedia(message)) {
                        continue;
                    }
                    final int mediaType = MediaDataController.getMediaType(message);
                    final boolean matches;
                    if (type == MediaDataController.MEDIA_PHOTOS_ONLY) {
                        matches = MessageObject.isPhoto(message);
                    } else if (type == MediaDataController.MEDIA_VIDEOS_ONLY) {
                        matches = mediaType == MediaDataController.MEDIA_PHOTOVIDEO && !MessageObject.isPhoto(message);
                    } else {
                        matches = mediaType == type;
                    }
                    if (matches) {
                        messages.add(message);
                        MessagesStorage.addUsersAndChatsFromMessage(message, userIds, chatIds, emojiIds);
                    }
                } catch (Throwable th) {
                    OSourceLog.e("OSourceHistoryHook.injectDeletedMedia.map", th);
                }
            }
            if (messages.isEmpty()) {
                return;
            }
            final QuadroResult entities = getEntities(MessagesStorage.getInstance(account), userIds, chatIds, emojiIds);
            final Pair<LongSparseArray<TLGen_User>, LongSparseArray<TLGen_Chat>> dicts = entities.getDicts();
            appendEntitiesToMessagesRes(res, entities);
            boolean added = false;
            for (int i = 0; i < messages.size(); i++) {
                try {
                    final MessageObject messageObject = new MessageObject(account, messages.get(i), dicts.first, dicts.second, true, false);
                    messageObject.createStrippedThumb();
                    objects.add(messageObject);
                    added = true;
                } catch (Throwable th) {
                    OSourceLog.e("OSourceHistoryHook.injectDeletedMedia.createMessageObject", th);
                }
            }
            if (added) {
                objects.sort(OSourceHistoryHook::compareMediaDescending);
            }
        } catch (Throwable th) {
            OSourceLog.e("OSourceHistoryHook.injectDeletedMedia.getMessages", th);
        }
    }
    public static boolean isEmpty(OSourceMessageBase osourceMessageBase) {
        if (osourceMessageBase == null) {
            return true;
        }
        boolean zIsEmpty = TextUtils.isEmpty(osourceMessageBase.text);
        byte[] bArr = osourceMessageBase.documentSerialized;
        boolean zExists = false;
        boolean z = bArr != null && bArr.length > 0;
        byte[] bArr2 = osourceMessageBase.richMessageSerialized;
        boolean z2 = bArr2 != null && bArr2.length > 0;
        if (!zIsEmpty || z || z2) {
            return false;
        }
        boolean z3 = (TextUtils.isEmpty(osourceMessageBase.mediaPath) || "/".equals(osourceMessageBase.mediaPath)) ? false : true;
        if (z3) {
            try {
                zExists = new File(osourceMessageBase.mediaPath).exists();
            } catch (Throwable unused) {
            }
        } else {
            zExists = z3;
        }
        return !zExists;
    }

    private static boolean isSupportedMode(int i) {
        return i == 0;
    }

    private static Map<MessageKey, TLRPC.Message> loadCachedReplyMessages(final MessagesStorage messagesStorage, final Set<MessageKey> set) {
        if (set == null || set.isEmpty()) {
            return new HashMap();
        }
        if (Thread.currentThread() == messagesStorage.getStorageQueue()) {
            return loadCachedReplyMessagesInternal(messagesStorage, set);
        }
        final AtomicReference atomicReference = new AtomicReference(new HashMap());
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        messagesStorage.getStorageQueue().postRunnable(new Runnable() {
            @Override
            public final void run() {
                OSourceHistoryHook.$r8$lambda$jN1ggLQsazAv2FIFc1OVb09_UdQ(atomicReference, messagesStorage, set, countDownLatch);
            }
        });
        try {
            OSourceLocalDatabaseUtils.awaitStorage(countDownLatch);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            OSourceLog.e("OSourceHistoryHook.loadCachedReplies.await", e);
        }
        return (Map) atomicReference.get();
    }

    private static Map<MessageKey, TLRPC.Message> loadCachedReplyMessagesInternal(MessagesStorage messagesStorage, Set<MessageKey> set) {
        MessagesStorage messagesStorage2;
        HashMap map = new HashMap();
        for (MessageKey messageKey : set) {
            messagesStorage2 = messagesStorage;
            try {
                    SaveMessageRequest saveMessageRequestLoadOSourceSnapshotInternal = messagesStorage2.loadOSourceSnapshotInternal(messageKey.dialogId, messageKey.messageId, 0L);
                    TLRPC.Message message = saveMessageRequestLoadOSourceSnapshotInternal != null ? saveMessageRequestLoadOSourceSnapshotInternal.getMessage() : null;
                    if (message != null) {
                        if (message.dialog_id == 0) {
                            message.dialog_id = messageKey.dialogId;
                        }
                        map.put(messageKey, message);
                    }
            } catch (Throwable th) {
                    OSourceLog.e("OSourceHistoryHook.loadCachedReplies", th);
            }
        }
        return map;
    }

    public static ArrayList<TLRPC.Message> loadDeletedRepliesForLoad(int i, long j, List<Integer> list) {
        if (OSourceConfig.getDisableHook() || list == null || list.isEmpty() || !needHook(j, 0L)) {
            return new ArrayList<>();
        }
        List<DeletedMessageFull> messagesByIds = OSourceMessagesController.getInstance(i).getMessagesByIds(j, list);
        if (messagesByIds.isEmpty()) {
            return new ArrayList<>();
        }
        ArrayList<TLRPC.Message> arrayList = new ArrayList<>();
        HashSet hashSet = new HashSet();
        for (DeletedMessageFull deletedMessageFull : messagesByIds) {
            if (!isEmpty(deletedMessageFull.message)) {
                try {
                    TLRPC.TL_message map = map(deletedMessageFull, i);
                    if (map.dialog_id == 0) {
                        map.dialog_id = j;
                    }
                    if (hashSet.add(Integer.valueOf(map.id))) {
                        arrayList.add(map);
                    }
                } catch (Throwable th) {
                    OSourceLog.e("OSourceHistoryHook.loadDeletedRepliesForLoad", th);
                }
            }
        }
        return arrayList;
    }

    private static Map<MessageKey, TLRPC.Message> loadDeletedReplyMessages(int i, OSourceMessagesController osourceMessagesController, Set<MessageKey> set) {
        HashMap map = new HashMap();
        if (set != null && !set.isEmpty()) {
            HashMap map2 = new HashMap();
            for (MessageKey messageKey : set) {
                ((ArrayList) map2.computeIfAbsent(Long.valueOf(messageKey.dialogId), new Function() {
                    @Override
                    public final Object apply(Object obj) {
                        return OSourceHistoryHook.m2737$r8$lambda$UXzjn1d5a3Csz1jRwBq4MXitUI((Long) obj);
                    }
                })).add(Integer.valueOf(messageKey.messageId));
            }
            for (Map.Entry entry : (Set<Map.Entry>) map2.entrySet()) {
                for (DeletedMessageFull deletedMessageFull : osourceMessagesController.getMessagesByIds(((Long) entry.getKey()).longValue(), (List<Integer>) entry.getValue())) {
                    if (!isEmpty(deletedMessageFull.message)) {
                        try {
                            TLRPC.TL_message map3 = map(deletedMessageFull, i);
                            map.put(new MessageKey(MessageObject.getDialogId(map3), map3.id), map3);
                        } catch (Throwable th) {
                            OSourceLog.e("OSourceHistoryHook.loadDeletedReplies", th);
                        }
                    }
                }
            }
        }
        return map;
    }

    public static TLRPC.TL_message map(DeletedMessageFull deletedMessageFull, int i) {
        TLRPC.TL_message tL_message = new TLRPC.TL_message();
        OSourceMapper.getInstance(i).map(deletedMessageFull.message, tL_message);
        OSourceMapper.getInstance(i).mapMedia(deletedMessageFull.message, tL_message);
        List<DeletedMessageReaction> list = deletedMessageFull.reactions;
        if (list != null && !list.isEmpty()) {
            tL_message.reactions = new TLGen_MessageReactions_messageReactions();
            int i2 = 0;
            for (DeletedMessageReaction deletedMessageReaction : deletedMessageFull.reactions) {
                TLRPC.TL_reactionCount tL_reactionCount = new TLRPC.TL_reactionCount();
                tL_reactionCount.count = deletedMessageReaction.count;
                tL_reactionCount.chosen = deletedMessageReaction.selfSelected;
                i2++;
                tL_reactionCount.chosen_order = i2;
                if (deletedMessageReaction.isCustom) {
                    TLRPC.TL_reactionCustomEmoji tL_reactionCustomEmoji = new TLRPC.TL_reactionCustomEmoji();
                    tL_reactionCustomEmoji.document_id = deletedMessageReaction.documentId;
                    tL_reactionCount.reaction = tL_reactionCustomEmoji;
                } else if (deletedMessageReaction.isPaid) {
                    tL_reactionCount.reaction = new TLRPC.TL_reactionPaid();
                } else {
                    TLRPC.TL_reactionEmoji tL_reactionEmoji = new TLRPC.TL_reactionEmoji();
                    tL_reactionEmoji.emoticon = deletedMessageReaction.emoticon;
                    tL_reactionCount.reaction = tL_reactionEmoji;
                }
                tL_message.reactions.results.add(tL_reactionCount);
            }
        }
        MessageObject.normalizeFlags(tL_message);
        tL_message.osourceDeleted = true;
        return tL_message;
    }

    private static void merge(ArrayList<MessageObject> arrayList, ArrayList<MessageObject> arrayList2, final boolean z, boolean z2) {
        arrayList2.addAll(arrayList);
        arrayList2.sort(new Comparator() {
            @Override
            public final int compare(Object obj, Object obj2) {
                return OSourceHistoryHook.compareMessages((MessageObject) obj, (MessageObject) obj2, z);
            }
        });
    }

    private static boolean needHook(long j, long j2) {
        if (j == -1905581924) {
            return j2 == 1;
        }
        return !BadgesController.INSTANCE.isExtera(Math.abs(j));
    }

    private static MessageObject normalizeReplyCandidate(MessageObject messageObject, MessageKey messageKey) {
        if (messageKey == null || !messageKey.matches(messageObject)) {
            return null;
        }
        return messageObject;
    }

    private static void putReplyCandidate(Map<MessageKey, MessageObject> map, MessageObject messageObject) {
        if (messageObject == null || messageObject.messageOwner == null || messageObject.getId() <= 0) {
            return;
        }
        map.putIfAbsent(new MessageKey(messageObject.getDialogId(), messageObject.getId()), messageObject);
    }

    private static void regenerateReplyDependentActionText(MessageObject messageObject) {
        TLRPC.Message message;
        TLGen_MessageAction messageAction;
        if (messageObject == null || (message = messageObject.messageOwner) == null || (messageAction = message.action) == null) {
            return;
        }
        if (messageAction instanceof TLGen_MessageAction_messageActionPinMessage) {
            messageObject.generatePinMessageText(null, null);
            return;
        }
        if (messageAction instanceof TLGen_MessageAction_messageActionGameScore) {
            messageObject.generateGameMessageText(null);
            return;
        }
        if (messageAction instanceof TLGen_MessageAction_messageActionPaymentSent) {
            messageObject.generatePaymentSentMessageText(null, false);
        } else if (messageAction instanceof TLGen_MessageAction_messageActionPaymentSentMe) {
            messageObject.generatePaymentSentMessageText(null, true);
        } else if (messageAction instanceof TLGen_MessageAction_messageActionSuggestedPostApproval) {
            messageObject.generateSuggestionApprovalMessageText();
        }
    }

    public static synchronized void removeInstance(ChatActivity chatActivity) {
        instances.remove(chatActivity.getClassGuid());
        for (OSourceHistoryPage.Pending[] pendingArr : chatActivity.osourceHistoryPending) {
            Arrays.fill(pendingArr, (Object) null);
        }
    }

    public static ArrayList<MessageObject> searchDeletedMessages(int i, long j, long j2, String str, int i2) {
        final int i3 = i;
        ArrayList<MessageObject> arrayList = new ArrayList<>();
        if (!OSourceConfig.getDisableHook() && needHook(j, j2)) {
            List<DeletedMessageFull> messagesForScroll = OSourceMessagesController.getInstance(i3).getMessagesForScroll(j, j2, str, Integer.MAX_VALUE, i2);
            if (!messagesForScroll.isEmpty()) {
                MessagesStorage messagesStorage = MessagesStorage.getInstance(i3);
                ArrayList arrayList2 = new ArrayList();
                ArrayList arrayList3 = new ArrayList();
                ArrayList arrayList4 = new ArrayList();
                ArrayList arrayList5 = new ArrayList();
                HashSet hashSet = new HashSet();
                for (DeletedMessageFull deletedMessageFull : messagesForScroll) {
                    if (!isEmpty(deletedMessageFull.message)) {
                        try {
                            TLRPC.TL_message map = map(deletedMessageFull, i3);
                            if (hashSet.add(Integer.valueOf(map.id))) {
                                arrayList2.add(map);
                                MessagesStorage.addUsersAndChatsFromMessage(map, arrayList3, arrayList4, arrayList5);
                            }
                        } catch (Throwable th) {
                            OSourceLog.e("OSourceHistoryHook.searchDeletedMessages.map", th);
                        }
                    }
                }
                if (!arrayList2.isEmpty()) {
                    QuadroResult entities = getEntities(messagesStorage, arrayList3, arrayList4, arrayList5);
                    Pair<LongSparseArray<TLGen_User>, LongSparseArray<TLGen_Chat>> dicts = entities.getDicts();
                    final ArrayList<TLGen_User> users = entities.getUsers();
                    final ArrayList<TLGen_Chat> chats = entities.getChats();
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public final void run() {
                            OSourceHistoryHook.m2738$r8$lambda$i6u6w7_s0lX3i2cKRoVFf0w5wI(i3, users, chats);
                        }
                    });
                    int size = arrayList2.size();
                    int i4 = 0;
                    while (i4 < size) {
                        int i5 = i4 + 1;
                        try {
                            MessageObject messageObject = new MessageObject(i3, (TLRPC.Message) arrayList2.get(i4), dicts.first, dicts.second, true, true, false);
                            messageObject.createStrippedThumb();
                            arrayList.add(messageObject);
                        } catch (Throwable th2) {
                            OSourceLog.e("OSourceHistoryHook.searchDeletedMessages.obj", th2);
                        }
                        i4 = i5;
                    }
                }
            }
        }
        return arrayList;
    }

    public static synchronized void setInstance(ChatActivity chatActivity) {
        try {
            for (int size = instances.size() - 1; size >= 0; size--) {
                SparseArray<WeakReference<ChatActivity>> sparseArray = instances;
                int iKeyAt = sparseArray.keyAt(size);
                ChatActivity chatActivity2 = sparseArray.valueAt(size).get();
                if (chatActivity2 == null || (chatActivity2 == chatActivity && iKeyAt != chatActivity.getClassGuid())) {
                    sparseArray.removeAt(size);
                }
            }
            instances.put(chatActivity.getClassGuid(), new WeakReference<>(chatActivity));
        } catch (Throwable th) {
            throw th;
        }
    }
}
