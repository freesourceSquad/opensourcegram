package com.kernel.osourcegram.utils.seq;

import android.text.TextUtils;
import org.telegram.tlgen.*;
import org.telegram.messenger.NotificationCenter;
import org.telegram.tgnet.TLRPC;

public class MediaUploadWaiter extends SyncWaiter {
    public volatile TLGen_InputFile inputFile;
    private final String path;

    public MediaUploadWaiter(int i, String str) {
        super(i);
        this.path = str;
        this.notifications.add(Integer.valueOf(NotificationCenter.fileUploaded));
        this.notifications.add(Integer.valueOf(NotificationCenter.fileUploadFailed));
    }

    @Override
    public void didReceivedNotification(int i, int i2, Object... objArr) {
        int i3 = NotificationCenter.fileUploaded;
        if ((i == i3 || i == NotificationCenter.fileUploadFailed) && TextUtils.equals(this.path, (String) objArr[0])) {
            if (i == i3) {
                this.inputFile = (TLGen_InputFile) objArr[1];
            }
            unsubscribe();
        }
    }
}
