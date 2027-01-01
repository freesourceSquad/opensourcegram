package com.kernel.osourcegram.controllers.messages;

import android.text.TextUtils;
import android.util.LongSparseArray;
import androidx.core.util.Pair;
import com.kernel.osourcegram.OSourceSaveExclusions;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.entities.DeletedDialog;
import com.kernel.osourcegram.database.entities.DeletedMessage;
import com.kernel.osourcegram.database.entities.DeletedMessageFull;
import com.kernel.osourcegram.utils.OSourceHistoryHook;
import com.kernel.osourcegram.utils.OSourceLog;
import com.kernel.osourcegram.utils.OSourceMessageUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.tgnet.TLRPC;

public class DeletedDialogService {
    private final OSourceMessagesController controller;

    public DeletedDialogService(OSourceMessagesController osourceMessagesController) {
        this.controller = osourceMessagesController;
    }

    private void collectDialogIds(List<DeletedDialog> list, ArrayList<Long> arrayList, ArrayList<Long> arrayList2) {
        Iterator<DeletedDialog> it = list.iterator();
        while (it.hasNext()) {
            long j = it.next().dialogId;
            if (DialogObject.isUserDialog(j)) {
                if (!arrayList.contains(Long.valueOf(j))) {
                    arrayList.add(Long.valueOf(j));
                }
            } else if (DialogObject.isChatDialog(j)) {
                long j2 = -j;
                if (!arrayList2.contains(Long.valueOf(j2))) {
                    arrayList2.add(Long.valueOf(j2));
                }
            }
        }
    }

    private MessageObject createWithEntities(TLRPC.Message message, LongSparseArray<TLGen_User> longSparseArray, LongSparseArray<TLGen_Chat> longSparseArray2) {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        MessagesStorage.addUsersAndChatsFromMessage(message, arrayList, arrayList2, null);
        Pair<androidx.collection.LongSparseArray<TLGen_User>, androidx.collection.LongSparseArray<TLGen_Chat>> dicts = OSourceHistoryHook.getEntities(this.controller.getMessagesStorageInternal(), arrayList, arrayList2).getDicts();
        if (longSparseArray != null) {
            for (int i = 0; i < dicts.first.size(); i++) {
                TLGen_User userValueAt = dicts.first.valueAt(i);
                longSparseArray.put(userValueAt.id, userValueAt);
            }
        }
        if (longSparseArray2 != null) {
            for (int i2 = 0; i2 < dicts.second.size(); i2++) {
                TLGen_Chat chatValueAt = dicts.second.valueAt(i2);
                longSparseArray2.put(chatValueAt.id, chatValueAt);
            }
        }
        return new MessageObject(this.controller.getCurrentAccount(), message, dicts.first, dicts.second, false, false);
    }
    public void onLoadLastMessages0(ArrayList arrayList, ArrayList arrayList2) {
        if (!arrayList.isEmpty()) {
            this.controller.getMessagesControllerInternal().putUsers(arrayList, true);
        }
        if (!arrayList2.isEmpty()) {
            this.controller.getMessagesControllerInternal().putChats(arrayList2, true);
        }
        this.controller.executeAsync(new Runnable() {
            @Override
            public final void run() {
                DeletedDialogService.this.loadDeletedDialogs();
            }
        }, "loadDeletedDialogs");
    }
    public void onRestoreDialogsOnUIThread1(List list, LongSparseArray longSparseArray, ArrayList arrayList, ArrayList arrayList2) {
        Iterator it = list.iterator();
        while (it.hasNext()) {
            DeletedDialog deletedDialog = (DeletedDialog) it.next();
            long j = deletedDialog.dialogId;
            try {
                if (DialogObject.isUserDialog(j)) {
                    if (((Boolean) longSparseArray.get(j, Boolean.FALSE)).booleanValue()) {
                        putDialog(deletedDialog);
                    }
                } else if (DialogObject.isChatDialog(j) && ((Boolean) longSparseArray.get(-j, Boolean.FALSE)).booleanValue()) {
                    putDialog(deletedDialog);
                }
            } catch (Throwable th) {
                OSourceLog.e("Failed to put deleted dialog " + j, th);
            }
        }
        this.controller.getMessagesControllerInternal().sortDialogs(null);
        try {
            if (!arrayList.isEmpty()) {
                this.controller.getMessagesControllerInternal().putUsers(arrayList, true);
            }
            if (!arrayList2.isEmpty()) {
                this.controller.getMessagesControllerInternal().putChats(arrayList2, true);
            }
            this.controller.getNotificationCenterInternal().postNotificationName(NotificationCenter.dialogsNeedReload, new Object[0]);
        } catch (Throwable th2) {
            OSourceLog.e("Failed to reload dialogs after loading deleted dialogs", th2);
        }
    }
    public void onSaveDeletedDialog3(DeletedDialog deletedDialog) {
        putDialog(deletedDialog);
        this.controller.getMessagesControllerInternal().sortDialogs(null);
        this.controller.getNotificationCenterInternal().postNotificationName(NotificationCenter.dialogsNeedReload, new Object[0]);
    }

