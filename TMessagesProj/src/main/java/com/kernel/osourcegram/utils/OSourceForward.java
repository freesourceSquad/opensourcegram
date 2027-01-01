package com.kernel.osourcegram.utils;

import android.text.TextUtils;
import android.util.LongSparseArray;
import com.exteragram.messenger.utils.chats.ChatUtils;
import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.controllers.OSourceAttachments;
import com.kernel.osourcegram.utils.seq.OSourceSequentialUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.telegram.tlgen.*;
import org.telegram.messenger.AccountInstance;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.DispatchQueue;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessageSuggestionParams;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_iv;

public abstract class OSourceForward {
    private static final DispatchQueue queue = new DispatchQueue("OSourceForward");
    private static final ConcurrentMap<Long, ForwardState> forwardStates = new ConcurrentHashMap();

    public record ForwardChunk(boolean isOSourceForwardNeeded, ArrayList<MessageObject> messages) {}

    public static class ForwardContext {
        private final long monoForumPeerId;
        private final long payStars;
        private boolean suggestionConsumed;
        private final MessageSuggestionParams suggestionParams;
        private final int videoTimestamp;
        private boolean videoTimestampConsumed;

        private ForwardContext(int i, long j, long j2, MessageSuggestionParams messageSuggestionParams) {
            this.videoTimestamp = i;
            this.payStars = j;
            this.monoForumPeerId = j2;
            this.suggestionParams = messageSuggestionParams;
        }
        public MessageSuggestionParams consumeSuggestionParams() {
            if (this.suggestionConsumed) {
                return null;
            }
            this.suggestionConsumed = true;
            return this.suggestionParams;
        }
        public int consumeVideoTimestamp() {
            int i;
            if (this.videoTimestampConsumed || (i = this.videoTimestamp) < 0) {
                return -1;
            }
            this.videoTimestampConsumed = true;
            return i;
        }
    }

    public static class ForwardState {
        public final int totalChunks;
        public int currentChunk = 0;
        public int totalMessages = 0;
        public int sentMessages = 0;
        public int state = 0;
        public boolean stopRequested = false;

        public ForwardState(int i) {
            this.totalChunks = i;
        }

