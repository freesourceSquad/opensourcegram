package org.telegram.messenger;

import com.kernel.osourcegram.controllers.OSourceAttachments;
import com.kernel.osourcegram.controllers.OSourceFilterCacheController;
import com.kernel.osourcegram.controllers.OSourceFilterController;
import com.kernel.osourcegram.controllers.OSourceGhostController;
import com.kernel.osourcegram.controllers.OSourceMapper;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.controllers.OSourceSpyController;
import android.content.SharedPreferences;

import org.telegram.tgnet.ConnectionsManager;
import org.telegram.ui.Components.Paint.PersistColorPalette;

public class AccountInstance {

    private int currentAccount;
    private static volatile AccountInstance[] Instance = new AccountInstance[UserConfig.MAX_ACCOUNT_COUNT];
    public static AccountInstance getInstance(int num) {
        AccountInstance localInstance = Instance[num];
        if (localInstance == null) {
            synchronized (AccountInstance.class) {
                localInstance = Instance[num];
                if (localInstance == null) {
                    Instance[num] = localInstance = new AccountInstance(num);
                }
            }
        }
        return localInstance;
    }

    public AccountInstance(int instance) {
        currentAccount = instance;
    }

    public MessagesController getMessagesController() {
        return MessagesController.getInstance(currentAccount);
    }

    public OSourceAttachments getOSourceAttachments() {
        return OSourceAttachments.getInstance(currentAccount);
    }

    public OSourceFilterCacheController getOSourceFilterCacheController() {
        return OSourceFilterCacheController.getInstance(currentAccount);
    }

    public OSourceFilterController getOSourceFilterController() {
        return OSourceFilterController.getInstance(currentAccount);
    }

    public OSourceGhostController getOSourceGhostController() {
        return OSourceGhostController.getInstance(currentAccount);
    }

    public OSourceMapper getOSourceMapper() {
        return OSourceMapper.getInstance(currentAccount);
    }

    public OSourceMessagesController getOSourceMessagesController() {
        return OSourceMessagesController.getInstance(currentAccount);
    }

    public OSourceSpyController getOSourceSpyController() {
        return OSourceSpyController.getInstance(currentAccount);
    }

    public GiftAuctionController getGiftAuctionsController() {
        return GiftAuctionController.getInstance(currentAccount);
    }

    public MessagesStorage getMessagesStorage() {
        return MessagesStorage.getInstance(currentAccount);
    }

    public ContactsController getContactsController() {
        return ContactsController.getInstance(currentAccount);
    }

    public PersistColorPalette getColorPalette() {
        return PersistColorPalette.getInstance(currentAccount);
    }

    public MediaDataController getMediaDataController() {
        return MediaDataController.getInstance(currentAccount);
    }

    public ConnectionsManager getConnectionsManager() {
        return ConnectionsManager.getInstance(currentAccount);
    }

    public NotificationsController getNotificationsController() {
        return NotificationsController.getInstance(currentAccount);
    }

    public NotificationCenter getNotificationCenter() {
        return NotificationCenter.getInstance(currentAccount);
    }

    public LocationController getLocationController() {
        return LocationController.getInstance(currentAccount);
    }

    public UserConfig getUserConfig() {
        return UserConfig.getInstance(currentAccount);
    }

    public DownloadController getDownloadController() {
        return DownloadController.getInstance(currentAccount);
    }

    public SendMessagesHelper getSendMessagesHelper() {
        return SendMessagesHelper.getInstance(currentAccount);
    }

    public SecretChatHelper getSecretChatHelper() {
        return SecretChatHelper.getInstance(currentAccount);
    }

    public StatsController getStatsController() {
        return StatsController.getInstance(currentAccount);
    }

    public FileLoader getFileLoader() {
        return FileLoader.getInstance(currentAccount);
    }

    public FileRefController getFileRefController() {
        return FileRefController.getInstance(currentAccount);
    }

    public SharedPreferences getNotificationsSettings() {
        return MessagesController.getNotificationsSettings(currentAccount);
    }

    public MemberRequestsController getMemberRequestsController() {
        return MemberRequestsController.getInstance(currentAccount);
    }

    public int getCurrentAccount() {
        return currentAccount;
    }
}
