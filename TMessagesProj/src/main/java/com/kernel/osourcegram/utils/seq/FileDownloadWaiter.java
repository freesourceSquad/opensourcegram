package com.kernel.osourcegram.utils.seq;

import android.text.TextUtils;
import com.kernel.osourcegram.utils.OSourceMessageUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;

public class FileDownloadWaiter extends SyncWaiter {
    private final ArrayList<MessageObject> messages;
    public final Object messagesLock;

    public FileDownloadWaiter(int i, ArrayList<MessageObject> arrayList) {
        super(i);
        this.messagesLock = new Object();
        this.messages = arrayList;
        this.notifications.add(Integer.valueOf(NotificationCenter.fileLoaded));
        this.notifications.add(Integer.valueOf(NotificationCenter.fileLoadFailed));
        this.notifications.add(Integer.valueOf(NotificationCenter.httpFileDidLoad));
        this.notifications.add(Integer.valueOf(NotificationCenter.httpFileDidFailedLoad));
    }
    public void onDidReceivedNotification0(String str, File file) {
        if (TextUtils.isEmpty(str)) {
            return;
        }
        synchronized (this.messagesLock) {
            try {
                Iterator<MessageObject> it = this.messages.iterator();
                while (it.hasNext()) {
                    MessageObject next = it.next();
                    ArrayList arrayList = new ArrayList();
                    TLRPC.Document document = next.getDocument();
                    TLRPC.Photo photo = MessageObject.getPhoto(next.messageOwner);
                    TLObject media = OSourceMessageUtils.getMedia(next.messageOwner);
                    arrayList.add(next.getDocumentName());
                    arrayList.add(FileLoader.getAttachFileName(document));
                    arrayList.add(FileLoader.getAttachFileName(photo));
                    arrayList.add(next.messageOwner.attachPath);
                    FileLoader fileLoader = FileLoader.getInstance(this.currentAccount);
                    if (document != null) {
                        arrayList.add(fileLoader.getPathToAttach(document).toString());
                        arrayList.add(fileLoader.getPathToAttach(document, true).toString());
                    }
                    if (photo != null) {
                        arrayList.add(fileLoader.getPathToAttach(photo).toString());
                        arrayList.add(fileLoader.getPathToAttach(photo, true).toString());
                    }
                    if (media != null) {
                        arrayList.add(fileLoader.getPathToAttach(media).toString());
                    }
                    int size = arrayList.size();
                    int i = 0;
                    while (i < size) {
                        Object obj = arrayList.get(i);
                        i++;
                        String str2 = (String) obj;
                        if (!TextUtils.isEmpty(str2) && !str2.endsWith("/cache") && str2.contains(str)) {
                            if (file != null && file.isFile()) {
                                if (!file.getName().equals(str + ".enc")) {
                                    next.messageOwner.attachPath = file.getAbsolutePath();
                                }
                            }
                            it.remove();
                            break;
                        }
                    }
                }
                if (this.messages.isEmpty()) {
                    unsubscribe();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override
    public void didReceivedNotification(int i, int i2, Object... objArr) {
        final File file;
        int i3 = NotificationCenter.fileLoaded;
        if (i == i3 || i == NotificationCenter.httpFileDidLoad || i == NotificationCenter.fileLoadFailed || i == NotificationCenter.httpFileDidFailedLoad) {
            final String str = (String) objArr[0];
            if (i != i3 || objArr.length <= 1) {
                file = null;
            } else {
                Object obj = objArr[1];
                if (obj instanceof File) {
                    file = (File) obj;
                } else {
                    file = null;
                }
            }
            Utilities.globalQueue.postRunnable(new Runnable() {
                @Override
                public final void run() {
                    FileDownloadWaiter.this.onDidReceivedNotification0(str, file);
                }
            });
        }
    }
}
