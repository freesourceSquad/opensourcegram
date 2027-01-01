package com.kernel.osourcegram.utils.seq;

import java.util.ArrayList;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserConfig;

public class MessageSendWaiter extends SyncWaiter {
    private final ArrayList<Integer> alreadySent;
    private boolean baselineReady;
    private long dialogId;
    private final ArrayList<Integer> initialSendingIds;
    public int sendingId;
    private final ArrayList<Integer> sendingIds;

    public MessageSendWaiter(int i) {
        super(i);
        this.alreadySent = new ArrayList<>();
        this.initialSendingIds = new ArrayList<>();
        this.sendingIds = new ArrayList<>();
        this.notifications.add(Integer.valueOf(NotificationCenter.messageReceivedByServer));
        this.notifications.add(Integer.valueOf(NotificationCenter.messageSendError));
        this.notifications.add(Integer.valueOf(NotificationCenter.messagesDeleted));
    }

    private ArrayList<Integer> getNewSendingIds(ArrayList<Integer> arrayList) {
        ArrayList<Integer> arrayList2 = new ArrayList<>();
        synchronized (this) {
            try {
                int size = arrayList.size();
                int i = 0;
                int i2 = 0;
                while (i2 < size) {
                    Integer num = arrayList.get(i2);
                    i2++;
                    Integer num2 = num;
                    if (!this.initialSendingIds.contains(num2) && !arrayList2.contains(num2)) {
                        arrayList2.add(num2);
                    }
                }
                ArrayList<Integer> arrayList3 = this.alreadySent;
                int size2 = arrayList3.size();
                while (i < size2) {
                    Integer num3 = arrayList3.get(i);
                    i++;
                    Integer num4 = num3;
                    if (!this.initialSendingIds.contains(num4) && !arrayList2.contains(num4)) {
                        arrayList2.add(num4);
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return arrayList2;
    }

    private void markSent(int i) {
        synchronized (this) {
            try {
                if (this.sendingIds.isEmpty()) {
                    if (!this.alreadySent.contains(Integer.valueOf(i))) {
                        this.alreadySent.add(Integer.valueOf(i));
                    }
                    return;
                }
                this.sendingIds.remove(Integer.valueOf(i));
                boolean zIsEmpty = this.sendingIds.isEmpty();
                if (zIsEmpty) {
                    unsubscribe();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void setSendingIds(ArrayList<Integer> arrayList) {
        boolean zIsEmpty;
        synchronized (this) {
            try {
                this.sendingIds.clear();
                this.sendingIds.addAll(arrayList);
                int i = 0;
                this.sendingId = this.sendingIds.isEmpty() ? 0 : this.sendingIds.get(0).intValue();
                ArrayList<Integer> arrayList2 = this.alreadySent;
                int size = arrayList2.size();
                while (i < size) {
                    Integer num = arrayList2.get(i);
                    i++;
                    Integer num2 = num;
                    ArrayList<Integer> arrayList3 = this.sendingIds;
                    num2.intValue();
                    arrayList3.remove(num2);
                }
                zIsEmpty = this.sendingIds.isEmpty();
            } catch (Throwable th) {
                throw th;
            }
        }
        if (zIsEmpty) {
            unsubscribe();
        }
    }

    @Override
    public void didReceivedNotification(int i, int i2, Object... objArr) {
        int i3 = NotificationCenter.messageReceivedByServer;
        int i4 = 0;
        if (i == i3 || i == NotificationCenter.messageSendError) {
            if (i == i3 && objArr.length > 3) {
                long jLongValue = ((Number) objArr[3]).longValue();
                if (jLongValue != 0 && this.dialogId != 0 && Math.abs(jLongValue) != Math.abs(this.dialogId)) {
                    return;
                }
            }
            markSent(((Integer) objArr[0]).intValue());
            return;
        }
        if (i == NotificationCenter.messagesDeleted) {
            ArrayList arrayList = (ArrayList) objArr[0];
            long jLongValue2 = ((Number) objArr[1]).longValue();
            if (Math.abs(jLongValue2) == Math.abs(this.dialogId) || jLongValue2 == 0 || this.dialogId == 0) {
                int size = arrayList.size();
                while (i4 < size) {
                    Object obj = arrayList.get(i4);
                    i4++;
                    markSent(((Integer) obj).intValue());
                }
            }
        }
    }

    public void prepare(long j) {
        if (j == 0) {
            j = UserConfig.getInstance(this.currentAccount).getClientUserId();
        }
        this.dialogId = j;
        ArrayList<Integer> sendingMessageIds = SendMessagesHelper.getInstance(this.currentAccount).getSendingMessageIds(j);
        synchronized (this) {
            this.initialSendingIds.clear();
            this.initialSendingIds.addAll(sendingMessageIds);
            this.sendingIds.clear();
            this.alreadySent.clear();
            this.sendingId = 0;
            this.baselineReady = true;
        }
    }

    public void trySetSendingId(long j) {
        trySetSendingIds(j, 1);
    }

    public void trySetSendingIds(long j, int i) {
        ArrayList<Integer> arrayList;
        if (j == 0) {
            j = UserConfig.getInstance(this.currentAccount).getClientUserId();
        }
        this.dialogId = j;
        if (i <= 0) {
            unsubscribe();
            return;
        }
        synchronized (this) {
            try {
                if (!this.baselineReady) {
                    this.baselineReady = true;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        SendMessagesHelper sendMessagesHelper = SendMessagesHelper.getInstance(this.currentAccount);
        long jCurrentTimeMillis = System.currentTimeMillis();
        while (true) {
            try {
                arrayList = getNewSendingIds(sendMessagesHelper.getSendingMessageIds(j));
            } catch (Exception unused) {
                arrayList = new ArrayList<>();
            }
            if (arrayList.size() >= i) {
                setSendingIds(arrayList);
                return;
            } else {
                if (System.currentTimeMillis() - jCurrentTimeMillis > 3500) {
                    unsubscribe();
                    return;
                }
                try {
                    Thread.sleep(20L);
                } catch (InterruptedException unused2) {
                    Thread.currentThread().interrupt();
                    unsubscribe();
                    return;
                }
            }
        }
    }
}
