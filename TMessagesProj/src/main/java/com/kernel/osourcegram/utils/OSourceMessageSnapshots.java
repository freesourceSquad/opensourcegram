package com.kernel.osourcegram.utils;

import androidx.collection.LongSparseArray;
import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.controllers.messages.SaveMessageRequest;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.NotificationsController;
import org.telegram.tgnet.TLRPC;

public abstract class OSourceMessageSnapshots {
    public static final OSourceDeletionRegistry<SaveMessageRequest> deletions = new OSourceDeletionRegistry<>(new LongSupplier() {
        @Override
        public final long getAsLong() {
            return OSourceMessageSnapshots.$r8$lambda$loIPyG8Thk463wYZON4Pgm2UAFw();
        }
    }, 604800000);
    public static void m2754$r8$lambda$Ehjdc1cnVhmlaE1GSoLk05CvhA(final int i, long j, final int i2, SaveMessageRequest saveMessageRequest, final int i3, boolean z, SaveMessageRequest saveMessageRequest2) {
        if (deletions.suppressServer(i, j, i2)) {
            return;
        }
        if (saveMessageRequest == null) {
            saveMessageRequest = saveMessageRequest2;
        }
        if (saveMessageRequest != null) {
            saveDeleted(i, saveMessageRequest, i3);
        } else if (z) {
            NotificationsController.getInstance(i).loadOSourceSnapshot(j, i2, new Consumer() {
                @Override
                public final void accept(Object obj) {
                    OSourceMessageSnapshots.m2755$r8$lambda$N5ljkYMWATBa5FptjpCJIiwRNc(i, i2, i3, (SaveMessageRequest) obj);
                }
            });
        }
    }
    public static void m2755$r8$lambda$N5ljkYMWATBa5FptjpCJIiwRNc(int i, int i2, int i3, SaveMessageRequest saveMessageRequest) {
        if (saveMessageRequest == null || deletions.suppressServer(i, saveMessageRequest.getDialogId(), i2)) {
            return;
        }
        saveDeleted(i, saveMessageRequest, i3);
    }

    public static void $r8$lambda$RSBmEXQdGHdI5WyhS9lW2V3Pf4g(ArrayList arrayList, int i, long j, ArrayList arrayList2) {
        int size = arrayList.size();
        int i2 = 0;
        while (i2 < size) {
            Object obj = arrayList.get(i2);
            i2++;
            deleteLocalInternal(i, j, ((Integer) obj).intValue());
        }
        LongSparseArray<ArrayList<Integer>> messageIdsByRandomIdsInternal = OSourceLocalDatabaseUtils.getMessageIdsByRandomIdsInternal(i, arrayList2);
        for (int i3 = 0; i3 < messageIdsByRandomIdsInternal.size(); i3++) {
            ArrayList<Integer> arrayListValueAt = messageIdsByRandomIdsInternal.valueAt(i3);
            int size2 = arrayListValueAt.size();
            int i4 = 0;
            while (i4 < size2) {
                Integer num = arrayListValueAt.get(i4);
                i4++;
                deleteLocalInternal(i, messageIdsByRandomIdsInternal.keyAt(i3), num.intValue());
            }
        }
    }

    public static long $r8$lambda$loIPyG8Thk463wYZON4Pgm2UAFw() {
        return System.nanoTime() / 1000000;
    }

    private static final java.util.HashMap<Integer, LongSparseArray<ArrayList<Integer>>> pendingNotifications = new java.util.HashMap<>();

    /** The chat hears of all the messages deleted by now at once: after a long sleep there are hundreds of them. */
    private static void notifyDeleted(int account, long dialogId, int messageId) {
        synchronized (pendingNotifications) {
            LongSparseArray<ArrayList<Integer>> byDialog = pendingNotifications.get(account);
            final boolean posted = byDialog != null;
            if (!posted) {
                pendingNotifications.put(account, byDialog = new LongSparseArray<>());
            }
            ArrayList<Integer> ids = byDialog.get(dialogId);
            if (ids == null) {
                byDialog.put(dialogId, ids = new ArrayList<>());
            }
            ids.add(messageId);
            if (posted) {
                return;
            }
        }
        AndroidUtilities.runOnUIThread(() -> {
            final LongSparseArray<ArrayList<Integer>> byDialog;
            synchronized (pendingNotifications) {
                byDialog = pendingNotifications.remove(account);
            }
            for (int a = 0; byDialog != null && a < byDialog.size(); a++) {
                NotificationCenter.getInstance(account).postNotificationName(OSourceConstants.MESSAGES_DELETED_NOTIFICATION, (Long) byDialog.keyAt(a), byDialog.valueAt(a));
            }
        });
    }

