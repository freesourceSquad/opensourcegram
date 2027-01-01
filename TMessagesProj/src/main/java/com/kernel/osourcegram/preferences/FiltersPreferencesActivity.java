package com.kernel.osourcegram.preferences;

import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.util.Consumer;
import com.exteragram.messenger.plugins.PluginsConstants;
import com.exteragram.messenger.preferences.BasePreferencesActivity;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.controllers.OSourceFilterCacheController;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.entities.RegexFilter;
import com.kernel.osourcegram.database.entities.RegexFilterGlobalExclusion;
import com.kernel.osourcegram.utils.OSourceMessageUtils;
import com.kernel.osourcegram.utils.filters.OSourceFilterUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.text.StringsKt;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLObject;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.EditTextSettingsCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.DialogsActivity;
import org.telegram.ui.TopicsFragment;

public final class FiltersPreferencesActivity extends BasePreferencesActivity implements NotificationCenter.NotificationCenterDelegate {
    private ActionBarMenuItem.Item exportItemItem;
    private final HashMap<Long, FilterItem> filtersByDialogId = new HashMap<>();
    private final HashMap<Integer, Long> idToDialog = new HashMap<>();
    private ActionBarMenuItem menuItem;
    private int sharedCount;

    public static final class FilterItem {
        private int minus;
        private int plus;

        public final int getMinus() {
            return this.minus;
        }

        public final int getPlus() {
            return this.plus;
        }

        public final void setMinus(int i) {
            this.minus = i;
        }

        public final void setPlus(int i) {
            this.plus = i;
        }
    }

