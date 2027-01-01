package com.kernel.osourcegram.controllers;

import android.text.TextUtils;
import androidx.core.util.Pair;
import com.google.android.gms.cast.MediaError;
import com.kernel.osourcegram.controllers.messages.SaveMessageRequest;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.entities.OSourceMessageBase;
import com.kernel.osourcegram.database.entities.DeletedDialog;
import com.kernel.osourcegram.utils.OSourceFileLocation;
import com.kernel.osourcegram.utils.OSourceFileUtils;
import com.kernel.osourcegram.utils.OSourceMessageUtils;
import java.io.File;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import org.telegram.tlgen.*;
import org.telegram.messenger.BaseController;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.tgnet.NativeByteBuffer;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_iv;

public class OSourceMapper extends BaseController {
    private static final OSourceMapper[] Instance = new OSourceMapper[16];

    public OSourceMapper(int i) {
        super(i);
    }

    /** Reads objects until the data ends; broken data gives an empty list. */
    public static <T extends TLObject> ArrayList<T> deserializeMultiple(byte[] data, Function<NativeByteBuffer, T> reader) {
        final ArrayList<T> result = new ArrayList<>();
        if (data == null || data.length == 0) {
            return result;
        }
        NativeByteBuffer buffer = null;
        try {
            buffer = new NativeByteBuffer(data.length);
            buffer.buffer.put(data);
            buffer.rewind();
            while (buffer.buffer.position() < buffer.buffer.limit()) {
                final T object = reader.apply(buffer);
                if (object != null) {
                    result.add(object);
                }
            }
            return result;
        } catch (Throwable ignore) {
            return new ArrayList<>();
        } finally {
            if (buffer != null) {
                buffer.reuse();
            }
        }
    }

    public static <T extends TLObject> T deserializeSingle(byte[] bArr, Function<NativeByteBuffer, T> function) {
        ArrayList arrayListDeserializeMultiple = deserializeMultiple(bArr, function);
        if (arrayListDeserializeMultiple.isEmpty()) {
            return null;
        }
        return (T) arrayListDeserializeMultiple.get(0);
    }

