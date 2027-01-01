package com.kernel.osourcegram.preferences;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import androidx.core.graphics.ColorUtils;
import androidx.media3.common.util.Consumer;
import com.exteragram.messenger.plugins.PluginsConstants;
import com.exteragram.messenger.preferences.BasePreferencesActivity;
import com.kernel.osourcegram.controllers.OSourceFilterCacheController;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.entities.RegexFilter;
import com.kernel.osourcegram.database.entities.RegexFilterGlobalExclusion;
import com.kernel.osourcegram.preferences.components.EmptyFiltersView;
import com.kernel.osourcegram.preferences.utils.RegexFilterPopup;
import com.kernel.osourcegram.utils.OSourceMessageUtils;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.BackDrawable;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

public final class FiltersListPreferencesActivity extends BasePreferencesActivity {
    private ActionBarMenuItem addItem;
    private ActionBarMenuItem confirmSelectionItem;
    private ActionBarMenuItem deleteItem;
    private final Long dialogId;
    private EmptyFiltersView emptyView;
    private ActionBarMenuItem excludeItem;
    private List<? extends RegexFilter> exclusions;
    private List<RegexFilter> filters;
    private Consumer<List<RegexFilter>> filtersReducer;
    private Consumer<RegexFilter> onFilterChosen;
    private TextView selectedCountTextView;
    private SelectionKind selectionKind;
    private ActionBarMenuItem toggleEnabledItem;
    private final HashMap<Integer, RegexFilter> idToFilter = new HashMap<>();
    private final HashMap<Integer, RegexFilter> idToExclusion = new HashMap<>();
    private final HashSet<UUID> selectedFilterIds = new HashSet<>();

    public enum SelectionKind {
        FILTER,
        EXCLUSION;

        private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static void $r8$lambda$H2r0iBfGS1xw4p92peKHiNrkC24(FiltersListPreferencesActivity filtersListPreferencesActivity, RegexFilter regexFilter) {
        RegexFilterGlobalExclusion regexFilterGlobalExclusion = new RegexFilterGlobalExclusion();
        regexFilterGlobalExclusion.dialogId = filtersListPreferencesActivity.dialogId.longValue();
        regexFilterGlobalExclusion.filterId = regexFilter.id;
        OSourceData.getRegexFilterDao().insertExclusion(regexFilterGlobalExclusion);
        OSourceFilterCacheController.rebuildCache();
        filtersListPreferencesActivity.getListView().adapter.update(true);
    }
    public static void m2541$r8$lambda$XDqLXqXWfqyY5f3jXlxf47VTT0(FiltersListPreferencesActivity filtersListPreferencesActivity, List list) {
        List<? extends RegexFilter> list2 = filtersListPreferencesActivity.exclusions;
        if (list2 != null) {
            for (final RegexFilter regexFilter : list2) {
                final Function1 function1 = new Function1() {
                    @Override
                    public final Object invoke(Object obj) {
                        return Boolean.valueOf(Intrinsics.areEqual(((RegexFilter) obj).id, regexFilter.id));
                    }
                };
                list.removeIf(new Predicate() {
                    @Override
                    public final boolean test(Object obj) {
                        return ((Boolean) function1.invoke(obj)).booleanValue();
                    }
                });
            }
        }
    }

    public static void $r8$lambda$d791PkycucjZPAffd4nXqSh20V8(final FiltersListPreferencesActivity filtersListPreferencesActivity, View view) {
        FiltersListPreferencesActivity filtersListPreferencesActivity2 = new FiltersListPreferencesActivity(null);
        filtersListPreferencesActivity2.setIsChooseMode(new Consumer() {
            @Override
            public final void accept(Object obj) {
                FiltersListPreferencesActivity.$r8$lambda$H2r0iBfGS1xw4p92peKHiNrkC24(filtersListPreferencesActivity, (RegexFilter) obj);
            }
        });
        if (filtersListPreferencesActivity.exclusions != null) {
            filtersListPreferencesActivity2.setReduce(new Consumer() {
                @Override
                public final void accept(Object obj) {
                    FiltersListPreferencesActivity.m2541$r8$lambda$XDqLXqXWfqyY5f3jXlxf47VTT0(filtersListPreferencesActivity, (List) obj);
                }
            });
        }
        filtersListPreferencesActivity.presentFragment(filtersListPreferencesActivity2);
    }

