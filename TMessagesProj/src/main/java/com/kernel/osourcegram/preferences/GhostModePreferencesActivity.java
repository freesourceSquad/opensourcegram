package com.kernel.osourcegram.preferences;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.FrameLayout;
import com.exteragram.messenger.ExteraConfig;
import com.exteragram.messenger.plugins.PluginsConstants;
import com.exteragram.messenger.preferences.BasePreferencesActivity;
import com.exteragram.messenger.utils.ui.PopupUtils;
import com.kernel.osourcegram.OSourceGhostConfig;
import com.kernel.osourcegram.OSourceState;
import com.kernel.osourcegram.GhostModeSettings;
import com.kernel.osourcegram.preferences.components.AccountCell;
import com.kernel.osourcegram.preferences.components.GhostModeAccountCell;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.StringCompanionObject;
import org.telegram.tlgen.*;
import org.telegram.messenger.AccountInstance;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BotWebViewVibrationEffect;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

public final class GhostModePreferencesActivity extends BasePreferencesActivity {
    private GhostModeSettings currentSettings;
    private boolean ghostModeMenuExpanded;
    private CharSequence[] sendWithoutSoundItems;
    private ActionBarMenuItem switchItem;

    public enum ItemId {
        HEADER,
        GHOST_MODE,
        DONT_READ_MESSAGES,
        DONT_READ_STORIES,
        DONT_SEND_ONLINE,
        DONT_SEND_UPLOAD,
        SEND_OFFLINE_AFTER_ONLINE,
        GHOST_LONG_TAP_DESC,
        MARK_READ_AFTER_ACTION,
        MARK_READ_DESC,
        USE_SCHEDULED,
        USE_SCHEDULED_DESC,
        SEND_WITHOUT_SOUND,
        SEND_WITHOUT_SOUND_DESC,
        SUGGEST_BEFORE_STORY,
        SUGGEST_BEFORE_STORY_DESC;

        private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
        private final int id = ordinal() + 1;

        ItemId() {
        }

        public static EnumEntries<ItemId> getEntries() {
            return $ENTRIES;
        }

        public final int getId() {
            return this.id;
        }
    }

