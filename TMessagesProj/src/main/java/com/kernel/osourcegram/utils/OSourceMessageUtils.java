package com.kernel.osourcegram.utils;

import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.util.Pair;
import androidx.collection.LongSparseArray;
import com.exteragram.messenger.utils.chats.ChatUtils;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.OSourceState;
import com.kernel.osourcegram.controllers.OSourceGhostController;
import com.kernel.osourcegram.utils.filters.OSourceRichMessageTextExtractor;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.Triple;
import org.mvel2.asm.Opcodes;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_iv;
import org.telegram.tgnet.tl.TL_keyboard;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.ColoredImageSpan;
import org.telegram.ui.Components.TranscribeButton;

public abstract class OSourceMessageUtils {
    private static SpannableStringBuilder burntIcon;
    private static SpannableStringBuilder crossIcon;
    private static SpannableStringBuilder expiringIcon;
    private static SpannableStringBuilder eyeCrossedIcon;
    private static SpannableStringBuilder oneViewIcon;
    private static SpannableStringBuilder trashBinIcon;
    private static final LinkedHashMap<String, Boolean> pseudoReplyGroupIds = new LinkedHashMap<String, Boolean>() {
        @Override
        public boolean removeEldestEntry(Map.Entry<String, Boolean> entry) {
            return size() > 16;
        }
    };
    private static final SpannableStringBuilder[][] inlineIcons = (SpannableStringBuilder[][]) Array.newInstance((Class<?>) SpannableStringBuilder.class, 2, 3);
    public static int[] deletedColors = {Opcodes.V_PREVIEW, -2349530, -2414729, -4184365, -7130134, -11581723, -14326805};

    private static int adjustScheduleTimeForProxy(int i) {
        return !SharedConfig.isProxyEnabled() ? i : ((i * 6) + 4) / 5;
    }