    public enum ItemId {
        HEADER_GENERAL,
        ENABLE,
        ENABLE_IN_CHATS,
        HIDE_FROM_BLOCKED,
        SHADOW_DIVIDER,
        SHARED_FILTERS,
        SHADOWBAN;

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
                iArr[ItemId.ENABLE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[ItemId.ENABLE_IN_CHATS.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[ItemId.HIDE_FROM_BLOCKED.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public static void $r8$lambda$PikoHca8JO_sHrT2mQ5bPSqkj8I(FiltersPreferencesActivity filtersPreferencesActivity, DialogInterface dialogInterface, int i) {
        String strExport = OSourceFilterUtils.export();
        if (i != 0) {
            if (i != 1) {
                return;
            }
            new OkHttpClient.Builder().followRedirects(true).build().newCall(new Request.Builder().url("https://dpaste.com/api/v2/").post(new MultipartBody.Builder().setType(MultipartBody.FORM).addFormDataPart("content", strExport).addFormDataPart("syntax", "json").addFormDataPart("title", "OSourceGram filters").build()).build()).enqueue(new FiltersExportCallback(filtersPreferencesActivity));
        } else {
            AndroidUtilities.addToClipboard(strExport);
            if (AndroidUtilities.shouldShowClipboardToast()) {
                try {
                    Toast.makeText(filtersPreferencesActivity.getParentActivity(), LocaleController.getString(R.string.TextCopied), 0).show();
                } catch (Exception unused) {
                }
            }
        }
    }

    public static void $r8$lambda$aCBdcQuXtiNGwWqP7kvy8O987vw(final FiltersPreferencesActivity filtersPreferencesActivity, DialogInterface dialogInterface, int i) {
        String string;
        CharSequence text = ((ClipboardManager) filtersPreferencesActivity.getContext().getSystemService("clipboard")).getText();
        if (text == null || (string = text.toString()) == null) {
            string = "";
        }
        if (i == 0) {
            try {
                OSourceFilterUtils.importFilters(filtersPreferencesActivity, string);
                return;
            } catch (Exception unused) {
                BulletinFactory.of(filtersPreferencesActivity).createSimpleBulletin(R.raw.error, LocaleController.getString(R.string.FiltersToastFailImport)).show();
                return;
            }
        }
        if (i != 1) {
            return;
        }
        String string2 = OSourceConfig.getPreferences().getString("lastFiltersImportLink", "");
        if (!StringsKt.contains(string, ".txt", false) && !StringsKt.contains(string, "github", false) && !StringsKt.contains(string, "bin", false) && !StringsKt.contains(string, "paste", false)) {
            string = string2;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(filtersPreferencesActivity.getContext());
        builder.setTitle(LocaleController.getString(R.string.FiltersImportURL));
        LinearLayout linearLayout = new LinearLayout(filtersPreferencesActivity.getContext());
        final EditTextSettingsCell editTextSettingsCell = new EditTextSettingsCell(filtersPreferencesActivity.getContext());
        editTextSettingsCell.setText(string, true);
        linearLayout.setGravity(1);
        linearLayout.addView(editTextSettingsCell, LayoutHelper.createLinear(-1, -2, 1, 0, 0, 24, 0));
        builder.setView(linearLayout);
        builder.setPositiveButton(LocaleController.getString(R.string.FiltersImportAction), new AlertDialog.OnButtonClickListener() {
            @Override
            public final void onClick(AlertDialog alertDialog, int i2) {
                OSourceFilterUtils.importFromLink(alertDialog, filtersPreferencesActivity, editTextSettingsCell.getText());
            }
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), new AlertDialog.OnButtonClickListener() {
            @Override
            public final void onClick(AlertDialog alertDialog, int i2) {
                alertDialog.cancel();
            }
        });
        builder.show();
    }

    public static void $r8$lambda$dAHtneHs4_unP0RUD3grMKExTEw(List list, List list2, FiltersPreferencesActivity filtersPreferencesActivity, AlertDialog alertDialog, int i) {
        Iterator it = list.iterator();
        while (it.hasNext()) {
            OSourceData.getRegexFilterDao().delete((UUID) it.next());
        }
        Iterator it2 = list2.iterator();
        while (it2.hasNext()) {
            RegexFilterGlobalExclusion regexFilterGlobalExclusion = (RegexFilterGlobalExclusion) it2.next();
            OSourceData.getRegexFilterDao().deleteExclusion(regexFilterGlobalExclusion.dialogId, regexFilterGlobalExclusion.filterId);
        }
        OSourceFilterCacheController.rebuildCache();
        filtersPreferencesActivity.getListView().adapter.update(true);
    }
    public static void m2544$r8$lambda$iibHTVu_RX0usg_cUWa9HKo5A(FiltersPreferencesActivity filtersPreferencesActivity, AlertDialog alertDialog, int i) {
        OSourceData.clearRegexFilterDatabase();
        OSourceFilterCacheController.rebuildCache();
        filtersPreferencesActivity.getListView().adapter.update(true);
    }

    public static boolean $r8$lambda$kP0GHz1mQyCrDlhBMzHRpVdgkzw(DialogsActivity dialogsActivity, FiltersPreferencesActivity filtersPreferencesActivity, DialogsActivity dialogsActivity2, ArrayList arrayList, CharSequence charSequence, boolean z, boolean z2, int i, int i2, TopicsFragment topicsFragment) {
        if (arrayList != null && !arrayList.isEmpty()) {
            long j = ((MessagesStorage.TopicKey) arrayList.get(0)).dialogId;
            if (dialogsActivity == dialogsActivity2) {
                filtersPreferencesActivity.presentFragment(new FiltersListPreferencesActivity(Long.valueOf(j)), true);
                return true;
            }
            dialogsActivity2.presentFragment(new FiltersListPreferencesActivity(Long.valueOf(j)), true);
        }
        return true;
    }
    public final void clearFilters() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(LocaleController.getString(R.string.FiltersClearPopupTitle));
        builder.setMessage(LocaleController.getString(R.string.FiltersClearPopupText));
        builder.setPositiveButton(LocaleController.getString(R.string.FiltersClearPopupActionText), new AlertDialog.OnButtonClickListener() {
            @Override
            public final void onClick(AlertDialog alertDialog, int i) {
                FiltersPreferencesActivity.m2544$r8$lambda$iibHTVu_RX0usg_cUWa9HKo5A(FiltersPreferencesActivity.this, alertDialog, i);
            }
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        final List<UUID> unknown = getUnknown();
        final List<RegexFilterGlobalExclusion> unknownExclusions = getUnknownExclusions();
        if (!unknown.isEmpty() || !unknownExclusions.isEmpty()) {
            builder.setNeutralButton(LocaleController.getString(R.string.FiltersClearPopupAltActionText), new AlertDialog.OnButtonClickListener() {
                @Override
                public final void onClick(AlertDialog alertDialog, int i) {
                    FiltersPreferencesActivity.$r8$lambda$dAHtneHs4_unP0RUD3grMKExTEw(unknown, unknownExclusions, FiltersPreferencesActivity.this, alertDialog, i);
                }
            });
        }
        AlertDialog alertDialogCreate = builder.create();
        showDialog(alertDialogCreate);
        View button = alertDialogCreate.getButton(-1);
        TextView textView = button instanceof TextView ? (TextView) button : null;
        if (textView != null) {
            textView.setTextColor(Theme.getColor(Theme.key_text_RedBold));
        }
    }
    public final void exportFilters() {
        BottomSheet.Builder builder = new BottomSheet.Builder(getContext());
        builder.setTitle(LocaleController.getString(R.string.FiltersExportTitle));
        builder.setItems(new CharSequence[]{LocaleController.getString(R.string.FiltersExportClipboard), LocaleController.getString(R.string.FiltersExportURL)}, new DialogInterface.OnClickListener() {
            @Override
            public final void onClick(DialogInterface dialogInterface, int i) {
                FiltersPreferencesActivity.$r8$lambda$PikoHca8JO_sHrT2mQ5bPSqkj8I(FiltersPreferencesActivity.this, dialogInterface, i);
            }
        });
        builder.create().show();
    }

    private final List<UUID> getUnknown() {
        HashSet hashSet = new HashSet();
        for (RegexFilter regexFilter : OSourceData.getRegexFilterDao().getAll()) {
            Long l = regexFilter.dialogId;
            if (l != null && OSourceMessageUtils.getDialogInAnyWay(l.longValue(), Integer.valueOf(UserConfig.selectedAccount), false) == null) {
                hashSet.add(regexFilter.id);
            }
        }
        return new ArrayList(hashSet);
    }

    private final List<RegexFilterGlobalExclusion> getUnknownExclusions() {
        HashSet hashSet = new HashSet();
        for (RegexFilterGlobalExclusion regexFilterGlobalExclusion : OSourceData.getRegexFilterDao().getAllExclusions()) {
            if (OSourceMessageUtils.getDialogInAnyWay(regexFilterGlobalExclusion.dialogId, Integer.valueOf(UserConfig.selectedAccount), false) == null || OSourceData.getRegexFilterDao().getById(regexFilterGlobalExclusion.filterId) == null) {
                hashSet.add(regexFilterGlobalExclusion);
            }
        }
        return new ArrayList(hashSet);
    }
    public final void importFilters() {
        BottomSheet.Builder builder = new BottomSheet.Builder(getContext());
        builder.setTitle(LocaleController.getString(R.string.FiltersImportTitle));
        builder.setItems(new CharSequence[]{LocaleController.getString(R.string.FiltersImportClipboard), LocaleController.getString(R.string.FiltersImportURL)}, new DialogInterface.OnClickListener() {
            @Override
            public final void onClick(DialogInterface dialogInterface, int i) {
                FiltersPreferencesActivity.$r8$lambda$aCBdcQuXtiNGwWqP7kvy8O987vw(FiltersPreferencesActivity.this, dialogInterface, i);
            }
        });
        builder.create().show();
    }
    public final void selectChat() {
        Bundle bundle = new Bundle();
        bundle.putInt("dialogsType", 666);
        bundle.putBoolean("onlySelect", true);
        bundle.putBoolean("canSelectTopics", false);
        bundle.putBoolean("allowSwitchAccount", true);
        bundle.putBoolean("checkCanWrite", false);
        final DialogsActivity dialogsActivity = new DialogsActivity(bundle);
        dialogsActivity.setDelegate(new DialogsActivity.DialogsActivityDelegate() {
            @Override
            public final boolean didSelectDialogs(DialogsActivity dialogsActivity2, ArrayList arrayList, CharSequence charSequence, boolean z, boolean z2, int i, int i2, TopicsFragment topicsFragment) {
                return FiltersPreferencesActivity.$r8$lambda$kP0GHz1mQyCrDlhBMzHRpVdgkzw(dialogsActivity, FiltersPreferencesActivity.this, dialogsActivity2, arrayList, charSequence, z, z2, i, i2, topicsFragment);
            }
        });
        presentFragment(dialogsActivity);
    }

    @Override
    public View createView(Context context) {
        View viewCreateView = super.createView(context);
        ActionBarMenuItem actionBarMenuItemAddItem = this.actionBar.createMenu().addItem(0, R.drawable.ic_ab_other);
        this.menuItem = actionBarMenuItemAddItem;
        if (actionBarMenuItemAddItem == null) {
            actionBarMenuItemAddItem = null;
        }
        actionBarMenuItemAddItem.setVisibility(OSourceConfig.getFiltersEnabled() ? 0 : 8);
        ActionBarMenuItem actionBarMenuItem = this.menuItem;
        if (actionBarMenuItem == null) {
            actionBarMenuItem = null;
        }
        actionBarMenuItem.lazilyAddSubItem(1, R.drawable.msg_user_search, LocaleController.getString(R.string.FiltersMenuSelectChat));
        ActionBarMenuItem actionBarMenuItem2 = this.menuItem;
        if (actionBarMenuItem2 == null) {
            actionBarMenuItem2 = null;
        }
        actionBarMenuItem2.lazilyAddSubItem(2, R.drawable.msg_archive, LocaleController.getString(R.string.FiltersMenuImport));
        ActionBarMenuItem actionBarMenuItem3 = this.menuItem;
        if (actionBarMenuItem3 == null) {
            actionBarMenuItem3 = null;
        }
        ActionBarMenuItem.Item itemLazilyAddSubItem = actionBarMenuItem3.lazilyAddSubItem(3, R.drawable.msg_unarchive, LocaleController.getString(R.string.FiltersMenuExport));
        this.exportItemItem = itemLazilyAddSubItem;
        if (itemLazilyAddSubItem == null) {
            itemLazilyAddSubItem = null;
        }
        itemLazilyAddSubItem.setVisibility(8);
        ActionBarMenuItem actionBarMenuItem4 = this.menuItem;
        if (actionBarMenuItem4 == null) {
            actionBarMenuItem4 = null;
        }
        ActionBarMenuItem.Item itemLazilyAddSubItem2 = actionBarMenuItem4.lazilyAddSubItem(4, R.drawable.msg_clear, LocaleController.getString(R.string.FiltersMenuClear));
        int i = Theme.key_color_red;
        itemLazilyAddSubItem2.setColors(Theme.getColor(i), Theme.getColor(i));
        ActionBarMenuItem actionBarMenuItem5 = this.menuItem;
        (actionBarMenuItem5 != null ? actionBarMenuItem5 : null).setSubMenuDelegate(new ActionBarMenuItem.ActionBarSubMenuItemDelegate() {
            @Override
            public void onHideSubMenu() {
            }

            @Override
            public void onShowSubMenu() {
                ActionBarMenuItem.Item item = FiltersPreferencesActivity.this.exportItemItem;
                if (item == null) {
                    item = null;
                }
                item.setVisibility((!FiltersPreferencesActivity.this.filtersByDialogId.isEmpty() || FiltersPreferencesActivity.this.sharedCount > 0) ? 0 : 8);
            }
        });
        this.actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    FiltersPreferencesActivity.this.finishFragment();
                    return;
                }
                if (id == 1) {
                    FiltersPreferencesActivity.this.selectChat();
                    return;
                }
                if (id == 2) {
                    FiltersPreferencesActivity.this.importFilters();
                } else if (id == 3) {
                    FiltersPreferencesActivity.this.exportFilters();
                } else {
                    if (id != 4) {
                        return;
                    }
                    FiltersPreferencesActivity.this.clearFilters();
                }
            }
        });
        return viewCreateView;
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id != OSourceConstants.PEER_RESOLVED_NOTIFICATION || this.fragmentView == null) {
            return;
        }
        getListView().adapter.update(false);
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        String strValueOf;
        this.sharedCount = 0;
        this.filtersByDialogId.clear();
        this.idToDialog.clear();
        List<RegexFilter> all = OSourceData.getRegexFilterDao().getAll();
        List<RegexFilterGlobalExclusion> allExclusions = OSourceData.getRegexFilterDao().getAllExclusions();
        Iterator<RegexFilter> it = all.iterator();
        while (it.hasNext()) {
            Long l = it.next().dialogId;
            if (l == null) {
                this.sharedCount++;
            } else {
                HashMap<Long, FilterItem> map = this.filtersByDialogId;
                FilterItem filterItem = map.get(l);
                if (filterItem == null) {
                    filterItem = new FilterItem();
                    map.put(l, filterItem);
                }
                FilterItem filterItem2 = filterItem;
                filterItem2.setPlus(filterItem2.getPlus() + 1);
            }
        }
        for (RegexFilterGlobalExclusion regexFilterGlobalExclusion : allExclusions) {
            HashMap<Long, FilterItem> map2 = this.filtersByDialogId;
            Long lValueOf = Long.valueOf(regexFilterGlobalExclusion.dialogId);
            FilterItem filterItem3 = map2.get(lValueOf);
            if (filterItem3 == null) {
                filterItem3 = new FilterItem();
                map2.put(lValueOf, filterItem3);
            }
            FilterItem filterItem4 = filterItem3;
            filterItem4.setMinus(filterItem4.getMinus() + 1);
        }
        items.add(UItem.asRippleCheck(ItemId.ENABLE.getId(), LocaleController.getString(R.string.RegexFiltersEnable)).setChecked(OSourceConfig.getFiltersEnabled()).setSearchable(this).setLinkAlias("filtersEnabled", this));
        if (!OSourceConfig.getFiltersEnabled()) {
            items.add(UItem.asShadow(LocaleController.getString(R.string.RegexFiltersEnableInfo)));
            return;
        }
        items.add(UItem.asShadow());
        items.add(UItem.asHeader(LocaleController.getString(R.string.General)));
        items.add(this.uCheck(ItemId.ENABLE_IN_CHATS, LocaleController.getString(R.string.RegexFiltersEnableSharedInChats), OSourceConfig.getRegexFiltersInChats(), null, 0, true, "filtersInChats", true, 0));
        items.add(this.uCheck(ItemId.HIDE_FROM_BLOCKED, LocaleController.getString(R.string.FiltersHideFromBlocked), OSourceConfig.getHideFromBlocked(), null, 0, true, "hideFromBlocked", true, 0));
        items.add(UItem.asShadow());
        items.add(UItem.asOSourcePeerCell(9998, Long.MIN_VALUE, LocaleController.getString(R.string.RegexFiltersShared), LocaleController.formatPluralString("RegexFiltersAmount", this.sharedCount, new Object[0])).setSearchable(this).setLinkAlias("sharedFilters", this));
        items.add(UItem.asOSourcePeerCell(9999, -9223372036854775807L, LocaleController.getString(R.string.FiltersShadowBan), LocaleController.formatPluralString("RegexFiltersAmount", OSourceFilterUtils.getShadowBanList().size(), new Object[0])).setSearchable(this).setLinkAlias("shadowBanList", this));
        items.add(UItem.asShadow());
        int i = 0;
        for (Map.Entry<Long, FilterItem> entry : this.filtersByDialogId.entrySet()) {
            long jLongValue = entry.getKey().longValue();
            FilterItem value = entry.getValue();
            TLObject dialogInAnyWay = OSourceMessageUtils.getDialogInAnyWay(jLongValue, Integer.valueOf(this.currentAccount));
            if (dialogInAnyWay != null) {
                strValueOf = ContactsController.formatName(dialogInAnyWay);
                if (strValueOf == null || strValueOf.length() == 0) {
                    strValueOf = null;
                }
                if (strValueOf == null) {
                    strValueOf = "?";
                }
            } else {
                strValueOf = String.valueOf(jLongValue);
            }
            StringBuilder sb = new StringBuilder();
            if (value.getPlus() > 0) {
                sb.append(LocaleController.formatPluralString("RegexFiltersAmount", value.getPlus(), new Object[0]));
            }
            if (value.getPlus() > 0 && value.getMinus() > 0) {
                sb.append(", ");
            }
            if (value.getMinus() > 0) {
                sb.append(LocaleController.formatPluralString("RegexFiltersExcludedAmount", value.getMinus(), new Object[0]));
            }
            String string = sb.toString();
            int i2 = i + 10000;
            this.idToDialog.put(Integer.valueOf(i2), Long.valueOf(jLongValue));
            items.add(UItem.asOSourcePeerCell(i2, jLongValue, strValueOf, string));
            i++;
        }
    }

