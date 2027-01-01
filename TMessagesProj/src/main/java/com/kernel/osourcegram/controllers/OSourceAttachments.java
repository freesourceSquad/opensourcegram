package com.kernel.osourcegram.controllers;

import com.kernel.osourcegram.utils.OSourceLog;
import android.text.TextUtils;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.controllers.messages.SaveMessageRequest;
import com.kernel.osourcegram.utils.OSourceFileUtils;
import com.kernel.osourcegram.utils.OSourceMessageUtils;
import com.kernel.osourcegram.utils.seq.OSourceSequentialUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import org.telegram.tlgen.*;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BaseController;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.secretmedia.EncryptedFileInputStream;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;

public class OSourceAttachments extends BaseController {
    private static final OSourceAttachments[] Instance = new OSourceAttachments[16];

    public OSourceAttachments(int i) {
        super(i);
    }

    private File copyFile(File file, File file2, boolean z) {
        File file3 = new File("/");
        boolean zMoveOrCopyFile = false;
        if (!file.exists() || file.isDirectory()) {
            return tryEncrypted(file, file2, false);
        }
        try {
            zMoveOrCopyFile = OSourceFileUtils.moveOrCopyFile(file, file2, z);
        } catch (Throwable unused) {
        }
        return zMoveOrCopyFile ? new File(file2.getAbsolutePath()) : file3;
    }

