package com.kernel.osourcegram.utils.seq;

import android.text.TextUtils;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.controllers.OSourceAttachments;
import com.kernel.osourcegram.utils.OSourceLog;
import com.kernel.osourcegram.utils.OSourceMessageUtils;
import com.kernel.osourcegram.utils.network.OSourceRequestUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessageSuggestionParams;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SendMessageChatArguments;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_iv;

public abstract class OSourceSequentialUtils {

    public static class DownloadRequest {
        private final TLRPC.Document document;
        private final MessageObject message;
        private final ImageLocation photoLocation;

        private DownloadRequest(MessageObject messageObject, TLRPC.Document document, ImageLocation imageLocation) {
            this.message = messageObject;
            this.document = document;
            this.photoLocation = imageLocation;
        }
    }

    public static void $r8$lambda$FUbzXpua6TbNdllUKRDFdzWenMg(DownloadRequest downloadRequest, FileLoader fileLoader) {
        if (downloadRequest.document != null) {
            fileLoader.loadFile(downloadRequest.document, downloadRequest.message, 3, 0);
        } else {
            fileLoader.loadFile(downloadRequest.photoLocation, downloadRequest.message, null, 3, 0);
        }
    }
    public static void m2776$r8$lambda$eTV63VhAGboUgPSxeo6V0Mc14o(TLRPC.MessageMedia[] messageMediaArr, CountDownLatch countDownLatch, TLObject tLObject, TLRPC.TL_error tL_error) {
        if (tLObject instanceof TLRPC.MessageMedia) {
            messageMediaArr[0] = (TLRPC.MessageMedia) tLObject;
        } else if (tL_error != null) {
            OSourceLog.w("failed to upload media: " + tL_error.text);
        }
        countDownLatch.countDown();
    }

    private static HashMap<String, String> createParams(long j, boolean z) {
        if (j == 0) {
            return null;
        }
        HashMap<String, String> map = new HashMap<>();
        map.put("groupId", String.valueOf(j));
        if (z) {
            map.put("final", "1");
        }
        return map;
    }