    public static boolean $r8$lambda$k8Zk04ZTkoSHch092ZHc3Ta515c(View view, MotionEvent motionEvent) {
        return true;
    }

    public FiltersListPreferencesActivity(Long l) {
        this.dialogId = l;
    }

    private final void bindSelectionHighlight(UItem item, final UUID filterId, final SelectionKind kind) {
        item.onBind(new Utilities.Callback() {
            @Override
            public final void run(Object obj) {
                FiltersListPreferencesActivity filtersListPreferencesActivity = FiltersListPreferencesActivity.this;
                ((View) obj).setBackgroundColor(filtersListPreferencesActivity.isSelected(filterId, kind) ? filtersListPreferencesActivity.getSelectedRowColor() : 0);
            }
        });
    }

    private final boolean canSelectKind(SelectionKind kind) {
        return this.onFilterChosen == null || kind == SelectionKind.FILTER;
    }

    private final void cancelPressedRipple(View view) {
        if (view != null) {
            view.setPressed(false);
            view.jumpDrawablesToCurrentState();
        }
        if (this.fragmentView != null) {
            getListView().cancelClickRunnables(true);
            getListView().jumpDrawablesToCurrentState();
            getListView().invalidate();
        }
    }
    public final void clearSelection(boolean animated) {
        this.selectedFilterIds.clear();
        this.selectionKind = null;
        if (this.actionBar.isActionModeShowed()) {
            this.actionBar.hideActionMode();
        }
        if (!animated || this.fragmentView == null) {
            updateSelectionVisibleRows();
        } else {
            getListView().adapter.update(animated);
        }
    }

    private final float colorDistance(int first, int second) {
        return ((Math.abs(Color.red(first) - Color.red(second)) + Math.abs(Color.green(first) - Color.green(second))) + Math.abs(Color.blue(first) - Color.blue(second))) / 3.0f;
    }
    public final void confirmSelectedFilters() {
        Consumer<RegexFilter> consumer = this.onFilterChosen;
        if (consumer == null || this.selectionKind != SelectionKind.FILTER) {
            return;
        }
        Iterator<RegexFilter> it = getSelectedFiltersFrom(this.filters).iterator();
        while (it.hasNext()) {
            consumer.accept(it.next());
        }
        finishFragment();
    }

