package com.kernel.osourcegram.utils.seq;

import android.text.TextUtils;
import java.util.ArrayList;
import org.telegram.messenger.NotificationCenter;

public class FileUploadWaiter extends SyncWaiter {
    private final ArrayList<Integer> alreadySent;
    private int messageId;
    private final String path;

    public FileUploadWaiter(int i, String str) {
        super(i);
        this.path = str;
        this.alreadySent = new ArrayList<>();
        this.notifications.add(Integer.valueOf(NotificationCenter.fileUploaded));
        this.notifications.add(Integer.valueOf(NotificationCenter.fileUploadFailed));
        this.notifications.add(Integer.valueOf(NotificationCenter.filePreparingFailed));
        this.notifications.add(Integer.valueOf(NotificationCenter.messageReceivedByServer));
    }

    private void process(String str) {
        if (TextUtils.isEmpty(this.path) || TextUtils.isEmpty(str)) {
            return;
        }
        if (this.path.contains(str) || str.endsWith(this.path)) {
            unsubscribe();
        }
    }

    @Override
    public void didReceivedNotification(int i, int i2, Object... objArr) {
        if (i == NotificationCenter.fileUploaded || i == NotificationCenter.fileUploadFailed) {
            process((String) objArr[0]);
            return;
        }
        if (i == NotificationCenter.filePreparingFailed) {
            process((String) objArr[1]);
            return;
        }
        if (i == NotificationCenter.messageReceivedByServer) {
            Integer num = (Integer) objArr[0];
            synchronized (this) {
                try {
                    int i3 = this.messageId;
                    if (i3 == 0) {
                        if (!this.alreadySent.contains(num)) {
                            this.alreadySent.add(num);
                        }
                    } else {
                        boolean z = i3 == num.intValue();
                        if (z) {
                            unsubscribe();
                        }
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    public void setMessageId(int i) {
        boolean z;
        synchronized (this) {
            try {
                this.messageId = i;
                z = i != 0 && this.alreadySent.contains(Integer.valueOf(i));
            } catch (Throwable th) {
                throw th;
            }
        }
        if (z) {
            unsubscribe();
        }
    }
}
