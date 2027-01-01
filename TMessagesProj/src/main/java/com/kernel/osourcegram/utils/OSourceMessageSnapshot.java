package com.kernel.osourcegram.utils;

import org.telegram.tgnet.SerializedData;
import org.telegram.tgnet.TLRPC;

public abstract class OSourceMessageSnapshot {
    /** A deep copy made by serializing; the flags it needs are set for that and restored afterwards. */
    public static TLRPC.Message copyMessage(TLRPC.Message message) {
        if (message == null) {
            return null;
        }
        final TLRPC.MessageMedia media = message.media;
        final TLRPC.MessageReplyHeader reply = message.reply_to;
        final int flags = message.flags;
        final int flags2 = message.flags2;
        final int mediaFlags = media != null ? media.flags : 0;
        final int replyFlags = reply != null ? reply.flags : 0;
        final SerializedData output = new SerializedData();
        SerializedData input = null;
        try {
            if (message.getClass() == TLRPC.TL_message.class) {
                if (media != null) {
                    message.flags |= TLRPC.MESSAGE_FLAG_HAS_MEDIA;
                    if (media instanceof TLRPC.TL_messageMediaPhoto && media.photo != null || media instanceof TLRPC.TL_messageMediaDocument && media.document != null) {
                        media.flags |= 1;
                    }
                }
                if (message.from_id != null) {
                    message.flags |= TLRPC.MESSAGE_FLAG_HAS_FROM_ID;
                }
                if (reply != null) {
                    message.flags |= TLRPC.MESSAGE_FLAG_REPLY;
                    if (reply instanceof TLRPC.TL_messageReplyHeader && reply.reply_to_top_id != 0) {
                        reply.flags |= 2;
                    }
                }
            }
            message.serializeToStream(output);
            input = new SerializedData(output.toByteArray());
            final TLRPC.Message copy = TLRPC.Message.TLdeserialize(input, input.readInt32(true), true);
            if (copy != null) {
                copy.attachPath = message.attachPath;
                copy.unread = message.unread;
                copy.media_unread = message.media_unread;
                copy.send_state = message.send_state;
                copy.dialog_id = message.dialog_id;
                copy.random_id = message.random_id;
                copy.ttl = message.ttl;
            }
            return copy;
        } catch (Throwable th) {
            OSourceLog.e("Failed to snapshot message " + message.id, th);
            return null;
        } finally {
            message.flags = flags;
            message.flags2 = flags2;
            if (media != null) {
                media.flags = mediaFlags;
            }
            if (reply != null) {
                reply.flags = replyFlags;
            }
            output.cleanup();
            if (input != null) {
                input.cleanup();
            }
        }
    }
}
