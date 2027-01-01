package com.kernel.osourcegram.utils.network;

import org.telegram.tgnet.TLMethod;
import android.os.SystemClock;
import android.text.TextUtils;
import androidx.media3.common.util.Consumer;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.OSourceGhostConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.telegram.tlgen.*;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.DispatchQueue;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.SecretChatHelper;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.Vector;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.tgnet.tl.TL_phone;
import org.telegram.tgnet.tl.TL_stories;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.LaunchActivity;

public abstract class OSourceRequestUtils {
    private static final DispatchQueue queue = new DispatchQueue("OSourceRequestUtils");

    public interface ProbeConsumer {
        void accept(String str, int i);
    }

    public interface ReadCallback {
        void onResult(boolean z);
    }

    public static void $r8$lambda$6oH2Mwstf4KtNI6im9kSIxSa8js(ReadCallback readCallback, TLObject tLObject, TLRPC.TL_error tL_error) {
        if (readCallback != null) {
            readCallback.onResult(tL_error == null);
        }
    }

    public static void $r8$lambda$AyvxCTLPbXanm1IzCH05ae80tE4(HashMap map) {
        HashMap<Long, String> map2 = new HashMap<Long, String>(map);
        for (int attempt = 0; attempt < 5 && !map2.isEmpty(); attempt++) {
            for (Map.Entry<Long, String> entry : new HashMap<>(map2).entrySet()) {
                final Long l = (Long) entry.getKey();
                final String str = (String) entry.getValue();
                final CountDownLatch countDownLatch = new CountDownLatch(1);
                final boolean[] zArr = new boolean[1];
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public final void run() {
                        OSourceRequestUtils.resolveChat(str, l.longValue(), new Consumer() {
                            @Override
                            public final void accept(Object obj) {
                                OSourceRequestUtils.$r8$lambda$RjZCDjjZI12iuXzoMb1ItfRUQmk(zArr, countDownLatch, (Boolean) obj);
                            }
                        });
                    }
                });
                try {
                    countDownLatch.await(60L, TimeUnit.SECONDS);
                } catch (InterruptedException unused) {
                }
                if (zArr[0]) {
                    map2.remove(l);
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public final void run() {
                            NotificationCenter.getGlobalInstance().postNotificationName(OSourceConstants.PEER_RESOLVED_NOTIFICATION, new Object[0]);
                        }
                    });
                    SystemClock.sleep(1500L);
                } else {
                    try {
                        Thread.sleep(20000L);
                    } catch (InterruptedException unused2) {
                    }
                }
            }
        }
    }

    public static void $r8$lambda$Feub_hy2e2Bt3pvDcH8_z8NQFuo(MessagesController messagesController, int i, ProbeConsumer probeConsumer, Long l) {
        if (l == null) {
            probeConsumer.accept(null, i);
            return;
        }
        TLGen_User user = messagesController.getUser(l);
        if (user != null) {
            probeOnline(i, user, probeConsumer);
        } else {
            probeConsumer.accept(null, i);
        }
    }

    public static void $r8$lambda$KKGE1_Q6wtYdxmx5jWKbx5UAPe0(ReadCallback readCallback, TLObject tLObject, TLRPC.TL_error tL_error) {
        if (readCallback != null) {
            readCallback.onResult(tL_error == null);
        }
    }

    public static void $r8$lambda$M59_RTkgj9pO2iVAIxhBrXRWVok(TLObject tLObject, TLRPC.TL_error tL_error) {
    }
    public static void m2767$r8$lambda$PmeYwIj1NCjCuTcVmVD4uHIrY(boolean[] zArr, final ProbeConsumer probeConsumer, CountDownLatch countDownLatch, final String str, final int i) {
        if (!TextUtils.isEmpty(str)) {
            synchronized (zArr) {
                try {
                    if (!zArr[0]) {
                        zArr[0] = true;
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public final void run() {
                                probeConsumer.accept(str, i);
                            }
                        });
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        countDownLatch.countDown();
    }

    public static void $r8$lambda$RjZCDjjZI12iuXzoMb1ItfRUQmk(boolean[] zArr, CountDownLatch countDownLatch, Boolean bool) {
        zArr[0] = bool.booleanValue();
        countDownLatch.countDown();
    }

    public static void $r8$lambda$XXKEWg49hnIqfKbkdiEljtghN7o(TLObject tLObject, TLRPC.TL_error tL_error) {
    }

    public static void $r8$lambda$YpzegL5_KE0ldTGlIdk27QhE4Ck(int i, Consumer consumer, TLGen_User user, TLObject tLObject, TLRPC.TL_error tL_error) {
        if (tL_error != null) {
            consumer.accept(null);
            return;
        }
        if (tLObject instanceof TLGen_UserFull) {
            formatStatusIfSuccess(i, ((TLGen_UserFull) tLObject).user != null ? ((TLGen_UserFull) tLObject).user : user, consumer);
            return;
        }
        if (!(tLObject instanceof TLGen_users_UserFull)) {
            consumer.accept(null);
            return;
        }
        TLGen_users_UserFull tL_users_userFull = (TLGen_users_UserFull) tLObject;
        TLGen_UserFull userFull = tL_users_userFull.full_user;
        TLGen_User user2 = userFull != null ? userFull.user : null;
        if (user2 == null) {
            ArrayList<TLGen_User> arrayList = tL_users_userFull.users;
            int size = arrayList.size();
            int i2 = 0;
            while (i2 < size) {
                TLGen_User user3 = arrayList.get(i2);
                i2++;
                TLGen_User user4 = user3;
                if (user4.id == user.id) {
                    user2 = user4;
                    break;
                }
            }
        }
        if (user2 == null) {
            consumer.accept(null);
            return;
        }
        formatStatusIfSuccess(i, user2, consumer);
    }
    public static void m2768$r8$lambda$awh_NgcwhLvOoRJkEFR4wqn2Tw(Consumer consumer, TLObject tLObject, TLRPC.TL_error tL_error) {
        if (tL_error == null && (tLObject instanceof Vector)) {
            ArrayList<?> arrayList = ((Vector) tLObject).objects;
            ArrayList arrayList2 = new ArrayList();
            for (int i = 0; i < arrayList.size(); i++) {
                if (arrayList.get(i) instanceof TLGen_User) {
                    arrayList2.add((TLGen_User) arrayList.get(i));
                }
            }
            if (!arrayList2.isEmpty()) {
                consumer.accept((TLGen_User) arrayList2.get(0));
                return;
            }
        }
        consumer.accept(null);
    }

    public static void $r8$lambda$dR63IyOo_PrEMd5rJWeAWfGW9LE(long j, MessagesController messagesController, Consumer consumer, TLObject tLObject, TLRPC.TL_error tL_error) {
        if (tL_error == null && (tLObject instanceof TLGen_ChatInvite)) {
            TLGen_ChatInvite chatInvite = (TLGen_ChatInvite) tLObject;
            if (chatInvite.chat != null && Math.abs(j) == Math.abs(chatInvite.chat.id)) {
                MessagesStorage messagesStorage = MessagesStorage.getInstance(UserConfig.selectedAccount);
                ArrayList arrayList = new ArrayList();
                arrayList.add(chatInvite.chat);
                messagesController.putChat(chatInvite.chat, false);
                messagesStorage.putUsersAndChats(null, arrayList, true, true);
            }
        }
        if (tL_error == null || !tL_error.text.contains("FLOOD_WAIT")) {
            consumer.accept(Boolean.TRUE);
        } else {
            consumer.accept(Boolean.FALSE);
        }
    }
    public static void m2769$r8$lambda$h9jgfy0uj059eoZqm0t_dTcFxw(MessagesController messagesController, ReadCallback readCallback, TLObject tLObject, TLRPC.TL_error tL_error) {
        if (tL_error == null && (tLObject instanceof TLGen_messages_AffectedMessages)) {
            TLGen_messages_AffectedMessages tL_messages_affectedMessages = (TLGen_messages_AffectedMessages) tLObject;
            messagesController.processNewDifferenceParams(-1, tL_messages_affectedMessages.pts, -1, tL_messages_affectedMessages.pts_count);
        }
        if (readCallback != null) {
            readCallback.onResult(tL_error == null);
        }
    }

    public static void $r8$lambda$nyoBypyDbQYnvDBPmVOsCMS2MbI(boolean[] zArr, final ProbeConsumer probeConsumer, int[] iArr, int[] iArr2, final String str, final int i) {
        synchronized (zArr) {
            try {
                if (zArr[0]) {
                    return;
                }
                if (!TextUtils.isEmpty(str)) {
                    zArr[0] = true;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public final void run() {
                            probeConsumer.accept(str, i);
                        }
                    });
                    return;
                }
                int i2 = iArr[0] + 1;
                iArr[0] = i2;
                if (i2 >= iArr2[0]) {
                    zArr[0] = true;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public final void run() {
                            probeConsumer.accept(null, UserConfig.selectedAccount);
                        }
                    });
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public static void $r8$lambda$y8IbBlmppYeSjo3VycNSwfMroXE(int i, ReadCallback readCallback, TLObject tLObject, TLRPC.TL_error tL_error) {
        if (tL_error == null) {
            TLGen_messages_AffectedMessages tL_messages_affectedMessages = (TLGen_messages_AffectedMessages) tLObject;
            MessagesController.getInstance(i).processNewDifferenceParams(-1, tL_messages_affectedMessages.pts, -1, tL_messages_affectedMessages.pts_count);
        }
        if (readCallback != null) {
            readCallback.onResult(tL_error == null);
        }
    }

    public static TLGen_InputMessage inputMessage(int id) {
        final TLGen_InputMessage_inputMessageID input = new TLGen_InputMessage_inputMessageID();
        input.id = id;
        return input;
    }

    public static void burnMedia(int i, boolean z, long j, MessageObject messageObject, ReadCallback readCallback) {
        if (z) {
            burnSecretMedia(i, j, messageObject.messageOwner.random_id, readCallback);
        } else {
            burnNormalMedia(i, j, messageObject.getId(), readCallback);
        }
    }

    private static void burnNormalMedia(final int i, long j, int i2, final ReadCallback readCallback) {
        TLMethod_messages_readMessageContents tL_messages_readMessageContents = new TLMethod_messages_readMessageContents();
        tL_messages_readMessageContents.osourceDialogId = j;
        tL_messages_readMessageContents.id.add(Integer.valueOf(i2));
        ConnectionsManager.getInstance(i).sendRequest(TLRPCWrappedBypass.wrap(tL_messages_readMessageContents), new RequestDelegate() {
            @Override
            public final void run(TLObject tLObject, TLRPC.TL_error tL_error) {
                OSourceRequestUtils.$r8$lambda$y8IbBlmppYeSjo3VycNSwfMroXE(i, readCallback, tLObject, tL_error);
            }
        });
    }

    private static void burnSecretMedia(int i, long j, long j2, ReadCallback readCallback) {
        if (j2 == 0 || j == 0) {
            if (readCallback != null) {
                readCallback.onResult(false);
                return;
            }
            return;
        }
        if (!DialogObject.isEncryptedDialog(j)) {
            if (readCallback != null) {
                readCallback.onResult(false);
                return;
            }
            return;
        }
        TLRPC.EncryptedChat encryptedChat = MessagesController.getInstance(i).getEncryptedChat(Integer.valueOf(DialogObject.getEncryptedChatId(j)));
        if (encryptedChat == null) {
            if (readCallback != null) {
                readCallback.onResult(false);
            }
        } else {
            ArrayList<Long> arrayList = new ArrayList<>();
            arrayList.add(Long.valueOf(j2));
            SecretChatHelper.getInstance(i).sendMessagesReadMessage(encryptedChat, arrayList, null);
            if (readCallback != null) {
                readCallback.onResult(true);
            }
        }
    }

    public static TLGen_InputPeer extractPeer(TLObject tLObject) {
        TLGen_InputPeer inputPeer;
        if (tLObject instanceof TLRPC.TL_messages_sendMessage) {
            inputPeer = ((TLRPC.TL_messages_sendMessage) tLObject).peer;
        } else if (tLObject instanceof TLRPC.TL_messages_sendMedia) {
            inputPeer = ((TLRPC.TL_messages_sendMedia) tLObject).peer;
        } else if (tLObject instanceof TLMethod_messages_sendMultiMedia) {
            inputPeer = ((TLMethod_messages_sendMultiMedia) tLObject).peer;
        } else if (tLObject instanceof TLMethod_messages_forwardMessages) {
            inputPeer = ((TLMethod_messages_forwardMessages) tLObject).to_peer;
        } else if (tLObject instanceof TLMethod_messages_sendInlineBotResult) {
            inputPeer = ((TLMethod_messages_sendInlineBotResult) tLObject).peer;
        } else {
            inputPeer = tLObject instanceof TLMethod_messages_sendPaidReaction ? ((TLMethod_messages_sendPaidReaction) tLObject).peer : null;
        }
        if (tLObject instanceof TLMethod_messages_sendReaction) {
            return ((TLMethod_messages_sendReaction) tLObject).peer;
        }
        return tLObject instanceof TLMethod_messages_sendVote ? ((TLMethod_messages_sendVote) tLObject).peer : inputPeer;
    }

    private static void fetchAndSet(final int i, final TLGen_User user, final Consumer<String> consumer) {
        TLMethod_users_getFullUser tL_users_getFullUser = new TLMethod_users_getFullUser();
        TLGen_InputUser_inputUser tL_inputUser = new TLGen_InputUser_inputUser();
        tL_users_getFullUser.id = tL_inputUser;
        tL_inputUser.user_id = user.id;
        tL_inputUser.access_hash = user.access_hash;
        ConnectionsManager.getInstance(i).sendRequest(tL_users_getFullUser, new RequestDelegate() {
            @Override
            public final void run(TLObject tLObject, TLRPC.TL_error tL_error) {
                OSourceRequestUtils.$r8$lambda$YpzegL5_KE0ldTGlIdk27QhE4Ck(i, consumer, user, tLObject, tL_error);
            }
        });
    }

    private static void fillPrivacy(int i, boolean z, TLGen_User user, ArrayList<Long> arrayList, ArrayList<Long> arrayList2, MessagesController messagesController, TLMethod_account_setPrivacy setprivacy) {
        if (i == 0) {
            if (z) {
                fillPrivacyEverybody(Long.valueOf(user.id), arrayList2, messagesController, setprivacy);
            } else {
                fillPrivacyEverybody(null, arrayList2, messagesController, setprivacy);
            }
        } else if (i == 1) {
            fillPrivacyNobody(user, !z, arrayList, messagesController, setprivacy);
        } else if (i == 2) {
            if (z) {
                fillPrivacyEverybody(Long.valueOf(user.id), arrayList2, messagesController, setprivacy);
                fillPrivacyNobody(user, false, arrayList, messagesController, setprivacy);
            } else {
                fillPrivacyEverybody(null, arrayList2, messagesController, setprivacy);
                fillPrivacyNobody(user, true, arrayList, messagesController, setprivacy);
            }
        }
        if (i == 0) {
            setprivacy.rules.add(new TLGen_InputPrivacyRule_inputPrivacyValueAllowAll());
        } else if (i == 1) {
            setprivacy.rules.add(new TLGen_InputPrivacyRule_inputPrivacyValueDisallowAll());
        } else if (i == 2) {
            setprivacy.rules.add(new TLGen_InputPrivacyRule_inputPrivacyValueAllowContacts());
        }
    }

    private static void fillPrivacyEverybody(Long l, ArrayList<Long> arrayList, MessagesController messagesController, TLMethod_account_setPrivacy setprivacy) {
        TLGen_InputUser inputUser;
        if (arrayList.isEmpty()) {
            return;
        }
        TLGen_InputPrivacyRule_inputPrivacyValueDisallowUsers tL_inputPrivacyValueDisallowUsers = new TLGen_InputPrivacyRule_inputPrivacyValueDisallowUsers();
        TLGen_InputPrivacyRule_inputPrivacyValueDisallowChatParticipants tL_inputPrivacyValueDisallowChatParticipants = new TLGen_InputPrivacyRule_inputPrivacyValueDisallowChatParticipants();
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Long l2 = arrayList.get(i);
            i++;
            Long l3 = l2;
            long jLongValue = l3.longValue();
            if (l == null || jLongValue != l.longValue()) {
                if (DialogObject.isUserDialog(jLongValue)) {
                    TLGen_User user = messagesController.getUser(l3);
                    if (user != null && (inputUser = messagesController.getInputUser(user)) != null) {
                        tL_inputPrivacyValueDisallowUsers.users.add(inputUser);
                    }
                } else {
                    tL_inputPrivacyValueDisallowChatParticipants.chats.add(Long.valueOf(-jLongValue));
                }
            }
        }
        setprivacy.rules.add(tL_inputPrivacyValueDisallowUsers);
        setprivacy.rules.add(tL_inputPrivacyValueDisallowChatParticipants);
    }

    private static void fillPrivacyNobody(TLGen_User user, boolean z, ArrayList<Long> arrayList, MessagesController messagesController, TLMethod_account_setPrivacy setprivacy) {
        TLGen_InputUser inputUser;
        TLGen_InputUser inputUser2;
        if (arrayList.isEmpty() && z) {
            return;
        }
        TLGen_InputPrivacyRule_inputPrivacyValueAllowUsers tL_inputPrivacyValueAllowUsers = new TLGen_InputPrivacyRule_inputPrivacyValueAllowUsers();
        TLGen_InputPrivacyRule_inputPrivacyValueAllowChatParticipants tL_inputPrivacyValueAllowChatParticipants = new TLGen_InputPrivacyRule_inputPrivacyValueAllowChatParticipants();
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Long l = arrayList.get(i);
            i++;
            Long l2 = l;
            long jLongValue = l2.longValue();
            if (!z || jLongValue != user.id) {
                if (DialogObject.isUserDialog(jLongValue)) {
                    TLGen_User user2 = messagesController.getUser(l2);
                    if (user2 != null && (inputUser2 = messagesController.getInputUser(user2)) != null) {
                        tL_inputPrivacyValueAllowUsers.users.add(inputUser2);
                    }
                } else {
                    tL_inputPrivacyValueAllowChatParticipants.chats.add(Long.valueOf(-jLongValue));
                }
            }
        }
        if (!z && (inputUser = messagesController.getInputUser(user)) != null) {
            tL_inputPrivacyValueAllowUsers.users.add(inputUser);
        }
        setprivacy.rules.add(tL_inputPrivacyValueAllowUsers);
        setprivacy.rules.add(tL_inputPrivacyValueAllowChatParticipants);
    }

    private static void formatStatusIfSuccess(int i, TLGen_User user, Consumer<String> consumer) {
        if (isKnownOnline(user)) {
            consumer.accept(LocaleController.formatUserStatus(i, user));
        } else {
            consumer.accept(null);
        }
    }

    public static Long getDialogId(TLGen_InputChannel inputChannel) {
        return Long.valueOf(-inputChannel.channel_id);
    }

    /* JADX WARN: Code duplicated, block: B:4:0x0008 A[PHI: r0
      0x0008: PHI (r0v4 long) = (r0v0 long), (r0v1 long) binds: [B:3:0x0006, B:6:0x000e] A[DONT_GENERATE, DONT_INLINE]] */
    public static Long getDialogId(TLGen_InputPeer inputPeer) {
        long j;
        long j2 = inputPeer.chat_id;
        if (j2 != 0) {
            j = -j2;
        } else {
            j2 = inputPeer.channel_id;
            if (j2 != 0) {
                j = -j2;
            } else {
                j = inputPeer.user_id;
            }
        }
        return Long.valueOf(j);
    }

    public static long getDialogIdFromReadReq(TLObject tLObject) {
        TLGen_InputPeer inputPeer;
        if (tLObject instanceof TLMethod_messages_readHistory) {
            return getDialogId(((TLMethod_messages_readHistory) tLObject).peer).longValue();
        }
        if (tLObject instanceof TLMethod_messages_readEncryptedHistory) {
            return ((TLMethod_messages_readEncryptedHistory) tLObject).peer.chat_id;
        }
        if (tLObject instanceof TLMethod_messages_readDiscussion) {
            return getDialogId(((TLMethod_messages_readDiscussion) tLObject).peer).longValue();
        }
        if (tLObject instanceof TLMethod_messages_readMessageContents) {
            return ((TLMethod_messages_readMessageContents) tLObject).osourceDialogId;
        }
        if (tLObject instanceof TLMethod_messages_readSavedHistory) {
            TLMethod_messages_readSavedHistory tL_messages_readSavedHistory = (TLMethod_messages_readSavedHistory) tLObject;
            TLGen_InputPeer inputPeer2 = tL_messages_readSavedHistory.peer;
            long jLongValue = inputPeer2 != null ? getDialogId(inputPeer2).longValue() : 0L;
            return (jLongValue != 0 || (inputPeer = tL_messages_readSavedHistory.parent_peer) == null) ? jLongValue : getDialogId(inputPeer).longValue();
        }
        if (tLObject instanceof TLMethod_channels_readHistory) {
            return getDialogId(((TLMethod_channels_readHistory) tLObject).channel).longValue();
        }
        if (tLObject instanceof TLMethod_channels_readMessageContents) {
            return getDialogId(((TLMethod_channels_readMessageContents) tLObject).channel).longValue();
        }
        if (tLObject instanceof TLMethod_messages_markDialogUnread) {
            TLGen_InputDialogPeer inputDialogPeer = ((TLMethod_messages_markDialogUnread) tLObject).peer;
            if (inputDialogPeer instanceof TLGen_InputDialogPeer_inputDialogPeer) {
                return getDialogId(((TLGen_InputDialogPeer_inputDialogPeer) inputDialogPeer).peer).longValue();
            }
        }
        return 0L;
    }

    public static long getDialogIdFromTypingReq(TLObject tLObject) {
        if (tLObject instanceof TLMethod_messages_setTyping) {
            return getDialogId(((TLMethod_messages_setTyping) tLObject).peer).longValue();
        }
        if (tLObject instanceof TLMethod_messages_setEncryptedTyping) {
            return ((TLMethod_messages_setEncryptedTyping) tLObject).peer.chat_id;
        }
        return 0L;
    }

    public static Integer getMessageId(TLObject tLObject) {
        if (tLObject instanceof TLMethod_messages_sendReaction) {
            return Integer.valueOf(((TLMethod_messages_sendReaction) tLObject).msg_id);
        }
        if (tLObject instanceof TLMethod_messages_sendPaidReaction) {
            return Integer.valueOf(((TLMethod_messages_sendPaidReaction) tLObject).msg_id);
        }
        if (tLObject instanceof TLMethod_messages_sendVote) {
            return Integer.valueOf(((TLMethod_messages_sendVote) tLObject).msg_id);
        }
        return null;
    }

    public static long getThreadId(long j) {
        BaseFragment safeLastFragment = LaunchActivity.getSafeLastFragment();
        if (!(safeLastFragment instanceof ChatActivity)) {
            return 0L;
        }
        ChatActivity chatActivity = (ChatActivity) safeLastFragment;
        if (chatActivity.getDialogId() == j) {
            return chatActivity.getThreadId();
        }
        return 0L;
    }

    public static boolean isEditMessageRequest(TLObject tLObject) {
        return tLObject instanceof TLMethod_messages_editMessage;
    }

    public static boolean isKnownOnline(TLGen_User user) {
        TLGen_UserStatus userStatus;
        TLGen_UserStatus userStatus2;
        int i;
        if (user == null || (userStatus = user.status) == null || userStatus.expires == 0 || UserObject.isDeleted(user) || (user instanceof TLGen_User_userEmpty) || (i = (userStatus2 = user.status).expires) == -1 || i == -100 || i == -101 || i == -102) {
            return false;
        }
        return (userStatus2 instanceof TLGen_UserStatus_userStatusOffline) || (userStatus2 instanceof TLGen_UserStatus_userStatusOnline);
    }

    public static boolean isOnlineRequest(long j, TLObject tLObject) {
        if (isSendMessageRequest(tLObject) || isReadMessageRequest(tLObject) || isEditMessageRequest(tLObject)) {
            return true;
        }
        if (OSourceGhostConfig.isMarkReadAfterAction(j) && isSendReactionRequest(tLObject)) {
            return true;
        }
        return (OSourceGhostConfig.isMarkReadAfterAction(j) && isSendPollRequest(tLObject)) || (tLObject instanceof TLMethod_messages_createChat) || (tLObject instanceof TLMethod_channels_createChannel) || (tLObject instanceof TLMethod_messages_createForumTopic) || (tLObject instanceof TLMethod_channels_leaveChannel) || (tLObject instanceof TLMethod_messages_deleteTopicHistory) || (tLObject instanceof TLMethod_messages_editForumTopic) || (tLObject instanceof TLMethod_messages_updatePinnedMessage) || (tLObject instanceof TLMethod_phone_requestCall) || (tLObject instanceof TLMethod_phone_acceptCall) || (tLObject instanceof TLMethod_phone_confirmCall) || (tLObject instanceof TLMethod_stories_sendStory) || (tLObject instanceof TLMethod_stories_sendReaction) || (tLObject instanceof TLMethod_stories_readStories);
    }

    public static boolean isReadMessageRequest(TLObject tLObject) {
        return (tLObject instanceof TLMethod_messages_readHistory) || (tLObject instanceof TLMethod_messages_readEncryptedHistory) || (tLObject instanceof TLMethod_messages_readDiscussion) || (tLObject instanceof TLMethod_messages_readMessageContents) || (tLObject instanceof TLMethod_messages_readSavedHistory) || (tLObject instanceof TLMethod_channels_readHistory) || (tLObject instanceof TLMethod_channels_readMessageContents) || (tLObject instanceof TLMethod_messages_markDialogUnread);
    }

    public static boolean isReadStoryRequest(TLObject tLObject) {
        return (tLObject instanceof TLMethod_stories_readStories) || (tLObject instanceof TLMethod_stories_incrementStoryViews);
    }

    public static boolean isSendMessageRequest(TLObject tLObject) {
        return (tLObject instanceof TLRPC.TL_messages_sendMessage) || (tLObject instanceof TLRPC.TL_messages_sendMedia) || (tLObject instanceof TLMethod_messages_sendMultiMedia) || (tLObject instanceof TLMethod_messages_forwardMessages) || (tLObject instanceof TLMethod_messages_sendInlineBotResult) || (tLObject instanceof TLMethod_messages_sendEncrypted) || (tLObject instanceof TLMethod_messages_sendEncryptedFile) || (tLObject instanceof TLRPC.TL_messages_sendEncryptedMultiMedia) || (tLObject instanceof TLMethod_messages_sendEncryptedService);
    }

    public static boolean isSendPollRequest(TLObject tLObject) {
        return tLObject instanceof TLMethod_messages_sendVote;
    }

    public static boolean isSendReactionRequest(TLObject tLObject) {
        return (tLObject instanceof TLMethod_messages_sendReaction) || (tLObject instanceof TLMethod_messages_sendPaidReaction);
    }

    public static boolean isSetTypingRequest(TLObject tLObject) {
        return (tLObject instanceof TLMethod_messages_setTyping) || (tLObject instanceof TLMethod_messages_setEncryptedTyping);
    }

    public static void markContentReadOnServer(int i, MessageObject messageObject) {
        MessagesController.getInstance(i).markMessageContentAsRead(messageObject, true);
        messageObject.setContentIsRead();
    }

    public static void markReadOnServer(int i, long j, int i2, int i3, long j2) {
        markReadOnServer(i, j, i2, i3, j2, false);
    }

    public static void markReadOnServer(int i, long j, int i2, int i3, long j2, ReadCallback readCallback) {
        markReadOnServer(i, j, i2, i3, j2, false, readCallback);
    }

    public static void markReadOnServer(int i, long j, int i2, int i3, long j2, boolean z) {
        markReadOnServer(i, j, i2, i3, j2, z, null);
    }

    public static void markReadOnServer(int i, long j, int i2, int i3, long j2, boolean z, final ReadCallback readCallback) {
        long j3;
        final TLMethod<?> tLObject;
        final MessagesController messagesController = MessagesController.getInstance(i);
        final ConnectionsManager connectionsManager = ConnectionsManager.getInstance(i);
        if (!MessagesStorage.getInstance(i).isMonoForum(j)) {
            j3 = 0;
        } else {
            if (j2 == 0 && z) {
                if (readCallback != null) {
                    readCallback.onResult(false);
                    return;
                }
                return;
            }
            j3 = j2;
        }
        if (j2 != 0 && j3 == 0) {
            final TLMethod_messages_readDiscussion tL_messages_readDiscussion = new TLMethod_messages_readDiscussion();
            tL_messages_readDiscussion.msg_id = (int) j2;
            tL_messages_readDiscussion.peer = messagesController.getInputPeer(j);
            tL_messages_readDiscussion.read_max_id = i2;
            queue.postRunnable(new Runnable() {
                @Override
                public final void run() {
                    connectionsManager.sendRequest(TLRPCWrappedBypass.wrap(tL_messages_readDiscussion), new RequestDelegate() {
                        @Override
                        public final void run(TLObject tLObject2, TLRPC.TL_error tL_error) {
                            OSourceRequestUtils.$r8$lambda$KKGE1_Q6wtYdxmx5jWKbx5UAPe0(readCallback, tLObject2, tL_error);
                        }
                    });
                }
            });
            return;
        }
        if (DialogObject.isEncryptedDialog(j)) {
            markReadOnServerSecret(i, i3, messagesController.getEncryptedChat(Integer.valueOf(DialogObject.getEncryptedChatId(j))), readCallback);
            return;
        }
        TLGen_InputPeer inputPeer = messagesController.getInputPeer(j);
        if (j3 != 0) {
            TLMethod_messages_readSavedHistory tL_messages_readSavedHistory = new TLMethod_messages_readSavedHistory();
            tL_messages_readSavedHistory.parent_peer = messagesController.getInputPeer(j);
            tL_messages_readSavedHistory.peer = messagesController.getInputPeer(j3);
            tL_messages_readSavedHistory.max_id = i2;
            tLObject = tL_messages_readSavedHistory;
        } else if (inputPeer instanceof TLGen_InputPeer_inputPeerChannel) {
            TLMethod_channels_readHistory tL_channels_readHistory = new TLMethod_channels_readHistory();
            tL_channels_readHistory.channel = messagesController.getInputChannel(-j);
            tL_channels_readHistory.max_id = i2;
            tLObject = tL_channels_readHistory;
        } else {
            TLMethod_messages_readHistory tL_messages_readHistory = new TLMethod_messages_readHistory();
            tL_messages_readHistory.peer = inputPeer;
            tL_messages_readHistory.max_id = i2;
            tLObject = tL_messages_readHistory;
        }
        queue.postRunnable(new Runnable() {
            @Override
            public final void run() {
                connectionsManager.sendRequest(TLRPCWrappedBypass.wrap(tLObject), new RequestDelegate() {
                    @Override
                    public final void run(TLObject tLObject2, TLRPC.TL_error tL_error) {
                        OSourceRequestUtils.m2769$r8$lambda$h9jgfy0uj059eoZqm0t_dTcFxw(messagesController, readCallback, tLObject2, tL_error);
                    }
                });
            }
        });
    }

    public static void markReadOnServerSecret(int i, int i2, TLRPC.EncryptedChat encryptedChat, final ReadCallback readCallback) {
        final ConnectionsManager connectionsManager = ConnectionsManager.getInstance(i);
        byte[] bArr = encryptedChat.auth_key;
        if (bArr == null || bArr.length <= 1) {
            if (readCallback != null) {
                readCallback.onResult(false);
                return;
            }
            return;
        }
        final TLMethod_messages_readEncryptedHistory tL_messages_readEncryptedHistory = new TLMethod_messages_readEncryptedHistory();
        TLGen_InputEncryptedChat tL_inputEncryptedChat = new TLGen_InputEncryptedChat();
        tL_messages_readEncryptedHistory.peer = tL_inputEncryptedChat;
        tL_inputEncryptedChat.chat_id = encryptedChat.id;
        tL_inputEncryptedChat.access_hash = encryptedChat.access_hash;
        tL_messages_readEncryptedHistory.max_date = i2;
        queue.postRunnable(new Runnable() {
            @Override
            public final void run() {
                connectionsManager.sendRequest(TLRPCWrappedBypass.wrap(tL_messages_readEncryptedHistory), new RequestDelegate() {
                    @Override
                    public final void run(TLObject tLObject, TLRPC.TL_error tL_error) {
                        OSourceRequestUtils.$r8$lambda$6oH2Mwstf4KtNI6im9kSIxSa8js(readCallback, tLObject, tL_error);
                    }
                });
            }
        });
    }

    // accounts whose "last seen" rules are changed right now; their stored rules must not be probed again
    private static final HashSet<Integer> activePrivacyProbes = new HashSet<>();

    /** Shows own last seen time to the user for a moment to see theirs, then puts the original rules back. */
    private static void performHack(final int account, int mode, final TLGen_User user, ArrayList<Long> allowed, ArrayList<Long> disallowed, MessagesController messagesController, final Consumer<String> consumer) {
        final ArrayList<TLGen_InputPrivacyRule> original = toInputRules(ContactsController.getInstance(account).getPrivacyRules(0), messagesController);
        // nothing is changed unless everything can be restored exactly
        if (original == null || mode < 0 || mode > 2 || !activePrivacyProbes.add(account)) {
            consumer.accept(null);
            return;
        }
        final TLMethod_account_setPrivacy request = new TLMethod_account_setPrivacy();
        request.key = TLGen_InputPrivacyKey.inputPrivacyKeyStatusTimestamp;
        fillPrivacy(mode, true, user, allowed, disallowed, messagesController, request);
        ConnectionsManager.getInstance(account).sendRequest(request, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error != null) {
                restorePrivacy(account, original, 3);
                consumer.accept(null);
                return;
            }
            fetchAndSet(account, user, status -> AndroidUtilities.runOnUIThread(() -> {
                restorePrivacy(account, original, 3);
                consumer.accept(status);
            }));
        }), 2);
    }

    private static void restorePrivacy(final int account, final ArrayList<TLGen_InputPrivacyRule> original, final int attempts) {
        final TLMethod_account_setPrivacy request = new TLMethod_account_setPrivacy();
        request.key = TLGen_InputPrivacyKey.inputPrivacyKeyStatusTimestamp;
        request.rules.addAll(original);
        ConnectionsManager.getInstance(account).sendRequest(request, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null && response instanceof TLGen_account_PrivacyRules) {
                final TLGen_account_PrivacyRules rules = (TLGen_account_PrivacyRules) response;
                MessagesController.getInstance(account).putUsers(rules.users, false);
                MessagesController.getInstance(account).putChats(rules.chats, false);
                ContactsController.getInstance(account).setPrivacyRules(rules.rules, 0);
            } else if (attempts > 1) {
                AndroidUtilities.runOnUIThread(() -> restorePrivacy(account, original, attempts - 1), 3000);
                return;
            } else {
                FileLog.e("Failed to restore last seen privacy: " + (error == null ? null : error.text));
            }
            activePrivacyProbes.remove(account);
        }), 2);
    }

    /** Returns null if the rules are unknown or one of them cannot be converted exactly. */
    private static ArrayList<TLGen_InputPrivacyRule> toInputRules(ArrayList<TLGen_PrivacyRule> rules, MessagesController messagesController) {
        if (rules == null || rules.isEmpty()) {
            return null;
        }
        final ArrayList<TLGen_InputPrivacyRule> result = new ArrayList<>();
        for (TLGen_PrivacyRule rule : rules) {
            if (rule instanceof TLGen_PrivacyRule_privacyValueAllowUsers) {
                final TLGen_InputPrivacyRule_inputPrivacyValueAllowUsers input = new TLGen_InputPrivacyRule_inputPrivacyValueAllowUsers();
                if (!addInputUsers(((TLGen_PrivacyRule_privacyValueAllowUsers) rule).users, input.users, messagesController)) {
                    return null;
                }
                result.add(input);
            } else if (rule instanceof TLGen_PrivacyRule_privacyValueDisallowUsers) {
                final TLGen_InputPrivacyRule_inputPrivacyValueDisallowUsers input = new TLGen_InputPrivacyRule_inputPrivacyValueDisallowUsers();
                if (!addInputUsers(((TLGen_PrivacyRule_privacyValueDisallowUsers) rule).users, input.users, messagesController)) {
                    return null;
                }
                result.add(input);
            } else if (rule instanceof TLGen_PrivacyRule_privacyValueAllowChatParticipants) {
                final TLGen_InputPrivacyRule_inputPrivacyValueAllowChatParticipants input = new TLGen_InputPrivacyRule_inputPrivacyValueAllowChatParticipants();
                input.chats.addAll(((TLGen_PrivacyRule_privacyValueAllowChatParticipants) rule).chats);
                result.add(input);
            } else if (rule instanceof TLGen_PrivacyRule_privacyValueDisallowChatParticipants) {
                final TLGen_InputPrivacyRule_inputPrivacyValueDisallowChatParticipants input = new TLGen_InputPrivacyRule_inputPrivacyValueDisallowChatParticipants();
                input.chats.addAll(((TLGen_PrivacyRule_privacyValueDisallowChatParticipants) rule).chats);
                result.add(input);
            } else if (rule instanceof TLGen_PrivacyRule_privacyValueAllowAll) {
                result.add(new TLGen_InputPrivacyRule_inputPrivacyValueAllowAll());
            } else if (rule instanceof TLGen_PrivacyRule_privacyValueDisallowAll) {
                result.add(new TLGen_InputPrivacyRule_inputPrivacyValueDisallowAll());
            } else if (rule instanceof TLGen_PrivacyRule_privacyValueAllowContacts) {
                result.add(new TLGen_InputPrivacyRule_inputPrivacyValueAllowContacts());
            } else if (rule instanceof TLGen_PrivacyRule_privacyValueDisallowContacts) {
                result.add(new TLGen_InputPrivacyRule_inputPrivacyValueDisallowContacts());
            } else if (rule instanceof TLGen_PrivacyRule_privacyValueAllowCloseFriends) {
                result.add(new TLGen_InputPrivacyRule_inputPrivacyValueAllowCloseFriends());
            } else if (rule instanceof TLGen_PrivacyRule_privacyValueAllowPremium) {
                result.add(new TLGen_InputPrivacyRule_inputPrivacyValueAllowPremium());
            } else if (rule instanceof TLGen_PrivacyRule_privacyValueAllowBots) {
                result.add(new TLGen_InputPrivacyRule_inputPrivacyValueAllowBots());
            } else if (rule instanceof TLGen_PrivacyRule_privacyValueDisallowBots) {
                result.add(new TLGen_InputPrivacyRule_inputPrivacyValueDisallowBots());
            } else {
                return null;
            }
        }
        return result;
    }

    private static boolean addInputUsers(ArrayList<Long> ids, ArrayList<TLGen_InputUser> target, MessagesController messagesController) {
        for (Long id : ids) {
            final TLGen_User user = messagesController.getUser(id);
            if (user == null) {
                return false;
            }
            target.add(messagesController.getInputUser(user));
        }
        return true;
    }

    private static void probeOnline(final int i, final TLGen_User user, final ProbeConsumer probeConsumer) {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                int i2 = i;
                ContactsController.getInstance(i2).loadPrivacySettings(false, new Runnable() {
                    @Override
                    public final void run() {
                        OSourceRequestUtils.probeOnlineInner(i2, user, probeConsumer);
                    }
                });
            }
        });
    }

    public static void probeOnline(final TLGen_User user, final ProbeConsumer probeConsumer) {
        queue.postRunnable(new Runnable() {
            @Override
            public final void run() {
                OSourceRequestUtils.probeOnlineInner(user, probeConsumer);
            }
        });
    }
    public static void probeOnlineInner(final int i, TLGen_User user, final ProbeConsumer probeConsumer) {
        int i2;
        int i3;
        if (user == null) {
            probeConsumer.accept(null, i);
            return;
        }
        Consumer consumer = new Consumer() {
            @Override
            public final void accept(Object obj) {
                probeConsumer.accept((String) obj, i);
            }
        };
        if (isKnownOnline(user)) {
            formatStatusIfSuccess(i, user, consumer);
            return;
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        int i4 = 0;
        ArrayList<TLGen_PrivacyRule> privacyRules = ContactsController.getInstance(i).getPrivacyRules(0);
        if (privacyRules == null || privacyRules.isEmpty()) {
            i2 = 1;
        } else {
            int size = privacyRules.size();
            int i5 = 0;
            byte b2 = -1;
            while (i5 < size) {
                TLGen_PrivacyRule privacyRule = privacyRules.get(i5);
                i5++;
                TLGen_PrivacyRule privacyRule2 = privacyRule;
                if (privacyRule2 instanceof TLGen_PrivacyRule_privacyValueAllowChatParticipants) {
                    TLGen_PrivacyRule_privacyValueAllowChatParticipants tL_privacyValueAllowChatParticipants = (TLGen_PrivacyRule_privacyValueAllowChatParticipants) privacyRule2;
                    int size2 = tL_privacyValueAllowChatParticipants.chats.size();
                    while (i4 < size2) {
                        arrayList.add(Long.valueOf(-tL_privacyValueAllowChatParticipants.chats.get(i4).longValue()));
                        i4++;
                        size = size;
                    }
                    i3 = size;
                } else {
                    i3 = size;
                    if (privacyRule2 instanceof TLGen_PrivacyRule_privacyValueDisallowChatParticipants) {
                        TLGen_PrivacyRule_privacyValueDisallowChatParticipants tL_privacyValueDisallowChatParticipants = (TLGen_PrivacyRule_privacyValueDisallowChatParticipants) privacyRule2;
                        int size3 = tL_privacyValueDisallowChatParticipants.chats.size();
                        for (int i6 = 0; i6 < size3; i6++) {
                            arrayList2.add(Long.valueOf(-tL_privacyValueDisallowChatParticipants.chats.get(i6).longValue()));
                        }
                    } else if (privacyRule2 instanceof TLGen_PrivacyRule_privacyValueAllowUsers) {
                        arrayList.addAll(((TLGen_PrivacyRule_privacyValueAllowUsers) privacyRule2).users);
                    } else if (privacyRule2 instanceof TLGen_PrivacyRule_privacyValueDisallowUsers) {
                        arrayList2.addAll(((TLGen_PrivacyRule_privacyValueDisallowUsers) privacyRule2).users);
                    } else if (b2 == -1) {
                        b2 = privacyRule2 instanceof TLGen_PrivacyRule_privacyValueAllowAll ? (byte) 0 : privacyRule2 instanceof TLGen_PrivacyRule_privacyValueDisallowAll ? (byte) 1 : (byte) 2;
                    }
                }
                size = i3;
                i4 = 0;
            }
            if (b2 == 0 || (b2 == -1 && !arrayList2.isEmpty())) {
                i2 = 0;
            } else if (b2 == 2 || !(b2 != -1 || arrayList2.isEmpty() || arrayList.isEmpty())) {
                i2 = 2;
            } else if (b2 == 1 || (b2 == -1 && !arrayList.isEmpty())) {
                i2 = 1;
            } else {
                i2 = 666;
            }
        }
        if (i2 == 0 && !arrayList2.contains(Long.valueOf(user.id))) {
            consumer.accept(null);
            return;
        }
        if (i2 == 2 && ((user.contact && !arrayList2.contains(Long.valueOf(user.id))) || arrayList.contains(Long.valueOf(user.id)))) {
            consumer.accept(null);
        } else if (i2 == 1 && arrayList.contains(Long.valueOf(user.id))) {
            consumer.accept(null);
        } else {
            performHack(i, i2, user, arrayList, arrayList2, MessagesController.getInstance(i), consumer);
        }
    }

    public static void probeOnlineInner(TLGen_User user, final ProbeConsumer probeConsumer) {
        if (user == null) {
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    probeConsumer.accept(null, UserConfig.selectedAccount);
                }
            });
            return;
        }
        final boolean[] zArr = new boolean[1];
        final int[] iArr = new int[1];
        final int[] iArr2 = new int[1];
        ProbeConsumer probeConsumer2 = new ProbeConsumer() {
            @Override
            public final void accept(String str, int i) {
                OSourceRequestUtils.$r8$lambda$nyoBypyDbQYnvDBPmVOsCMS2MbI(zArr, probeConsumer, iArr, iArr2, str, i);
            }
        };
        long j = user.id;
        String str = user.username;
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        probeWithAccount(UserConfig.selectedAccount, j, str, new ProbeConsumer() {
            @Override
            public final void accept(String str2, int i) {
                OSourceRequestUtils.m2767$r8$lambda$PmeYwIj1NCjCuTcVmVD4uHIrY(zArr, probeConsumer, countDownLatch, str2, i);
            }
        });
        try {
            countDownLatch.await(60L, TimeUnit.SECONDS);
        } catch (InterruptedException unused) {
        }
        if (zArr[0]) {
            return;
        }
        if (!OSourceConfig.getProbeUsingOtherAccounts()) {
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    probeConsumer.accept(null, UserConfig.selectedAccount);
                }
            });
            return;
        }
        for (int i = 0; i < 16; i++) {
            if (i != UserConfig.selectedAccount && UserConfig.getInstance(i).isClientActivated()) {
                iArr2[0] = iArr2[0] + 1;
            }
        }
        if (iArr2[0] == 0) {
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    probeConsumer.accept(null, UserConfig.selectedAccount);
                }
            });
            return;
        }
        for (int i2 = 0; i2 < 16; i2++) {
            if (i2 != UserConfig.selectedAccount && UserConfig.getInstance(i2).isClientActivated()) {
                probeWithAccount(i2, j, str, probeConsumer2);
            }
        }
    }

    private static void probeWithAccount(final int i, long j, String str, final ProbeConsumer probeConsumer) {
        if (!UserConfig.getInstance(i).isClientActivated()) {
            probeConsumer.accept(null, i);
            return;
        }
        final MessagesController messagesController = MessagesController.getInstance(i);
        MessagesStorage messagesStorage = MessagesStorage.getInstance(i);
        TLGen_User user = messagesController.getUser(Long.valueOf(j));
        if (user == null) {
            user = messagesStorage.getUserSync(j);
        }
        if (user != null) {
            probeOnline(i, user, probeConsumer);
        } else if (TextUtils.isEmpty(str)) {
            probeConsumer.accept(null, i);
        } else {
            messagesController.getUserNameResolver().resolve(str, new Utilities.Callback() {
                @Override
                public final void run(Object obj) {
                    OSourceRequestUtils.$r8$lambda$Feub_hy2e2Bt3pvDcH8_z8NQFuo(messagesController, i, probeConsumer, (Long) obj);
                }
            });
        }
    }

    public static void requestUser(int i, long j, final Consumer<TLGen_User> consumer) {
        MessagesController messagesController = MessagesController.getInstance(i);
        ConnectionsManager connectionsManager = ConnectionsManager.getInstance(i);
        TLMethod_users_getUsers tL_users_getUsers = new TLMethod_users_getUsers();
        tL_users_getUsers.id.add(messagesController.getInputUser(j));
        connectionsManager.sendRequest(tL_users_getUsers, new RequestDelegate() {
            @Override
            public final void run(TLObject tLObject, TLRPC.TL_error tL_error) {
                OSourceRequestUtils.m2768$r8$lambda$awh_NgcwhLvOoRJkEFR4wqn2Tw(consumer, tLObject, tL_error);
            }
        });
    }

    public static void resolveAllChats(final HashMap<Long, String> map) {
        queue.postRunnable(new Runnable() {
            @Override
            public final void run() {
                OSourceRequestUtils.$r8$lambda$AyvxCTLPbXanm1IzCH05ae80tE4(map);
            }
        });
    }

    public static void resolveChat(String str, final long j, final Consumer<Boolean> consumer) {
        final MessagesController messagesController = MessagesController.getInstance(UserConfig.selectedAccount);
        if (str.startsWith("@")) {
            messagesController.getUserNameResolver().resolve(str.substring(1), new Utilities.Callback() {
                @Override
                public final void run(Object obj) {
                    consumer.accept(Boolean.TRUE);
                }
            });
        } else {
            if (!str.startsWith("t.me") && !str.startsWith("https://t.me")) {
                consumer.accept(Boolean.TRUE);
                return;
            }
            String strSubstring = str.substring(str.lastIndexOf("/+") + 2);
            TLMethod_messages_checkChatInvite tL_messages_checkChatInvite = new TLMethod_messages_checkChatInvite();
            tL_messages_checkChatInvite.hash = strSubstring;
            ConnectionsManager.getInstance(UserConfig.selectedAccount).sendRequest(tL_messages_checkChatInvite, new RequestDelegate() {
                @Override
                public final void run(TLObject tLObject, TLRPC.TL_error tL_error) {
                    OSourceRequestUtils.$r8$lambda$dR63IyOo_PrEMd5rJWeAWfGW9LE(j, messagesController, consumer, tLObject, tL_error);
                }
            });
        }
    }

    public static void sendOffline(int i) {
        ConnectionsManager connectionsManager = ConnectionsManager.getInstance(i);
        TLMethod_account_updateStatus updatestatus = new TLMethod_account_updateStatus();
        updatestatus.offline = true;
        connectionsManager.sendRequest(TLRPCWrappedBypass.wrap(updatestatus), new RequestDelegate() {
            @Override
            public final void run(TLObject tLObject, TLRPC.TL_error tL_error) {
                OSourceRequestUtils.$r8$lambda$XXKEWg49hnIqfKbkdiEljtghN7o(tLObject, tL_error);
            }
        });
    }

    public static void sendOnline(int i) {
        ConnectionsManager connectionsManager = ConnectionsManager.getInstance(i);
        TLMethod_account_updateStatus updatestatus = new TLMethod_account_updateStatus();
        updatestatus.offline = false;
        connectionsManager.sendRequest(TLRPCWrappedBypass.wrap(updatestatus), new RequestDelegate() {
            @Override
            public final void run(TLObject tLObject, TLRPC.TL_error tL_error) {
                OSourceRequestUtils.$r8$lambda$M59_RTkgj9pO2iVAIxhBrXRWVok(tLObject, tL_error);
            }
        });
    }
}
