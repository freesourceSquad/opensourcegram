package com.kernel.osourcegram.controllers;

import com.kernel.osourcegram.controllers.messages.AttachmentsCacheManager;
import com.kernel.osourcegram.controllers.messages.DeletedDialogService;
import com.kernel.osourcegram.controllers.messages.DeletedMessageService;
import com.kernel.osourcegram.controllers.messages.EditedMessageService;
import com.kernel.osourcegram.controllers.messages.MessageDeleteWrapper;
import com.kernel.osourcegram.controllers.messages.SaveMessageRequest;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.entities.DeletedMessageFull;
import com.kernel.osourcegram.database.entities.EditedMessage;
import com.kernel.osourcegram.utils.OSourceLog;
import com.kernel.osourcegram.utils.OSourceMessageKey;
import com.kernel.osourcegram.utils.OSourcePerMessageExecutor;
import com.kernel.osourcegram.utils.ThreadSafeLongSparseArray;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Function;
import org.telegram.tlgen.*;
import org.telegram.messenger.BaseController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;

public class OSourceMessagesController extends BaseController {
    private static volatile OSourceMessagesController[] Instance = new OSourceMessagesController[16];
    private final DeletedDialogService deletedDialogService;
    private final DeletedMessageService deletedMessageService;
    private final EditedMessageService editedMessageService;
    private final ExecutorService executor;
    private final ThreadSafeLongSparseArray<MessageObject> lastMessages;
    private final ConcurrentHashMap<Long, ConcurrentHashMap<Long, MessageObject>> lastTopicMessages;
    private final OSourcePerMessageExecutor messageExecutor;

    public static void $r8$lambda$70TCRl5RdQZsYidA8zGApkkaweY(Runnable runnable, String str) {
        try {
            runnable.run();
        } catch (Throwable th) {
            OSourceLog.e(str, th);
        }
    }

    public static void $r8$lambda$CL9aOvC3HBrYp9jv0BgeAzi0UUw(Runnable runnable, String str) {
        try {
            runnable.run();
        } catch (Throwable th) {
            OSourceLog.e(str, th);
        }
    }

    public static ConcurrentHashMap $r8$lambda$MmnRHluDCYh2yhdJ1rRdHpeWpcU(Long l) {
        return new ConcurrentHashMap();
    }

    public static Thread $r8$lambda$tSgyiFiq_DtF_Dz2KNWw_2fP438(int i, Runnable runnable) {
        Thread thread = new Thread(runnable);
        thread.setName("ctrl_" + i);
        return thread;
    }

    public OSourceMessagesController(final int i) {
        super(i);
        ExecutorService executorServiceNewFixedThreadPool = Executors.newFixedThreadPool(3, new ThreadFactory() {
            @Override
            public final Thread newThread(Runnable runnable) {
                return OSourceMessagesController.$r8$lambda$tSgyiFiq_DtF_Dz2KNWw_2fP438(i, runnable);
            }
        });
        this.executor = executorServiceNewFixedThreadPool;
        this.messageExecutor = new OSourcePerMessageExecutor(executorServiceNewFixedThreadPool);
        this.lastMessages = new ThreadSafeLongSparseArray<>();
        this.lastTopicMessages = new ConcurrentHashMap<>();
        this.deletedMessageService = new DeletedMessageService(this);
        this.editedMessageService = new EditedMessageService(this);
        final DeletedDialogService deletedDialogService = new DeletedDialogService(this);
        this.deletedDialogService = deletedDialogService;
        Objects.requireNonNull(deletedDialogService);
        executeAsync(new Runnable() {
            @Override
            public final void run() {
                deletedDialogService.loadLastMessages();
            }
        }, "loadLastMessages");
    }

    public static void clear() {
        OSourceData.clearMessageDatabase();
        for (OSourceMessagesController controller : Instance) { // the numbers of the accounts may have gaps
            if (controller != null) {
                controller.executor.shutdown();
            }
        }
        Instance = new OSourceMessagesController[16];
    }

    public static void clearAttachments() {
        AttachmentsCacheManager.clearAll();
    }

