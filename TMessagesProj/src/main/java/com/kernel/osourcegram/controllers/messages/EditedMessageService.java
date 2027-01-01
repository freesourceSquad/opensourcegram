package com.kernel.osourcegram.controllers.messages;

import android.text.TextUtils;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.OSourceSaveExclusions;
import com.kernel.osourcegram.controllers.OSourceMapper;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.controllers.OSourceSpyController;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.entities.EditedMessage;
import com.kernel.osourcegram.utils.OSourceLog;
import com.kernel.osourcegram.utils.OSourceMessageSnapshot;
import java.util.Arrays;
import java.util.List;
import org.telegram.tlgen.*;
import org.telegram.messenger.MessageObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_iv;

public class EditedMessageService {
    private final OSourceMessagesController controller;

    public EditedMessageService(OSourceMessagesController osourceMessagesController) {
        this.controller = osourceMessagesController;
    }

    private static boolean isSameMedia(TLRPC.Message a, TLRPC.Message b) {
        final TLRPC.MessageMedia first = a.media;
        final TLRPC.MessageMedia second = b.media;
        if (first instanceof TLRPC.TL_messageMediaPhoto && second instanceof TLRPC.TL_messageMediaPhoto && first.photo != null && second.photo != null) {
            return first.photo.id == second.photo.id;
        }
        if (first instanceof TLRPC.TL_messageMediaDocument && second instanceof TLRPC.TL_messageMediaDocument && first.document != null && second.document != null) {
            return first.document.id == second.document.id;
        }
        return first == second || first != null && second != null && first.getClass() == second.getClass();
    }

    private static boolean isSameRichMessage(TLRPC.Message message, TLRPC.Message message2) {
        TLGen_RichMessage richMessage = message.rich_message;
        TLGen_RichMessage richMessage2 = message2.rich_message;
        if (richMessage == null && richMessage2 == null) {
            return true;
        }
        if (richMessage == null || richMessage2 == null) {
            return false;
        }
        return Arrays.equals(OSourceMapper.serializeSingle(richMessage), OSourceMapper.serializeSingle(richMessage2));
    }
    public void onOnMessageEdited0(SaveMessageRequest saveMessageRequest, TLRPC.Message message) {
        TLGen_Peer peer;
        try {
            boolean z = true;
            boolean z2 = OSourceSaveExclusions.saveEditedMessageFor(this.controller.getCurrentAccount(), saveMessageRequest.getDialogId(), MessageObject.getFromChatId(saveMessageRequest.getMessage())) || saveMessageRequest.isForce();
            if (z2 || OSourceConfig.getSaveLocalOnline()) {
                TLRPC.Message message2 = saveMessageRequest.getMessage();
                if (saveMessageRequest.isForce() || !isSameMedia(message2, message)) {
                    z = false;
                }
                if (z && TextUtils.equals(message2.message, message.message) && Arrays.equals(OSourceMapper.serializeMultiple(message2.entities), OSourceMapper.serializeMultiple(message.entities)) && isSameRichMessage(message2, message)) {
                    return;
                }
                if (!saveMessageRequest.isForce() && (peer = message.from_id) != null && peer.user_id != 0 && !message.edit_hide) {
                    OSourceSpyController osourceSpyControllerInternal = this.controller.getOSourceSpyControllerInternal();
                    if (osourceSpyControllerInternal.saveOnlineActivity(message.from_id.user_id, message.edit_date)) {
                        osourceSpyControllerInternal.updateInterfaces();
                    }
                }
                if (z2) {
                    saveEditedMessage(saveMessageRequest, z);
                }
            }
        } catch (Throwable th) {
            OSourceLog.e("onMessageEdited", th);
        }
    }

    private void saveEditedMessage(SaveMessageRequest saveMessageRequest, boolean z) {
        EditedMessage lastRevision;
        String str;
        EditedMessage editedMessage = new EditedMessage();
        this.controller.getOSourceMapperInternal().map(saveMessageRequest, editedMessage);
        try {
            this.controller.getOSourceMapperInternal().mapMedia(saveMessageRequest, editedMessage, !z);
        } catch (Exception e) {
            OSourceLog.e("Failed to map media for edited message " + saveMessageRequest.getMessageId(), e);
        }
        if (!z && !TextUtils.isEmpty(editedMessage.mediaPath) && (lastRevision = OSourceData.getEditedMessageDao().getLastRevision(this.controller.getUserId(), saveMessageRequest.getDialogId(), saveMessageRequest.getMessageId())) != null && !TextUtils.equals(editedMessage.mediaPath, lastRevision.mediaPath) && (str = lastRevision.mediaPath) != null && !str.contains(OSourceConfig.getSavePathFolder())) {
            OSourceData.getEditedMessageDao().updateMediaPathForRevisionsBetweenDates(this.controller.getUserId(), saveMessageRequest.getDialogId(), saveMessageRequest.getMessageId(), lastRevision.mediaPath, editedMessage.mediaPath);
        }
        OSourceData.getEditedMessageDao().insert(editedMessage);
    }

    public boolean deleteRevision(long j, long j2) {
        EditedMessage revision = OSourceData.getEditedMessageDao().getRevision(this.controller.getUserId(), j, j2);
        if (revision == null) {
            return false;
        }
        OSourceData.getEditedMessageDao().deleteRevision(this.controller.getUserId(), j, j2);
        AttachmentsCacheManager.deleteUnreferencedMedia(revision.mediaPath);
        return true;
    }

    public List<EditedMessage> getRevisions(long j, int i, int i2, long j2, int i3) {
        return i2 == Integer.MAX_VALUE ? OSourceData.getEditedMessageDao().getAllRevisions(this.controller.getUserId(), j, i, i3) : OSourceData.getEditedMessageDao().getAllRevisionsBefore(this.controller.getUserId(), j, i, i2, j2, i3);
    }

    public boolean hasAnyRevisions(long j, int i) {
        return OSourceData.getEditedMessageDao().hasAnyRevisions(this.controller.getUserId(), j, i);
    }

    public void onMessageEdited(SaveMessageRequest saveMessageRequest, TLRPC.Message message) {
        final SaveMessageRequest saveMessageRequestSnapshot = saveMessageRequest.snapshot();
        final TLRPC.Message messageCopyMessage = OSourceMessageSnapshot.copyMessage(message);
        if (saveMessageRequestSnapshot != null) {
            if (saveMessageRequest.isForce() || messageCopyMessage != null) {
                this.controller.executeForMessage(saveMessageRequestSnapshot.getDialogId(), saveMessageRequestSnapshot.getMessageId(), new Runnable() {
                    @Override
                    public final void run() {
                        EditedMessageService.this.onOnMessageEdited0(saveMessageRequestSnapshot, messageCopyMessage);
                    }
                }, "saveEditedMessage");
            }
        }
    }
}