        public void decreaseTotalMessages() {
            this.totalMessages--;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(OSourceConstants.UPDATE_CHAT_RESTRICTION, new Object[0]);
                }
            });
        }

        public void increaseChunk() {
            this.currentChunk++;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(OSourceConstants.UPDATE_CHAT_RESTRICTION, new Object[0]);
                }
            });
        }

        public void increaseSentMessages() {
            this.sentMessages++;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(OSourceConstants.UPDATE_CHAT_RESTRICTION, new Object[0]);
                }
            });
        }

        public void requestStop() {
            this.stopRequested = true;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(OSourceConstants.UPDATE_CHAT_RESTRICTION, new Object[0]);
                }
            });
        }

        public void setState(int i) {
            this.state = i;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(OSourceConstants.UPDATE_CHAT_RESTRICTION, new Object[0]);
                }
            });
        }
    }

    public static void forceStop() {
        forwardStates.clear();
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(OSourceConstants.UPDATE_CHAT_RESTRICTION, new Object[0]);
            }
        });
    }

    public static void forwardMessages(int i, ArrayList<MessageObject> arrayList, long j, boolean z, boolean z2, int i2, int i3, MessageObject messageObject, ForwardState forwardState, int i4, long j2, long j3, MessageSuggestionParams messageSuggestionParams) {
        forwardMessages(i, arrayList, j, z, z2, i2, i3, messageObject, forwardState, new ForwardContext(i4, j2, j3, messageSuggestionParams));
    }

    /* JADX WARN: Code duplicated, block: B:134:0x0326 A[Catch: all -> 0x013c, PHI: r30 r31 r34
      0x0326: PHI (r30v4 android.util.LongSparseArray) = 
      (r30v1 android.util.LongSparseArray)
      (r30v1 android.util.LongSparseArray)
      (r30v1 android.util.LongSparseArray)
      (r30v5 android.util.LongSparseArray)
     binds: [B:113:0x02c8, B:130:0x031a, B:109:0x028b, B:96:0x0240] A[DONT_GENERATE, DONT_INLINE]
      0x0326: PHI (r31v4 android.util.LongSparseArray) = 
      (r31v1 android.util.LongSparseArray)
      (r31v1 android.util.LongSparseArray)
      (r31v1 android.util.LongSparseArray)
      (r31v5 android.util.LongSparseArray)
     binds: [B:113:0x02c8, B:130:0x031a, B:109:0x028b, B:96:0x0240] A[DONT_GENERATE, DONT_INLINE]
      0x0326: PHI (r34v5 boolean) = (r34v0 boolean), (r34v0 boolean), (r34v2 boolean), (r34v6 boolean) binds: [B:113:0x02c8, B:130:0x031a, B:109:0x028b, B:96:0x0240] A[DONT_GENERATE, DONT_INLINE], TRY_LEAVE, TryCatch #1 {all -> 0x013c, blocks: (B:52:0x0122, B:61:0x0158, B:63:0x0163, B:65:0x0171, B:67:0x018a, B:73:0x01b6, B:77:0x01cb, B:80:0x01d3, B:81:0x01e1, B:83:0x01e7, B:87:0x01f1, B:89:0x0206, B:91:0x020c, B:95:0x0219, B:134:0x0326, B:98:0x0246, B:102:0x0272, B:105:0x027b, B:109:0x028b, B:110:0x02af, B:115:0x02cc, B:118:0x02d3, B:120:0x02d9, B:121:0x02dd, B:125:0x02e8, B:129:0x02f3, B:131:0x031c, B:124:0x02e6, B:133:0x0322, B:76:0x01c6, B:64:0x016d), top: B:145:0x0122 }] */
    private static void forwardMessages(int account, ArrayList<MessageObject> messages, long peer, boolean hideCaption, boolean notify, int scheduleDate, int scheduleRepeatPeriod, MessageObject replyToTopMsg, ForwardState parentState, ForwardContext context) {
        final boolean ownsState = parentState == null;
        final ForwardState state = ownsState ? new ForwardState(1) : parentState;
        forwardStates.put(peer, state);
        try {
            final ArrayList<MessageObject> toDownload = new ArrayList<>();
            final LongSparseArray<Long> groupRemaining = new LongSparseArray<>();
            final LongSparseArray<Long> groupIds = new LongSparseArray<>();
            final boolean fullForward = isFullOSourceForwardsNeeded(account, messages);
            for (MessageObject message : messages) {
                if ((fullForward || OSourceMessageUtils.isUnforwardable(message)) && OSourceMessageUtils.isMediaDownloadable(message, false)) {
                    toDownload.add(message);
                }
                final long groupId = message.getGroupId();
                if (groupId != 0) {
                    groupRemaining.put(groupId, groupRemaining.get(groupId, 0L) + 1);
                    if (groupIds.get(groupId) == null) {
                        groupIds.put(groupId, Utilities.random.nextLong());
                    }
                }
            }
            if (!toDownload.isEmpty()) {
                state.setState(1);
                OSourceSequentialUtils.loadDocumentsSync(account, toDownload);
            }
            state.totalMessages = messages.size();
            state.sentMessages = 0;
            state.setState(2);
            for (MessageObject messageObject : messages) {
                if (state.stopRequested) {
                    break;
                }
                if (OSourceRichForward.canForward(account, messageObject, peer)) {
                    state.setState(1);
                    final ArrayList<TLGen_InputUser> richAttachments = new ArrayList<>();
                    final TLGen_RichMessage richMessage = OSourceRichForward.prepare(account, messageObject, richAttachments);
                    state.setState(2);
                    if (richMessage != null) {
                        OSourceSequentialUtils.sendRichMessageSync(account, richMessage, richAttachments, peer, replyToTopMsg, replyToTopMsg, notify, scheduleDate, scheduleRepeatPeriod, context.payStars, context.monoForumPeerId, context.consumeSuggestionParams());
                        state.increaseSentMessages();
                        continue;
                    }
                }
                final CharSequence messageText = ChatUtils.getInstance().getMessageText(messageObject, null);
                String text = messageText == null ? "" : messageText.toString();
                final boolean hasMedia = OSourceMessageUtils.isMediaDownloadable(messageObject, false);
                final long groupId = messageObject.getGroupId();
                final Long newGroupId = groupIds.get(groupId, 0L);
                boolean lastInGroup = false;
                if (groupId != 0) {
                    final long remaining = groupRemaining.get(groupId) - 1;
                    groupRemaining.put(groupId, remaining);
                    lastInGroup = remaining == 0;
                }
                final String path = OSourceAttachments.getInstance(account).getExistingPath(messageObject, false);
                final File file = TextUtils.isEmpty(path) ? null : new File(path);
                if (TextUtils.isEmpty(text) && !hasMedia) {
                    state.decreaseTotalMessages();
                    continue;
                }
                final boolean spoiler = messageObject.hasMediaSpoilers() && !messageObject.isHiddenSensitive();
                final boolean invertMedia = messageObject.messageOwner.invert_media;
                final TLRPC.Document document = OSourceMessageUtils.getDocument(messageObject.messageOwner);
                final TLRPC.Photo photo = OSourceMessageUtils.getPhoto(messageObject.messageOwner);
                final ArrayList<TLRPC.MessageEntity> entities = messageObject.messageOwner.entities;
                if (!messageObject.isAnimatedEmoji() && (messageObject.isSticker() || messageObject.isAnimatedSticker())) {
                    OSourceSequentialUtils.sendStickerMessageSync(account, document, null, peer, replyToTopMsg, replyToTopMsg, notify, scheduleDate, scheduleRepeatPeriod, false, context.payStars, context.monoForumPeerId, context.consumeSuggestionParams());
                    state.increaseSentMessages();
                } else if (!hasMedia) {
                    OSourceSequentialUtils.sendTextMessageSync(account, text, peer, replyToTopMsg, replyToTopMsg, null, false, entities, notify, scheduleDate, scheduleRepeatPeriod, context.payStars, context.monoForumPeerId, context.consumeSuggestionParams());
                    state.increaseSentMessages();
                } else if (document != null) {
                    if (file == null || !file.exists()) {
                        state.decreaseTotalMessages();
                        continue;
                    }
                    OSourceSequentialUtils.sendDocumentMessageSync(account, mapDocument(account, messageObject, document, file, false), file.getAbsolutePath(), peer, replyToTopMsg, replyToTopMsg, hideCaption ? null : text, hideCaption ? null : entities, notify, scheduleDate, scheduleRepeatPeriod, newGroupId, lastInGroup, spoiler, invertMedia, context.payStars, context.monoForumPeerId, context.consumeSuggestionParams());
                    state.increaseSentMessages();
                } else if (photo != null) {
                    final TLRPC.TL_photo mapped = file == null || !file.exists() ? null : mapPhoto(account, photo, file);
                    if (mapped == null) {
                        state.decreaseTotalMessages();
                        continue;
                    }
                    if (!TextUtils.isEmpty(photo.caption)) {
                        text = photo.caption;
                    }
                    if (OSourceSequentialUtils.sendPhotoMessageSync(account, mapped, file.getAbsolutePath(), peer, replyToTopMsg, replyToTopMsg, hideCaption ? null : text, hideCaption ? null : entities, notify, scheduleDate, scheduleRepeatPeriod, newGroupId, lastInGroup, spoiler, invertMedia, context.payStars, context.monoForumPeerId, context.consumeSuggestionParams())) {
                        state.increaseSentMessages();
                    } else {
                        state.decreaseTotalMessages();
                    }
                } else {
                    state.increaseSentMessages();
                }
            }
            state.setState(3);
        } finally {
            if (ownsState) {
                forwardStates.remove(peer, state);
            }
        }
    }

    public static String getForwardingStatus(long j) {
        String string;
        ForwardState forwardState = forwardStates.get(Long.valueOf(j));
        if (forwardState == null) {
            return null;
        }
        String string2 = LocaleController.formatString(R.string.OSourceForwardStatusSentCount, Integer.valueOf(forwardState.sentMessages), Integer.valueOf(forwardState.totalMessages));
        String string3 = LocaleController.formatString(R.string.OSourceForwardStatusChunkCount, Integer.valueOf(forwardState.currentChunk + 1), Integer.valueOf(forwardState.totalChunks));
        if (forwardState.totalChunks > 1) {
            string2 = string2 + " \u2022 " + string3;
        }
        int i = forwardState.state;
        if (i == 0) {
            string = LocaleController.getString(R.string.OSourceForwardStatusPreparing);
        } else {
            if (i == 1) {
                return LocaleController.getString(R.string.OSourceForwardStatusLoadingMedia);
            }
            string = i == 2 ? LocaleController.getString(R.string.OSourceForwardStatusForwarding) : LocaleController.getString(R.string.OSourceForwardStatusFinished);
        }
        return string + "\n" + string2;
    }

    public static DispatchQueue getQueue() {
        return queue;
    }

    public static void intelligentForward(int i, ArrayList<MessageObject> arrayList, long j, boolean z, boolean z2, boolean z3, int i2, int i3, MessageObject messageObject, int i4, long j2, long j3, MessageSuggestionParams messageSuggestionParams) {
        ForwardContext forwardContext = new ForwardContext(i4, j2, j3, messageSuggestionParams);
        ArrayList arrayList2 = new ArrayList();
        ArrayList arrayList3 = new ArrayList();
        ForwardChunk forwardChunk = new ForwardChunk(isOSourceForwardNeeded(arrayList.get(0)), arrayList3);
        int size = arrayList.size();
        int i5 = 0;
        while (i5 < size) {
            MessageObject messageObject2 = arrayList.get(i5);
            i5++;
            MessageObject messageObject3 = messageObject2;
            if (isOSourceForwardNeeded(messageObject3) != forwardChunk.isOSourceForwardNeeded) {
                arrayList2.add(forwardChunk);
                arrayList3 = new ArrayList();
                forwardChunk = new ForwardChunk(isOSourceForwardNeeded(messageObject3), arrayList3);
            }
            arrayList3.add(messageObject3);
        }
        arrayList2.add(forwardChunk);
        ForwardState forwardState = new ForwardState(arrayList2.size());
        forwardStates.put(Long.valueOf(j), forwardState);
        try {
            int size2 = arrayList2.size();
            int i6 = 0;
            while (i6 < size2) {
                int i7 = i6 + 1;
                ForwardChunk forwardChunk2 = (ForwardChunk) arrayList2.get(i6);
                if (forwardChunk2.isOSourceForwardNeeded) {
                    ForwardContext forwardContext2 = forwardContext;
                    forwardMessages(i, forwardChunk2.messages, j, z2, z3, i2, i3, messageObject, forwardState, forwardContext2);
                    forwardContext = forwardContext2;
                } else {
                    forwardState.totalMessages = forwardChunk2.messages.size();
                    forwardState.sentMessages = 0;
                    forwardState.setState(2);
                    OSourceSequentialUtils.forwardMessagesSync(i, forwardChunk2.messages, j, z, z2, z3, i2, i3, messageObject, forwardContext.consumeVideoTimestamp(), forwardContext.payStars, forwardContext.monoForumPeerId, forwardContext.consumeSuggestionParams());
                    forwardState.sentMessages = forwardState.totalMessages;
                    forwardState.setState(3);
                }
                forwardState.increaseChunk();
                i6 = i7;
            }
            forwardState.setState(3);
        } finally {
            forwardStates.remove(Long.valueOf(j), forwardState);
        }
    }

    public static boolean isOSourceForwardNeeded(ArrayList<MessageObject> arrayList) {
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            MessageObject messageObject = arrayList.get(i);
            i++;
            if (isOSourceForwardNeeded(messageObject)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isOSourceForwardNeeded(MessageObject messageObject) {
        return OSourceMessageUtils.isUnforwardable(messageObject);
    }

    public static boolean isForwarding(long j) {
        int i;
        ForwardState forwardState = forwardStates.get(Long.valueOf(j));
        if (j == 0 || forwardState == null || (i = forwardState.state) == 3) {
            return false;
        }
        int i2 = forwardState.currentChunk;
        int i3 = forwardState.totalChunks;
        if (i2 >= i3 || forwardState.stopRequested) {
            return false;
        }
        return !(i3 == 0 || forwardState.totalMessages == 0) || i == 1;
    }

    public static boolean isFullOSourceForwardsNeeded(int i, ArrayList<MessageObject> arrayList) {
        return isFullOSourceForwardsNeeded(i, arrayList.get(0));
    }

    public static boolean isFullOSourceForwardsNeeded(int i, MessageObject messageObject) {
        return OSourceMessageUtils.isChatNoForwards(i, messageObject.getDialogId());
    }

    private static TLRPC.TL_document mapDocument(int i, MessageObject messageObject, TLRPC.Document document, File file, boolean z) {
        TLRPC.TL_document tL_document = new TLRPC.TL_document();
        tL_document.flags = document.flags;
        tL_document.file_reference = z ? document.file_reference : new byte[0];
        tL_document.dc_id = z ? document.dc_id : Integer.MIN_VALUE;
        tL_document.user_id = document.user_id;
        tL_document.version = document.version;
        tL_document.mime_type = document.mime_type;
        tL_document.file_name = document.file_name;
        tL_document.file_name_fixed = document.file_name_fixed;
        tL_document.date = AccountInstance.getInstance(i).getConnectionsManager().getCurrentTime();
        if (file != null) {
            tL_document.size = (int) file.length();
        }
        tL_document.thumbs = document.thumbs;
        tL_document.video_thumbs = document.video_thumbs;
        tL_document.localThumbPath = document.localThumbPath;
        tL_document.attributes = document.attributes;
        if (file != null) {
            tL_document.localPath = file.getAbsolutePath();
        }
        if (messageObject.isGif()) {
            tL_document.mime_type = "image/gif";
        }
        return tL_document;
    }

    private static TLRPC.TL_photo mapPhoto(int i, TLRPC.Photo photo, File file) {
        TLRPC.TL_photo tL_photoGeneratePhotoSizes = SendMessagesHelper.getInstance(i).generatePhotoSizes(file.getAbsolutePath(), null);
        if (tL_photoGeneratePhotoSizes == null) {
            return null;
        }
        tL_photoGeneratePhotoSizes.flags = photo.flags;
        tL_photoGeneratePhotoSizes.has_stickers = photo.has_stickers;
        tL_photoGeneratePhotoSizes.date = AccountInstance.getInstance(i).getConnectionsManager().getCurrentTime();
        tL_photoGeneratePhotoSizes.geo = photo.geo;
        tL_photoGeneratePhotoSizes.caption = photo.caption;
        return tL_photoGeneratePhotoSizes;
    }

    public static boolean stop(long j) {
        ForwardState forwardState = forwardStates.get(Long.valueOf(j));
        if (forwardState == null) {
            return false;
        }
        forwardState.requestStop();
        return true;
    }
}