    private final void createActionMode(Context context) {
        ActionBarMenu actionBarMenuCreateActionMode = this.actionBar.createActionMode();
        TextView textView = new TextView(context);
        textView.setGravity(16);
        textView.setTextSize(18.0f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        textView.setTextColor(Theme.getColor(Theme.key_actionBarDefaultTitle, this.resourceProvider));
        textView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return FiltersListPreferencesActivity.$r8$lambda$k8Zk04ZTkoSHch092ZHc3Ta515c(view, motionEvent);
            }
        });
        this.selectedCountTextView = textView;
        actionBarMenuCreateActionMode.addView(textView, LayoutHelper.createLinear(0, -1, 1.0f, 72, 0, 0, 0));
        this.actionBar.setActionModeColor(Theme.getColor(Theme.key_actionBarDefault, this.resourceProvider));
        this.actionBar.setItemsColor(Theme.getColor(Theme.key_actionBarDefaultIcon, this.resourceProvider), true);
        this.actionBar.setItemsBackgroundColor(Theme.getColor(Theme.key_actionBarDefaultSelector, this.resourceProvider), true);
        this.toggleEnabledItem = actionBarMenuCreateActionMode.addItem(101, R.drawable.msg_noise_off);
        ActionBarMenuItem actionBarMenuItemAddItem = actionBarMenuCreateActionMode.addItem(102, R.drawable.ic_ab_done);
        this.confirmSelectionItem = actionBarMenuItemAddItem;
        if (actionBarMenuItemAddItem == null) {
            actionBarMenuItemAddItem = null;
        }
        actionBarMenuItemAddItem.setContentDescription(LocaleController.getString(R.string.Done));
        ActionBarMenuItem actionBarMenuItemAddItem2 = actionBarMenuCreateActionMode.addItem(100, R.drawable.msg_delete);
        this.deleteItem = actionBarMenuItemAddItem2;
        (actionBarMenuItemAddItem2 != null ? actionBarMenuItemAddItem2 : null).setContentDescription(LocaleController.getString(R.string.Delete));
    }
    public final void deleteSelected() {
        if (isSelectionMode()) {
            SelectionKind selectionKind = this.selectionKind;
            if (selectionKind == SelectionKind.FILTER) {
                for (RegexFilter regexFilter : getSelectedFiltersFrom(this.filters)) {
                    OSourceData.getRegexFilterDao().delete(regexFilter.id);
                    OSourceData.getRegexFilterDao().deleteExclusionsByFilterId(regexFilter.id);
                }
            } else if (selectionKind == SelectionKind.EXCLUSION && this.dialogId != null) {
                Iterator<RegexFilter> it = getSelectedFiltersFrom(this.exclusions).iterator();
                while (it.hasNext()) {
                    OSourceData.getRegexFilterDao().deleteExclusion(this.dialogId.longValue(), it.next().id);
                }
            }
            OSourceFilterCacheController.rebuildCache();
            clearSelection(true);
        }
    }

    private final int ensureSelectedRowContrast(int selectedColor, int fragmentBackground, int rowBackground, int highlight) {
        if (colorDistance(selectedColor, fragmentBackground) >= 18.0f) {
            return selectedColor;
        }
        if (colorDistance(rowBackground, fragmentBackground) >= 10.0f) {
            selectedColor = ColorUtils.blendARGB(selectedColor, rowBackground, 0.38f);
        }
        if (colorDistance(selectedColor, fragmentBackground) < 18.0f) {
            selectedColor = Theme.blendOver(selectedColor, ColorUtils.setAlphaComponent(highlight, 28));
        }
        if (colorDistance(selectedColor, fragmentBackground) < 18.0f) {
            return Theme.blendOver(selectedColor, ColorUtils.setAlphaComponent(ColorUtils.calculateLuminance(fragmentBackground) >= 0.5d ? -16777216 : -1, 16));
        }
        return selectedColor;
    }
    public final RegexFilter getFilterById(int id) {
        RegexFilter regexFilter = this.idToFilter.get(Integer.valueOf(id));
        return regexFilter == null ? this.idToExclusion.get(Integer.valueOf(id)) : regexFilter;
    }
    public final UItem getItemAtPosition(int position) {
        UniversalAdapter universalAdapter;
        if (this.fragmentView == null || (universalAdapter = getListView().adapter) == null) {
            return null;
        }
        return universalAdapter.getItem(position);
    }
    public final SelectionKind getItemKind(int itemId) {
        if (this.idToFilter.containsKey(Integer.valueOf(itemId))) {
            return SelectionKind.FILTER;
        }
        if (this.idToExclusion.containsKey(Integer.valueOf(itemId))) {
            return SelectionKind.EXCLUSION;
        }
        return null;
    }

    private final Boolean getSelectedFiltersEnabledState() {
        List<RegexFilter> list = this.filters;
        if (list == null) {
            return null;
        }
        Boolean boolValueOf = null;
        for (RegexFilter regexFilter : list) {
            if (this.selectedFilterIds.contains(regexFilter.id)) {
                boolean z = regexFilter.enabled;
                if (boolValueOf == null) {
                    boolValueOf = Boolean.valueOf(z);
                } else if (!Intrinsics.areEqual(boolValueOf, Boolean.valueOf(z))) {
                    return null;
                }
            }
        }
        return boolValueOf;
    }

    private final List<RegexFilter> getSelectedFiltersFrom(List<? extends RegexFilter> source) {
        ArrayList arrayList;
        if (source != null) {
            arrayList = new ArrayList();
            for (Object obj : source) {
                if (this.selectedFilterIds.contains(((RegexFilter) obj).id)) {
                    arrayList.add(obj);
                }
            }
        } else {
            arrayList = null;
        }
        return arrayList == null ? CollectionsKt.emptyList() : arrayList;
    }

    private final int getSelectedRowColor() {
        int color = Theme.getColor(Theme.key_windowBackgroundGray, this.resourceProvider);
        int alphaComponent = ColorUtils.setAlphaComponent(Theme.getColor(Theme.key_windowBackgroundWhite, this.resourceProvider), 255);
        int iBlendARGB = ColorUtils.blendARGB(color, alphaComponent, 0.96f);
        int color2 = Theme.getColor(Theme.key_settings_listSelector, this.resourceProvider);
        int alphaComponent2 = ColorUtils.setAlphaComponent(color2, RangesKt.coerceIn((int) (Color.alpha(color2) * 0.85f), 14, 28));
        int alphaComponent3 = ColorUtils.setAlphaComponent(Theme.getColor(Theme.key_windowBackgroundChecked, this.resourceProvider), 255);
        return ensureSelectedRowContrast(Theme.blendOver(Theme.blendOver(iBlendARGB, alphaComponent2), ColorUtils.setAlphaComponent(alphaComponent3, ColorUtils.calculateLuminance(alphaComponent) < 0.5d ? 26 : 18)), color, alphaComponent, alphaComponent3);
    }

    private final boolean isExclusionItem(int id) {
        return id >= 30000 && this.idToExclusion.containsKey(Integer.valueOf(id));
    }

    private final boolean isSelected(UUID filterId, SelectionKind kind) {
        return this.selectionKind == kind && this.selectedFilterIds.contains(filterId);
    }
    public final boolean isSelectionMode() {
        return (this.selectionKind == null || this.selectedFilterIds.isEmpty()) ? false : true;
    }

    private final void setSelectionMode(SelectionKind kind) {
        this.selectionKind = kind;
    }
    public final void setSelectionState(UItem item, boolean selected) {
        SelectionKind itemKind;
        RegexFilter filterById = getFilterById(item.id);
        if (filterById == null || (itemKind = getItemKind(item.id)) == null) {
            return;
        }
        if (!isSelectionMode()) {
            setSelectionMode(itemKind);
        } else if (this.selectionKind != itemKind) {
            return;
        }
        HashSet<UUID> hashSet = this.selectedFilterIds;
        if (selected) {
            hashSet.add(filterById.id);
        } else {
            hashSet.remove(filterById.id);
        }
        if (this.selectedFilterIds.isEmpty()) {
            clearSelection(false);
            return;
        }
        updateSelectionActionMode();
        if (!this.actionBar.isActionModeShowed()) {
            this.actionBar.showActionMode();
        }
        updateSelectionVisibleRows();
    }

    private final void startSwipeSelection(int position, RegexFilter startFilter, final SelectionKind kind) {
        if (this.fragmentView == null || this.selectionKind != kind) {
            return;
        }
        final boolean z = !this.selectedFilterIds.contains(startFilter.id);
        final HashSet hashSet = new HashSet(this.selectedFilterIds);
        getListView().startMultiselect(position, false, new RecyclerListView.onMultiSelectionChanged() {
            @Override
            public boolean canSelect(int position2) {
                RegexFilter filterById;
                UItem itemAtPosition = FiltersListPreferencesActivity.this.getItemAtPosition(position2);
                if (itemAtPosition == null || (filterById = FiltersListPreferencesActivity.this.getFilterById(itemAtPosition.id)) == null || FiltersListPreferencesActivity.this.getItemKind(itemAtPosition.id) != kind) {
                    return false;
                }
                boolean z2 = z;
                HashSet<UUID> hashSet2 = hashSet;
                return z2 ? hashSet2.contains(filterById.id) : !hashSet2.contains(filterById.id);
            }

            @Override
            public int checkPosition(int position2, boolean selectionFromTop) {
                return position2;
            }

            @Override
            public void getPaddings(int[] paddings) {
                paddings[0] = FiltersListPreferencesActivity.this.getListView().getPaddingTop();
                paddings[1] = FiltersListPreferencesActivity.this.getListView().getPaddingBottom();
            }

            @Override
            public boolean limitReached() {
                return false;
            }

            @Override
            public void onSelectionChanged(int position2, boolean selected, float x, float y) {
                RegexFilter filterById;
                UItem itemAtPosition = FiltersListPreferencesActivity.this.getItemAtPosition(position2);
                if (itemAtPosition == null || (filterById = FiltersListPreferencesActivity.this.getFilterById(itemAtPosition.id)) == null) {
                    return;
                }
                if (z) {
                    selected = !selected;
                }
                if (selected == FiltersListPreferencesActivity.this.selectedFilterIds.contains(filterById.id)) {
                    return;
                }
                FiltersListPreferencesActivity.this.setSelectionState(itemAtPosition, selected);
            }

            @Override
            public void scrollBy(int dy) {
                FiltersListPreferencesActivity.this.getListView().scrollBy(0, dy);
            }
        });
    }
    public final void toggleSelectedEnabled() {
        Boolean selectedFiltersEnabledState;
        if (this.selectionKind == SelectionKind.FILTER && (selectedFiltersEnabledState = getSelectedFiltersEnabledState()) != null) {
            boolean z = !selectedFiltersEnabledState.booleanValue();
            for (RegexFilter regexFilter : getSelectedFiltersFrom(this.filters)) {
                regexFilter.enabled = z;
                OSourceData.getRegexFilterDao().update(regexFilter);
            }
            OSourceFilterCacheController.rebuildCache();
            clearSelection(true);
        }
    }

    private final void toggleSelection(UItem item) {
        RegexFilter filterById = getFilterById(item.id);
        if (filterById == null) {
            return;
        }
        setSelectionState(item, !this.selectedFilterIds.contains(filterById.id));
    }

    private final void updateSelectionActionMode() {
        TextView textView = this.selectedCountTextView;
        if (textView != null) {
            textView.setText(String.valueOf(this.selectedFilterIds.size()));
        }
        Consumer<RegexFilter> consumer = this.onFilterChosen;
        ActionBarMenuItem actionBarMenuItem = this.confirmSelectionItem;
        if (consumer != null) {
            if (actionBarMenuItem == null) {
                actionBarMenuItem = null;
            }
            actionBarMenuItem.setVisibility(this.selectionKind != SelectionKind.FILTER ? 8 : 0);
            ActionBarMenuItem actionBarMenuItem2 = this.deleteItem;
            if (actionBarMenuItem2 == null) {
                actionBarMenuItem2 = null;
            }
            actionBarMenuItem2.setVisibility(8);
            ActionBarMenuItem actionBarMenuItem3 = this.toggleEnabledItem;
            (actionBarMenuItem3 != null ? actionBarMenuItem3 : null).setVisibility(8);
            return;
        }
        if (actionBarMenuItem == null) {
            actionBarMenuItem = null;
        }
        actionBarMenuItem.setVisibility(8);
        ActionBarMenuItem actionBarMenuItem4 = this.deleteItem;
        if (actionBarMenuItem4 == null) {
            actionBarMenuItem4 = null;
        }
        actionBarMenuItem4.setVisibility(0);
        if (this.selectionKind != SelectionKind.FILTER) {
            ActionBarMenuItem actionBarMenuItem5 = this.toggleEnabledItem;
            (actionBarMenuItem5 != null ? actionBarMenuItem5 : null).setVisibility(8);
            return;
        }
        Boolean selectedFiltersEnabledState = getSelectedFiltersEnabledState();
        ActionBarMenuItem actionBarMenuItem6 = this.toggleEnabledItem;
        if (actionBarMenuItem6 == null) {
            actionBarMenuItem6 = null;
        }
        actionBarMenuItem6.setVisibility(selectedFiltersEnabledState == null ? 8 : 0);
        if (selectedFiltersEnabledState != null) {
            boolean zBooleanValue = selectedFiltersEnabledState.booleanValue();
            ActionBarMenuItem actionBarMenuItem7 = this.toggleEnabledItem;
            if (actionBarMenuItem7 == null) {
                actionBarMenuItem7 = null;
            }
            actionBarMenuItem7.setIcon(!zBooleanValue ? R.drawable.msg_noise_on : R.drawable.msg_noise_off);
            ActionBarMenuItem actionBarMenuItem8 = this.toggleEnabledItem;
            (actionBarMenuItem8 != null ? actionBarMenuItem8 : null).setContentDescription(LocaleController.getString(!zBooleanValue ? R.string.Enable : R.string.Disable));
        }
    }

    private final void updateSelectionVisibleRows() {
        if (this.fragmentView == null) {
            return;
        }
        int childCount = getListView().getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = getListView().getChildAt(i);
            UItem itemAtPosition = getItemAtPosition(getListView().getChildAdapterPosition(childAt));
            RegexFilter filterById = itemAtPosition != null ? getFilterById(itemAtPosition.id) : null;
            SelectionKind itemKind = itemAtPosition != null ? getItemKind(itemAtPosition.id) : null;
            if (filterById != null && itemKind != null) {
                childAt.setBackgroundColor(isSelected(filterById.id, itemKind) ? getSelectedRowColor() : 0);
            }
        }
    }

    @Override
    public boolean canBeginSlide() {
        return !isSelectionMode() && super.canBeginSlide();
    }

    @Override
    public View createView(Context context) {
        View viewCreateView = super.createView(context);
        this.actionBar.setBackButtonDrawable(new BackDrawable(false));
        this.actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    boolean zIsSelectionMode = FiltersListPreferencesActivity.this.isSelectionMode();
                    FiltersListPreferencesActivity filtersListPreferencesActivity = FiltersListPreferencesActivity.this;
                    if (zIsSelectionMode) {
                        filtersListPreferencesActivity.clearSelection(false);
                        return;
                    } else {
                        filtersListPreferencesActivity.finishFragment();
                        return;
                    }
                }
                switch (id) {
                    case 100:
                        FiltersListPreferencesActivity.this.deleteSelected();
                        break;
                    case 101:
                        FiltersListPreferencesActivity.this.toggleSelectedEnabled();
                        break;
                    case 102:
                        FiltersListPreferencesActivity.this.confirmSelectedFilters();
                        break;
                }
            }
        });
        ActionBarMenu actionBarMenuCreateMenu = this.actionBar.createMenu();
        ActionBarMenuItem actionBarMenuItemAddItem = actionBarMenuCreateMenu.addItem(0, R.drawable.msg_blur_radial);
        actionBarMenuItemAddItem.setVisibility(0);
        actionBarMenuItemAddItem.setTag(null);
        actionBarMenuItemAddItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                FiltersListPreferencesActivity.$r8$lambda$d791PkycucjZPAffd4nXqSh20V8(FiltersListPreferencesActivity.this, view);
            }
        });
        this.excludeItem = actionBarMenuItemAddItem;
        ActionBarMenuItem actionBarMenuItemAddItem2 = actionBarMenuCreateMenu.addItem(1, R.drawable.msg_add);
        actionBarMenuItemAddItem2.setContentDescription(LocaleController.getString(R.string.Add));
        actionBarMenuItemAddItem2.setVisibility(0);
        actionBarMenuItemAddItem2.setTag(null);
        actionBarMenuItemAddItem2.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                FiltersListPreferencesActivity filtersListPreferencesActivity = FiltersListPreferencesActivity.this;
                filtersListPreferencesActivity.presentFragment(new RegexFilterEditActivity(filtersListPreferencesActivity.dialogId));
            }
        });
        this.addItem = actionBarMenuItemAddItem2;
        if (this.dialogId == null) {
            ActionBarMenuItem actionBarMenuItem = this.excludeItem;
            if (actionBarMenuItem == null) {
                actionBarMenuItem = null;
            }
            actionBarMenuItem.setVisibility(8);
        }
        if (this.onFilterChosen != null) {
            ActionBarMenuItem actionBarMenuItem2 = this.addItem;
            if (actionBarMenuItem2 == null) {
                actionBarMenuItem2 = null;
            }
            actionBarMenuItem2.setVisibility(8);
            ActionBarMenuItem actionBarMenuItem3 = this.excludeItem;
            (actionBarMenuItem3 != null ? actionBarMenuItem3 : null).setVisibility(8);
        }
        createActionMode(context);
        return viewCreateView;
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        List<RegexFilter> mutableList;
        List<RegexFilter> excludedByDialogId;
        if (this.dialogId == null) {
            mutableList = CollectionsKt.toMutableList((Collection) OSourceData.getRegexFilterDao().getShared());
            excludedByDialogId = null;
        } else {
            mutableList = CollectionsKt.toMutableList((Collection) OSourceData.getRegexFilterDao().getByDialogId(this.dialogId.longValue()));
            excludedByDialogId = OSourceData.getRegexFilterDao().getExcludedByDialogId(this.dialogId.longValue());
        }
        this.filters = mutableList;
        this.exclusions = excludedByDialogId;
        Consumer<List<RegexFilter>> consumer = this.filtersReducer;
        if (consumer != null) {
            consumer.accept(mutableList);
        }
        this.idToFilter.clear();
        this.idToExclusion.clear();
        List<RegexFilter> list = mutableList;
        if (!list.isEmpty()) {
            items.add(UItem.asHeader(LocaleController.getString(R.string.RegexFiltersHeader)));
            int i = 0;
            for (Object obj : mutableList) {
                int i2 = i + 1;
                if (i < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                RegexFilter regexFilter = (RegexFilter) obj;
                int i3 = i + 20000;
                this.idToFilter.put(Integer.valueOf(i3), regexFilter);
                UItem uItemAsButton = UItem.asButton(i3, regexFilter.text);
                if (!regexFilter.enabled) {
                    uItemAsButton.gray();
                }
                bindSelectionHighlight(uItemAsButton, regexFilter.id, SelectionKind.FILTER);
                items.add(uItemAsButton);
                i = i2;
            }
        }
        List<RegexFilter> list2 = excludedByDialogId;
        if (list2 != null && !list2.isEmpty()) {
            if (!list.isEmpty()) {
                items.add(UItem.asShadow());
            }
            items.add(UItem.asHeader(LocaleController.getString(R.string.RegexFiltersExcluded)));
            int i4 = 0;
            for (Object obj2 : excludedByDialogId) {
                int i5 = i4 + 1;
                if (i4 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                RegexFilter regexFilter2 = (RegexFilter) obj2;
                int i6 = i4 + 30000;
                this.idToExclusion.put(Integer.valueOf(i6), regexFilter2);
                UItem uItemAsButton2 = UItem.asButton(i6, regexFilter2.text);
                bindSelectionHighlight(uItemAsButton2, regexFilter2.id, SelectionKind.EXCLUSION);
                items.add(uItemAsButton2);
                i4 = i5;
            }
        }
        if (mutableList.isEmpty()) {
            if (list2 == null || list2.isEmpty()) {
                EmptyFiltersView emptyFiltersView = this.emptyView;
                if (emptyFiltersView == null) {
                    emptyFiltersView = new EmptyFiltersView(getContext(), this.resourceProvider);
                    this.emptyView = emptyFiltersView;
                }
                items.add(UItem.asFullscreenCustom(emptyFiltersView, 0, true).setTransparent(true));
            }
        }
    }

    @Override
    public String getTitle() {
        Long l = this.dialogId;
        if (l == null) {
            return LocaleController.getString(R.string.RegexFiltersShared);
        }
        String name = ContactsController.formatName(OSourceMessageUtils.getDialogInAnyWay(l.longValue(), Integer.valueOf(UserConfig.selectedAccount)));
        return (name == null || name.length() == 0) ? "?" : OSourceMessageUtils.shortify(name, 20).toString();
    }

    @Override
    public boolean isSwipeBackEnabled(MotionEvent event) {
        return !isSelectionMode() && super.isSwipeBackEnabled(event);
    }

    @Override
    public boolean onBackPressed(boolean invoked) {
        if (!isSelectionMode()) {
            return super.onBackPressed(invoked);
        }
        if (invoked) {
            clearSelection(false);
        }
        return false;
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        RegexFilter filterById = getFilterById(item.id);
        if (filterById == null) {
            return;
        }
        if (isSelectionMode()) {
            toggleSelection(item);
            return;
        }
        Consumer<RegexFilter> consumer = this.onFilterChosen;
        if (consumer == null) {
            RegexFilterPopup.show(this, view, x, y, filterById, isExclusionItem(item.id) ? this.dialogId : null);
        } else {
            consumer.accept(filterById);
            finishFragment();
        }
    }

    @Override
    public boolean onLongClick(UItem item, View view, int position, float x, float y) {
        RegexFilter filterById = getFilterById(item.id);
        if (filterById == null) {
            return super.onLongClick(item, view, position, x, y);
        }
        SelectionKind itemKind = getItemKind(item.id);
        if (itemKind == null || !canSelectKind(itemKind)) {
            if (this.onFilterChosen != null) {
                y = y;
                position = position;
            } else if (!isExclusionItem(item.id)) {
                RegexFilterPopup.show(this, view, x, y, filterById, null);
                return true;
            }
            return super.onLongClick(item, view, position, x, y);
        }
        boolean zIsSelectionMode = isSelectionMode();
        toggleSelection(item);
        if (!zIsSelectionMode && isSelectionMode()) {
            cancelPressedRipple(view);
        }
        startSwipeSelection(position, filterById, itemKind);
        return true;
    }

    @Override
    public void onResume() {
        if (this.fragmentView != null) {
            getListView().adapter.update(false);
        }
        super.onResume();
    }

    public final void setIsChooseMode(Consumer<RegexFilter> onFilterChosen) {
        this.onFilterChosen = onFilterChosen;
    }

    public final void setReduce(Consumer<List<RegexFilter>> reduce) {
        this.filtersReducer = reduce;
    }
}