    private static boolean canHoldCaption(TLRPC.TL_document tL_document) {
        if (tL_document == null) {
            return false;
        }
        ArrayList<TLRPC.DocumentAttribute> arrayList = tL_document.attributes;
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            TLRPC.DocumentAttribute documentAttribute = arrayList.get(i);
            i++;
            TLRPC.DocumentAttribute documentAttribute2 = documentAttribute;
            if ((documentAttribute2 instanceof TLRPC.TL_documentAttributeSticker) || (documentAttribute2 instanceof TLRPC.TL_documentAttributeCustomEmoji) || ((documentAttribute2 instanceof TLRPC.TL_documentAttributeVideo) && documentAttribute2.round_message)) {
                return false;
            }
        }
        return !MessageObject.isAnimatedStickerDocument(tL_document, true);
    }

    public static int compareMessages(TLRPC.Message message, TLRPC.Message message2) {
        int i;
        int i2;
        if (message != null && message2 != null) {
            int i3 = message.id;
            if (i3 <= 0 || (i2 = message2.id) <= 0) {
                if (i3 >= 0 || (i = message2.id) >= 0) {
                    int i4 = message.date;
                    int i5 = message2.date;
                    if (i4 > i5) {
                        return -1;
                    }
                    if (i4 < i5) {
                        return 1;
                    }
                } else {
                    if (i3 < i) {
                        return -1;
                    }
                    if (i3 > i) {
                        return 1;
                    }
                }
            } else {
                if (i3 > i2) {
                    return -1;
                }
                if (i3 < i2) {
                    return 1;
                }
            }
        }
        return 0;
    }

    private static CharSequence extract(MessageObject messageObject) {
        TLGen_RichMessage richMessage;
        StringBuilder sb = new StringBuilder();
        if (messageObject.type == 36 && (richMessage = messageObject.messageOwner.rich_message) != null) {
            sb.append(OSourceRichMessageTextExtractor.extract(richMessage));
        } else if (!TextUtils.isEmpty(messageObject.messageText) && messageObject.messageText != LocaleController.getString(R.string.AttachVideo) && messageObject.messageText != LocaleController.getString(R.string.AttachPhoto) && messageObject.messageText != LocaleController.getString(R.string.Album)) {
            sb.append(messageObject.messageText);
            sb.append("\n");
        }
        if (!TextUtils.isEmpty(messageObject.caption)) {
            sb.append(messageObject.caption);
            sb.append("\n");
        }
        if (messageObject.isVoiceTranscriptionOpen() && !TranscribeButton.isTranscribing(messageObject)) {
            sb.append(messageObject.getVoiceTranscription());
            sb.append("\n");
        }
        String restrictionReason = MessagesController.getInstance(messageObject.currentAccount).getRestrictionReason(messageObject.messageOwner.restriction_reason);
        if (!TextUtils.isEmpty(restrictionReason)) {
            sb.append(restrictionReason);
            sb.append("\n");
        }
        return sb;
    }

    private static CharSequence extract(MessageObject messageObject, MessageObject.GroupedMessages groupedMessages) {
        if (groupedMessages == null) {
            return extract(messageObject);
        }
        StringBuilder sb = new StringBuilder();
        int size = groupedMessages.messages.size();
        for (int i = 0; i < size; i++) {
            sb.append(extract(groupedMessages.messages.get(i)));
        }
        return sb;
    }

    public static CharSequence extractAllText(MessageObject messageObject, MessageObject.GroupedMessages groupedMessages) {
        ArrayList<TL_keyboard.KeyboardInlineButtonRow> arrayList;
        ArrayList<TLGen_KeyboardButtonRow> arrayList2;
        StringBuilder sb = new StringBuilder(extract(messageObject, groupedMessages));
        ArrayList<TLRPC.MessageEntity> arrayList3 = messageObject.messageOwner.entities;
        int i = 0;
        if (arrayList3 != null && !arrayList3.isEmpty()) {
            ArrayList<TLRPC.MessageEntity> arrayList4 = messageObject.messageOwner.entities;
            int size = arrayList4.size();
            int i2 = 0;
            while (i2 < size) {
                TLRPC.MessageEntity messageEntity = arrayList4.get(i2);
                i2++;
                TLRPC.MessageEntity messageEntity2 = messageEntity;
                if (messageEntity2 instanceof TLRPC.TL_messageEntityTextUrl) {
                    sb.append("\n");
                    sb.append(messageEntity2.url);
                }
            }
            sb.append("\n");
        }
        ArrayList arrayList5 = new ArrayList();
        TLRPC.ReplyMarkup replyMarkup = messageObject.messageOwner.reply_markup;
        if ((replyMarkup instanceof TLRPC.TL_replyKeyboardMarkup) && (arrayList2 = ((TLRPC.TL_replyKeyboardMarkup) replyMarkup).rows) != null) {
            int size2 = arrayList2.size();
            int i3 = 0;
            while (i3 < size2) {
                TLGen_KeyboardButtonRow keyboardButtonRow = arrayList2.get(i3);
                i3++;
                arrayList5.addAll(keyboardButtonRow.buttons);
            }
        } else if ((replyMarkup instanceof TLRPC.TL_replyInlineMarkup) && (arrayList = ((TLRPC.TL_replyInlineMarkup) replyMarkup).rows) != null) {
            int size3 = arrayList.size();
            int i4 = 0;
            while (i4 < size3) {
                TL_keyboard.KeyboardInlineButtonRow keyboardInlineButtonRow = arrayList.get(i4);
                i4++;
                arrayList5.addAll(keyboardInlineButtonRow.buttons);
            }
        }
        if (!arrayList5.isEmpty()) {
            sb.append("\n");
            int size4 = arrayList5.size();
            while (i < size4) {
                Object obj = arrayList5.get(i);
                i++;
                TL_keyboard.KeyboardButtonProto keyboardButtonProto = (TL_keyboard.KeyboardButtonProto) obj;
                sb.append("<button>");
                sb.append(keyboardButtonProto.getText());
                sb.append(" ");
                sb.append(keyboardButtonProto.getUrl());
                sb.append("</button>\n");
            }
        }
        sb.append("\n<type>");
        sb.append(messageObject.type);
        sb.append("</type>");
        return sb;
    }

    public static MessageObject extractFromUpdates(int i, long j, Integer num, LongSparseArray<ArrayList<MessageObject>> longSparseArray, ArrayList<TLRPC.Message> arrayList, ArrayList<MessageObject> arrayList2) {
        TLGen_Peer peer;
        TLGen_Peer peer2;
        ArrayList<MessageObject> arrayList3;
        TLGen_Peer peer3;
        int i2 = 0;
        if (longSparseArray != null && !longSparseArray.isEmpty() && (arrayList3 = longSparseArray.get(j)) != null) {
            int size = arrayList3.size();
            int i3 = 0;
            while (i3 < size) {
                MessageObject messageObject = arrayList3.get(i3);
                i3++;
                MessageObject messageObject2 = messageObject;
                if (messageObject2.getId() == num.intValue() && (messageObject2.getDialogId() == j || (j == 0 && ((peer3 = messageObject2.messageOwner.peer_id) == null || peer3.channel_id == 0)))) {
                    return messageObject2;
                }
            }
        }
        if (arrayList != null && !arrayList.isEmpty()) {
            int size2 = arrayList.size();
            int i4 = 0;
            while (i4 < size2) {
                TLRPC.Message message = arrayList.get(i4);
                i4++;
                TLRPC.Message message2 = message;
                if (message2.id == num.intValue() && (MessageObject.getDialogId(message2) == j || (j == 0 && ((peer2 = message2.peer_id) == null || peer2.channel_id == 0)))) {
                    return new MessageObject(i, message2, false, false);
                }
            }
        }
        if (arrayList2 == null || arrayList2.isEmpty()) {
            return null;
        }
        int size3 = arrayList2.size();
        while (i2 < size3) {
            MessageObject messageObject3 = arrayList2.get(i2);
            i2++;
            MessageObject messageObject4 = messageObject3;
            if (messageObject4.getId() == num.intValue() && (messageObject4.getDialogId() == j || (j == 0 && ((peer = messageObject4.messageOwner.peer_id) == null || peer.channel_id == 0)))) {
                return messageObject4;
            }
        }
        return null;
    }

    public static Triple<CharSequence, Integer, Boolean> formatTTL(MessageObject messageObject, boolean z) {
        TLRPC.Message message;
        int i;
        TLRPC.MessageMedia messageMedia;
        if (messageObject == null || (message = messageObject.messageOwner) == null || (i = message.ttl) == 0 || (messageMedia = message.media) == null || (messageMedia instanceof TLRPC.TL_messageMediaEmpty) || message.osourceDeleted) {
            return null;
        }
        if (i < 0) {
            i = 0;
        }
        initializeIcons();
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        boolean zIsMessageBurned = OSourceState.isMessageBurned(messageObject.currentAccount, messageObject.getDialogId(), messageObject.getId());
        if (i != Integer.MAX_VALUE) {
            CharSequence burntIcon2 = zIsMessageBurned ? getBurntIcon() : expiringIcon;
            int burntIconWidth = zIsMessageBurned ? getBurntIconWidth() : Theme.chat_expiringDrawable.getIntrinsicWidth();
            if (z) {
                spannableStringBuilder = spannableStringBuilder.append(burntIcon2).append((CharSequence) " ");
            }
            return new Triple<>(spannableStringBuilder.append((CharSequence) String.valueOf(i)).append((CharSequence) "s"), Integer.valueOf(burntIconWidth), Boolean.TRUE);
        }
        if (messageObject.isVoice() || messageObject.isRoundVideo()) {
            if (zIsMessageBurned && z) {
                return new Triple<>(spannableStringBuilder.append(getBurntIcon()).append((CharSequence) " "), Integer.valueOf(getBurntIconWidth()), Boolean.FALSE);
            }
            return null;
        }
        CharSequence burntIcon3 = zIsMessageBurned ? getBurntIcon() : oneViewIcon;
        int burntIconWidth2 = zIsMessageBurned ? getBurntIconWidth() : Theme.chat_oneViewDrawable.getIntrinsicWidth();
        if (z) {
            spannableStringBuilder = spannableStringBuilder.append(burntIcon3).append((CharSequence) " ");
        }
        return new Triple<>(spannableStringBuilder.append((CharSequence) LocaleController.getString(R.string.OneViewTTL)), Integer.valueOf(burntIconWidth2), Boolean.TRUE);
    }

    private static CharSequence getBurntIcon() {
        initializeIcons();
        return new SpannableStringBuilder().append((CharSequence) burntIcon);
    }

    private static int getBurntIconWidth() {
        initializeIcons();
        return Theme.chat_burntDrawable.getIntrinsicWidth();
    }

    public static CharSequence getDeletedIcon() {
        SpannableStringBuilder spannableStringBuilder;
        initializeIcons();
        if (OSourceConfig.getDeletedIcon() == 0) {
            return new SpannableStringBuilder();
        }
        SpannableStringBuilder spannableStringBuilder2 = new SpannableStringBuilder();
        if (OSourceConfig.getDeletedIcon() == 1) {
            spannableStringBuilder = trashBinIcon;
        } else {
            spannableStringBuilder = OSourceConfig.getDeletedIcon() == 2 ? crossIcon : eyeCrossedIcon;
        }
        return spannableStringBuilder2.append((CharSequence) spannableStringBuilder);
    }

    public static CharSequence getDeletedIconInline(int i) {
        Drawable drawableMutate;
        initializeIcons();
        int deletedIcon = OSourceConfig.getDeletedIcon();
        if (deletedIcon == 0) {
            return new SpannableStringBuilder();
        }
        SpannableStringBuilder[][] spannableStringBuilderArr = inlineIcons;
        int i2 = deletedIcon - 1;
        SpannableStringBuilder spannableStringBuilder = spannableStringBuilderArr[i][i2];
        if (spannableStringBuilder != null) {
            return spannableStringBuilder;
        }
        if (deletedIcon == 1) {
            drawableMutate = Theme.chat_trashBinDrawable;
        } else {
            drawableMutate = deletedIcon == 2 ? Theme.chat_crossDrawable : Theme.chat_eyeCrossedDrawable;
        }
        if (drawableMutate == null) {
            return new SpannableStringBuilder();
        }
        Drawable.ConstantState constantState = drawableMutate.getConstantState();
        if (constantState != null) {
            drawableMutate = constantState.newDrawable().mutate();
        }
        SpannableStringBuilder spannableStringBuilder2 = new SpannableStringBuilder("\u200b ");
        ColoredImageSpan coloredImageSpan = new ColoredImageSpan(drawableMutate);
        if (deletedIcon == 3) {
            coloredImageSpan.setTranslateX(-AndroidUtilities.dp(1.0f));
        }
        spannableStringBuilder2.setSpan(coloredImageSpan, 0, 1, 33);
        spannableStringBuilderArr[i][i2] = spannableStringBuilder2;
        return spannableStringBuilder2;
    }

    public static Drawable getDeletedIconPreviewDrawable() {
        if (OSourceConfig.getDeletedIcon() == 0) {
            return null;
        }
        if (OSourceConfig.getDeletedIcon() == 1) {
            return Theme.chat_trashBinPreviewDrawable;
        }
        return OSourceConfig.getDeletedIcon() == 2 ? Theme.chat_crossPreviewDrawable : Theme.chat_eyeCrossedPreviewDrawable;
    }

    public static int getDeletedIconWidth() {
        initializeIcons();
        if (OSourceConfig.getDeletedIcon() == 0) {
            return 0;
        }
        if (OSourceConfig.getDeletedIcon() == 1) {
            return Theme.chat_trashBinDrawable.getIntrinsicWidth();
        }
        return OSourceConfig.getDeletedIcon() == 2 ? Theme.chat_crossDrawable.getIntrinsicWidth() : Theme.chat_eyeCrossedDrawable.getIntrinsicWidth();
    }

    private static TLObject getDialogFromAccountNumber(int i, long j) {
        TLObject userOrChat = MessagesController.getInstance(i).getUserOrChat(j);
        if (userOrChat != null) {
            return userOrChat;
        }
        TLGen_User userSync = MessagesStorage.getInstance(i).getUserSync(j);
        if (userSync != null) {
            return userSync;
        }
        TLGen_Chat chatSync = MessagesStorage.getInstance(i).getChatSync(j);
        return chatSync != null ? chatSync : MessagesStorage.getInstance(i).getChatSync(Math.abs(j));
    }

    public static TLObject getDialogInAnyWay(long j, Integer num) {
        return getDialogInAnyWay(j, num, true);
    }

    public static TLObject getDialogInAnyWay(long j, Integer num, boolean z) {
        TLObject dialogFromAccountNumber;
        TLObject dialogFromAccountNumber2 = getDialogFromAccountNumber(num.intValue(), j);
        if (dialogFromAccountNumber2 != null) {
            return dialogFromAccountNumber2;
        }
        for (int i = 0; i < 16; i++) {
            if (i != num.intValue() && UserConfig.isValidAccount(i) && (dialogFromAccountNumber = getDialogFromAccountNumber(i, j)) != null) {
                return dialogFromAccountNumber;
            }
        }
        if (!z) {
            return null;
        }
        TLGen_Chat_chat tL_chat = new TLGen_Chat_chat();
        tL_chat.id = j;
        tL_chat.title = "Unknown (ID: " + j + ")";
        return tL_chat;
    }

    public static TLRPC.Document getDocument(TLRPC.Message message) {
        if (message == null) {
            return null;
        }
        TLObject media = getMedia(message);
        if (media instanceof TLRPC.Document) {
            return (TLRPC.Document) media;
        }
        return null;
    }

    public static TLObject getMedia(TLRPC.Message message) {
        if (message == null) {
            return null;
        }
        TLRPC.Document document = MessageObject.getDocument(message);
        if (document != null) {
            return document;
        }
        TLRPC.Photo photo = MessageObject.getPhoto(message);
        if (photo != null) {
            return photo;
        }
        TLRPC.MessageMedia media = MessageObject.getMedia(message);
        if (media != null && (media instanceof TLRPC.TL_messageMediaPaidMedia)) {
            TLRPC.TL_messageMediaPaidMedia tL_messageMediaPaidMedia = (TLRPC.TL_messageMediaPaidMedia) media;
            if (!tL_messageMediaPaidMedia.extended_media.isEmpty()) {
                TLGen_MessageExtendedMedia messageExtendedMedia = tL_messageMediaPaidMedia.extended_media.get(0);
                if (messageExtendedMedia instanceof TLGen_MessageExtendedMedia_messageExtendedMedia) {
                    TLRPC.MessageMedia messageMedia = ((TLGen_MessageExtendedMedia_messageExtendedMedia) messageExtendedMedia).media;
                    TLRPC.Document document2 = messageMedia.document;
                    if (document2 != null) {
                        return document2;
                    }
                    TLRPC.Photo photo2 = messageMedia.photo;
                    if (photo2 != null) {
                        return photo2;
                    }
                }
            }
        }
        return null;
    }

    public static long getMessageSize(MessageObject messageObject) {
        long size = messageObject.getSize();
        if (size != 0) {
            return size;
        }
        if (messageObject.isPhoto()) {
            return getPhotoSize(MessageObject.getPhoto(messageObject.messageOwner));
        }
        return 0L;
    }

    public static int getMinRealId(ArrayList<MessageObject> arrayList) {
        for (int size = arrayList.size() - 1; size >= 0; size--) {
            MessageObject messageObject = arrayList.get(size);
            if (messageObject != null && messageObject.getId() > 0 && !MessageObject.isEphemeralMessageId(messageObject.getId()) && messageObject.isSent()) {
                return messageObject.getId();
            }
        }
        return Integer.MAX_VALUE;
    }

    public static TLRPC.Photo getPhoto(TLRPC.Message message) {
        if (message == null) {
            return null;
        }
        TLObject media = getMedia(message);
        if (media instanceof TLRPC.Photo) {
            return (TLRPC.Photo) media;
        }
        return null;
    }

    public static long getPhotoSize(TLRPC.Photo photo) {
        TLRPC.PhotoSize closestPhotoSizeWithSize;
        if (photo == null || (closestPhotoSizeWithSize = FileLoader.getClosestPhotoSizeWithSize(photo.sizes, AndroidUtilities.getPhotoSize(true))) == null) {
            return 0L;
        }
        return closestPhotoSizeWithSize.size;
    }

    public static int getScheduleTime() {
        return adjustScheduleTimeForProxy(12);
    }

    public static int getScheduleTime(TLRPC.TL_photo tL_photo, TLRPC.TL_document tL_document) {
        if (tL_document != null && tL_document.access_hash != 0 && (MessageObject.isStickerDocument(tL_document) || MessageObject.isAnimatedStickerDocument(tL_document, true))) {
            return getScheduleTime();
        }
        if (tL_document != null && tL_document.access_hash != 0 && MessageObject.isGifDocument(tL_document)) {
            return getScheduleTime();
        }
        long photoSize = getPhotoSize(tL_photo);
        long j = tL_document == null ? 0L : tL_document.size;
        float fMax = photoSize != 0 ? 12.0f + Math.max(6, (int) Math.ceil(((photoSize / 1024.0f) / 1024.0f) * 4.5f)) : 12.0f;
        if (j != 0) {
            fMax += Math.max(6, (int) Math.ceil(((j / 1024.0f) / 1024.0f) * 4.5f));
        }
        return adjustScheduleTimeForProxy((int) Math.ceil(fMax));
    }

    private static boolean hasUnrevealedPaidMedia(MessageObject messageObject) {
        TLRPC.Message message;
        return (messageObject == null || (message = messageObject.messageOwner) == null || !hasUnrevealedPaidMedia(message.media)) ? false : true;
    }

    private static boolean hasUnrevealedPaidMedia(TLRPC.MessageMedia messageMedia) {
        if (messageMedia instanceof TLRPC.TL_messageMediaPaidMedia) {
            TLRPC.TL_messageMediaPaidMedia tL_messageMediaPaidMedia = (TLRPC.TL_messageMediaPaidMedia) messageMedia;
            if (tL_messageMediaPaidMedia.stars_amount != 0) {
                if (tL_messageMediaPaidMedia.extended_media.isEmpty()) {
                    return true;
                }
                ArrayList<TLGen_MessageExtendedMedia> arrayList = tL_messageMediaPaidMedia.extended_media;
                int size = arrayList.size();
                int i = 0;
                while (i < size) {
                    TLGen_MessageExtendedMedia messageExtendedMedia = arrayList.get(i);
                    i++;
                    if (messageExtendedMedia instanceof TLGen_MessageExtendedMedia_messageExtendedMediaPreview) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static void initializeIcons() {
        if (trashBinIcon != null) {
            return;
        }
        trashBinIcon = new SpannableStringBuilder("\u200b");
        ColoredImageSpan coloredImageSpan = new ColoredImageSpan(Theme.chat_trashBinDrawable);
        if (OSourceConfig.getDeletedIconColor() > 0) {
            coloredImageSpan.setOverrideColor(deletedColors[OSourceConfig.getDeletedIconColor() - 1]);
        }
        trashBinIcon.setSpan(coloredImageSpan, 0, 1, 33);
        crossIcon = new SpannableStringBuilder("\u200b");
        ColoredImageSpan coloredImageSpan2 = new ColoredImageSpan(Theme.chat_crossDrawable);
        if (OSourceConfig.getDeletedIconColor() > 0) {
            coloredImageSpan2.setOverrideColor(deletedColors[OSourceConfig.getDeletedIconColor() - 1]);
        }
        crossIcon.setSpan(coloredImageSpan2, 0, 1, 33);
        eyeCrossedIcon = new SpannableStringBuilder("\u200b");
        ColoredImageSpan coloredImageSpan3 = new ColoredImageSpan(Theme.chat_eyeCrossedDrawable);
        coloredImageSpan3.setTranslateX(-AndroidUtilities.dp(1.0f));
        if (OSourceConfig.getDeletedIconColor() > 0) {
            coloredImageSpan3.setOverrideColor(deletedColors[OSourceConfig.getDeletedIconColor() - 1]);
        }
        eyeCrossedIcon.setSpan(coloredImageSpan3, 0, 1, 33);
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder("\u200b");
        oneViewIcon = spannableStringBuilder;
        spannableStringBuilder.setSpan(new ColoredImageSpan(Theme.chat_oneViewDrawable), 0, 1, 33);
        SpannableStringBuilder spannableStringBuilder2 = new SpannableStringBuilder("\u200b");
        expiringIcon = spannableStringBuilder2;
        spannableStringBuilder2.setSpan(new ColoredImageSpan(Theme.chat_expiringDrawable), 0, 1, 33);
        SpannableStringBuilder spannableStringBuilder3 = new SpannableStringBuilder("\u200b");
        burntIcon = spannableStringBuilder3;
        spannableStringBuilder3.setSpan(new ColoredImageSpan(Theme.chat_burntDrawable), 0, 1, 33);
    }

    public static boolean isOSourceDeleted(MessageObject messageObject) {
        return messageObject != null && isOSourceDeleted(messageObject.messageOwner);
    }

    public static boolean isOSourceDeleted(TLRPC.Message message) {
        return message != null && message.osourceDeleted;
    }

    public static boolean isChatNoForwards(int i, long j) {
        TLRPC.TL_chatBannedRights tL_chatBannedRights;
        TLGen_Chat chat;
        TLRPC.TL_chatBannedRights tL_chatBannedRights2;
        TLGen_UserFull userFull;
        MessagesController messagesController = MessagesController.getInstance(i);
        TLGen_Chat chat2 = messagesController.getChat(Long.valueOf(j));
        if (chat2 == null) {
            chat2 = messagesController.getChat(Long.valueOf(-j));
        }
        if (chat2 == null) {
            if (DialogObject.isUserDialog(j) && (userFull = messagesController.getUserFull(j)) != null) {
                return userFull.osourceNoforwards_peer_enabled || userFull.osourceNoforwards_my_enabled;
            }
            return false;
        }
        if ((chat2 instanceof TLGen_Chat_channelForbidden) || (chat2 instanceof TLGen_Chat_chatForbidden) || ((tL_chatBannedRights = chat2.banned_rights) != null && tL_chatBannedRights.view_messages)) {
            return true;
        }
        TLGen_InputChannel inputChannel = chat2.migrated_to;
        if (inputChannel == null || (chat = messagesController.getChat(Long.valueOf(inputChannel.channel_id))) == null) {
            return chat2.osourceNoforwards;
        }
        if ((chat instanceof TLGen_Chat_channelForbidden) || (chat instanceof TLGen_Chat_chatForbidden) || ((tL_chatBannedRights2 = chat2.banned_rights) != null && tL_chatBannedRights2.view_messages)) {
            return true;
        }
        return chat.osourceNoforwards;
    }

    public static boolean isExpiredMessage(MessageObject messageObject) {
        TLRPC.Message message;
        if (messageObject != null && (message = messageObject.messageOwner) != null) {
            TLRPC.MessageMedia messageMedia = message.media;
            if (messageMedia instanceof TLRPC.TL_messageMediaEmpty) {
                return true;
            }
            if (messageMedia instanceof TLRPC.TL_messageMediaDocument) {
                TLRPC.Document document = messageMedia.document;
                if (((document instanceof TLRPC.TL_documentEmpty) || document == null) && messageMedia.ttl_seconds != 0) {
                    return true;
                }
            }
            if ((messageMedia instanceof TLRPC.TL_messageMediaPhoto) && (messageMedia.photo instanceof TLRPC.TL_photoEmpty) && messageMedia.ttl_seconds != 0) {
                return true;
            }
        }
        return false;
    }

    public static boolean isMediaDownloadable(MessageObject messageObject, boolean z) {
        TLRPC.Message message;
        TLRPC.MessageMedia messageMedia;
        if (messageObject == null || (message = messageObject.messageOwner) == null || (messageMedia = message.media) == null || (messageMedia.photo instanceof TLRPC.TL_photoEmpty) || (messageMedia.document instanceof TLRPC.TL_documentEmpty) || MessageObject.isMediaEmpty(message)) {
            return false;
        }
        TLRPC.MessageMedia messageMedia2 = messageObject.messageOwner.media;
        if ((messageMedia2 instanceof TLRPC.TL_messageMediaPaidMedia) && ((TLRPC.TL_messageMediaPaidMedia) messageMedia2).stars_amount != 0) {
            return !hasUnrevealedPaidMedia(messageObject);
        }
        boolean z2 = (messageObject.isSecretMedia() && !messageObject.isVoice()) || messageObject.isGif() || messageObject.isNewGif() || messageObject.isRoundVideo() || messageObject.isVideo() || messageObject.isPhoto() || messageObject.isSticker() || messageObject.isAnimatedSticker();
        if (z || z2) {
            return z2;
        }
        return messageObject.isDocument() || messageObject.isMusic() || messageObject.isVoice();
    }

    public static boolean isUnforwardable(MessageObject messageObject) {
        TLRPC.Message message;
        if (messageObject == null || (message = messageObject.messageOwner) == null) {
            return false;
        }
        if ((message instanceof TLRPC.TL_message_secret) || (message instanceof TLRPC.TL_message_secret_layer72) || message.osourceDeleted || message.osourceNoforwards || message.ttl != 0) {
            return true;
        }
        TLRPC.MessageMedia messageMedia = message.media;
        return (messageMedia instanceof TLRPC.TL_messageMediaPaidMedia) && ((TLRPC.TL_messageMediaPaidMedia) messageMedia).stars_amount != 0;
    }

    public static boolean isUnrepliable(MessageObject messageObject) {
        TLRPC.Message message;
        if (messageObject == null || (message = messageObject.messageOwner) == null) {
            return false;
        }
        if (message.osourceDeleted || message.osourceNoforwards) {
            return true;
        }
        return isChatNoForwards(messageObject.currentAccount, messageObject.getDialogId());
    }

    public static boolean isUnsaveable(MessageObject messageObject) {
        TLRPC.Message message;
        if (messageObject == null || (message = messageObject.messageOwner) == null) {
            return false;
        }
        if (message.osourceDeleted || message.osourceNoforwards || message.ttl != 0 || messageObject.isVoice() || messageObject.isRoundVideo()) {
            return true;
        }
        TLRPC.MessageMedia messageMedia = messageObject.messageOwner.media;
        return (messageMedia instanceof TLRPC.TL_messageMediaPaidMedia) && ((TLRPC.TL_messageMediaPaidMedia) messageMedia).stars_amount != 0;
    }

    public static Pair<String, String> prependPseudoReply(String str, String str2, TLRPC.TL_photo tL_photo, TLRPC.TL_document tL_document, String str3, long j, ChatActivity.ReplyQuote replyQuote, MessageObject messageObject, ArrayList<TLRPC.MessageEntity> arrayList) {
        int length;
        String str4 = str;
        String str5 = str2;
        if (!TextUtils.isEmpty(str3) && pseudoReplyGroupIds.containsKey(str3)) {
            return new Pair<>(str4, str5);
        }
        int length2 = 0;
        boolean z = tL_photo != null || canHoldCaption(tL_document);
        if (TextUtils.isEmpty(str4) && TextUtils.isEmpty(str5) && !z) {
            return new Pair<>(str4, str5);
        }
        if (TextUtils.isEmpty(messageObject.messageText) || "null".contentEquals(messageObject.messageText)) {
            try {
                messageObject.updateMessageText();
            } catch (Exception unused) {
            }
            if (TextUtils.isEmpty(messageObject.messageText) || "null".contentEquals(messageObject.messageText)) {
                return new Pair<>(str4, str5);
            }
        }
        TLObject fromPeerObject = messageObject.getFromPeerObject();
        boolean zIsUserDialog = DialogObject.isUserDialog(j);
        String name = "";
        if (!zIsUserDialog || Math.abs(messageObject.getDialogId()) != Math.abs(j)) {
            if (fromPeerObject instanceof TLGen_Chat) {
                name = ((TLGen_Chat) fromPeerObject).title;
            } else if (fromPeerObject instanceof TLGen_User) {
                TLGen_User user = (TLGen_User) fromPeerObject;
                name = ContactsController.formatName(user.first_name, user.last_name);
            }
            if (!TextUtils.isEmpty(name)) {
                name = name + "\n";
            }
        }
        if (!TextUtils.isEmpty(str3)) {
            pseudoReplyGroupIds.put(str3, Boolean.TRUE);
        }
        long senderId = replyQuote != null ? replyQuote.peerId : messageObject.getSenderId();
        String str6 = name + ((Object) shortify(replyQuote != null ? replyQuote.getText() : messageObject.messageText, 100));
        if (TextUtils.isEmpty(str4)) {
            if (!TextUtils.isEmpty(str5)) {
                str5 = str6 + "\n" + str5;
                length = str6.length();
            } else if (z) {
                length2 = str6.length();
                str5 = str6;
            }
            shiftEntities(arrayList, length2);
            TLRPC.MessageEntity tL_messageEntityBold = new TLRPC.TL_messageEntityBold();
            tL_messageEntityBold.length = name.length();
            arrayList.add(tL_messageEntityBold);
            TLRPC.TL_inputMessageEntityMentionName tL_inputMessageEntityMentionName = new TLRPC.TL_inputMessageEntityMentionName();
            tL_inputMessageEntityMentionName.user_id = ChatUtils.getInstance().getMessagesController().getInputUser(senderId);
            tL_inputMessageEntityMentionName.length = name.length();
            arrayList.add(tL_inputMessageEntityMentionName);
            TLRPC.MessageEntity tL_messageEntityBlockquote = new TLRPC.TL_messageEntityBlockquote();
            tL_messageEntityBlockquote.length = str6.length();
            arrayList.add(tL_messageEntityBlockquote);
            return new Pair<>(str4, str5);
        }
        str4 = str6 + "\n" + str4;
        length = str6.length();
        length2 = length + 1;
        shiftEntities(arrayList, length2);
        TLRPC.MessageEntity tL_messageEntityBold2 = new TLRPC.TL_messageEntityBold();
        tL_messageEntityBold2.length = name.length();
        arrayList.add(tL_messageEntityBold2);
        TLRPC.TL_inputMessageEntityMentionName tL_inputMessageEntityMentionName2 = new TLRPC.TL_inputMessageEntityMentionName();
        tL_inputMessageEntityMentionName2.user_id = ChatUtils.getInstance().getMessagesController().getInputUser(senderId);
        tL_inputMessageEntityMentionName2.length = name.length();
        arrayList.add(tL_inputMessageEntityMentionName2);
        TLRPC.MessageEntity tL_messageEntityBlockquote2 = new TLRPC.TL_messageEntityBlockquote();
        tL_messageEntityBlockquote2.length = str6.length();
        arrayList.add(tL_messageEntityBlockquote2);
        return new Pair<>(str4, str5);
    }

    public static void reinitializeIcons() {
        trashBinIcon = null;
        for (SpannableStringBuilder[] spannableStringBuilderArr : inlineIcons) {
            Arrays.fill(spannableStringBuilderArr, (Object) null);
        }
        initializeIcons();
    }

    public static void shiftEntities(ArrayList<TLRPC.MessageEntity> arrayList, int i) {
        if (arrayList == null || arrayList.isEmpty() || i == 0) {
            return;
        }
        int size = arrayList.size();
        int i2 = 0;
        while (i2 < size) {
            TLRPC.MessageEntity messageEntity = arrayList.get(i2);
            i2++;
            messageEntity.offset += i;
        }
    }

    public static CharSequence shortify(CharSequence charSequence, int i) {
        if (TextUtils.isEmpty(charSequence) || charSequence.length() <= i) {
            return charSequence;
        }
        return ((Object) charSequence.subSequence(0, i - 1)) + "…";
    }

    public static boolean shouldIgnoreNotification(MessageObject messageObject) {
        TLRPC.Message message;
        if (messageObject == null) {
            return false;
        }
        int i = messageObject.currentAccount;
        return OSourceGhostController.getInstance(i).isUseScheduledMessages() && (message = messageObject.messageOwner) != null && message.from_scheduled && UserConfig.getInstance(i).getClientUserId() != messageObject.getDialogId();
    }
}