    public static final class WhenMappings {
        public static final int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[ItemId.values().length];
            try {
                iArr[ItemId.DONT_READ_MESSAGES.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[ItemId.DONT_READ_STORIES.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[ItemId.DONT_SEND_ONLINE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[ItemId.DONT_SEND_UPLOAD.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[ItemId.SEND_OFFLINE_AFTER_ONLINE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[ItemId.GHOST_MODE.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr[ItemId.MARK_READ_AFTER_ACTION.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                iArr[ItemId.USE_SCHEDULED.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                iArr[ItemId.SEND_WITHOUT_SOUND.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                iArr[ItemId.SUGGEST_BEFORE_STORY.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }
    public final class AnonymousClass1 extends ActionBar.ActionBarMenuOnItemClick {
        final AvatarDrawable $avatarDrawable;
        final HashMap<Long, FrameLayout> $cells;
        final AccountCell $globalCell;
        final BackupImageView $imageView;
        final TLGen_User $user;
        public static void m2548$r8$lambda$oEKYc1y7i4olzpOCR1lZ0vK8g(HashMap<Long, FrameLayout> map, int i, Boolean bool) {
            for (Map.Entry<Long, FrameLayout> entry : map.entrySet()) {
                ((FrameLayout) entry.getValue()).setSelected(((Number) entry.getKey()).longValue() == ((long) i));
            }
        }

        public AnonymousClass1(BackupImageView backupImageView, TLGen_User user, AccountCell accountCell, AvatarDrawable avatarDrawable, HashMap<Long, FrameLayout> map) {
            this.$imageView = backupImageView;
            this.$user = user;
            this.$globalCell = accountCell;
            this.$avatarDrawable = avatarDrawable;
            this.$cells = map;
        }

        @Override
        public void onItemClick(final int id) {
            Drawable drawable;
            if (id == -1) {
                GhostModePreferencesActivity.this.finishFragment();
            } else if (id != 10) {
                OSourceGhostConfig.setGlobalOverride(false, BulletinFactory.global());
                int i = id - 20;
                TLGen_User currentUser = UserConfig.getInstance(i).getCurrentUser();
                if (currentUser != null) {
                    GhostModePreferencesActivity.this.currentSettings = OSourceGhostConfig.getGhostModeSettings(currentUser.id);
                    this.$avatarDrawable.setInfo(i, currentUser);
                    TLRPC.UserProfilePhoto userProfilePhoto = currentUser.photo;
                    if (userProfilePhoto == null || (drawable = userProfilePhoto.strippedBitmap) == null) {
                        drawable = this.$avatarDrawable;
                    }
                    GhostModePreferencesActivity.this.updateImage(this.$imageView, currentUser, drawable);
                }
            } else {
                OSourceGhostConfig.setGlobalOverride(true, BulletinFactory.global());
                GhostModePreferencesActivity.this.currentSettings = OSourceGhostConfig.getGhostModeSettings(-1L);
                GhostModePreferencesActivity.this.updateImage(this.$imageView, this.$user, this.$globalCell.getAvatarDrawable());
            }
            ActionBarMenuItem actionBarMenuItem = GhostModePreferencesActivity.this.switchItem;
            ActionBarMenuItem actionBarMenuItem2 = actionBarMenuItem != null ? actionBarMenuItem : null;
            final HashMap<Long, FrameLayout> map = this.$cells;
            actionBarMenuItem2.setOnMenuDismiss(new Utilities.Callback() {
                @Override
                public final void run(Object obj) {
                    GhostModePreferencesActivity.AnonymousClass1.m2548$r8$lambda$oEKYc1y7i4olzpOCR1lZ0vK8g(map, id, (Boolean) obj);
                }
            });
            GhostModePreferencesActivity.this.getListView().adapter.update(true);
            NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.mainUserInfoChanged, new Object[0]);
        }
    }

    public static void $r8$lambda$DYTYtHZC2PLbyJCGxWsqBVPcmRg(GhostModePreferencesActivity ghostModePreferencesActivity, View view) {
        GhostModeSettings ghostModeSettings = ghostModePreferencesActivity.currentSettings;
        if (ghostModeSettings == null) {
            ghostModeSettings = null;
        }
        OSourceGhostConfig.toggleGhostMode(ghostModeSettings.userId, BulletinFactory.of(ghostModePreferencesActivity));
        ghostModePreferencesActivity.getListView().adapter.update(true);
    }

    public static void $r8$lambda$s9iBQupdO2ORLt0gEe1IjTg77OM(GhostModePreferencesActivity ghostModePreferencesActivity, int i) {
        GhostModeSettings ghostModeSettings = ghostModePreferencesActivity.currentSettings;
        if ((ghostModeSettings == null ? null : ghostModeSettings).sendWithoutSound == i) {
            return;
        }
        (ghostModeSettings == null ? null : ghostModeSettings).sendWithoutSound = i;
        if (ghostModeSettings == null) {
            ghostModeSettings = null;
        }
        ghostModeSettings.save();
    }

    private final int getGhostModeSelectedCount() {
        GhostModeSettings ghostModeSettings = this.currentSettings;
        if (ghostModeSettings == null) {
            ghostModeSettings = null;
        }
        List listListOf = CollectionsKt.listOf((Object[]) new Boolean[]{Boolean.valueOf(!ghostModeSettings.sendReadMessagePackets), Boolean.valueOf(!ghostModeSettings.sendReadStoryPackets), Boolean.valueOf(!ghostModeSettings.sendOnlinePackets), Boolean.valueOf(!ghostModeSettings.sendUploadProgress), Boolean.valueOf(ghostModeSettings.sendOfflinePacketAfterOnline)});
        int i = 0;
        if ((listListOf instanceof Collection) && listListOf.isEmpty()) {
            return 0;
        }
        Iterator it = listListOf.iterator();
        while (it.hasNext()) {
            if (((Boolean) it.next()).booleanValue() && (i = i + 1) < 0) {
                CollectionsKt.throwCountOverflow();
            }
        }
        return i;
    }
    public final void updateImage(BackupImageView imageView, TLGen_User user, Drawable image) {
        if (OSourceGhostConfig.isGlobalOverride()) {
            imageView.setImageDrawable(image);
        } else {
            imageView.setImage(ImageLocation.getForUserOrChat(user, 1), "50_50", ImageLocation.getForUserOrChat(user, 2), "50_50", image, user);
        }
    }

    @Override
    public View createView(Context context) {
        Drawable avatarDrawable;
        TLRPC.UserProfilePhoto userProfilePhoto;
        int i;
        float f;
        boolean z;
        ActionBarMenuItem actionBarMenuItem;
        if (UserConfig.getActivatedAccountsCount() == 1 && !OSourceGhostConfig.isGlobalOverride()) {
            GhostModeSettings ghostModeSettings = OSourceGhostConfig.getGhostModeSettings(getUserConfig().clientUserId);
            ghostModeSettings.userId = -1L;
            ghostModeSettings.save();
            OSourceGhostConfig.setGlobalOverride(true, BulletinFactory.of(this));
            OSourceGhostConfig.reloadConfig();
        }
        this.currentSettings = OSourceGhostConfig.getGhostModeSettings(getUserConfig().clientUserId);
        View viewCreateView = super.createView(context);
        this.switchItem = this.actionBar.menu.addItemWithWidth(1, 0, AndroidUtilities.dp(48.0f));
        this.actionBar.setGlassMenuRadius(Math.min(AndroidUtilities.dp(23.0f), ExteraConfig.getAvatarCorners(36.0f, false, false) + AndroidUtilities.dp(5.0f)));
        AvatarDrawable avatarDrawable2 = new AvatarDrawable();
        avatarDrawable2.setTextSize(AndroidUtilities.dp(12.0f));
        BackupImageView backupImageView = new BackupImageView(context);
        backupImageView.setRoundRadius(ExteraConfig.getAvatarCorners(36.0f, false, false));
        ActionBarMenuItem actionBarMenuItem2 = this.switchItem;
        if (actionBarMenuItem2 == null) {
            actionBarMenuItem2 = null;
        }
        actionBarMenuItem2.addView(backupImageView, LayoutHelper.createFrame(36, 36, 17));
        HashMap map = new HashMap();
        AccountCell accountCell = new AccountCell(context);
        accountCell.setSelected(OSourceGhostConfig.isGlobalOverride());
        ActionBarMenuItem actionBarMenuItem3 = this.switchItem;
        if (actionBarMenuItem3 == null) {
            actionBarMenuItem3 = null;
        }
        float f2 = 268.0f;
        actionBarMenuItem3.addSubItem(10, accountCell, AndroidUtilities.dp(268.0f), AndroidUtilities.dp(48.0f));
        map.put(10L, accountCell);
        for (int account = 0; account < 16; account++) {
            final TLGen_User accountUser = AccountInstance.getInstance(account).getUserConfig().getCurrentUser();
            if (accountUser == null) {
                continue;
            }
            final GhostModeAccountCell cell = new GhostModeAccountCell(context);
            cell.setAccount(account);
            cell.setSelected(!OSourceGhostConfig.isGlobalOverride() && accountUser.id == this.currentSettings.userId);
            final int itemId = account + 20;
            this.switchItem.addSubItem(itemId, cell, AndroidUtilities.dp(268.0f), AndroidUtilities.dp(48.0f));
            map.put(Long.valueOf(itemId), cell);
        }
        TLGen_User currentUser2 = getUserConfig().getCurrentUser();
        avatarDrawable2.setInfo(this.currentAccount, currentUser2);
        backupImageView.getImageReceiver().setCurrentAccount(this.currentAccount);
        if (currentUser2 == null || (userProfilePhoto = currentUser2.photo) == null || (avatarDrawable = userProfilePhoto.strippedBitmap) == null) {
            avatarDrawable = avatarDrawable2;
        }
        if (OSourceGhostConfig.isGlobalOverride()) {
            avatarDrawable = accountCell.getAvatarDrawable();
        }
        updateImage(backupImageView, currentUser2, avatarDrawable);
        this.actionBar.setActionBarMenuOnItemClick(new AnonymousClass1(backupImageView, currentUser2, accountCell, avatarDrawable2, map));
        if (UserConfig.getActivatedAccountsCount() == 1) {
            ActionBarMenuItem actionBarMenuItem4 = this.switchItem;
            (actionBarMenuItem4 == null ? null : actionBarMenuItem4).setVisibility(8);
        }
        return viewCreateView;
    }

    @Override
    protected boolean expandFor(int itemId) {
        if (ghostModeMenuExpanded || itemId != ItemId.DONT_READ_MESSAGES.getId() && itemId != ItemId.DONT_READ_STORIES.getId() && itemId != ItemId.DONT_SEND_ONLINE.getId() && itemId != ItemId.DONT_SEND_UPLOAD.getId() && itemId != ItemId.SEND_OFFLINE_AFTER_ONLINE.getId()) {
            return false;
        }
        ghostModeMenuExpanded = true;
        return true;
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(LocaleController.getString(R.string.GhostEssentialsHeader)));
        int ghostModeSelectedCount = getGhostModeSelectedCount();
        int id = ItemId.GHOST_MODE.getId();
        String string = LocaleController.getString(R.string.GhostModeToggle);
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        UItem uItemAsExteraExpandableSwitch = UItem.asExteraExpandableSwitch(id, string, String.format(Locale.US, "%d/5", Arrays.copyOf(new Object[]{Integer.valueOf(ghostModeSelectedCount)}, 1)), new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                GhostModePreferencesActivity.$r8$lambda$DYTYtHZC2PLbyJCGxWsqBVPcmRg(GhostModePreferencesActivity.this, view);
            }
        });
        GhostModeSettings ghostModeSettings = this.currentSettings;
        if (ghostModeSettings == null) {
            ghostModeSettings = null;
        }
        items.add(uItemAsExteraExpandableSwitch.setChecked(OSourceGhostConfig.isGhostModeActive(ghostModeSettings.userId)).setCollapsed(!this.ghostModeMenuExpanded).setSearchable(this).setLinkAlias("ghostModeToggle", this));
        final GhostModeSettings settings = this.currentSettings;
        // the options are found before the group is opened too
        UItem.asRoundCheckbox(ItemId.DONT_READ_MESSAGES.getId(), LocaleController.getString(R.string.DontReadMessages)).setSearchable(this);
        UItem.asRoundCheckbox(ItemId.DONT_READ_STORIES.getId(), LocaleController.getString(R.string.DontReadStories)).setSearchable(this);
        UItem.asRoundCheckbox(ItemId.DONT_SEND_ONLINE.getId(), LocaleController.getString(R.string.DontSendOnlinePackets)).setSearchable(this);
        UItem.asRoundCheckbox(ItemId.DONT_SEND_UPLOAD.getId(), LocaleController.getString(R.string.DontSendUploadProgress)).setSearchable(this);
        UItem.asRoundCheckbox(ItemId.SEND_OFFLINE_AFTER_ONLINE.getId(), LocaleController.getString(R.string.SendOfflinePacketAfterOnline)).setSearchable(this);
        if (this.ghostModeMenuExpanded) {
            items.add(UItem.asRoundCheckbox(ItemId.DONT_READ_MESSAGES.getId(), LocaleController.getString(R.string.DontReadMessages)).setChecked(!settings.sendReadMessagePackets).setEnabled(!settings.sendReadMessagePacketsLocked).pad());
            items.add(UItem.asRoundCheckbox(ItemId.DONT_READ_STORIES.getId(), LocaleController.getString(R.string.DontReadStories)).setChecked(!settings.sendReadStoryPackets).setEnabled(!settings.sendReadStoryPacketsLocked).pad());
            items.add(UItem.asRoundCheckbox(ItemId.DONT_SEND_ONLINE.getId(), LocaleController.getString(R.string.DontSendOnlinePackets)).setChecked(!settings.sendOnlinePackets).setEnabled(!settings.sendOnlinePacketsLocked).pad());
            items.add(UItem.asRoundCheckbox(ItemId.DONT_SEND_UPLOAD.getId(), LocaleController.getString(R.string.DontSendUploadProgress)).setChecked(!settings.sendUploadProgress).setEnabled(!settings.sendUploadProgressLocked).pad());
            items.add(UItem.asRoundCheckbox(ItemId.SEND_OFFLINE_AFTER_ONLINE.getId(), LocaleController.getString(R.string.SendOfflinePacketAfterOnline)).setChecked(settings.sendOfflinePacketAfterOnline).setEnabled(!settings.sendOfflinePacketAfterOnlineLocked).pad());
            items.add(UItem.asShadow(LocaleController.getString(R.string.GhostModeOptionLongTapDescription)));
        }
        items.add(uCheck(ItemId.MARK_READ_AFTER_ACTION, LocaleController.getString(R.string.MarkReadAfterAction), settings.markReadAfterAction, null, 0, true, "markReadAfterAction", true, 0));
        items.add(UItem.asShadow(LocaleController.getString(R.string.MarkReadAfterActionDescription)));
        items.add(uCheck(ItemId.USE_SCHEDULED, LocaleController.getString(R.string.UseScheduledMessages), settings.useScheduledMessages, null, 0, true, "useScheduledMessages", true, 0));
        items.add(UItem.asShadow(LocaleController.getString(R.string.UseScheduledMessagesDescription)));
        items.add(uButton(ItemId.SEND_WITHOUT_SOUND, LocaleController.getString(R.string.SendWithoutSoundByDefault), 0, this.sendWithoutSoundItems[settings.sendWithoutSound], null, null, true, "sendWithoutSound", false, false, null));
        items.add(UItem.asShadow(LocaleController.getString(R.string.SendWithoutSoundByDefaultDescription)));
        items.add(uCheck(ItemId.SUGGEST_BEFORE_STORY, LocaleController.getString(R.string.SuggestGhostModeBeforeViewingStory), settings.suggestGhostModeBeforeViewingStory, null, 0, true, "suggestGhostModeBeforeViewingStory", true, 0));
        items.add(UItem.asShadow(LocaleController.getString(R.string.SuggestGhostModeBeforeViewingStoryDescription)));
    }

    @Override
    public String getTitle() {
        return LocaleController.getString(R.string.CategoryGhostMode);
    }

    @Override
    public void initializeOptionStrings() {
        this.sendWithoutSoundItems = new CharSequence[]{LocaleController.getString(R.string.SendWithoutSoundByDefaultNever), LocaleController.getString(R.string.SendWithoutSoundByDefaultInGhostMode), LocaleController.getString(R.string.SendWithoutSoundByDefaultAlways)};
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        int i = item.id;
        if (i <= 0 || i > ItemId.getEntries().size()) {
            return;
        }
        switch (WhenMappings.$EnumSwitchMapping$0[ItemId.getEntries().get(item.id - 1).ordinal()]) {
            case 1:
                GhostModeSettings ghostModeSettings = this.currentSettings;
                if (!(ghostModeSettings == null ? null : ghostModeSettings).sendReadMessagePacketsLocked) {
                    (ghostModeSettings == null ? null : ghostModeSettings).sendReadMessagePackets = !(ghostModeSettings == null ? null : ghostModeSettings).sendReadMessagePackets;
                    (ghostModeSettings != null ? ghostModeSettings : null).save();
                    getListView().adapter.update(true);
                    break;
                }
                break;
            case 2:
                GhostModeSettings ghostModeSettings2 = this.currentSettings;
                if (!(ghostModeSettings2 == null ? null : ghostModeSettings2).sendReadStoryPacketsLocked) {
                    (ghostModeSettings2 == null ? null : ghostModeSettings2).sendReadStoryPackets = !(ghostModeSettings2 == null ? null : ghostModeSettings2).sendReadStoryPackets;
                    (ghostModeSettings2 != null ? ghostModeSettings2 : null).save();
                    getListView().adapter.update(true);
                    break;
                }
                break;
            case 3:
                GhostModeSettings ghostModeSettings3 = this.currentSettings;
                if (!(ghostModeSettings3 == null ? null : ghostModeSettings3).sendOnlinePacketsLocked) {
                    (ghostModeSettings3 == null ? null : ghostModeSettings3).sendOnlinePackets = !(ghostModeSettings3 == null ? null : ghostModeSettings3).sendOnlinePackets;
                    (ghostModeSettings3 != null ? ghostModeSettings3 : null).save();
                    getListView().adapter.update(true);
                    break;
                }
                break;
            case 4:
                GhostModeSettings ghostModeSettings4 = this.currentSettings;
                if (!(ghostModeSettings4 == null ? null : ghostModeSettings4).sendUploadProgressLocked) {
                    (ghostModeSettings4 == null ? null : ghostModeSettings4).sendUploadProgress = !(ghostModeSettings4 == null ? null : ghostModeSettings4).sendUploadProgress;
                    (ghostModeSettings4 != null ? ghostModeSettings4 : null).save();
                    getListView().adapter.update(true);
                    break;
                }
                break;
            case 5:
                GhostModeSettings ghostModeSettings5 = this.currentSettings;
                if (!(ghostModeSettings5 == null ? null : ghostModeSettings5).sendOfflinePacketAfterOnlineLocked) {
                    (ghostModeSettings5 == null ? null : ghostModeSettings5).sendOfflinePacketAfterOnline = !(ghostModeSettings5 == null ? null : ghostModeSettings5).sendOfflinePacketAfterOnline;
                    (ghostModeSettings5 != null ? ghostModeSettings5 : null).save();
                    getListView().adapter.update(true);
                    break;
                }
                break;
            case 6:
                this.ghostModeMenuExpanded = !this.ghostModeMenuExpanded;
                getListView().adapter.update(true);
                break;
            case 7:
                GhostModeSettings ghostModeSettings6 = this.currentSettings;
                (ghostModeSettings6 == null ? null : ghostModeSettings6).markReadAfterAction = !(ghostModeSettings6 == null ? null : ghostModeSettings6).markReadAfterAction;
                if (ghostModeSettings6 == null) {
                    ghostModeSettings6 = null;
                }
                ghostModeSettings6.save();
                GhostModeSettings ghostModeSettings7 = this.currentSettings;
                if ((ghostModeSettings7 == null ? null : ghostModeSettings7).markReadAfterAction) {
                    if ((ghostModeSettings7 == null ? null : ghostModeSettings7).useScheduledMessages) {
                        (ghostModeSettings7 == null ? null : ghostModeSettings7).useScheduledMessages = false;
                        (ghostModeSettings7 != null ? ghostModeSettings7 : null).save();
                    }
                }
                getListView().adapter.update(true);
                break;
            case 8:
                GhostModeSettings ghostModeSettings8 = this.currentSettings;
                (ghostModeSettings8 == null ? null : ghostModeSettings8).useScheduledMessages = !(ghostModeSettings8 == null ? null : ghostModeSettings8).useScheduledMessages;
                if (ghostModeSettings8 == null) {
                    ghostModeSettings8 = null;
                }
                ghostModeSettings8.save();
                OSourceState.setAutomaticallyScheduled(false, -1);
                GhostModeSettings ghostModeSettings9 = this.currentSettings;
                if ((ghostModeSettings9 == null ? null : ghostModeSettings9).useScheduledMessages) {
                    if ((ghostModeSettings9 == null ? null : ghostModeSettings9).markReadAfterAction) {
                        (ghostModeSettings9 == null ? null : ghostModeSettings9).markReadAfterAction = false;
                        (ghostModeSettings9 != null ? ghostModeSettings9 : null).save();
                    }
                }
                getListView().adapter.update(true);
                break;
            case 9:
                if (getParentActivity() != null) {
                    CharSequence[] charSequenceArr = this.sendWithoutSoundItems;
                    CharSequence[] charSequenceArr2 = charSequenceArr == null ? null : charSequenceArr;
                    String string = LocaleController.getString(R.string.SendWithoutSoundByDefault);
                    GhostModeSettings ghostModeSettings10 = this.currentSettings;
                    showListDialog(item, charSequenceArr2, string, (ghostModeSettings10 != null ? ghostModeSettings10 : null).sendWithoutSound, new PopupUtils.OnItemClickListener() {
                        @Override
                        public final void onClick(int i2) {
                            GhostModePreferencesActivity.$r8$lambda$s9iBQupdO2ORLt0gEe1IjTg77OM(GhostModePreferencesActivity.this, i2);
                        }
                    });
                    break;
                }
                break;
            case 10:
                GhostModeSettings ghostModeSettings11 = this.currentSettings;
                (ghostModeSettings11 == null ? null : ghostModeSettings11).suggestGhostModeBeforeViewingStory = !(ghostModeSettings11 == null ? null : ghostModeSettings11).suggestGhostModeBeforeViewingStory;
                (ghostModeSettings11 != null ? ghostModeSettings11 : null).save();
                getListView().adapter.update(true);
                break;
        }
    }

    @Override
    public boolean onLongClick(UItem item, View view, int position, float x, float y) {
        final GhostModeSettings settings = this.currentSettings;
        final boolean[] locked = {
                settings.sendReadMessagePacketsLocked,
                settings.sendReadStoryPacketsLocked,
                settings.sendOnlinePacketsLocked,
                settings.sendUploadProgressLocked,
                settings.sendOfflinePacketAfterOnlineLocked,
        };
        int lockedCount = 0;
        for (boolean value : locked) {
            if (value) {
                lockedCount++;
            }
        }
        final int[] ids = {
                ItemId.DONT_READ_MESSAGES.getId(),
                ItemId.DONT_READ_STORIES.getId(),
                ItemId.DONT_SEND_ONLINE.getId(),
                ItemId.DONT_SEND_UPLOAD.getId(),
                ItemId.SEND_OFFLINE_AFTER_ONLINE.getId(),
        };
        int index = 0;
        while (index < ids.length && ids[index] != item.id) {
            index++;
        }
        if (index == ids.length) {
            return super.onLongClick(item, view, position, x, y);
        }
        // At least one option must stay unlocked, or the ghost mode switch would do nothing.
        if (lockedCount == locked.length - 1 && !locked[index]) {
            BotWebViewVibrationEffect.NOTIFICATION_WARNING.vibrate();
            return false;
        }
        switch (index) {
            case 0:
                settings.sendReadMessagePacketsLocked = !locked[index];
                break;
            case 1:
                settings.sendReadStoryPacketsLocked = !locked[index];
                break;
            case 2:
                settings.sendOnlinePacketsLocked = !locked[index];
                break;
            case 3:
                settings.sendUploadProgressLocked = !locked[index];
                break;
            default:
                settings.sendOfflinePacketAfterOnlineLocked = !locked[index];
                break;
        }
        settings.save();
        getListView().adapter.update(true);
        return true;
    }
}