    public static void deleteLocal(final int i, final long j, ArrayList<Integer> arrayList, ArrayList<Long> arrayList2, boolean z) {
        ArrayList arrayList3 = arrayList == null ? new ArrayList() : new ArrayList(arrayList);
        ArrayList arrayList4 = arrayList2 == null ? new ArrayList() : new ArrayList(arrayList2);
        if (z) {
            final ArrayList arrayList5 = arrayList4;
            final ArrayList arrayList6 = arrayList3;
            MessagesStorage.getInstance(i).getStorageQueue().postRunnable(new Runnable() {
                @Override
                public final void run() {
                    OSourceMessageSnapshots.$r8$lambda$RSBmEXQdGHdI5WyhS9lW2V3Pf4g(arrayList6, i, j, arrayList5);
                }
            });
        } else {
            int size = arrayList3.size();
            int i2 = 0;
            while (i2 < size) {
                Object obj = arrayList3.get(i2);
                i2++;
                deletions.remove(new OSourceMessageKey(i, j, ((Integer) obj).intValue()));
            }
        }
    }

    public static void deleteLocalInternal(int i, long j, int i2) {
        int i3;
        OSourceMessageKey osourceMessageKey = new OSourceMessageKey(i, j, i2);
        OSourceDeletionRegistry<SaveMessageRequest> osourceDeletionRegistry = deletions;
        OSourceDeletionRegistry.Deletion<SaveMessageRequest> deletionTakeLocal = osourceDeletionRegistry.takeLocal(osourceMessageKey);
        if (deletionTakeLocal == null) {
            i3 = i2;
            SaveMessageRequest saveMessageRequestLoadOSourceSnapshotInternal = MessagesStorage.getInstance(i).loadOSourceSnapshotInternal(j, i3, 0L);
            if (saveMessageRequestLoadOSourceSnapshotInternal == null) {
                return;
            } else {
                deletionTakeLocal = osourceDeletionRegistry.takeLocalOrRegister(new OSourceMessageKey(i, saveMessageRequestLoadOSourceSnapshotInternal.getDialogId(), i3), (saveMessageRequestLoadOSourceSnapshotInternal.getMessage().peer_id == null || saveMessageRequestLoadOSourceSnapshotInternal.getMessage().peer_id.channel_id == 0) ? false : true, saveMessageRequestLoadOSourceSnapshotInternal);
            }
        } else {
            i3 = i2;
        }
        if (deletionTakeLocal.first()) {
            if (deletionTakeLocal.intent() == OSourceDeletionRegistry.Intent.PURGE) {
                OSourceMessagesController.getInstance(i).purgeMessage(deletionTakeLocal.key().dialogId(), i3);
            } else if (deletionTakeLocal.snapshot() != null) {
                saveDeleted(i, deletionTakeLocal.snapshot(), 0);
            }
        }
    }

    public static void deleteServer(final int i, final long j, final int i2, final SaveMessageRequest saveMessageRequest, final int i3, final boolean z) {
        MessagesStorage.getInstance(i).loadOSourceSnapshot(j, i2, 0L, new Consumer() {
            @Override
            public final void accept(Object obj) {
                OSourceMessageSnapshots.m2754$r8$lambda$Ehjdc1cnVhmlaE1GSoLk05CvhA(i, j, i2, saveMessageRequest, i3, z, (SaveMessageRequest) obj);
            }
        });
    }

    public static void registerDeletion(int i, TLRPC.Message message, long j, int i2, boolean z) {
        SaveMessageRequest saveMessageRequest;
        if (z) {
            saveMessageRequest = null;
        } else {
            TLRPC.Message messageCopyMessage = OSourceMessageSnapshot.copyMessage(message);
            if (messageCopyMessage == null) {
                return;
            }
            messageCopyMessage.id = i2;
            messageCopyMessage.dialog_id = j;
            saveMessageRequest = new SaveMessageRequest(i, messageCopyMessage);
        }
        OSourceDeletionRegistry<SaveMessageRequest> osourceDeletionRegistry = deletions;
        OSourceMessageKey osourceMessageKey = new OSourceMessageKey(i, j, i2);
        TLGen_Peer peer = message.peer_id;
        osourceDeletionRegistry.register(osourceMessageKey, (peer == null || peer.channel_id == 0) ? false : true, z ? OSourceDeletionRegistry.Intent.PURGE : OSourceDeletionRegistry.Intent.SAVE, saveMessageRequest);
    }

    private static void saveDeleted(final int i, final SaveMessageRequest saveMessageRequest, int i2) {
        saveMessageRequest.setRequestCatchTime(i2);
        OSourceMessagesController.getInstance(i).onMessageDeleted(saveMessageRequest);
        notifyDeleted(i, saveMessageRequest.getDialogId(), saveMessageRequest.getMessageId());
    }
}
