package com.kernel.osourcegram.controllers;

import com.kernel.osourcegram.utils.TimeLimit;
import java.util.AbstractMap;
import android.text.TextUtils;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.utils.OSourceMessageUtils;
import com.kernel.osourcegram.utils.filters.OSourceFilterUtils;
import com.kernel.osourcegram.utils.filters.HashablePattern;
import com.kernel.osourcegram.utils.filters.ReversiblePattern;
import java.util.ArrayList;
import java.util.HashSet;
import org.telegram.tlgen.*;
import org.telegram.messenger.BaseController;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.MessageObject;
import org.telegram.tgnet.TLRPC;

public class OSourceFilterController extends BaseController {
    private static final OSourceFilterController[] Instance = new OSourceFilterController[16];

    public OSourceFilterController(int i) {
        super(i);
    }

    public static OSourceFilterController getInstance(int i) {
        OSourceFilterController osourceFilterController;
        OSourceFilterController[] osourceFilterControllerArr = Instance;
        OSourceFilterController osourceFilterController2 = osourceFilterControllerArr[i];
        if (osourceFilterController2 != null) {
            return osourceFilterController2;
        }
        synchronized (OSourceFilterController.class) {
            try {
                osourceFilterController = osourceFilterControllerArr[i];
                if (osourceFilterController == null) {
                    osourceFilterController = new OSourceFilterController(i);
                    osourceFilterControllerArr[i] = osourceFilterController;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return osourceFilterController;
    }

    public static boolean isEnabled(TLGen_Chat chat) {
        if (OSourceConfig.getFiltersEnabled()) {
            return OSourceConfig.getRegexFiltersInChats() || ChatObject.isChannel(chat);
        }
        return false;
    }

    private boolean isFilterBlocked(MessageObject messageObject) {
        TLGen_Peer peer;
        long j = messageObject.messageOwner.via_bot_id;
        if (j != 0 && isBlocked(j)) {
            return true;
        }
        if (MessageObject.getPeerId(messageObject.messageOwner.from_id) != messageObject.getDialogId()) {
            if (isBlocked(MessageObject.getPeerId(messageObject.messageOwner.from_id))) {
                return true;
            }
            TLGen_MessageFwdHeader messageFwdHeader = messageObject.messageOwner.fwd_from;
            if (messageFwdHeader != null && (peer = messageFwdHeader.from_id) != null && isBlocked(MessageObject.getPeerId(peer))) {
                return true;
            }
        }
        return false;
    }

    /** An expression of the user may take forever on some text, and it is asked while the list is drawn. */
    private static boolean matches(ReversiblePattern pattern, String text) {
        final Boolean found = TimeLimit.run(new AbstractMap.SimpleImmutableEntry<>(pattern.pattern(), text), pattern.pattern(), 200,
            () -> pattern.pattern().matcher(text).find());
        return found != null && found != pattern.reversed(); // without an answer the message stays
    }

    private boolean isFiltered(CharSequence charSequence, long j) {
        if (TextUtils.isEmpty(charSequence)) {
            return false;
        }
        final String text = charSequence.toString();
        ArrayList<ReversiblePattern> patternsByDialogId = getOSourceFilterCacheController().getPatternsByDialogId(j);
        if (patternsByDialogId != null) {
            int size = patternsByDialogId.size();
            int i = 0;
            while (i < size) {
                ReversiblePattern reversiblePattern = patternsByDialogId.get(i);
                i++;
                if (matches(reversiblePattern, text)) {
                    return true;
                }
            }
        }
        HashSet<HashablePattern> exclusionsByDialogId = getOSourceFilterCacheController().getExclusionsByDialogId(j);
        ArrayList<HashablePattern> sharedPatterns = getOSourceFilterCacheController().getSharedPatterns();
        if (sharedPatterns != null) {
            int size2 = sharedPatterns.size();
            int i2 = 0;
            while (i2 < size2) {
                HashablePattern hashablePattern = sharedPatterns.get(i2);
                i2++;
                HashablePattern hashablePattern2 = hashablePattern;
                if (exclusionsByDialogId == null || !exclusionsByDialogId.contains(hashablePattern2)) {
                    if (matches(hashablePattern2.getReversiblePattern(), text)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void invalidate(MessageObject messageObject) {
        if (messageObject == null) {
            return;
        }
        getOSourceFilterCacheController().invalidate(messageObject);
    }

    public boolean isBlocked(long j) {
        if (!OSourceConfig.getFiltersEnabled()) {
            return false;
        }
        if (getUserConfig().getClientUserId() == j || !OSourceFilterUtils.isShadowBanned(j)) {
            return OSourceConfig.getHideFromBlocked() && getMessagesController().blockePeers.indexOfKey(j) >= 0;
        }
        return true;
    }

    public boolean isFiltered(TLGen_Chat chat, MessageObject messageObject, MessageObject.GroupedMessages groupedMessages) {
        if (!OSourceConfig.getFiltersEnabled()) {
            return false;
        }
        if ((messageObject == null && (groupedMessages == null || (messageObject = groupedMessages.findPrimaryMessageObject()) == null)) || messageObject.isOut() || messageObject.isOutOwner()) {
            return false;
        }
        if (isFilterBlocked(messageObject)) {
            return true;
        }
        if (chat == null && messageObject.getChatId() != 0) {
            chat = getMessagesController().getChat(Long.valueOf(messageObject.getChatId()));
        }
        if ((chat == null && !OSourceConfig.getRegexFiltersInChats()) || !isEnabled(chat)) {
            return false;
        }
        OSourceFilterCacheController osourceFilterCacheController = getOSourceFilterCacheController();
        Boolean boolIsFiltered = osourceFilterCacheController.isFiltered(messageObject, groupedMessages);
        if (boolIsFiltered != null) {
            return boolIsFiltered.booleanValue();
        }
        boolean zIsFiltered = isFiltered(OSourceMessageUtils.extractAllText(messageObject, groupedMessages), messageObject.getDialogId());
        osourceFilterCacheController.putFiltered(messageObject, groupedMessages, zIsFiltered);
        return zIsFiltered;
    }

    public boolean isFilteredWithoutCaching(MessageObject messageObject) {
        if (!OSourceConfig.getFiltersEnabled() || messageObject.isOut() || messageObject.isOutOwner()) {
            return false;
        }
        if (isFilterBlocked(messageObject)) {
            return true;
        }
        TLGen_Chat chat = messageObject.getChatId() != 0 ? getMessagesController().getChat(Long.valueOf(messageObject.getChatId())) : null;
        if ((chat == null && !OSourceConfig.getRegexFiltersInChats()) || !isEnabled(chat)) {
            return false;
        }
        Boolean boolIsFiltered = getOSourceFilterCacheController().isFiltered(messageObject, null);
        return boolIsFiltered != null ? boolIsFiltered.booleanValue() : isFiltered(OSourceMessageUtils.extractAllText(messageObject, null), messageObject.getDialogId());
    }
}