    private void loadChatsFromStorage(ArrayList<Long> arrayList, LongSparseArray<Boolean> longSparseArray, ArrayList<TLGen_Chat> arrayList2) {
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Long l = arrayList.get(i);
            i++;
            Long l2 = l;
            TLGen_Chat chat = this.controller.getMessagesStorageInternal().getChat(l2.longValue());
            longSparseArray.put(l2.longValue(), Boolean.valueOf(chat != null));
            if (chat != null) {
                arrayList2.add(chat);
            }
        }
    }
    public void loadDeletedDialogs() {
        List<DeletedDialog> all = OSourceData.getDeletedDialogDao().getAll(this.controller.getUserId());
        if (all.isEmpty()) {
            return;
        }
        ArrayList<Long> arrayList = new ArrayList<>();
        ArrayList<Long> arrayList2 = new ArrayList<>();
        collectDialogIds(all, arrayList, arrayList2);
        LongSparseArray<Boolean> longSparseArray = new LongSparseArray<>();
        ArrayList<TLGen_User> arrayList3 = new ArrayList<>();
        ArrayList<TLGen_Chat> arrayList4 = new ArrayList<>();
        loadUsersFromStorage(arrayList, longSparseArray, arrayList3);
        loadChatsFromStorage(arrayList2, longSparseArray, arrayList4);
        restoreDialogsOnUIThread(all, longSparseArray, arrayList3, arrayList4);
    }

    private void loadUsersFromStorage(ArrayList<Long> arrayList, LongSparseArray<Boolean> longSparseArray, ArrayList<TLGen_User> arrayList2) {
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Long l = arrayList.get(i);
            i++;
            Long l2 = l;
            TLGen_User user = this.controller.getMessagesStorageInternal().getUser(l2.longValue());
            longSparseArray.put(l2.longValue(), Boolean.valueOf(user != null));
            if (user != null) {
                arrayList2.add(user);
            }
        }
    }

    private void putDialog(DeletedDialog deletedDialog) {
        if (this.controller.getMessagesControllerInternal().getDialog(deletedDialog.dialogId) != null) {
            return;
        }
        TLGen_Dialog_dialog tL_dialog = new TLGen_Dialog_dialog();
        this.controller.getOSourceMapperInternal().map(deletedDialog, tL_dialog);
        this.controller.getMessagesControllerInternal().dialogs_dict.put(tL_dialog.id, tL_dialog);
        this.controller.getMessagesControllerInternal().getAllDialogs().add(tL_dialog);
        MessageObject lastMessageCached = this.controller.getLastMessageCached(deletedDialog.dialogId);
        if (lastMessageCached != null) {
            ArrayList<MessageObject> arrayList = this.controller.getMessagesControllerInternal().dialogMessage.get(tL_dialog.id);
            if (arrayList == null || arrayList.isEmpty() || arrayList.get(0).messageOwner.id < lastMessageCached.messageOwner.id) {
                ArrayList<MessageObject> arrayList2 = new ArrayList<>();
                arrayList2.add(lastMessageCached);
                this.controller.getMessagesControllerInternal().dialogMessage.put(tL_dialog.id, arrayList2);
            }
        }
    }

    private void restoreDialogsOnUIThread(final List<DeletedDialog> list, final LongSparseArray<Boolean> longSparseArray, final ArrayList<TLGen_User> arrayList, final ArrayList<TLGen_Chat> arrayList2) {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                DeletedDialogService.this.onRestoreDialogsOnUIThread1(list, longSparseArray, arrayList, arrayList2);
            }
        });
    }
    public void onOnDialogDeleted2(long j, TLGen_Dialog dialog) {
        if (OSourceSaveExclusions.saveDeletedMessageFor(this.controller.getCurrentAccount(), j)) {
            DeletedDialog deletedDialog = OSourceData.getDeletedDialogDao().get(this.controller.getUserId(), j);
            if (deletedDialog != null) {
                OSourceData.getDeletedDialogDao().delete(deletedDialog);
            }
            final DeletedDialog deletedDialog2 = new DeletedDialog();
            this.controller.getOSourceMapperInternal().map(dialog, deletedDialog2);
            OSourceData.getDeletedDialogDao().insert(deletedDialog2);
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    DeletedDialogService.this.onSaveDeletedDialog3(deletedDialog2);
                }
            }, 1500L);
        }
    }

    public void deleteDialog(long j) {
        // called by the UI, which must not wait for the disk
        this.controller.executeAsync(() -> OSourceData.getDeletedDialogDao().delete(this.controller.getUserId(), j), "deleteDialog");
    }

    public void deleteExistingDialogs(ArrayList<Long> arrayList) {
        if (arrayList == null || arrayList.isEmpty()) {
            return;
        }
        OSourceData.getDeletedDialogDao().deleteExisting(this.controller.getUserId(), arrayList);
    }

    public synchronized void loadLastMessages() {
        List<DeletedMessageFull> lastMessages = OSourceData.getDeletedMessageDao().getLastMessages(this.controller.getUserId());
        LongSparseArray<TLGen_User> longSparseArray = new LongSparseArray<>();
        LongSparseArray<TLGen_Chat> longSparseArray2 = new LongSparseArray<>();
        this.controller.getLastMessages().clear();
        this.controller.clearTopicMessages();
        for (DeletedMessageFull deletedMessageFull : lastMessages) {
            if (!OSourceHistoryHook.isEmpty(deletedMessageFull.message)) {
                TLRPC.TL_message tL_message = new TLRPC.TL_message();
                this.controller.getOSourceMapperInternal().map(deletedMessageFull.message, tL_message);
                try {
                    this.controller.getOSourceMapperInternal().mapMedia(deletedMessageFull.message, tL_message);
                } catch (Exception e) {
                    OSourceLog.e("Failed to map media for message " + deletedMessageFull.message.messageId, e);
                }
                MessageObject messageObjectCreateWithEntities = createWithEntities(tL_message, longSparseArray, longSparseArray2);
                if (!TextUtils.isEmpty(messageObjectCreateWithEntities.messageText)) {
                    MessageObject lastMessageCached = this.controller.getLastMessageCached(deletedMessageFull.message.dialogId);
                    if (lastMessageCached == null || OSourceMessageUtils.compareMessages(lastMessageCached.messageOwner, messageObjectCreateWithEntities.messageOwner) > 0) {
                        this.controller.getLastMessages().put(deletedMessageFull.message.dialogId, messageObjectCreateWithEntities);
                    }
                    OSourceMessagesController osourceMessagesController = this.controller;
                    DeletedMessage deletedMessage = deletedMessageFull.message;
                    osourceMessagesController.putLastTopicMessage(deletedMessage.dialogId, deletedMessage.topicId, messageObjectCreateWithEntities);
                }
            }
        }
        final ArrayList arrayList = new ArrayList(longSparseArray.size());
        for (int i = 0; i < longSparseArray.size(); i++) {
            arrayList.add(longSparseArray.valueAt(i));
        }
        final ArrayList arrayList2 = new ArrayList(longSparseArray2.size());
        for (int i2 = 0; i2 < longSparseArray2.size(); i2++) {
            arrayList2.add(longSparseArray2.valueAt(i2));
        }
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                DeletedDialogService.this.onLoadLastMessages0(arrayList, arrayList2);
            }
        });
    }

    public void onDialogDeleted(final long j) {
        try {
            final TLGen_Dialog dialog = this.controller.getMessagesControllerInternal().getDialog(j);
            if (dialog == null) {
                return;
            }
            this.controller.executeAsync(new Runnable() {
                @Override
                public final void run() {
                    DeletedDialogService.this.onOnDialogDeleted2(j, dialog);
                }
            }, "saveDeletedDialog");
        } catch (Throwable th) {
            OSourceLog.e("onDialogDeleted", th);
        }
    }

    public void updateDeletedDialogsFolder(ArrayList<Long> arrayList, int i) {
        if (arrayList == null || arrayList.isEmpty()) {
            return;
        }
        OSourceData.getDeletedDialogDao().updateDialogsFolder(this.controller.getUserId(), arrayList, i);
    }

    public synchronized void updateLastMessage(long j, long j2, TLRPC.Message message) {
        MessageObject messageObjectCreateWithEntities;
        try {
            MessageObject messageObject = this.controller.getLastMessages().get(j);
            if (messageObject == null || OSourceMessageUtils.compareMessages(messageObject.messageOwner, message) > 0) {
                messageObjectCreateWithEntities = createWithEntities(message, null, null);
                this.controller.getLastMessages().put(j, messageObjectCreateWithEntities);
            } else {
                messageObjectCreateWithEntities = null;
            }
            MessageObject lastTopicMessageCached = this.controller.getLastTopicMessageCached(j, j2);
            if (lastTopicMessageCached == null || OSourceMessageUtils.compareMessages(lastTopicMessageCached.messageOwner, message) > 0) {
                if (messageObjectCreateWithEntities == null) {
                    messageObjectCreateWithEntities = createWithEntities(message, null, null);
                }
                this.controller.putLastTopicMessage(j, j2, messageObjectCreateWithEntities);
            }
        } catch (Throwable th) {
            throw th;
        }
    }
}
