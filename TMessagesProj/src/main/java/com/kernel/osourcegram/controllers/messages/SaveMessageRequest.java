package com.kernel.osourcegram.controllers.messages;

import com.kernel.osourcegram.utils.OSourceMessageSnapshot;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;

public class SaveMessageRequest {
    private long dialogId;
    private TLRPC.Message message;
    private int messageId;
    private long monoForumTopicId;
    private int requestCatchTime;
    private long topicId;
    private Source source = Source.UI_OBJECT;
    private long capturedAt = System.currentTimeMillis();
    private boolean force = false;

    public enum Source {
        UI_OBJECT,
        STORAGE_ROW,
        SAME_BATCH_UPDATE,
        NOTIFICATION
    }

    public SaveMessageRequest(int i, TLRPC.Message message) {
        this.dialogId = -1L;
        this.topicId = -1L;
        this.monoForumTopicId = -1L;
        this.messageId = -1;
        this.requestCatchTime = -1;
        if (message == null) {
            return;
        }
        this.message = message;
        this.dialogId = MessageObject.getDialogId(message);
        this.topicId = MessageObject.getDialogId(this.message) == UserConfig.getInstance(i).getClientUserId() ? 0L : MessageObject.getTopicId(i, message, MessagesController.getInstance(i).isForum(message));
        this.messageId = message.id;
        this.requestCatchTime = (int) (System.currentTimeMillis() / 1000);
        this.monoForumTopicId = MessageObject.getMonoForumTopicId(message);
        if (this.topicId == 0 && MessagesController.getInstance(i).isMonoForum(this.dialogId)) {
            this.topicId = this.monoForumTopicId;
        }
    }

    public SaveMessageRequest(TLRPC.Message message, long j, long j2, int i, int i2) {
        this.monoForumTopicId = -1L;
        this.requestCatchTime = -1;
        this.message = message;
        this.dialogId = j;
        this.topicId = j2;
        this.messageId = i;
        this.requestCatchTime = i2 < 1397411401 ? (int) (System.currentTimeMillis() / 1000) : i2;
        this.monoForumTopicId = MessageObject.getMonoForumTopicId(message);
    }

    public void forceSaveEdited() {
        this.force = true;
    }

    public long getCapturedAt() {
        return this.capturedAt;
    }

    public long getDialogId() {
        return this.dialogId;
    }

    public TLRPC.Message getMessage() {
        return this.message;
    }

    public int getMessageId() {
        return this.messageId;
    }

    public long getMonoForumTopicId() {
        return this.monoForumTopicId;
    }

    public int getRequestCatchTime() {
        return this.requestCatchTime;
    }

    public Source getSource() {
        return this.source;
    }

    public long getTopicId() {
        return this.topicId;
    }

    public boolean isForce() {
        return this.force;
    }

    public void setDialogId(long j) {
        if (j == 0) {
            return;
        }
        this.dialogId = j;
    }

    public void setMessage(TLRPC.Message message) {
        this.message = message;
    }

    public void setRequestCatchTime(int i) {
        if (i >= 1397411401) {
            this.requestCatchTime = i;
        }
    }

    public void setSource(Source source) {
        this.source = source;
    }

    public void setTopicId(long j) {
        this.topicId = j;
    }

    public SaveMessageRequest snapshot() {
        TLRPC.Message messageCopyMessage = OSourceMessageSnapshot.copyMessage(this.message);
        if (messageCopyMessage == null) {
            return null;
        }
        SaveMessageRequest saveMessageRequest = new SaveMessageRequest(messageCopyMessage, this.dialogId, this.topicId, this.messageId, this.requestCatchTime);
        saveMessageRequest.force = this.force;
        saveMessageRequest.source = this.source;
        saveMessageRequest.capturedAt = this.capturedAt;
        return saveMessageRequest;
    }
}