    @Override
    public String getTitle() {
        return LocaleController.getString(R.string.RegexFilters);
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        int i = item.id;
        if (i == 9998) {
            presentFragment(new FiltersListPreferencesActivity(null));
            return;
        }
        if (i == 9999) {
            presentFragment(new FiltersShadowBanPreferencesActivity());
            return;
        }
        if (i >= 10000) {
            Long l = this.idToDialog.get(Integer.valueOf(i));
            if (l != null) {
                presentFragment(new FiltersListPreferencesActivity(Long.valueOf(l.longValue())));
                return;
            }
            return;
        }
        if (i <= 0 || i > ItemId.getEntries().size()) {
            return;
        }
        int i2 = WhenMappings.$EnumSwitchMapping$0[ItemId.getEntries().get(item.id - 1).ordinal()];
        if (i2 == 1) {
            toggleBooleanSettingAndRefresh(item, new Consumer() {
                @Override
                public final void accept(Object obj) {
                    OSourceConfig.setFiltersEnabled(((Boolean) obj).booleanValue());
                }
            });
            ((TextCheckCell) view).setBackgroundColorAnimated(OSourceConfig.getFiltersEnabled(), Theme.getColor(OSourceConfig.getFiltersEnabled() ? Theme.key_windowBackgroundChecked : Theme.key_windowBackgroundUnchecked));
            ActionBarMenuItem actionBarMenuItem = this.menuItem;
            (actionBarMenuItem != null ? actionBarMenuItem : null).setVisibility(OSourceConfig.getFiltersEnabled() ? 0 : 8);
            return;
        }
        if (i2 == 2) {
            toggleBooleanSettingAndRefresh(item, new Consumer() {
                @Override
                public final void accept(Object obj) {
                    OSourceConfig.setRegexFiltersInChats(((Boolean) obj).booleanValue());
                }
            });
            return;
        }
        if (i2 != 3) {
            return;
        }
        toggleBooleanSettingAndRefresh(item, new Consumer() {
            @Override
            public final void accept(Object obj) {
                OSourceConfig.setHideFromBlocked(((Boolean) obj).booleanValue());
            }
        });
        if (OSourceConfig.getHideFromBlocked()) {
            getMessagesController().getBlockedPeersFull(true);
            if (OSourceConfig.getFiltersEnabled()) {
                return;
            }
            OSourceConfig.setFiltersEnabled(true);
            getListView().adapter.update(true);
            OSourceFilterCacheController.rebuildCache();
            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, LocaleController.getString(R.string.FiltersHideFromBlockedNote)).show();
        }
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        NotificationCenter.getGlobalInstance().addObserver(this, OSourceConstants.PEER_RESOLVED_NOTIFICATION);
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        NotificationCenter.getGlobalInstance().removeObserver(this, OSourceConstants.PEER_RESOLVED_NOTIFICATION);
        super.onFragmentDestroy();
    }
}