    public static OSourceMapper getInstance(int i) {
        OSourceMapper osourceMapper;
        OSourceMapper[] osourceMapperArr = Instance;
        OSourceMapper osourceMapper2 = osourceMapperArr[i];
        if (osourceMapper2 != null) {
            return osourceMapper2;
        }
        synchronized (OSourceMapper.class) {
            try {
                osourceMapper = osourceMapperArr[i];
                if (osourceMapper == null) {
                    osourceMapper = new OSourceMapper(i);
                    osourceMapperArr[i] = osourceMapper;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return osourceMapper;
    }

    /** @return null when the objects cannot be serialized */
    public static byte[] serializeMultiple(ArrayList<? extends TLObject> objects) {
        if (objects == null || objects.isEmpty()) {
            return new byte[0];
        }
        NativeByteBuffer buffer = null;
        try {
            int size = 0;
            for (TLObject object : objects) {
                size += object.getObjectSize();
            }
            buffer = new NativeByteBuffer(size);
            for (TLObject object : objects) {
                object.serializeToStream(buffer);
            }
            buffer.rewind();
            final byte[] result = new byte[buffer.remaining()];
            buffer.buffer.get(result);
            return result;
        } catch (Throwable ignore) {
            return null;
        } finally {
            if (buffer != null) {
                buffer.reuse();
            }
        }
    }

    public static byte[] serializeSingle(TLObject tLObject) {
        return serializeMultiple(new ArrayList<>(java.util.Collections.singletonList(tLObject)));
    }

    public void map(SaveMessageRequest saveMessageRequest, OSourceMessageBase osourceMessageBase) {
        TLRPC.Message message = saveMessageRequest.getMessage();
        osourceMessageBase.userId = getUserConfig().getClientUserId();
        osourceMessageBase.dialogId = saveMessageRequest.getDialogId();
        osourceMessageBase.groupedId = message.grouped_id;
        osourceMessageBase.peerId = MessageObject.getPeerId(message.peer_id);
        osourceMessageBase.fromId = MessageObject.getPeerId(message.from_id);
        long topicId = saveMessageRequest.getTopicId();
        osourceMessageBase.topicId = topicId;
        if (topicId == 0 && getMessagesController().isMonoForum(saveMessageRequest.getDialogId())) {
            osourceMessageBase.topicId = saveMessageRequest.getMonoForumTopicId();
        }
        osourceMessageBase.messageId = message.id;
        osourceMessageBase.date = message.date;
        int i = message.flags;
        osourceMessageBase.flags = i;
        if (message.unread) {
            osourceMessageBase.flags = i | 1;
        }
        osourceMessageBase.editDate = message.edit_date;
        osourceMessageBase.views = message.views;
        TLGen_MessageFwdHeader messageFwdHeader = message.fwd_from;
        if (messageFwdHeader != null) {
            osourceMessageBase.fwdFlags = messageFwdHeader.flags;
            osourceMessageBase.fwdFromId = MessageObject.getPeerId(messageFwdHeader.from_id);
            TLGen_MessageFwdHeader messageFwdHeader2 = message.fwd_from;
            osourceMessageBase.fwdName = messageFwdHeader2.from_name;
            osourceMessageBase.fwdDate = messageFwdHeader2.date;
            osourceMessageBase.fwdPostAuthor = messageFwdHeader2.post_author;
        }
        TLRPC.MessageReplyHeader messageReplyHeader = message.reply_to;
        if (messageReplyHeader != null) {
            osourceMessageBase.replySerialized = serializeSingle(messageReplyHeader);
        }
        TLRPC.ReplyMarkup replyMarkup = message.reply_markup;
        if (replyMarkup != null) {
            osourceMessageBase.replyMarkupSerialized = serializeSingle(replyMarkup);
        }
        osourceMessageBase.postAuthor = message.post_author;
        osourceMessageBase.entityCreateDate = saveMessageRequest.getRequestCatchTime();
        osourceMessageBase.text = message.message;
        osourceMessageBase.textEntities = serializeMultiple(message.entities);
        TLGen_RichMessage richMessage = message.rich_message;
        if (richMessage != null) {
            osourceMessageBase.richMessageSerialized = serializeSingle(richMessage);
        }
    }

    public void map(OSourceMessageBase osourceMessageBase, TLRPC.Message message) {
        int i = osourceMessageBase.flags;
        message.dialog_id = osourceMessageBase.dialogId;
        message.grouped_id = osourceMessageBase.groupedId;
        message.peer_id = getMessagesController().getPeer(osourceMessageBase.peerId);
        message.from_id = getMessagesController().getPeer(osourceMessageBase.fromId);
        int i2 = osourceMessageBase.messageId;
        message.id = i2;
        message.realId = i2;
        message.date = osourceMessageBase.date;
        int i3 = osourceMessageBase.flags;
        message.flags = i3;
        if (osourceMessageBase.topicId != 0 && ((i3 & 268435456) != 0 || getMessagesController().isMonoForum(osourceMessageBase.dialogId))) {
            message.saved_peer_id = getMessagesController().getPeer(osourceMessageBase.topicId);
            message.flags |= 268435456;
        }
        message.unread = (i & 1) != 0;
        message.out = (i & 2) != 0;
        message.mentioned = (i & 16) != 0;
        message.media_unread = (i & 32) != 0;
        message.silent = (i & 8192) != 0;
        message.post = (i & 16384) != 0;
        message.from_scheduled = (262144 & i) != 0;
        message.legacy = (524288 & i) != 0;
        message.edit_hide = (2097152 & i) != 0;
        message.pinned = (16777216 & i) != 0;
        message.noforwards = false;
        message.osourceNoforwards = (67108864 & i) != 0;
        message.invert_media = (134217728 & i) != 0;
        message.edit_date = osourceMessageBase.editDate;
        message.views = osourceMessageBase.views;
        if ((message.flags & 4) != 0) {
            TLGen_MessageFwdHeader_messageFwdHeader tL_messageFwdHeader = new TLGen_MessageFwdHeader_messageFwdHeader();
            message.fwd_from = tL_messageFwdHeader;
            tL_messageFwdHeader.flags = osourceMessageBase.fwdFlags;
            if (osourceMessageBase.fwdFromId != 0) {
                tL_messageFwdHeader.from_id = getMessagesController().getPeer(osourceMessageBase.fwdFromId);
            }
            TLGen_MessageFwdHeader messageFwdHeader = message.fwd_from;
            messageFwdHeader.from_name = osourceMessageBase.fwdName;
            messageFwdHeader.date = osourceMessageBase.fwdDate;
            messageFwdHeader.post_author = osourceMessageBase.fwdPostAuthor;
            if ((osourceMessageBase.fwdFlags & 16) != 0 && osourceMessageBase.fromId < 0 && osourceMessageBase.dialogId != getUserConfig().getClientUserId()) {
                message.fwd_from.saved_from_peer = new TLGen_Peer_peerChannel();
                message.fwd_from.saved_from_peer.channel_id = -osourceMessageBase.fromId;
            }
        }
        if ((message.flags & 8) != 0) {
            if (osourceMessageBase.replyFlags != 0) {
                TLRPC.TL_messageReplyHeader tL_messageReplyHeader = new TLRPC.TL_messageReplyHeader();
                message.reply_to = tL_messageReplyHeader;
                tL_messageReplyHeader.flags = osourceMessageBase.replyFlags;
                tL_messageReplyHeader.reply_to_msg_id = osourceMessageBase.replyMessageId;
                tL_messageReplyHeader.reply_to_peer_id = getMessagesController().getPeer(osourceMessageBase.replyPeerId);
                TLRPC.MessageReplyHeader messageReplyHeader = message.reply_to;
                messageReplyHeader.reply_to_top_id = osourceMessageBase.replyTopId;
                messageReplyHeader.forum_topic = osourceMessageBase.replyForumTopic;
            } else {
                message.reply_to = (TLRPC.MessageReplyHeader) deserializeSingle(osourceMessageBase.replySerialized, new Function() {
                    @Override
                    public final Object apply(Object obj) {
                        NativeByteBuffer nativeByteBuffer = (NativeByteBuffer) obj;
                        return TLRPC.MessageReplyHeader.TLdeserialize(nativeByteBuffer, nativeByteBuffer.readInt32(false), false);
                    }
                });
            }
        }
        if ((i & 64) != 0) {
            message.reply_markup = (TLRPC.ReplyMarkup) deserializeSingle(osourceMessageBase.replyMarkupSerialized, new Function() {
                @Override
                public final Object apply(Object obj) {
                    NativeByteBuffer nativeByteBuffer = (NativeByteBuffer) obj;
                    return TLRPC.ReplyMarkup.TLdeserialize(nativeByteBuffer, nativeByteBuffer.readInt32(false), false);
                }
            });
        }
        message.post_author = osourceMessageBase.postAuthor;
        message.message = osourceMessageBase.text;
        message.entities = deserializeMultiple(osourceMessageBase.textEntities, new Function() {
            @Override
            public final Object apply(Object obj) {
                NativeByteBuffer nativeByteBuffer = (NativeByteBuffer) obj;
                return TLRPC.MessageEntity.TLdeserialize(nativeByteBuffer, nativeByteBuffer.readInt32(false), false);
            }
        });
        message.rich_message = (TLGen_RichMessage) deserializeSingle(osourceMessageBase.richMessageSerialized, new Function() {
            @Override
            public final Object apply(Object obj) {
                NativeByteBuffer nativeByteBuffer = (NativeByteBuffer) obj;
                return TLGen_RichMessage.TLdeserialize(nativeByteBuffer, nativeByteBuffer.readInt32(false), false);
            }
        });
    }

    public void map(DeletedDialog deletedDialog, TLGen_Dialog dialog) {
        dialog.id = deletedDialog.dialogId;
        dialog.peer = getMessagesController().getPeer(deletedDialog.peerId);
        Integer num = deletedDialog.folderId;
        if (num != null) {
            dialog.folder_id = num.intValue();
        }
        dialog.top_message = deletedDialog.topMessage;
        dialog.last_message_date = deletedDialog.lastMessageDate;
        dialog.flags = deletedDialog.flags;
    }

    public void map(TLGen_Dialog dialog, DeletedDialog deletedDialog) {
        deletedDialog.userId = getUserConfig().getClientUserId();
        deletedDialog.dialogId = dialog.id;
        deletedDialog.peerId = MessageObject.getPeerId(dialog.peer);
        deletedDialog.folderId = Integer.valueOf(dialog.folder_id);
        deletedDialog.topMessage = dialog.top_message;
        deletedDialog.lastMessageDate = dialog.last_message_date;
        deletedDialog.flags = dialog.flags;
        deletedDialog.entityCreateDate = getConnectionsManager().getCurrentTime();
    }

    /**
     * Fills the media columns of a saved message.
     *
     * @param save copy the attachment into the folder of saved attachments; otherwise only remember where it is
     */
    public void mapMedia(SaveMessageRequest request, OSourceMessageBase target, boolean save) {
        final TLRPC.Message message = request.getMessage();
        if (!OSourceMessageUtils.isMediaDownloadable(new MessageObject(this.currentAccount, message, false, true), false) || !getOSourceAttachments().shouldSaveMedia(request)) {
            return;
        }
        final TLRPC.MessageMedia media = message.media;
        if (media == null) {
            target.documentType = 0;
        } else if (media instanceof TLRPC.TL_messageMediaPhoto && media.photo != null) {
            target.documentType = 1;
        } else if (media instanceof TLRPC.TL_messageMediaDocument && media.document != null && (MessageObject.isStickerMessage(message) || "application/x-tgsticker".equals(media.document.mime_type))) {
            target.documentType = 2;
            mapSticker(request, target, save);
        } else {
            target.documentType = 3;
        }
        if (target.documentType != 1 && target.documentType != 3) {
            return;
        }

        File file = new File("/");
        String previousPath = null;
        try {
            if (save) {
                previousPath = getOSourceAttachments().getExistingPath(message, false);
                file = getOSourceAttachments().processAttachment(request);
                final TLRPC.MessageMedia unwrapped = MessageObject.getMedia(message);
                if (unwrapped != null && MessageObject.isVideoDocument(unwrapped.document)) {
                    for (TLRPC.PhotoSize size : unwrapped.document.thumbs) {
                        if (size instanceof TLRPC.TL_photoSize) {
                            final File thumb = getOSourceAttachments().processThumb((TLRPC.TL_photoSize) size);
                            if (thumb != null && !thumb.getAbsolutePath().equals("/")) {
                                target.hqThumbPath = thumb.getAbsolutePath();
                                break;
                            }
                        }
                    }
                }
            } else {
                file = new File(getOSourceAttachments().getExistingPath(message, false));
            }
            final TLRPC.Document document = message.media.document;
            if (document != null) {
                target.documentAttributesSerialized = serializeMultiple(document.attributes);
                target.thumbsSerialized = serializeMultiple(document.thumbs);
                target.mimeType = document.mime_type;
            }
        } catch (Throwable ignore) {
        }
        final String path = file == null ? null : file.getAbsolutePath();
        target.mediaPath = path == null || path.equals("/") ? null : path;
        if (target.mediaPath != null && previousPath != null && !previousPath.equals("/")) {
            OSourceData.getEditedMessageDao().relocateMediaPath(previousPath, target.mediaPath);
        }
    }

    private void mapSticker(SaveMessageRequest request, OSourceMessageBase target, boolean save) {
        final TLRPC.MessageMedia media = request.getMessage().media;
        target.mimeType = media.document.mime_type;
        NativeByteBuffer buffer = null;
        try {
            buffer = new NativeByteBuffer(media.getObjectSize());
            media.serializeToStream(buffer);
            buffer.rewind();
            final byte[] bytes = new byte[buffer.remaining()];
            buffer.readBytes(bytes, false);
            target.documentSerialized = bytes;
        } catch (Throwable ignore) {
        } finally {
            if (buffer != null) {
                buffer.reuse();
            }
        }
        if (save && MessageObject.getInputStickerSet(media.document) == null) {
            try {
                final String path = getOSourceAttachments().processAttachment(request, true).getAbsolutePath();
                target.mediaPath = path.equals("/") ? null : path;
            } catch (Throwable ignore) {
            }
        }
    }

    /** Restores the media of a saved message from its columns. */
    public void mapMedia(OSourceMessageBase source, TLRPC.Message message) {
        final int type = source.documentType;
        final String path = source.mediaPath;
        if (type == 0 || type != 2 && TextUtils.isEmpty(path)) {
            return;
        }
        if (type == 2) {
            restoreSticker(source, message);
            return;
        }
        message.attachPath = path;
        final File file = new File(path);
        if (type == 1) {
            Pair<Integer, Integer> size = OSourceFileUtils.extractImageSizeFromName(file.getName());
            if (size == null) {
                size = OSourceFileUtils.extractImageSizeFromFile(file.getAbsolutePath());
            }
            if (size == null) {
                size = new Pair<>(500, 302);
            }
            final TLRPC.TL_photoSize photoSize = new TLRPC.TL_photoSize();
            photoSize.size = (int) file.length();
            photoSize.w = size.first;
            photoSize.h = size.second;
            photoSize.type = "y";
            photoSize.location = new OSourceFileLocation(path);
            message.media = new TLRPC.TL_messageMediaPhoto();
            message.media.flags = 1;
            message.media.photo = new TLRPC.TL_photo();
            message.media.photo.has_stickers = false;
            message.media.photo.date = source.date;
            message.media.photo.sizes.add(photoSize);
        } else if (type == 3) {
            final String name = OSourceFileUtils.getReadableFilename(file.getName());
            final TLRPC.TL_document document = new TLRPC.TL_document();
            message.media = new TLRPC.TL_messageMediaDocument();
            message.media.flags = 1;
            message.media.document = document;
            document.date = source.date;
            document.localPath = path;
            document.file_name = name;
            document.file_name_fixed = name;
            document.size = file.length();
            document.mime_type = source.mimeType;
            document.attributes = deserializeMultiple(source.documentAttributesSerialized, buffer -> TLRPC.DocumentAttribute.TLdeserialize(buffer, buffer.readInt32(false), false));
            final ArrayList<TLRPC.PhotoSize> thumbs = deserializeMultiple(source.thumbsSerialized, buffer -> TLRPC.PhotoSize.TLdeserialize(0L, 0L, 0L, buffer, buffer.readInt32(false), false));
            for (TLRPC.PhotoSize thumb : thumbs) {
                if (thumb == null) {
                    continue;
                }
                final boolean hasBytes = thumb.bytes != null && thumb.bytes.length != 0;
                if (thumb instanceof TLRPC.TL_photoSize && !TextUtils.isEmpty(source.hqThumbPath) && !hasBytes) {
                    thumb.location = new OSourceFileLocation(source.hqThumbPath);
                }
                if (hasBytes || thumb.location != null) {
                    document.thumbs.add(thumb);
                }
            }
        }
    }

    private void restoreSticker(OSourceMessageBase source, TLRPC.Message message) {
        NativeByteBuffer buffer = null;
        try {
            buffer = new NativeByteBuffer(source.documentSerialized.length);
            buffer.put(ByteBuffer.wrap(source.documentSerialized));
            buffer.rewind();
            message.media = TLRPC.MessageMedia.TLdeserialize(buffer, buffer.readInt32(false), false);
            message.stickerVerified = 1;
        } catch (Throwable ignore) {
        } finally {
            if (buffer != null) {
                buffer.reuse();
            }
        }
        final TLRPC.Document document = message.media == null ? null : message.media.document;
        if (document == null || MessageObject.getInputStickerSet(document) != null) {
            return;
        }
        if (!TextUtils.isEmpty(source.mediaPath) && new File(source.mediaPath).exists()) {
            document.localPath = source.mediaPath;
            return;
        }
        if (getFileLoader().getPathToAttach(document, true).exists()) {
            return;
        }
        // The sticker belongs to no set and its file is gone: show its emoji instead.
        String alt = null;
        for (TLRPC.DocumentAttribute attribute : document.attributes) {
            if (attribute instanceof TLRPC.TL_documentAttributeSticker) {
                alt = attribute.alt;
                break;
            }
        }
        final String title = LocaleController.getString(R.string.AttachSticker);
        message.media = new TLRPC.TL_messageMediaEmpty();
        message.message = TextUtils.isEmpty(alt) ? title : alt + " " + title;
    }
}
