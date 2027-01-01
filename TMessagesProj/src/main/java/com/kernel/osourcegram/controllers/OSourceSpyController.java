package com.kernel.osourcegram.controllers;

import android.util.LruCache;
import com.exteragram.messenger.utils.chats.ChatUtils;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.entities.SpyLastSeen;
import com.kernel.osourcegram.database.entities.SpyMessageContentsRead;
import com.kernel.osourcegram.database.entities.SpyMessageRead;
import com.kernel.osourcegram.utils.OSourceLocalDatabaseUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;
import java.util.function.LongConsumer;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BaseController;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_stories;

public class OSourceSpyController extends BaseController {
    private static final OSourceSpyController[] Instance = new OSourceSpyController[16];
    private final LruCache<Long, Integer> onlineCache;

    public OSourceSpyController(int i) {
        super(i);
        this.onlineCache = new LruCache<>(1000);
    }

    public static OSourceSpyController getInstance(int i) {
        OSourceSpyController osourceSpyController;
        OSourceSpyController[] osourceSpyControllerArr = Instance;
        OSourceSpyController osourceSpyController2 = osourceSpyControllerArr[i];
        if (osourceSpyController2 != null) {
            return osourceSpyController2;
        }
        synchronized (OSourceSpyController.class) {
            try {
                osourceSpyController = osourceSpyControllerArr[i];
                if (osourceSpyController == null) {
                    osourceSpyController = new OSourceSpyController(i);
                    osourceSpyControllerArr[i] = osourceSpyController;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return osourceSpyController;
    }

    public static boolean isBadStatus(TLGen_UserStatus userStatus) {
        int i;
        return userStatus == null || (userStatus instanceof TLGen_UserStatus_userStatusRecently) || (userStatus instanceof TLGen_UserStatus_userStatusLastWeek) || (userStatus instanceof TLGen_UserStatus_userStatusLastMonth) || (i = userStatus.expires) == -1 || i == -100 || i == -101 || i == -102 || i == -1000 || i == -1001 || i == -1002;
    }
    public void onLoadLastSeen4(long j) {
        if (getLastSeen(j) != null) {
            updateInterfaces();
        }
    }
    public void onSaveOnlineActivity3(int i, long j) {
        if (j == 0 || !saveOnlineActivity(j, i)) {
            return;
        }
        updateInterfaces();
    }
    private final java.util.concurrent.atomic.AtomicBoolean interfacesUpdatePosted = new java.util.concurrent.atomic.AtomicBoolean();

    public void onUpdateInterfaces5() {
        interfacesUpdatePosted.set(false);
        NotificationCenter.getInstance(this.currentAccount).postNotificationName(NotificationCenter.updateInterfaces, Integer.valueOf(MessagesController.UPDATE_MASK_STATUS));
    }

    private void onMessageContentsReadInner(long j, String str) {
        int currentTime = getConnectionsManager().getCurrentTime();
        Iterator<Integer> itIterateThroughMessageIds = OSourceLocalDatabaseUtils.iterateThroughMessageIds(this.currentAccount, String.format(Locale.US, "SELECT mid FROM messages_v2 WHERE mid IN (%s) AND uid = %d", str, Long.valueOf(j)));
        while (itIterateThroughMessageIds.hasNext()) {
            Integer next = itIterateThroughMessageIds.next();
            final SpyMessageContentsRead spyMessageContentsRead = new SpyMessageContentsRead();
            spyMessageContentsRead.userId = getUserConfig().getClientUserId();
            spyMessageContentsRead.dialogId = j;
            spyMessageContentsRead.messageId = next.intValue();
            spyMessageContentsRead.entityCreateDate = currentTime;
            getOSourceMessagesController().executeForMessage(j, next.intValue(), new Runnable() {
                @Override
                public final void run() {
                    OSourceData.getSpyDao().insert(spyMessageContentsRead);
                }
            }, "saveMessageRead");
        }
    }

    private void onMessageReadInner(long j, String str) {
        int currentTime = getConnectionsManager().getCurrentTime();
        Iterator<Integer> itIterateThroughMessageIds = OSourceLocalDatabaseUtils.iterateThroughMessageIds(this.currentAccount, str);
        while (itIterateThroughMessageIds.hasNext()) {
            Integer next = itIterateThroughMessageIds.next();
            final SpyMessageRead spyMessageRead = new SpyMessageRead();
            spyMessageRead.userId = getUserConfig().getClientUserId();
            spyMessageRead.dialogId = j;
            spyMessageRead.messageId = next.intValue();
            spyMessageRead.entityCreateDate = currentTime;
            getOSourceMessagesController().executeForMessage(j, next.intValue(), new Runnable() {
                @Override
                public final void run() {
                    OSourceData.getSpyDao().insert(spyMessageRead);
                }
            }, "saveMessageRead");
        }
    }

    public Integer getLastSeen(long j) {
        if (!OSourceConfig.getSaveLocalOnline()) {
            return null;
        }
        Integer num = this.onlineCache.get(Long.valueOf(j));
        if (num != null && num.intValue() >= 1397411401) {
            return num;
        }
        SpyLastSeen lastSeen = OSourceData.getSpyDao().getLastSeen(j);
        if (lastSeen == null || lastSeen.lastSeenDate < 1397411401) {
            return null;
        }
        this.onlineCache.put(Long.valueOf(j), Integer.valueOf(lastSeen.lastSeenDate));
        return Integer.valueOf(lastSeen.lastSeenDate);
    }

    public Integer getLastSeenCached(long j) {
        if (OSourceConfig.getSaveLocalOnline()) {
            return this.onlineCache.get(Long.valueOf(j));
        }
        return null;
    }

    public SpyMessageContentsRead getMessageContentsRead(long j, int i) {
        if (OSourceConfig.getSaveReadDate()) {
            return OSourceData.getSpyDao().getMessageContentsRead(getUserConfig().getClientUserId(), j, i);
        }
        return null;
    }

    public SpyMessageRead getMessageRead(long j, int i) {
        if (OSourceConfig.getSaveReadDate()) {
            return OSourceData.getSpyDao().getMessageRead(getUserConfig().getClientUserId(), j, i);
        }
        return null;
    }

    public void loadLastSeen(final long j) {
        if (OSourceConfig.getSaveLocalOnline()) {
            Integer num = this.onlineCache.get(Long.valueOf(j));
            if (num == null || num.intValue() <= 1397411401) {
                ChatUtils.utilsQueue.postRunnable(new Runnable() {
                    @Override
                    public final void run() {
                        OSourceSpyController.this.onLoadLastSeen4(j);
                    }
                });
            }
        }
    }

    public void onEncryptedMessageRead(long j, int i) {
        if (OSourceConfig.getSaveReadDate()) {
            try {
                onMessageReadInner(j, String.format(Locale.US, "SELECT mid FROM messages_v2 WHERE uid = %d AND date <= %d AND read_state IN(0,2) AND out = 1", Long.valueOf(j), Integer.valueOf(i)));
            } catch (Throwable unused) {
            }
        }
    }

    public void onMessageContentsRead(long j, String str) {
        if (OSourceConfig.getSaveReadDate()) {
            try {
                onMessageContentsReadInner(j, str);
            } catch (Throwable unused) {
            }
        }
    }

    public void onMessageRead(long j, int i) {
        if (OSourceConfig.getSaveReadDate()) {
            try {
                onMessageReadInner(j, String.format(Locale.US, "SELECT mid FROM messages_v2 WHERE uid = %d AND mid > 0 AND mid <= %d AND read_state IN(0,2) AND out = 1", Long.valueOf(j), Integer.valueOf(i)));
            } catch (Throwable unused) {
            }
        }
    }

    public boolean saveOnlineActivity(long j, int i) {
        Integer lastSeen;
        if (OSourceConfig.getSaveLocalOnline() && j > 0 && UserConfig.getInstance(this.currentAccount).getClientUserId() != j) {
            int currentTime = getConnectionsManager().getCurrentTime();
            if (i < 1397411401 || i > currentTime || ((lastSeen = getLastSeen(j)) != null && lastSeen.intValue() <= currentTime && lastSeen.intValue() >= i)) {
                return false;
            }
            SpyLastSeen spyLastSeen = new SpyLastSeen();
            spyLastSeen.userId = j;
            spyLastSeen.lastSeenDate = i;
            // after a long sleep there are thousands of them: the updates do not wait for the disk
            ChatUtils.utilsQueue.postRunnable(() -> {
                try {
                    OSourceData.getSpyDao().insert(spyLastSeen);
                } catch (Exception e) {
                    com.kernel.osourcegram.utils.OSourceLog.e(e); // e.g. no space left
                }
            });
            MessagesController messagesController = MessagesController.getInstance(this.currentAccount);
            if (i >= currentTime - 30) {
                messagesController.onlinePrivacy.put(Long.valueOf(j), Integer.valueOf(i));
            }
            this.onlineCache.put(Long.valueOf(j), Integer.valueOf(i));
            TLGen_User user = messagesController.getUser(Long.valueOf(j));
            if (user != null && !user.bot && isBadStatus(user.status)) {
                return true;
            }
        }
        return false;
    }

    public boolean saveOnlineActivity(TLRPC.Message message) {
        TLGen_Peer peer;
        if (message == null || (message instanceof TLRPC.TL_messageEmpty) || message.from_scheduled || (peer = message.from_id) == null) {
            return false;
        }
        long j = peer.user_id;
        if (j == 0) {
            return false;
        }
        return saveOnlineActivity(j, message.date);
    }

    /* JADX WARN: Code restructure failed: missing block: B:28:0x0063, code lost:
    
        if (r4 == 0) goto L29;
     */
    /* JADX WARN: Code restructure failed: missing block: B:38:0x007e, code lost:
    
        if (r4 == 0) goto L39;
     */
    /* JADX WARN: Code restructure failed: missing block: B:45:0x008f, code lost:
    
        if (r4 == 0) goto L46;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public boolean saveOnlineActivity(TLGen_Update update, int i) {
        long peerDialogId;
        boolean zSaveOnlineActivity = false;
        if (OSourceConfig.getSaveLocalOnline() && update != null) {
            if (update instanceof TLGen_Update_updateNewMessage) {
                return saveOnlineActivity(((TLGen_Update_updateNewMessage) update).message);
            }
            if (update instanceof TLGen_Update_updateNewChannelMessage) {
                return saveOnlineActivity(((TLGen_Update_updateNewChannelMessage) update).message);
            }
            if (update instanceof TLGen_Update_updateReadMessagesContents) {
                TLGen_Update_updateReadMessagesContents tL_updateReadMessagesContents = (TLGen_Update_updateReadMessagesContents) update;
                int i2 = tL_updateReadMessagesContents.date;
                if (i2 != 0) {
                    i = i2;
                }
                final int date = i;
                ArrayList<Integer> arrayList = tL_updateReadMessagesContents.messages;
                int size = arrayList.size();
                int i3 = 0;
                while (i3 < size) {
                    Integer num = arrayList.get(i3);
                    i3++;
                    getMessagesStorage().resolveOSourceContentReadUser(num.intValue(), new LongConsumer() {
                        @Override
                        public final void accept(long j) {
                            OSourceSpyController.this.onSaveOnlineActivity3(date, j);
                        }
                    });
                }
                return false;
            }
            if (update instanceof TLGen_Update_updateReadHistoryOutbox) {
                TLGen_Peer peer = ((TLGen_Update_updateReadHistoryOutbox) update).peer;
                return peer != null && peer.user_id != 0 && i != 0 && saveOnlineActivity(peer.user_id, i);
            }
            if (update instanceof TLGen_Update_updateUserTyping) {
                peerDialogId = ((TLGen_Update_updateUserTyping) update).user_id;
            } else {
                if (update instanceof TLGen_Update_updateChatUserTyping) {
                    TLGen_Peer peer2 = ((TLGen_Update_updateChatUserTyping) update).from_id;
                    return peer2 != null && peer2.user_id != 0 && i != 0 && saveOnlineActivity(peer2.user_id, i);
                }
                if (update instanceof TLGen_Update_updateChannelUserTyping) {
                    TLGen_Peer peer3 = ((TLGen_Update_updateChannelUserTyping) update).from_id;
                    return peer3 != null && peer3.user_id != 0 && i != 0 && saveOnlineActivity(peer3.user_id, i);
                }
                if (update instanceof TLGen_Update_updateStory) {
                    TLGen_Update_updateStory tL_updateStory = (TLGen_Update_updateStory) update;
                    TLGen_Peer peer4 = tL_updateStory.peer;
                    return peer4 != null && peer4.user_id != 0 && tL_updateStory.story instanceof TL_stories.TL_storyItem && tL_updateStory.story.date != 0 && saveOnlineActivity(peer4.user_id, tL_updateStory.story.date);
                }
                if (update instanceof TLGen_Update_updateUserName) {
                    peerDialogId = ((TLGen_Update_updateUserName) update).user_id;
                    if (peerDialogId == 0) {
                        return false;
                    }
                } else if (update instanceof TLGen_Update_updateUserPhone) {
                    peerDialogId = ((TLGen_Update_updateUserPhone) update).user_id;
                    if (peerDialogId == 0) {
                        return false;
                    }
                } else if (update instanceof TLGen_Update_updateUserStatus) {
                    TLGen_Update_updateUserStatus tL_updateUserStatus = (TLGen_Update_updateUserStatus) update;
                    if (tL_updateUserStatus.user_id == 0 || isBadStatus(tL_updateUserStatus.status)) {
                        return false;
                    }
                    TLGen_UserStatus userStatus = tL_updateUserStatus.status;
                    if (!(userStatus instanceof TLGen_UserStatus_userStatusOnline)) {
                        i = userStatus.expires;
                    }
                    peerDialogId = tL_updateUserStatus.user_id;
                } else if (update instanceof TLGen_Update_updateNewStoryReaction) {
                    peerDialogId = DialogObject.getPeerDialogId(((TLGen_Update_updateNewStoryReaction) update).peer);
                    if (peerDialogId == 0 || getMessagesController().getUser(Long.valueOf(peerDialogId)) == null) {
                        return false;
                    }
                } else {
                    if (update instanceof TLGen_Update_updateGroupCallParticipants) {
                        ArrayList<TLGen_GroupCallParticipant> arrayList2 = ((TLGen_Update_updateGroupCallParticipants) update).participants;
                        int size2 = arrayList2.size();
                        int i4 = 0;
                        while (i4 < size2) {
                            TLGen_GroupCallParticipant groupCallParticipant = arrayList2.get(i4);
                            i4++;
                            TLGen_GroupCallParticipant groupCallParticipant2 = groupCallParticipant;
                            TLGen_Peer peer5 = groupCallParticipant2.peer;
                            if (peer5 != null) {
                                long j = peer5.user_id;
                                if (j != 0) {
                                    zSaveOnlineActivity |= saveOnlineActivity(j, Math.max(groupCallParticipant2.date, groupCallParticipant2.active_date));
                                }
                            }
                        }
                        return zSaveOnlineActivity;
                    }
                    i = 0;
                    peerDialogId = 0;
                }
            }
            if (i != 0 && peerDialogId != 0) {
                return saveOnlineActivity(peerDialogId, i);
            }
        }
        return false;
    }

    /** One redraw for everything that has changed since the previous one. */
    public void updateInterfaces() {
        if (!interfacesUpdatePosted.compareAndSet(false, true)) {
            return;
        }
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                OSourceSpyController.this.onUpdateInterfaces5();
            }
        }, 100);
    }
}
