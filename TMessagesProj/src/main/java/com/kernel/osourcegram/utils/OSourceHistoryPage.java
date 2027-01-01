package com.kernel.osourcegram.utils;

import android.util.SparseArray;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.dao.DeletedMessageDao;
import com.kernel.osourcegram.database.entities.DeletedMessage;
import com.kernel.osourcegram.database.entities.DeletedMessageFull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.jvm.internal.LongCompanionObject;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ChatActivity;

public final class OSourceHistoryPage {
    private int direction;
    public Pending newer;
    private Pending older;
    public final int originalLiveCount;
    private Pending source;
    private boolean split;

    public static final class Pending {
        private final int account;
        private Object[] args;
        private final long dialogId;
        private final boolean forward;
        private final ArrayList<MessageObject> live;
        private final Source merged;
        private final int originalLiveCount;
        private final Source primary;
        private final boolean secret;
        private boolean terminalCacheEnd;
        private boolean terminalEnd;
        private final long topicId;

        private Pending(int i, long j, long j2, boolean z, boolean z2, ArrayList<MessageObject> arrayList, Source source, Source source2, int i2) {
            this.account = i;
            this.dialogId = j;
            this.topicId = j2;
            this.secret = z;
            this.forward = z2;
            this.live = arrayList;
            this.primary = source;
            this.merged = source2;
            this.originalLiveCount = i2;
        }
        public int onRead0(MessageObject messageObject, MessageObject messageObject2) {
            return (this.forward ? -1 : 1) * OSourceHistoryHook.compareMessages(messageObject, messageObject2, this.secret);
        }
        public int onRead1(MessageObject messageObject, MessageObject messageObject2) {
            return OSourceHistoryHook.compareMessages(messageObject, messageObject2, this.secret);
        }
        public Result read(TLGen_messages_Messages messages_messages, SparseArray<MessageObject>[] sparseArrayArr, int i) {
            Source source = this.primary;
            List<DeletedMessageFull> listLoad = source == null ? Collections.EMPTY_LIST : source.load(this.account);
            Source source2 = this.merged;
            List<DeletedMessageFull> listLoad2 = source2 == null ? Collections.EMPTY_LIST : source2.load(this.account);
            ArrayList arrayList = new ArrayList(listLoad);
            arrayList.addAll(listLoad2);
            ArrayList arrayList2 = new ArrayList(this.live);
            OSourceHistoryHook.appendDeletedMessages(this.account, arrayList2, messages_messages, sparseArrayArr, arrayList, this.secret);
            arrayList2.sort(new Comparator() {
                @Override
                public final int compare(Object obj, Object obj2) {
                    return Pending.this.onRead0((MessageObject) obj, (MessageObject) obj2);
                }
            });
            int iMin = Math.min(i, arrayList2.size());
            if (iMin > 0) {
                MessageObject messageObject = (MessageObject) arrayList2.get(iMin - 1);
                while (iMin < arrayList2.size() && iMin < i + 10 && messageObject.getGroupId() != 0 && ((MessageObject) arrayList2.get(iMin)).getDialogId() == messageObject.getDialogId() && ((MessageObject) arrayList2.get(iMin)).getGroupId() == messageObject.getGroupId()) {
                    iMin++;
                }
            }
            MessageObject messageObject2 = iMin < arrayList2.size() ? (MessageObject) arrayList2.get(iMin - 1) : null;
            Iterator it = java.util.Arrays.asList(listLoad, listLoad2).iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                List list = (List) it.next();
                if (list.size() >= 120) {
                    DeletedMessage deletedMessage = ((DeletedMessageFull) list.get(list.size() - 1)).message;
                    MessageObject messageObjectPosition = OSourceHistoryPage.position(this.account, deletedMessage.dialogId, deletedMessage.messageId, deletedMessage.date);
                    if (messageObject2 == null || (this.forward ? -1 : 1) * OSourceHistoryHook.compareMessages(messageObjectPosition, messageObject2, this.secret) < 0) {
                        messageObject2 = messageObjectPosition;
                    }
                }
            }
            while (iMin > 0 && messageObject2 != null) {
                if ((this.forward ? -1 : 1) * OSourceHistoryHook.compareMessages((MessageObject) arrayList2.get(iMin - 1), messageObject2, this.secret) <= 0) {
                    break;
                }
                iMin--;
            }
            ArrayList arrayList3 = new ArrayList();
            ArrayList<MessageObject> arrayList4 = this.live;
            int size = arrayList4.size();
            int i2 = 0;
            while (i2 < size) {
                MessageObject messageObject3 = arrayList4.get(i2);
                i2++;
                MessageObject messageObject4 = messageObject3;
                if (messageObject2 != null) {
                    if ((this.forward ? -1 : 1) * OSourceHistoryHook.compareMessages(messageObject4, messageObject2, this.secret) > 0) {
                        arrayList3.add(messageObject4);
                    }
                }
            }
            Source source3 = this.primary;
            Source sourceAdvance = source3 == null ? null : source3.advance(listLoad, messageObject2, this.secret, this.forward);
            Source source4 = this.merged;
            Source sourceAdvance2 = source4 == null ? null : source4.advance(listLoad2, messageObject2, this.secret, this.forward);
            ArrayList arrayList5 = new ArrayList(arrayList2.subList(0, iMin));
            arrayList5.sort(new Comparator() {
                @Override
                public final int compare(Object obj, Object obj2) {
                    return Pending.this.onRead1((MessageObject) obj, (MessageObject) obj2);
                }
            });
            return new Result(arrayList5, (arrayList3.isEmpty() && sourceAdvance == null && sourceAdvance2 == null) ? null : new Pending(this.account, this.dialogId, this.topicId, this.secret, this.forward, arrayList3, sourceAdvance, sourceAdvance2, this.originalLiveCount));
        }
    }

    public static final class Result {
        final ArrayList<MessageObject> messages;
        final Pending next;

        public Result(ArrayList<MessageObject> arrayList, Pending pending) {
            this.messages = arrayList;
            this.next = pending;
        }
    }

    public static final class Source {
        final boolean ascending;
        final boolean byDate;
        final int cursorDate;
        final long cursorFakeId;
        final int cursorId;
        final long dialogId;
        final int endDate;
        final int endId;
        final boolean hasCursor;
        final int startDate;
        final int startId;
        final long topicId;

        public Source(long j, long j2, int i, int i2, int i3, int i4, boolean z, boolean z2, MessageObject messageObject, boolean z3) {
            this(j, j2, i, i2, i3, i4, z, z2, messageObject != null, messageObject == null ? 0 : messageObject.getId(), messageObject != null ? messageObject.messageOwner.date : 0, z3 ? 0L : LongCompanionObject.MAX_VALUE);
        }

        public Source(long j, long j2, int i, int i2, int i3, int i4, boolean z, boolean z2, boolean z3, int i5, int i6, long j3) {
            this.dialogId = j;
            this.topicId = j2;
            this.startId = i;
            this.endId = i2;
            this.startDate = i3;
            this.endDate = i4;
            this.byDate = z;
            this.ascending = z2;
            this.hasCursor = z3;
            this.cursorId = i5;
            this.cursorDate = i6;
            this.cursorFakeId = j3;
        }

        public Source advance(List<DeletedMessageFull> list, MessageObject messageObject, boolean z, boolean z2) {
            int iCompare;
            int iCompare2;
            DeletedMessageFull deletedMessageFull = null;
            for (DeletedMessageFull deletedMessageFull2 : list) {
                DeletedMessage deletedMessage = deletedMessageFull2.message;
                if (messageObject == null) {
                    iCompare2 = 0;
                } else if (z) {
                    iCompare2 = Integer.compare(deletedMessage.messageId, messageObject.getId());
                } else {
                    iCompare2 = ((this.dialogId != messageObject.getDialogId() || MessageObject.isEphemeralMessageId(messageObject.getId())) && (iCompare = Integer.compare(messageObject.messageOwner.date, deletedMessage.date)) != 0) ? iCompare : Integer.compare(messageObject.getId(), deletedMessage.messageId);
                }
                if ((z2 ? -1 : 1) * iCompare2 > 0) {
                    break;
                }
                deletedMessageFull = deletedMessageFull2;
            }
            if (deletedMessageFull == null) {
                if (list.isEmpty()) {
                    return null;
                }
                return this;
            }
            if (deletedMessageFull == list.get(list.size() - 1) && list.size() < 120) {
                return null;
            }
            long j = this.dialogId;
            long j2 = this.topicId;
            int i = this.startId;
            int i2 = this.endId;
            int i3 = this.startDate;
            int i4 = this.endDate;
            boolean z3 = this.byDate;
            boolean z4 = this.ascending;
            DeletedMessage deletedMessage2 = deletedMessageFull.message;
            return new Source(j, j2, i, i2, i3, i4, z3, z4, true, deletedMessage2.messageId, deletedMessage2.date, deletedMessage2.fakeId);
        }

        public List<DeletedMessageFull> load(int i) {
            DeletedMessageDao deletedMessageDao = OSourceData.getDeletedMessageDao();
            long userId = OSourceMessagesController.getInstance(i).getUserId();
            long j = this.dialogId;
            long j2 = this.topicId;
            return deletedMessageDao.getHistoryPage(userId, j, j2 == 0 ? null : Long.valueOf(j2), this.startId, this.endId, this.startDate, this.endDate, this.byDate, this.ascending, this.hasCursor, this.cursorId, this.cursorDate, this.cursorFakeId);
        }
    }

    public static void $r8$lambda$Xs1ur2WrxBUiHNGgbS5bKMoxE1w(int i, ChatActivity chatActivity, int i2, int i3, Pending pending, int i4, Object[] objArr) {
        if (OSourceHistoryHook.getActivity(i) == chatActivity && chatActivity.osourceHistoryPending[i2][i3] == pending) {
            NotificationCenter.getInstance(i4).postNotificationName(NotificationCenter.messagesDidLoad, objArr);
        }
    }

    public static void $r8$lambda$kn3nVmUJx9Vo5pj9f7SFwhroYjQ(final int i, final ChatActivity chatActivity, final int i2, final int i3, final Pending pending, final int i4, TLGen_messages_Messages_messages tL_messages_messages, Result result, int i5, int i6, OSourceHistoryPage osourceHistoryPage, long j, int i7, long j2) {
        if (OSourceHistoryHook.getActivity(i) == chatActivity && chatActivity.osourceHistoryPending[i2][i3] == pending) {
            MessagesController messagesController = MessagesController.getInstance(i4);
            messagesController.putUsers(tL_messages_messages.users, true);
            messagesController.putChats(tL_messages_messages.chats, true);
            final Object[] objArr = (Object[]) pending.args.clone();
            objArr[2] = result.messages;
            objArr[4] = 0;
            objArr[6] = 0;
            objArr[8] = Integer.valueOf(i5);
            objArr[11] = Integer.valueOf(i6);
            objArr[15] = osourceHistoryPage;
            Runnable runnable = new Runnable() {
                @Override
                public final void run() {
                    OSourceHistoryPage.$r8$lambda$Xs1ur2WrxBUiHNGgbS5bKMoxE1w(i, chatActivity, i2, i3, pending, i4, objArr);
                }
            };
            if (pending.secret) {
                runnable.run();
            } else {
                MediaDataController.getInstance(i4).loadReplyMessagesForMessages(result.messages, j, i7, j2, runnable, i, null);
            }
        }
    }
    public static void m2739$r8$lambda$wlazlWDhhKo5fFgoIxICwDX2go(final Pending pending, final ChatActivity chatActivity, final int i, final int i2, final int i3, final int i4, final int i5, final int i6, final long j, final int i7, final long j2) {
        final TLGen_messages_Messages_messages tL_messages_messages = new TLGen_messages_Messages_messages();
        final Result result = pending.read(tL_messages_messages, chatActivity.messagesDict, 120);
        final OSourceHistoryPage osourceHistoryPage = new OSourceHistoryPage(pending.originalLiveCount);
        osourceHistoryPage.source = pending;
        if (pending.forward) {
            osourceHistoryPage.newer = result.next;
        } else {
            osourceHistoryPage.older = result.next;
        }
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                OSourceHistoryPage.$r8$lambda$kn3nVmUJx9Vo5pj9f7SFwhroYjQ(i, chatActivity, i2, i3, pending, i4, tL_messages_messages, result, i5, i6, osourceHistoryPage, j, i7, j2);
            }
        });
    }

    private OSourceHistoryPage(int i) {
        this.originalLiveCount = i;
    }

    /**
     * Merges a loaded page of the history with the deleted messages of the same range. What does not fit into
     * the page stays in {@link #older} and {@link #newer} until the chat asks for more.
     *
     * @param loadType the type of messages.getHistory request: 1 loads newer messages, 2-4 load around {@code aroundId}
     */
    public static OSourceHistoryPage create(int account, ArrayList<MessageObject> objects, TLGen_messages_Messages res, SparseArray<MessageObject>[] loaded, int startId, int endId, int startDate, int endDate, long dialogId, long topicId, final boolean secret, long mergedDialogId, int loadType, int aroundId) {
        int liveCount = 0;
        for (int i = 0; i < objects.size(); i++) {
            if (!OSourceMessageUtils.isOSourceDeleted(objects.get(i))) {
                liveCount++;
            }
        }
        final OSourceHistoryPage page = new OSourceHistoryPage(liveCount);

        MessageObject center = null;
        if (aroundId != 0 && (loadType == 2 || loadType == 3 || loadType == 4)) {
            for (int i = 0; i < objects.size(); i++) {
                final MessageObject object = objects.get(i);
                if (center == null || Math.abs((long) object.getId() - aroundId) < Math.abs((long) center.getId() - aroundId)) {
                    center = object;
                }
            }
            if (center != null && center.getId() != aroundId) {
                final Integer date = OSourceData.getDeletedMessageDao().getMessageDate(OSourceMessagesController.getInstance(account).getUserId(), dialogId, aroundId);
                center = position(account, dialogId, aroundId, date == null ? center.messageOwner.date : date);
            }
        }
        page.split = center != null;
        page.direction = loadType == 1 ? 1 : 0;

        final ArrayList<MessageObject> source = new ArrayList<>(objects);
        objects.clear();
        for (int direction = 0; direction < 2; direction++) {
            final boolean forward = direction == 1;
            if (center == null && direction != page.direction) {
                continue;
            }
            final ArrayList<MessageObject> live = new ArrayList<>();
            for (int i = 0; i < source.size(); i++) {
                final MessageObject object = source.get(i);
                if (center == null || (OSourceHistoryHook.compareMessages(object, center, secret) < 0) == forward) {
                    live.add(object);
                }
            }
            final Source primary = new Source(dialogId, topicId, startId, endId, 0, 0, false, secret != forward, center, forward);
            final Source merged = mergedDialogId != 0 && startDate != 0 ? new Source(mergedDialogId, 0L, Integer.MIN_VALUE, Integer.MAX_VALUE, startDate, endDate, true, forward, center, forward) : null;
            final Pending pending = new Pending(account, dialogId, topicId, secret, forward, live, primary, merged, liveCount);
            final int limit = center == null ? 120 : forward ? 120 - objects.size() : 60;
            final Result result = pending.read(res, loaded, limit);
            objects.addAll(result.messages);
            if (forward) {
                page.newer = result.next;
            } else {
                page.older = result.next;
            }
        }
        objects.sort((a, b) -> OSourceHistoryHook.compareMessages(a, b, secret));
        return page;
    }

    public static boolean loadNext(final int i, final long j, final int i2, final int i3, final long j2, final int i4, final int i5) {
        final ChatActivity activity;
        final int i6;
        if (i3 == 0 && ((i4 == 0 || i4 == 1) && (activity = OSourceHistoryHook.getActivity(i2)) != null && activity.getCurrentAccount() == i && activity.getChatMode() == i3)) {
            if (j == activity.getDialogId()) {
                i6 = 0;
            } else {
                i6 = j == activity.getMergeDialogId() ? 1 : -1;
            }
            if (i6 >= 0 && (i6 != 0 || j2 == activity.getTopicId())) {
                final int i7 = i4 == 1 ? 1 : 0;
                final Pending pending = activity.osourceHistoryPending[i6][i7];
                if (pending != null) {
                    if (pending.topicId == (i6 == 1 ? 0L : activity.getOSourceDeletedMessagesTopicId()) && !activity.willClearMessagesOnLoad(i5)) {
                        if (OSourceConfig.getDisableHook()) {
                            activity.osourceHistoryPending[i6][i7] = null;
                            return false;
                        }
                        Utilities.stageQueue.postRunnable(new Runnable() {
                            @Override
                            public final void run() {
                                OSourceHistoryPage.m2739$r8$lambda$wlazlWDhhKo5fFgoIxICwDX2go(pending, activity, i2, i6, i7, i, i4, i5, j, i3, j2);
                            }
                        });
                        return true;
                    }
                }
            }
        }
        return false;
    }
    public static MessageObject position(int i, long j, int i2, int i3) {
        TLRPC.TL_message tL_message = new TLRPC.TL_message();
        tL_message.dialog_id = j;
        tL_message.id = i2;
        tL_message.date = i3;
        tL_message.message = "";
        return new MessageObject(i, tL_message, false, false);
    }

    /** Keeps the rest of the page in the chat and hides the "end reached" flags until that rest is shown. */
    public void apply(ChatActivity chatActivity, Object[] args, int index, boolean[] endReached, boolean[] cacheEndReached, boolean[] forwardEndReached) {
        if (this.source != null) {
            if (this.source.forward) {
                forwardEndReached[index] = this.source.terminalEnd;
            } else {
                endReached[index] = this.source.terminalEnd;
                cacheEndReached[index] = this.source.terminalCacheEnd;
            }
        }
        for (int side = 0; side < 2; side++) {
            final boolean affected = this.source != null ? side == (this.source.forward ? 1 : 0) : this.split || side == this.direction;
            if (!affected) {
                continue;
            }
            final Pending pending = side == 0 ? this.older : this.newer;
            chatActivity.osourceHistoryPending[index][side] = pending;
            if (pending == null) {
                continue;
            }
            pending.args = args.clone();
            pending.args[2] = null;
            pending.args[15] = null;
            final boolean[] end = side == 0 ? endReached : forwardEndReached;
            pending.terminalEnd = end[index];
            pending.terminalCacheEnd = cacheEndReached[index];
            end[index] = false;
        }
    }
}
