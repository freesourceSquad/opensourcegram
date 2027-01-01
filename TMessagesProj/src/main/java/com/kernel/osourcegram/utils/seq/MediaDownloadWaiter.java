package com.kernel.osourcegram.utils.seq;

import android.text.TextUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import org.telegram.messenger.NotificationCenter;

public class MediaDownloadWaiter extends SyncWaiter {
    private final ArrayList<String> fileNames;

    public MediaDownloadWaiter(int i, Collection<String> collection) {
        super(i);
        this.fileNames = new ArrayList<>(collection);
        this.notifications.add(Integer.valueOf(NotificationCenter.fileLoaded));
        this.notifications.add(Integer.valueOf(NotificationCenter.fileLoadFailed));
    }

    private void process(String str) {
        if (TextUtils.isEmpty(str)) {
            return;
        }
        synchronized (this.fileNames) {
            try {
                Iterator<String> it = this.fileNames.iterator();
                while (it.hasNext()) {
                    if (TextUtils.equals(str, it.next())) {
                        it.remove();
                        break;
                    }
                }
                if (this.fileNames.isEmpty()) {
                    unsubscribe();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override
    public void didReceivedNotification(int i, int i2, Object... objArr) {
        if (i == NotificationCenter.fileLoaded || i == NotificationCenter.fileLoadFailed) {
            process((String) objArr[0]);
        }
    }
}
