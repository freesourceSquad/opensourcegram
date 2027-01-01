package org.telegram.messenger;

import com.kernel.osourcegram.controllers.OSourceAttachments;
import com.kernel.osourcegram.controllers.OSourceFilterCacheController;
import com.kernel.osourcegram.controllers.OSourceFilterController;
import com.kernel.osourcegram.controllers.OSourceGhostController;
import com.kernel.osourcegram.controllers.OSourceMapper;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.controllers.OSourceSpyController;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.ui.Components.Paint.PersistColorPalette;

public class BaseController {

    protected final int currentAccount;
    private AccountInstance parentAccountInstance;

    public BaseController(int num) {
        parentAccountInstance = AccountInstance.getInstance(num);
        currentAccount = num;
    }

    protected final AccountInstance getAccountInstance() {
        return parentAccountInstance;
    }

    public final OSourceAttachments getOSourceAttachments() {
        return parentAccountInstance.getOSourceAttachments();
    }

    public final OSourceFilterCacheController getOSourceFilterCacheController() {
        return parentAccountInstance.getOSourceFilterCacheController();
    }

    public final OSourceFilterController getOSourceFilterController() {
        return parentAccountInstance.getOSourceFilterController();
    }

    public final OSourceGhostController getOSourceGhostController() {
        return parentAccountInstance.getOSourceGhostController();
    }

    public final OSourceMapper getOSourceMapper() {
        return parentAccountInstance.getOSourceMapper();
    }

    public final OSourceMessagesController getOSourceMessagesController() {
        return parentAccountInstance.getOSourceMessagesController();
    }

    public final OSourceSpyController getOSourceSpyController() {
        return parentAccountInstance.getOSourceSpyController();
    }

    protected final AppGlobalConfig getAppGlobalConfig() {
        return getMessagesController().config;
    }

    protected final MessagesController getMessagesController() {
        return parentAccountInstance.getMessagesController();
    }

    protected final ContactsController getContactsController() {
        return parentAccountInstance.getContactsController();
    }

    protected final PersistColorPalette getColorPalette() {
        return parentAccountInstance.getColorPalette();
    }

    protected final MediaDataController getMediaDataController() {
        return parentAccountInstance.getMediaDataController();
    }

    protected final ConnectionsManager getConnectionsManager() {
        return parentAccountInstance.getConnectionsManager();
    }

    protected final LocationController getLocationController() {
        return parentAccountInstance.getLocationController();
    }

    protected final NotificationsController getNotificationsController() {
        return parentAccountInstance.getNotificationsController();
    }

    protected final NotificationCenter getNotificationCenter() {
        return parentAccountInstance.getNotificationCenter();
    }

    protected final UserConfig getUserConfig() {
        return parentAccountInstance.getUserConfig();
    }

    protected final MessagesStorage getMessagesStorage() {
        return parentAccountInstance.getMessagesStorage();
    }

    protected final DownloadController getDownloadController() {
        return parentAccountInstance.getDownloadController();
    }

    protected final SendMessagesHelper getSendMessagesHelper() {
        return parentAccountInstance.getSendMessagesHelper();
    }

    protected final SecretChatHelper getSecretChatHelper() {
        return parentAccountInstance.getSecretChatHelper();
    }

    protected final StatsController getStatsController() {
        return parentAccountInstance.getStatsController();
    }

    protected final FileLoader getFileLoader() {
        return parentAccountInstance.getFileLoader();
    }

    protected final FileRefController getFileRefController() {
        return parentAccountInstance.getFileRefController();
    }

    protected final MemberRequestsController getMemberRequestsController() {
        return parentAccountInstance.getMemberRequestsController();
    }
}
