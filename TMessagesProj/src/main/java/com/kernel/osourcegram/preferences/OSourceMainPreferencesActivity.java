package com.kernel.osourcegram.preferences;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import com.exteragram.messenger.plugins.PluginsConstants;
import com.exteragram.messenger.preferences.BasePreferencesActivity;
import com.exteragram.messenger.preferences.components.HeaderSettingsCell;
import com.exteragram.messenger.utils.system.VibratorUtils;
import java.util.ArrayList;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.settings.SettingsSearchActivity;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.LaunchActivity;

public final class OSourceMainPreferencesActivity extends BasePreferencesActivity {
    private HeaderSettingsCell headerSettingsCell;

    public enum PreferenceItem {
        HEADER_CELL,
        GHOST_MODE_CATEGORY,
        SPY_CATEGORY,
        FILTERS_CATEGORY,
        CUSTOMIZATION_CATEGORY,
        CHANNEL,
        RELEASES,
        SOURCE_CODE,
        DOCS;

        private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
        private final int id = ordinal() + 1;

        PreferenceItem() {
        }

        public static EnumEntries<PreferenceItem> getEntries() {
            return $ENTRIES;
        }
    }

    public static final class WhenMappings {
        public static final int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[PreferenceItem.values().length];
            try {
                iArr[PreferenceItem.HEADER_CELL.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[PreferenceItem.GHOST_MODE_CATEGORY.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[PreferenceItem.SPY_CATEGORY.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[PreferenceItem.FILTERS_CATEGORY.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[PreferenceItem.CUSTOMIZATION_CATEGORY.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[PreferenceItem.CHANNEL.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr[PreferenceItem.RELEASES.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                iArr[PreferenceItem.SOURCE_CODE.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                iArr[PreferenceItem.DOCS.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    @Override
    public View createView(Context context) {
        HeaderSettingsCell headerSettingsCell = new HeaderSettingsCell(context);
        headerSettingsCell.setIsOSourceGram(true);
        this.headerSettingsCell = headerSettingsCell;
        View viewCreateView = super.createView(context);
        this.fragmentView = viewCreateView;
        final ActionBarMenuItem searchItem = this.actionBar.createMenu().addItem(1, R.drawable.outline_header_search);
        searchItem.setContentDescription(LocaleController.getString(R.string.SettingsSearchTitle));
        searchItem.setOnClickListener(v -> presentFragment(new SettingsSearchActivity()));
        return viewCreateView;
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        HeaderSettingsCell headerSettingsCell = this.headerSettingsCell;
        if (headerSettingsCell == null) {
            headerSettingsCell = null;
        }
        items.add(UItem.asCustomShadow(headerSettingsCell, 198));
        items.add(UItem.asHeader(LocaleController.getString(R.string.Categories)));
        PreferenceItem preferenceItem = PreferenceItem.GHOST_MODE_CATEGORY;
        String string = LocaleController.getString(R.string.CategoryGhostMode);
        items.add(this.uCategory(preferenceItem, string, R.drawable.osource_ghost, "ghostMode"));
        PreferenceItem preferenceItem2 = PreferenceItem.SPY_CATEGORY;
        String string2 = LocaleController.getString(R.string.CategorySpy);
        items.add(this.uCategory(preferenceItem2, string2, R.drawable.msg_bots, "spy"));
        PreferenceItem preferenceItem3 = PreferenceItem.FILTERS_CATEGORY;
        String string3 = LocaleController.getString(R.string.CategoryFilters);
        items.add(this.uCategory(preferenceItem3, string3, R.drawable.menu_tag_filter, "filters"));
        PreferenceItem preferenceItem4 = PreferenceItem.CUSTOMIZATION_CATEGORY;
        String string4 = LocaleController.getString(R.string.CategoryCustomization);
        items.add(this.uCategory(preferenceItem4, string4, R.drawable.msg_theme, "customization"));
        items.add(UItem.asShadow());
        items.add(UItem.asHeader(LocaleController.getString(R.string.Links)));
        // found by the search in the main settings, where they are too
        items.add(this.uButton(PreferenceItem.CHANNEL, LocaleController.getString(R.string.OSourceChannel), R.drawable.msg_channel, "@" + OSourceConstants.CHANNEL_USERNAME, null, null, false, null, false, false, null));
        items.add(this.uButton(PreferenceItem.RELEASES, LocaleController.getString(R.string.OSourceReleases), R.drawable.msg_download, "@" + OSourceConstants.RELEASES_USERNAME, null, null, false, null, false, false, true));
        items.add(this.uButton(PreferenceItem.SOURCE_CODE, LocaleController.getString(R.string.SourceCode), R.drawable.msg_link, "GitHub", null, false, false, null, false, false, null));
        items.add(UItem.asShadow());
    }

    @Override
    public int getListTopPadding(int topInset) {
        return topInset + AndroidUtilities.dp(12.0f);
    }

    @Override
    public String getTitle() {
        String string = LocaleController.getString(R.string.OSourcePreferences);
        return string;
    }

    @Override
    public boolean hasHeaderFade() {
        return false;
    }

    @Override
    public boolean needHideTitle() {
        return true;
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        int i = item.id;
        if (i <= 0 || i > PreferenceItem.getEntries().size()) {
            return;
        }
        switch (WhenMappings.$EnumSwitchMapping$0[PreferenceItem.getEntries().get(item.id - 1).ordinal()]) {
            case 1:
                if (!BuildVars.PM_BUILD) {
                    Activity parentActivity = getParentActivity();
                    LaunchActivity launchActivity = parentActivity instanceof LaunchActivity ? (LaunchActivity) parentActivity : null;
                    if (launchActivity != null) {
                        launchActivity.checkAppUpdate(true);
                    }
                }
                break;
            case 2:
                presentFragment(new GhostModePreferencesActivity());
                break;
            case 3:
                presentFragment(new SpyPreferencesActivity());
                break;
            case 4:
                presentFragment(new FiltersPreferencesActivity());
                break;
            case 5:
                presentFragment(new CustomizationPreferencesActivity());
                break;
            case 6:
                getMessagesController().openByUserName(OSourceConstants.CHANNEL_USERNAME, this, 1);
                break;
            case 7:
                getMessagesController().openByUserName(OSourceConstants.RELEASES_USERNAME, this, 1);
                break;
            case 8:
                Browser.openUrl(getParentActivity(), OSourceConstants.SOURCE_CODE_URL);
                break;
        }
    }

    @Override
    public boolean onLongClick(UItem item, View view, int position, float x, float y) {
        View view2 = item.view;
        HeaderSettingsCell headerSettingsCell = this.headerSettingsCell;
        if (headerSettingsCell == null) {
            headerSettingsCell = null;
        }
        if (view2 != headerSettingsCell) {
            return super.onLongClick(item, view, position, x, y);
        }
        presentFragment(new DebugPreferencesActivity());
        view.performHapticFeedback(VibratorUtils.getType(3), 1);
        return true;
    }
}
