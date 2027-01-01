package com.kernel.osourcegram.controllers.messages;

import android.text.TextUtils;
import com.kernel.osourcegram.OSourceSaveExclusions;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.entities.DeletedMessage;
import com.kernel.osourcegram.database.entities.DeletedMessageFull;
import com.kernel.osourcegram.database.entities.DeletedMessageReaction;
import com.kernel.osourcegram.utils.OSourceLocalDatabaseUtils;
import com.kernel.osourcegram.utils.OSourceLog;
import com.kernel.osourcegram.utils.OSourceMessageKey;
import com.kernel.osourcegram.utils.OSourceMessageSnapshots;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.telegram.tlgen.*;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesStorage;
import org.telegram.tgnet.TLRPC;

public class DeletedMessageService {
    private final OSourceMessagesController controller;

    public DeletedMessageService(OSourceMessagesController osourceMessagesController) {
        this.controller = osourceMessagesController;
    }

    private void clearDialogRowsAndMedia(long j, Long l) {
        List<String> mediaPathsForDialog = OSourceData.getDeletedMessageDao().getMediaPathsForDialog(this.controller.getUserId(), j, l);
        OSourceData.getDeletedMessageDao().clearForDialog(this.controller.getUserId(), j, l);
        Iterator<String> it = mediaPathsForDialog.iterator();
        while (it.hasNext()) {
            AttachmentsCacheManager.deleteUnreferencedMedia(it.next());
        }
    }
    public void onClearDeletedFromDialog3(long j, Long l, boolean z, long j2) {
        clearDialogRowsAndMedia(j, l);
        if (z) {
            clearDialogRowsAndMedia(j2, l);
            clearDialogRowsAndMedia(j2, null);
        }
    }
    public void onOnMessageDeleted0(SaveMessageRequest saveMessageRequest) {
        if (OSourceMessageSnapshots.deletions.isPurge(new OSourceMessageKey(this.controller.getCurrentAccount(), saveMessageRequest.getDialogId(), saveMessageRequest.getMessageId())) || !validateForSave(saveMessageRequest) || messageExists(saveMessageRequest)) {
            return;
        }
        saveDeletedMessage(saveMessageRequest);
    }
    public void onSaveHistory2(SaveMessageRequest saveMessageRequest, AtomicInteger atomicInteger, Runnable runnable) {
        try {
            if (validateForSave(saveMessageRequest) && !messageExists(saveMessageRequest) && !OSourceMessageSnapshots.deletions.isPurge(new OSourceMessageKey(this.controller.getCurrentAccount(), saveMessageRequest.getDialogId(), saveMessageRequest.getMessageId()))) {
                saveDeletedMessage(saveMessageRequest);
            }
        } finally {
            if (atomicInteger.decrementAndGet() == 0) {
                runnable.run();
            }
        }
    }

    private boolean messageExists(SaveMessageRequest saveMessageRequest) {
        return OSourceData.getDeletedMessageDao().exists(this.controller.getUserId(), saveMessageRequest.getDialogId(), resolveTopicId(saveMessageRequest), saveMessageRequest.getMessageId());
    }