    public static void forwardMessagesSync(int i, final ArrayList<MessageObject> arrayList, final long j, final boolean z, final boolean z2, final boolean z3, final int i2, final int i3, final MessageObject messageObject, final int i4, final long j2, final long j3, final MessageSuggestionParams messageSuggestionParams) {
        Long dialogId = OSourceRequestUtils.getDialogId(MessagesController.getInstance(i).getInputPeer(j));
        MessageSendWaiter messageSendWaiter = new MessageSendWaiter(i);
        messageSendWaiter.prepare(dialogId.longValue());
        messageSendWaiter.subscribe();
        final SendMessagesHelper sendMessagesHelper = SendMessagesHelper.getInstance(i);
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                sendMessagesHelper.sendMessage(arrayList, j, z, z2, z3, i2, i3, messageObject, i4, j2, j3, messageSuggestionParams);
            }
        });
        messageSendWaiter.trySetSendingIds(dialogId.longValue(), arrayList.size());
        messageSendWaiter.await();
    }

    public static void loadDocumentsSync(int i, ArrayList<MessageObject> arrayList) {
        ImageLocation forPhoto;
        if (arrayList == null || arrayList.isEmpty()) {
            return;
        }
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        int size = arrayList.size();
        int i2 = 0;
        int i3 = 0;
        while (i3 < size) {
            MessageObject messageObject = arrayList.get(i3);
            i3++;
            MessageObject messageObject2 = messageObject;
            if (OSourceMessageUtils.isMediaDownloadable(messageObject2, false)) {
                String existingPath = OSourceAttachments.getInstance(i).getExistingPath(messageObject2, false);
                if (!TextUtils.isEmpty(existingPath)) {
                    File file = new File(existingPath);
                    final boolean downloaded = file.exists() && !file.isDirectory() && file.length() == OSourceMessageUtils.getMessageSize(messageObject2);
                    if (downloaded || existingPath.startsWith(OSourceConfig.getSavePath())) {
                        continue;
                    }
                }
                TLRPC.Document document = OSourceMessageUtils.getDocument(messageObject2.messageOwner);
                TLRPC.Photo photo = OSourceMessageUtils.getPhoto(messageObject2.messageOwner);
                TLRPC.Document document2 = null;
                if (document != null) {
                    arrayList2.add(messageObject2);
                    arrayList3.add(new DownloadRequest(messageObject2, document, null));
                } else if (photo != null && (forPhoto = ImageLocation.getForPhoto(FileLoader.getClosestPhotoSizeWithSize(photo.sizes, AndroidUtilities.getPhotoSize(true)), photo)) != null) {
                    arrayList2.add(messageObject2);
                    arrayList3.add(new DownloadRequest(messageObject2, document2, forPhoto));
                }
            }
        }
        if (arrayList2.isEmpty()) {
            return;
        }
        FileDownloadWaiter fileDownloadWaiter = new FileDownloadWaiter(i, arrayList2);
        fileDownloadWaiter.subscribe();
        final FileLoader fileLoader = FileLoader.getInstance(i);
        int size2 = arrayList3.size();
        while (i2 < size2) {
            Object obj = arrayList3.get(i2);
            i2++;
            final DownloadRequest downloadRequest = (DownloadRequest) obj;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    OSourceSequentialUtils.$r8$lambda$FUbzXpua6TbNdllUKRDFdzWenMg(downloadRequest, fileLoader);
                }
            });
        }
        fileDownloadWaiter.await();
    }

    public static void loadMediaSync(int i, final Object obj, ArrayList<TLObject> arrayList) {
        if (arrayList == null || arrayList.isEmpty()) {
            return;
        }
        final FileLoader fileLoader = FileLoader.getInstance(i);
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        int size = arrayList.size();
        int i2 = 0;
        int i3 = 0;
        while (i3 < size) {
            TLObject tLObject = arrayList.get(i3);
            i3++;
            TLObject tLObject2 = tLObject;
            if (tLObject2 instanceof TLRPC.Document) {
                final TLRPC.Document document = (TLRPC.Document) tLObject2;
                arrayList2.add(FileLoader.getAttachFileName(document));
                arrayList3.add(new Runnable() {
                    @Override
                    public final void run() {
                        fileLoader.loadFile(document, obj, 3, 0);
                    }
                });
            } else if (tLObject2 instanceof TLRPC.Photo) {
                TLRPC.Photo photo = (TLRPC.Photo) tLObject2;
                TLRPC.PhotoSize closestPhotoSizeWithSize = FileLoader.getClosestPhotoSizeWithSize(photo.sizes, AndroidUtilities.getPhotoSize(true));
                final ImageLocation forPhoto = ImageLocation.getForPhoto(closestPhotoSizeWithSize, photo);
                String attachFileName = FileLoader.getAttachFileName(closestPhotoSizeWithSize);
                if (forPhoto != null && !TextUtils.isEmpty(attachFileName)) {
                    arrayList2.add(attachFileName);
                    arrayList3.add(new Runnable() {
                        @Override
                        public final void run() {
                            fileLoader.loadFile(forPhoto, obj, null, 3, 0);
                        }
                    });
                }
            }
        }
        if (arrayList3.isEmpty()) {
            return;
        }
        MediaDownloadWaiter mediaDownloadWaiter = new MediaDownloadWaiter(i, arrayList2);
        mediaDownloadWaiter.subscribe();
        int size2 = arrayList3.size();
        while (i2 < size2) {
            Object obj2 = arrayList3.get(i2);
            i2++;
            AndroidUtilities.runOnUIThread((Runnable) obj2);
        }
        mediaDownloadWaiter.await();
    }

    public static void sendDocumentMessageSync(int i, String str, long j, long j2, boolean z, final SendMessagesHelper.SendMessageParams sendMessageParams) {
        MessageSendWaiter messageSendWaiter;
        boolean z2 = j2 == 0 || z;
        FileUploadWaiter fileUploadWaiter = null;
        if (z2) {
            messageSendWaiter = new MessageSendWaiter(i);
            messageSendWaiter.prepare(j);
            messageSendWaiter.subscribe();
        } else {
            messageSendWaiter = null;
        }
        if (j2 == 0) {
            fileUploadWaiter = new FileUploadWaiter(i, str);
            fileUploadWaiter.subscribe();
        }
        final SendMessagesHelper sendMessagesHelper = SendMessagesHelper.getInstance(i);
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                sendMessagesHelper.sendMessage(sendMessageParams);
            }
        });
        if (z2) {
            messageSendWaiter.trySetSendingId(j);
        }
        if (j2 == 0) {
            fileUploadWaiter.setMessageId(messageSendWaiter.sendingId);
            fileUploadWaiter.await();
        }
        if (z2) {
            messageSendWaiter.await();
        }
    }

    public static void sendDocumentMessageSync(int i, TLRPC.TL_document tL_document, String str, long j, MessageObject messageObject, MessageObject messageObject2, String str2, ArrayList<TLRPC.MessageEntity> arrayList, boolean z, int i2, int i3, Long l, boolean z2, boolean z3, boolean z4, long j2, long j3, MessageSuggestionParams messageSuggestionParams) {
        Long dialogId = OSourceRequestUtils.getDialogId(MessagesController.getInstance(i).getInputPeer(j));
        SendMessagesHelper.SendMessageParams sendMessageParamsOf = SendMessagesHelper.SendMessageParams.of(null, str2, null, null, null, null, tL_document, null, null, null, j, str, messageObject, messageObject2, null, false, null, arrayList, null, createParams(l.longValue(), z2), z, i2, i3, 0, null, null, false, z3);
        sendMessageParamsOf.invert_media = z4;
        sendMessageParamsOf.payStars = j2;
        sendMessageParamsOf.monoForumPeer = j3;
        sendMessageParamsOf.suggestionParams = messageSuggestionParams;
        sendDocumentMessageSync(i, str, dialogId.longValue(), l.longValue(), z2, sendMessageParamsOf);
    }

    public static boolean sendPhotoMessageSync(int i, TLRPC.TL_photo tL_photo, String str, long j, MessageObject messageObject, MessageObject messageObject2, String str2, ArrayList<TLRPC.MessageEntity> arrayList, boolean z, int i2, int i3, Long l, boolean z2, boolean z3, boolean z4, long j2, long j3, MessageSuggestionParams messageSuggestionParams) {
        MessageSendWaiter messageSendWaiter;
        MessageSendWaiter messageSendWaiter2;
        TLRPC.PhotoSize closestPhotoSizeWithSize = FileLoader.getClosestPhotoSizeWithSize(tL_photo.sizes, AndroidUtilities.getPhotoSize(true));
        if (closestPhotoSizeWithSize == null || closestPhotoSizeWithSize.location == null) {
            return false;
        }
        String str3 = FileLoader.getDirectory(4) + "/" + closestPhotoSizeWithSize.location.volume_id + "_" + closestPhotoSizeWithSize.location.local_id + ".jpg";
        Long dialogId = OSourceRequestUtils.getDialogId(MessagesController.getInstance(i).getInputPeer(j));
        boolean z5 = l.longValue() == 0 || z2;
        FileUploadWaiter fileUploadWaiter = null;
        if (z5) {
            messageSendWaiter = new MessageSendWaiter(i);
            messageSendWaiter.prepare(dialogId.longValue());
            messageSendWaiter.subscribe();
        } else {
            messageSendWaiter = null;
        }
        if (l.longValue() == 0) {
            fileUploadWaiter = new FileUploadWaiter(i, str3);
            fileUploadWaiter.subscribe();
        }
        final SendMessagesHelper sendMessagesHelper = SendMessagesHelper.getInstance(i);
        HashMap<String, String> mapCreateParams = createParams(l.longValue(), z2);
        if (mapCreateParams != null) {
            mapCreateParams.put("originalPath", str3);
        }
        FileUploadWaiter fileUploadWaiter2 = fileUploadWaiter;
        MessageSendWaiter messageSendWaiter3 = messageSendWaiter;
        final SendMessagesHelper.SendMessageParams sendMessageParamsOf = SendMessagesHelper.SendMessageParams.of(tL_photo, str, j, messageObject, messageObject2, str2, arrayList, null, mapCreateParams, z, i2, i3, 0, null, false, z3);
        sendMessageParamsOf.invert_media = z4;
        sendMessageParamsOf.payStars = j2;
        sendMessageParamsOf.monoForumPeer = j3;
        sendMessageParamsOf.suggestionParams = messageSuggestionParams;
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                sendMessagesHelper.sendMessage(sendMessageParamsOf);
            }
        });
        if (z5) {
            messageSendWaiter2 = messageSendWaiter3;
            messageSendWaiter2.trySetSendingId(dialogId.longValue());
        } else {
            messageSendWaiter2 = messageSendWaiter3;
        }
        if (l.longValue() == 0) {
            fileUploadWaiter2.setMessageId(messageSendWaiter2.sendingId);
            fileUploadWaiter2.await();
        }
        if (z5) {
            messageSendWaiter2.await();
        }
        return true;
    }

    public static void sendRichMessageSync(int i, TLGen_RichMessage richMessage, ArrayList<TLGen_InputUser> arrayList, long j, MessageObject messageObject, MessageObject messageObject2, boolean z, int i2, int i3, long j2, long j3, MessageSuggestionParams messageSuggestionParams) {
        Long dialogId = OSourceRequestUtils.getDialogId(MessagesController.getInstance(i).getInputPeer(j));
        MessageSendWaiter messageSendWaiter = new MessageSendWaiter(i);
        messageSendWaiter.prepare(dialogId.longValue());
        messageSendWaiter.subscribe();
        final SendMessagesHelper sendMessagesHelper = SendMessagesHelper.getInstance(i);
        final SendMessagesHelper.SendMessageParams sendMessageParamsOfRichMessage = SendMessagesHelper.SendMessageParams.ofRichMessage(richMessage, j, messageObject, messageObject2, null, null, z, i2, i3);
        if (arrayList == null || arrayList.isEmpty()) {
            arrayList = null;
        }
        sendMessageParamsOfRichMessage.richMessageInputUsers = arrayList;
        sendMessageParamsOfRichMessage.payStars = j2;
        sendMessageParamsOfRichMessage.monoForumPeer = j3;
        sendMessageParamsOfRichMessage.suggestionParams = messageSuggestionParams;
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                sendMessagesHelper.sendMessage(sendMessageParamsOfRichMessage);
            }
        });
        messageSendWaiter.trySetSendingId(dialogId.longValue());
        messageSendWaiter.await();
    }

    public static void sendStickerMessageSync(int i, final TLRPC.Document document, final String str, final long j, final MessageObject messageObject, final MessageObject messageObject2, final boolean z, final int i2, final int i3, final boolean z2, final long j2, final long j3, final MessageSuggestionParams messageSuggestionParams) {
        Long dialogId = OSourceRequestUtils.getDialogId(MessagesController.getInstance(i).getInputPeer(j));
        MessageSendWaiter messageSendWaiter = new MessageSendWaiter(i);
        messageSendWaiter.prepare(dialogId.longValue());
        messageSendWaiter.subscribe();
        final SendMessagesHelper sendMessagesHelper = SendMessagesHelper.getInstance(i);
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                sendMessagesHelper.sendSticker(document, str, j, messageObject, messageObject2, null, null, null, z, i2, i3, z2, null, SendMessageChatArguments.EMPTY, j2, j3, messageSuggestionParams);
            }
        });
        messageSendWaiter.trySetSendingId(dialogId.longValue());
        messageSendWaiter.await();
    }

    public static void sendTextMessageSync(int i, String str, long j, MessageObject messageObject, MessageObject messageObject2, TLGen_WebPage webPage, boolean z, ArrayList<TLRPC.MessageEntity> arrayList, boolean z2, int i2, int i3, long j2, long j3, MessageSuggestionParams messageSuggestionParams) {
        Long dialogId = OSourceRequestUtils.getDialogId(MessagesController.getInstance(i).getInputPeer(j));
        MessageSendWaiter messageSendWaiter = new MessageSendWaiter(i);
        messageSendWaiter.prepare(dialogId.longValue());
        messageSendWaiter.subscribe();
        final SendMessagesHelper sendMessagesHelper = SendMessagesHelper.getInstance(i);
        final SendMessagesHelper.SendMessageParams sendMessageParamsOf = SendMessagesHelper.SendMessageParams.of(str, j, messageObject, messageObject2, webPage, z, arrayList, null, null, z2, i2, i3, null, false);
        sendMessageParamsOf.payStars = j2;
        sendMessageParamsOf.monoForumPeer = j3;
        sendMessageParamsOf.suggestionParams = messageSuggestionParams;
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                sendMessagesHelper.sendMessage(sendMessageParamsOf);
            }
        });
        messageSendWaiter.trySetSendingId(dialogId.longValue());
        messageSendWaiter.await();
    }

    public static TLGen_InputFile uploadFileSync(final int i, final String str, final boolean z, final int i2) {
        MediaUploadWaiter mediaUploadWaiter = new MediaUploadWaiter(i, str);
        mediaUploadWaiter.subscribe();
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                FileLoader.getInstance(i).uploadFile(str, false, z, i2);
            }
        });
        mediaUploadWaiter.await();
        return mediaUploadWaiter.inputFile;
    }

    public static TLRPC.MessageMedia uploadMediaSync(int i, TLRPC.InputMedia inputMedia) {
        TLMethod_messages_uploadMedia tL_messages_uploadMedia = new TLMethod_messages_uploadMedia();
        tL_messages_uploadMedia.peer = new TLGen_InputPeer_inputPeerSelf();
        tL_messages_uploadMedia.media = inputMedia;
        final TLRPC.MessageMedia[] messageMediaArr = new TLRPC.MessageMedia[1];
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        ConnectionsManager.getInstance(i).sendRequest(tL_messages_uploadMedia, new RequestDelegate() {
            @Override
            public final void run(TLObject tLObject, TLRPC.TL_error tL_error) {
                OSourceSequentialUtils.m2776$r8$lambda$eTV63VhAGboUgPSxeo6V0Mc14o(messageMediaArr, countDownLatch, tLObject, tL_error);
            }
        });
        try {
            if (countDownLatch.await(300L, TimeUnit.SECONDS)) {
                return messageMediaArr[0];
            }
            return null;
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}