    public static OSourceAttachments getInstance(int i) {
        OSourceAttachments osourceAttachments;
        OSourceAttachments[] osourceAttachmentsArr = Instance;
        OSourceAttachments osourceAttachments2 = osourceAttachmentsArr[i];
        if (osourceAttachments2 != null) {
            return osourceAttachments2;
        }
        synchronized (OSourceAttachments.class) {
            try {
                osourceAttachments = osourceAttachmentsArr[i];
                if (osourceAttachments == null) {
                    osourceAttachments = new OSourceAttachments(i);
                    osourceAttachmentsArr[i] = osourceAttachments;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return osourceAttachments;
    }

    private File tryEncrypted(File file, File target, boolean limitSize) {
        File encrypted = new File(FileLoader.getDirectory(4), file.getName() + ".enc");
        if (!encrypted.exists() || (limitSize && encrypted.length() > 8388608)) {
            return new File("/");
        }
        File key = new File(FileLoader.getInternalCacheDir(), encrypted.getName() + ".key");
        if (key.exists() && encrypted.length() > 0 && key.length() > 0) {
            try (EncryptedFileInputStream input = new EncryptedFileInputStream(encrypted, key); FileOutputStream output = new FileOutputStream(target)) {
                byte[] buffer = new byte[1024];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    output.write(buffer, 0, read);
                }
                return target;
            } catch (Exception e) {
                OSourceLog.e(e);
            }
        }
        return new File("/");
    }

    public String getExistingPath(MessageObject messageObject) {
        return getExistingPath(messageObject, true);
    }

    public String getExistingPath(MessageObject messageObject, boolean z) {
        TLObject media;
        TLObject media2;
        TLRPC.MessageMedia messageMedia;
        TLRPC.MessageMedia messageMedia2;
        FileLoader fileLoader = FileLoader.getInstance(messageObject.currentAccount);
        long messageSize = OSourceMessageUtils.getMessageSize(messageObject);
        String string = messageObject.messageOwner.attachPath;
        if (!TextUtils.isEmpty(string)) {
            File file = new File(string);
            if (!file.exists() || file.length() != messageSize || file.isDirectory()) {
                string = null;
            }
        }
        if (TextUtils.isEmpty(string)) {
            String string2 = fileLoader.getPathToMessage(messageObject.messageOwner).toString();
            File file2 = new File(string2);
            if (!file2.exists() || file2.length() != messageSize || file2.isDirectory()) {
                string = null;
            }
            if (!TextUtils.isEmpty(string2)) {
                File fileTryEncrypted = tryEncrypted(file2, new File(string2), !z);
                if (!fileTryEncrypted.getAbsolutePath().equals("/")) {
                    return fileTryEncrypted.getAbsolutePath();
                }
            }
        }
        if (TextUtils.isEmpty(string)) {
            string = fileLoader.getPathToAttach(messageObject.getDocument(), null, false).toString();
            File file3 = new File(string);
            if (!file3.exists() || file3.length() != messageSize || file3.isDirectory()) {
                string = null;
            }
        }
        if (TextUtils.isEmpty(string)) {
            string = fileLoader.getPathToAttach(messageObject.getDocument(), null, true).toString();
            File file4 = new File(string);
            if (!file4.exists() || file4.length() != messageSize || file4.isDirectory()) {
                string = null;
            }
        }
        if (TextUtils.isEmpty(string) && (messageMedia2 = messageObject.messageOwner.media) != null) {
            string = fileLoader.getPathToAttach(messageMedia2.photo, null, false).toString();
            File file5 = new File(string);
            if (!file5.exists() || file5.isDirectory()) {
                string = null;
            }
        }
        if (TextUtils.isEmpty(string) && (messageMedia = messageObject.messageOwner.media) != null) {
            string = fileLoader.getPathToAttach(messageMedia.photo, null, true).toString();
            File file6 = new File(string);
            if (!file6.exists() || file6.isDirectory()) {
                string = null;
            }
        }
        if (TextUtils.isEmpty(string) && (media2 = OSourceMessageUtils.getMedia(messageObject.messageOwner)) != null) {
            string = fileLoader.getPathToAttach(media2, null, false).toString();
            File file7 = new File(string);
            if (!file7.exists() || file7.isDirectory()) {
                string = null;
            }
        }
        if (z && TextUtils.isEmpty(string)) {
            if (Thread.currentThread() == ApplicationLoader.applicationHandler.getLooper().getThread()) {
                return "/";
            }
            if (ApplicationLoader.isConnectedToWiFi()) {
                if (messageSize > OSourceConfig.getSaveMediaOnWiFiLimit()) {
                    return "/";
                }
            } else if (messageSize > OSourceConfig.getSaveMediaOnCellularDataLimit()) {
                return "/";
            }
            OSourceSequentialUtils.loadDocumentsSync(messageObject.currentAccount, new ArrayList<>(java.util.Collections.singletonList(messageObject)));
            return getExistingPath(messageObject, false);
        }
        if (TextUtils.isEmpty(string) || new File(string).isDirectory()) {
            string = fileLoader.getPathToMessage(messageObject.messageOwner).toString();
        }
        if (TextUtils.isEmpty(string) || new File(string).isDirectory()) {
            string = fileLoader.getPathToAttach(messageObject.getDocument(), null, false).toString();
        }
        if (TextUtils.isEmpty(string) || new File(string).isDirectory()) {
            string = fileLoader.getPathToAttach(messageObject.getDocument(), null, true).toString();
        }
        if ((TextUtils.isEmpty(string) || new File(string).isDirectory()) && (media = OSourceMessageUtils.getMedia(messageObject.messageOwner)) != null) {
            string = fileLoader.getPathToAttach(media, null, false).toString();
        }
        return (TextUtils.isEmpty(string) || new File(string).isDirectory()) ? "/" : string;
    }

    public String getExistingPath(TLRPC.Message message, boolean z) {
        return getExistingPath(new MessageObject(this.currentAccount, message, false, true), z);
    }

    public String getExistingPathPhoto(TLRPC.TL_photoSize tL_photoSize) {
        FileLoader fileLoader = FileLoader.getInstance(this.currentAccount);
        String string = "";
        if (TextUtils.isEmpty(string)) {
            string = fileLoader.getPathToAttach(tL_photoSize, null, false, false).toString();
            if (!new File(string).exists()) {
                string = null;
            }
        }
        return TextUtils.isEmpty(string) ? fileLoader.getPathToAttach(tL_photoSize, null, true, false).toString() : string;
    }

    public File processAttachment(SaveMessageRequest saveMessageRequest) {
        return processAttachment(saveMessageRequest, saveMessageRequest.isForce());
    }

    public File processAttachment(SaveMessageRequest saveMessageRequest, boolean z) {
        TLRPC.Message message = saveMessageRequest.getMessage();
        return copyFile(new File(getExistingPath(new MessageObject(this.currentAccount, message, false, true))), new File(OSourceConfig.getSavePathJava(), OSourceFileUtils.getFilename(message)), z);
    }

    public File processThumb(TLRPC.TL_photoSize tL_photoSize) {
        return copyFile(new File(getExistingPathPhoto(tL_photoSize)), new File(OSourceConfig.getSavePathJava(), OSourceFileUtils.getFilename(tL_photoSize)), true);
    }

    public boolean shouldSaveMedia(SaveMessageRequest saveMessageRequest) {
        TLRPC.Message message;
        if (!OSourceConfig.getSaveMedia() || (message = saveMessageRequest.getMessage()) == null || message.media == null) {
            return false;
        }
        if (DialogObject.isUserDialog(saveMessageRequest.getDialogId())) {
            return OSourceConfig.getSaveMediaInPrivateChats();
        }
        TLGen_Chat chat = getMessagesController().getChat(Long.valueOf(Math.abs(saveMessageRequest.getDialogId())));
        if (chat == null) {
            return true;
        }
        boolean zIsPublic = ChatObject.isPublic(chat);
        if (ChatObject.isChannelAndNotMegaGroup(chat)) {
            return zIsPublic ? OSourceConfig.getSaveMediaInPublicChannels() : OSourceConfig.getSaveMediaInPrivateChannels();
        }
        return zIsPublic ? OSourceConfig.getSaveMediaInPublicGroups() : OSourceConfig.getSaveMediaInPrivateGroups();
    }
}