    private void processDeletedReactions(long j, TLGen_MessageReactions tL_messageReactions) {
        ArrayList<TLRPC.ReactionCount> arrayList = tL_messageReactions.results;
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            TLRPC.ReactionCount reactionCount = arrayList.get(i);
            i++;
            TLRPC.ReactionCount reactionCount2 = reactionCount;
            if (!(reactionCount2.reaction instanceof TLRPC.TL_reactionEmpty)) {
                DeletedMessageReaction deletedMessageReaction = new DeletedMessageReaction();
                deletedMessageReaction.deletedMessageId = j;
                deletedMessageReaction.count = reactionCount2.count;
                deletedMessageReaction.selfSelected = reactionCount2.chosen;
                TLRPC.Reaction reaction = reactionCount2.reaction;
                if (reaction instanceof TLRPC.TL_reactionEmoji) {
                    deletedMessageReaction.emoticon = ((TLRPC.TL_reactionEmoji) reaction).emoticon;
                } else if (reaction instanceof TLRPC.TL_reactionCustomEmoji) {
                    deletedMessageReaction.documentId = ((TLRPC.TL_reactionCustomEmoji) reaction).document_id;
                    deletedMessageReaction.isCustom = true;
                } else if (reaction instanceof TLRPC.TL_reactionPaid) {
                    deletedMessageReaction.isPaid = true;
                }
                OSourceData.getDeletedMessageDao().insertReaction(deletedMessageReaction);
            }
        }
    }

    private long resolveTopicId(SaveMessageRequest saveMessageRequest) {
        long topicId = saveMessageRequest.getTopicId();
        return (topicId == 0 && this.controller.getMessagesControllerInternal().isMonoForum(saveMessageRequest.getDialogId())) ? saveMessageRequest.getMonoForumTopicId() : topicId;
    }
    public void onOnHistoryFlushed1(TLGen_Dialog dialog, int i, final Runnable runnable) {
        MessagesStorage messagesStorage = MessagesStorage.getInstance(this.controller.getCurrentAccount());
        ArrayList arrayList = new ArrayList();
        Iterator<TLRPC.Message> itIterateThroughMessages = OSourceLocalDatabaseUtils.iterateThroughMessages(this.controller.getCurrentAccount(), "SELECT data FROM messages_v2 WHERE uid = " + dialog.id + " AND mid <= " + i + " UNION ALL SELECT t.data FROM messages_topics t WHERE t.uid = " + dialog.id + " AND t.mid <= " + i + " AND NOT EXISTS (SELECT 1 FROM messages_v2 m WHERE m.uid = t.uid AND m.mid = t.mid)");
        while (itIterateThroughMessages.hasNext()) {
            SaveMessageRequest saveMessageRequestLoadOSourceSnapshotInternal = messagesStorage.loadOSourceSnapshotInternal(dialog.id, itIterateThroughMessages.next().id, 0L);
            if (saveMessageRequestLoadOSourceSnapshotInternal != null) {
                arrayList.add(saveMessageRequestLoadOSourceSnapshotInternal);
            }
        }
        if (arrayList.isEmpty()) {
            this.controller.executeAsync(runnable, "saveHistory");
            return;
        }
        final AtomicInteger atomicInteger = new AtomicInteger(arrayList.size());
        int size = arrayList.size();
        int i2 = 0;
        while (i2 < size) {
            Object obj = arrayList.get(i2);
            i2++;
            final SaveMessageRequest saveMessageRequest = (SaveMessageRequest) obj;
            this.controller.executeForMessage(saveMessageRequest.getDialogId(), saveMessageRequest.getMessageId(), new Runnable() {
                @Override
                public final void run() {
                    DeletedMessageService.this.onSaveHistory2(saveMessageRequest, atomicInteger, runnable);
                }
            }, "saveHistory");
        }
    }

    private boolean validateForSave(SaveMessageRequest saveMessageRequest) {
        try {
            if (saveMessageRequest.getMessage() == null) {
                OSourceLog.e("onMessageDeleted: message is null");
                return false;
            }
            TLRPC.Message message = saveMessageRequest.getMessage();
            if (message.id < 0 && (!DialogObject.isEncryptedDialog(saveMessageRequest.getDialogId()) || message.send_state != 0)) {
                OSourceLog.e("onMessageDeleted: message was not sent");
                return false;
            }
            if (!OSourceSaveExclusions.saveDeletedMessageFor(this.controller.getCurrentAccount(), saveMessageRequest.getDialogId(), MessageObject.getFromChatId(message))) {
                OSourceLog.e("onMessageDeleted: saveDeletedMessageFor is false");
                return false;
            }
            if (!(message instanceof TLRPC.TL_messageService) && !(message instanceof TLRPC.TL_messageEmpty)) {
                return true;
            }
            OSourceLog.e("onMessageDeleted: message is empty");
            return false;
        } catch (Throwable th) {
            OSourceLog.e("onMessageDeleted", th);
            return false;
        }
    }

    public void clearDeletedFromDialog(final long j, final long j2, final Long l) {
        this.controller.getLastMessages().remove(j);
        this.controller.removeTopicMessages(j);
        final boolean z = (j2 == 0 || j2 == j) ? false : true;
        if (z) {
            this.controller.getLastMessages().remove(j2);
            this.controller.removeTopicMessages(j2);
        }
        this.controller.executeAsync(new Runnable() {
            @Override
            public final void run() {
                DeletedMessageService.this.onClearDeletedFromDialog3(j, l, z, j2);
            }
        }, "clearDeletedFromDialog");
    }

    public boolean deleteMessage(long j, int i) {
        DeletedMessageFull message = getMessage(j, i);
        if (message == null) {
            return false;
        }
        OSourceData.getDeletedMessageDao().delete(this.controller.getUserId(), j, i);
        AttachmentsCacheManager.deleteUnreferencedMedia(message.message.mediaPath);
        return true;
    }

    public int getDeletedCount(long j, long j2, String str) {
        if (TextUtils.isEmpty(str)) {
            str = "";
        }
        String str2 = str;
        return j2 == 0 ? OSourceData.getDeletedMessageDao().getDeletedCountTopicless(this.controller.getUserId(), j, str2) : OSourceData.getDeletedMessageDao().getDeletedCountForTopic(this.controller.getUserId(), j, j2, str2);
    }

    public DeletedMessageFull getMessage(long j, int i) {
        return OSourceData.getDeletedMessageDao().getMessage(this.controller.getUserId(), j, i);
    }

    public List<DeletedMessageFull> getMessagesByIds(long j, List<Integer> list) {
        return (list == null || list.isEmpty()) ? Collections.EMPTY_LIST : OSourceData.getDeletedMessageDao().getMessagesByIds(this.controller.getUserId(), j, list);
    }

    public List<DeletedMessageFull> getMessagesForScroll(long j, long j2, String str, int i, int i2) {
        String str2 = TextUtils.isEmpty(str) ? "" : str;
        return j2 == 0 ? OSourceData.getDeletedMessageDao().getMessagesForScrollTopicless(this.controller.getUserId(), j, str2, i, i2) : OSourceData.getDeletedMessageDao().getMessagesForScrollForTopic(this.controller.getUserId(), j, j2, str2, i, i2);
    }

    public void onHistoryFlushed(final TLGen_Dialog dialog, final int i, final Runnable runnable) {
        if (dialog == null) {
            return;
        }
        MessagesStorage.getInstance(this.controller.getCurrentAccount()).getStorageQueue().postRunnable(new Runnable() {
            @Override
            public final void run() {
                DeletedMessageService.this.onOnHistoryFlushed1(dialog, i, runnable);
            }
        });
    }

    public void onMessageDeleted(SaveMessageRequest saveMessageRequest) {
        final SaveMessageRequest saveMessageRequestSnapshot = saveMessageRequest.snapshot();
        if (saveMessageRequestSnapshot == null) {
            return;
        }
        this.controller.executeForMessage(saveMessageRequestSnapshot.getDialogId(), saveMessageRequestSnapshot.getMessageId(), new Runnable() {
            @Override
            public final void run() {
                DeletedMessageService.this.onOnMessageDeleted0(saveMessageRequestSnapshot);
            }
        }, "saveDeletedMessage");
    }

    public void saveDeletedMessage(SaveMessageRequest saveMessageRequest) {
        DeletedMessage deletedMessage = new DeletedMessage();
        deletedMessage.userId = this.controller.getUserId();
        deletedMessage.dialogId = saveMessageRequest.getDialogId();
        deletedMessage.messageId = saveMessageRequest.getMessageId();
        deletedMessage.entityCreateDate = saveMessageRequest.getRequestCatchTime();
        TLRPC.Message message = saveMessageRequest.getMessage();
        this.controller.getOSourceMapperInternal().map(saveMessageRequest, deletedMessage);
        try {
            this.controller.getOSourceMapperInternal().mapMedia(saveMessageRequest, deletedMessage, true);
        } catch (Throwable th) {
            OSourceLog.e("saveDeletedMessage.mapMedia", th);
        }
        long jInsert = OSourceData.getDeletedMessageDao().insert(deletedMessage);
        this.controller.updateLastMessage(saveMessageRequest.getDialogId(), resolveTopicId(saveMessageRequest), message);
        TLGen_MessageReactions tL_messageReactions = message.reactions;
        if (tL_messageReactions != null) {
            processDeletedReactions(jInsert, tL_messageReactions);
        }
    }
}
