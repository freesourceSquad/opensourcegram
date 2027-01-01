package com.kernel.osourcegram.preferences;

import android.view.View;
import com.exteragram.messenger.plugins.PluginsConstants;
import com.exteragram.messenger.preferences.BasePreferencesActivity;
import com.kernel.osourcegram.OSourceSaveExclusions;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

public final class SaveExclusionsPreferencesActivity extends BasePreferencesActivity {

    public enum ItemId {
        MODE_ALL,
        MODE_SELECTED,
        ALWAYS,
        NEVER;

        private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());
        private final int id = ordinal() + 1;

        ItemId() {
        }

        public final int getId() {
            return this.id;
        }
    }
    public static Unit m2559$r8$lambda$LbYr3hCLHgPe172YEL5oy0Ux1o(boolean z, ArrayList arrayList, int i) {
        HashSet hashSet = new HashSet();
        int size = arrayList.size();
        int i2 = 0;
        while (i2 < size) {
            Object obj = arrayList.get(i2);
            i2++;
            hashSet.add(String.valueOf(((Number) obj).longValue()));
        }
        OSourceSaveExclusions.setSaveExclusions(z, hashSet, i);
        return Unit.INSTANCE;
    }

    private final String getListTitle(boolean always) {
        return LocaleController.getString(always ? R.string.SaveExclusionsAlwaysSave : R.string.SaveExclusionsNeverSave);
    }

    private final String getListValue(Set<String> ids, int flags) {
        List<SaveExclusionsSelectActivity.Companion.Category> categories = SaveExclusionsSelectActivity.INSTANCE.getCategories();
        ArrayList arrayList = new ArrayList();
        for (Object obj : categories) {
            if ((((SaveExclusionsSelectActivity.Companion.Category) obj).getFlag() & flags) != 0) {
                arrayList.add(obj);
            }
        }
        if (arrayList.isEmpty() && ids.isEmpty()) {
            return LocaleController.getString(R.string.FilterAddChats);
        }
        if (arrayList.isEmpty()) {
            return LocaleController.formatPluralString("Chats", ids.size(), new Object[0]);
        }
        if (arrayList.size() == 1 && ids.isEmpty()) {
            return LocaleController.getString(((SaveExclusionsSelectActivity.Companion.Category) arrayList.get(0)).getTitle());
        }
        return LocaleController.getString(((SaveExclusionsSelectActivity.Companion.Category) arrayList.get(0)).getTitle()) + " +" + ((arrayList.size() - 1) + ids.size());
    }

    private final UItem listButton(boolean always) {
        return always ? UItem.asButton(ItemId.ALWAYS.getId(), getListTitle(true), getListValue(OSourceSaveExclusions.getSaveExclusionsAlways(), OSourceSaveExclusions.getSaveExclusionsAlwaysFlags())) : UItem.asButton(ItemId.NEVER.getId(), getListTitle(false), getListValue(OSourceSaveExclusions.getSaveExclusionsNever(), OSourceSaveExclusions.getSaveExclusionsNeverFlags()));
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        String string;
        boolean saveExclusionsWhitelist = OSourceSaveExclusions.getSaveExclusionsWhitelist();
        if (!saveExclusionsWhitelist) {
            string = LocaleController.getString(R.string.SaveExclusionsAllChatsInfo);
        } else if (OSourceSaveExclusions.getSaveExclusionsAlways().isEmpty() && OSourceSaveExclusions.getSaveExclusionsAlwaysFlags() == 0) {
            string = LocaleController.getString(R.string.SaveExclusionsSelectedChatsInfo) + ' ' + LocaleController.getString(R.string.SaveExclusionsNothingSaved);
        } else {
            string = LocaleController.getString(R.string.SaveExclusionsSelectedChatsInfo);
        }
        items.add(UItem.asTopView(getTitle(), LocaleController.getString(R.string.SaveExclusionsTopInfo), "RestrictedEmoji", "📥"));
        items.add(UItem.asHeader(LocaleController.getString(R.string.SaveExclusionsModeHeader)));
        items.add(UItem.asRadio(ItemId.MODE_ALL.getId(), LocaleController.getString(R.string.FilterAllChats)).setChecked(!saveExclusionsWhitelist));
        items.add(UItem.asRadio(ItemId.MODE_SELECTED.getId(), LocaleController.getString(R.string.SaveExclusionsOnlySelected)).setChecked(saveExclusionsWhitelist));
        items.add(UItem.asShadow(AndroidUtilities.replaceTags(string)));
        boolean z = ((saveExclusionsWhitelist ? OSourceSaveExclusions.getSaveExclusionsAlwaysFlags() : OSourceSaveExclusions.getSaveExclusionsNeverFlags()) == 0 && (saveExclusionsWhitelist ? OSourceSaveExclusions.getSaveExclusionsNever() : OSourceSaveExclusions.getSaveExclusionsAlways()).isEmpty() && (saveExclusionsWhitelist ? OSourceSaveExclusions.getSaveExclusionsNeverFlags() : OSourceSaveExclusions.getSaveExclusionsAlwaysFlags()) == 0) ? false : true;
        items.add(UItem.asHeader(LocaleController.getString(R.string.SaveExclusionsHeader)));
        items.add(listButton(saveExclusionsWhitelist));
        if (z) {
            items.add(listButton(!saveExclusionsWhitelist));
        }
        items.add(UItem.asShadow(AndroidUtilities.replaceTags(LocaleController.getString(R.string.SaveExclusionsInfo))));
    }

    @Override
    public String getTitle() {
        return LocaleController.getString(R.string.SaveExclusions);
    }

    @Override
    public boolean needHideTitle() {
        return true;
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        final boolean z;
        int i = item.id;
        if (i == ItemId.MODE_ALL.getId() || i == ItemId.MODE_SELECTED.getId()) {
            z = item.id == ItemId.MODE_SELECTED.getId();
            if (OSourceSaveExclusions.getSaveExclusionsWhitelist() != z) {
                OSourceSaveExclusions.setSaveExclusionsWhitelist(z);
                getListView().adapter.update(true);
                return;
            }
            return;
        }
        ItemId itemId = ItemId.ALWAYS;
        if (i == itemId.getId() || i == ItemId.NEVER.getId()) {
            z = item.id == itemId.getId();
            Set<String> saveExclusionsAlways = z ? OSourceSaveExclusions.getSaveExclusionsAlways() : OSourceSaveExclusions.getSaveExclusionsNever();
            ArrayList arrayList = new ArrayList();
            Iterator<String> it = saveExclusionsAlways.iterator();
            while (it.hasNext()) {
                Long longOrNull = StringsKt.toLongOrNull((String) it.next());
                if (longOrNull != null) {
                    arrayList.add(longOrNull);
                }
            }
            presentFragment(new SaveExclusionsSelectActivity(getListTitle(z), arrayList, z ? OSourceSaveExclusions.getSaveExclusionsAlwaysFlags() : OSourceSaveExclusions.getSaveExclusionsNeverFlags(), new Function2() {
                @Override
                public final Object invoke(Object obj, Object obj2) {
                    return SaveExclusionsPreferencesActivity.m2559$r8$lambda$LbYr3hCLHgPe172YEL5oy0Ux1o(z, (ArrayList) obj, ((Integer) obj2).intValue());
                }
            }));
        }
    }
}