    public static OSourceMessagesController getInstance(int i) {
        OSourceMessagesController osourceMessagesController;
        OSourceMessagesController osourceMessagesController2 = Instance[i];
        if (osourceMessagesController2 != null) {
            return osourceMessagesController2;
        }
        synchronized (OSourceMessagesController.class) {
            try {
                osourceMessagesController = Instance[i];
                if (osourceMessagesController == null) {
                    OSourceMessagesController[] osourceMessagesControllerArr = Instance;
                    OSourceMessagesController osourceMessagesController3 = new OSourceMessagesController(i);
                    osourceMessagesControllerArr[i] = osourceMessagesController3;
                    osourceMessagesController = osourceMessagesController3;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return osourceMessagesController;
    }
    public void onPurgeMessage4(long j, int i) {
        wrapDelete().deleteMessage(j, i).commit();
    }

    public static void onAttachmentsCleanUp() {
        getInstance(UserConfig.selectedAccount).executeAsync(new Runnable() {
            @Override
            public final void run() {
                AttachmentsCacheManager.cleanUp();
            }
        }, "attachmentsCleanUp");
    }

    public void clearDeletedFromDialog(long j, long j2, Long l) {
        this.deletedMessageService.clearDeletedFromDialog(j, j2, l);
    }

    public void clearTopicMessages() {
        this.lastTopicMessages.clear();
    }

    public void deleteDialog(long j) {
        this.deletedDialogService.deleteDialog(j);
    }

    public void deleteExistingDialogs(ArrayList<Long> arrayList) {
        this.deletedDialogService.deleteExistingDialogs(arrayList);
    }

    public boolean deleteRevision(long j, long j2) {
        return this.editedMessageService.deleteRevision(j, j2);
    }

    public void executeAsync(final Runnable runnable, final String str) {
        if (!this.executor.isShutdown() && !this.executor.isTerminated()) {
            this.executor.execute(new Runnable() {
                @Override
                public final void run() {
                    OSourceMessagesController.$r8$lambda$CL9aOvC3HBrYp9jv0BgeAzi0UUw(runnable, str);
                }
            });
            return;
        }
        OSourceLog.w("executor is shut down, cannot execute task: " + str);
    }

    public void executeForMessage(long j, int i, final Runnable runnable, final String str) {
        if (!this.executor.isShutdown() && !this.executor.isTerminated()) {
            this.messageExecutor.execute(new OSourceMessageKey(this.currentAccount, j, i), new Runnable() {
                @Override
                public final void run() {
                    OSourceMessagesController.$r8$lambda$70TCRl5RdQZsYidA8zGApkkaweY(runnable, str);
                }
            });
            return;
        }
        OSourceLog.w("executor is shut down, cannot execute task: " + str);
    }

    public OSourceMapper getOSourceMapperInternal() {
        return getOSourceMapper();
    }

    public OSourceSpyController getOSourceSpyControllerInternal() {
        return getOSourceSpyController();
    }

    public int getCurrentAccount() {
        return this.currentAccount;
    }

    public int getDeletedCount(long j, long j2, String str) {
        return this.deletedMessageService.getDeletedCount(j, j2, str);
    }

    public DeletedDialogService getDeletedDialogServiceInternal() {
        return this.deletedDialogService;
    }

    public ExecutorService getExecutor() {
        return this.executor;
    }

    public MessageObject getLastMessageCached(long j) {
        return this.lastMessages.get(j);
    }

    public ThreadSafeLongSparseArray<MessageObject> getLastMessages() {
        return this.lastMessages;
    }

    public int getLastMessagesCount() {
        return this.lastMessages.size();
    }

    public MessageObject getLastTopicMessageCached(long j, long j2) {
        ConcurrentHashMap<Long, MessageObject> concurrentHashMap = this.lastTopicMessages.get(Long.valueOf(j));
        if (concurrentHashMap == null) {
            return null;
        }
        return concurrentHashMap.get(Long.valueOf(j2));
    }

    public List<DeletedMessageFull> getMessagesByIds(long j, List<Integer> list) {
        return this.deletedMessageService.getMessagesByIds(j, list);
    }

    public MessagesController getMessagesControllerInternal() {
        return getMessagesController();
    }

    public List<DeletedMessageFull> getMessagesForScroll(long j, long j2, String str, int i, int i2) {
        return this.deletedMessageService.getMessagesForScroll(j, j2, str, i, i2);
    }

    public MessagesStorage getMessagesStorageInternal() {
        return getMessagesStorage();
    }

    public NotificationCenter getNotificationCenterInternal() {
        return getNotificationCenter();
    }

    public List<EditedMessage> getRevisions(long j, int i, int i2, long j2, int i3) {
        return this.editedMessageService.getRevisions(j, i, i2, j2, i3);
    }

    public long getUserId() {
        return getUserConfig().getClientUserId();
    }

    public boolean hasAnyRevisions(long j, int i) {
        return this.editedMessageService.hasAnyRevisions(j, i);
    }

    public void onDialogDeleted(long j) {
        this.deletedDialogService.onDialogDeleted(j);
    }

    public void onHistoryFlushed(TLGen_Dialog dialog, int i, Runnable runnable) {
        this.deletedMessageService.onHistoryFlushed(dialog, i, runnable);
    }

    public void onMessageDeleted(SaveMessageRequest saveMessageRequest) {
        this.deletedMessageService.onMessageDeleted(saveMessageRequest);
    }

    public void onMessageEdited(SaveMessageRequest saveMessageRequest, TLRPC.Message message) {
        this.editedMessageService.onMessageEdited(saveMessageRequest, message);
    }

    public void purgeMessage(final long j, final int i) {
        executeForMessage(j, i, new Runnable() {
            @Override
            public final void run() {
                OSourceMessagesController.this.onPurgeMessage4(j, i);
            }
        }, "purgeMessage");
    }

    public void putLastTopicMessage(long j, long j2, MessageObject messageObject) {
        if (messageObject == null) {
            return;
        }
        this.lastTopicMessages.computeIfAbsent(Long.valueOf(j), new Function() {
            @Override
            public final Object apply(Object obj) {
                return OSourceMessagesController.$r8$lambda$MmnRHluDCYh2yhdJ1rRdHpeWpcU((Long) obj);
            }
        }).put(Long.valueOf(j2), messageObject);
    }

    public void removeTopicMessages(long j) {
        this.lastTopicMessages.remove(Long.valueOf(j));
    }

    public void updateDeletedDialogsFolder(ArrayList<Long> arrayList, int i) {
        this.deletedDialogService.updateDeletedDialogsFolder(arrayList, i);
    }

    public void updateLastMessage(long j, long j2, TLRPC.Message message) {
        this.deletedDialogService.updateLastMessage(j, j2, message);
    }

    public MessageDeleteWrapper wrapDelete() {
        return new MessageDeleteWrapper(this, this.deletedMessageService);
    }
}
