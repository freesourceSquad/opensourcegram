package com.kernel.osourcegram.preferences;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import com.exteragram.messenger.plugins.PluginsConstants;
import com.exteragram.messenger.preferences.BasePreferencesActivity;
import com.kernel.osourcegram.controllers.OSourceFilterCacheController;
import com.kernel.osourcegram.preferences.components.EmptyFiltersView;
import com.kernel.osourcegram.preferences.utils.ShadowBanPopup;
import com.kernel.osourcegram.utils.OSourceMessageUtils;
import com.kernel.osourcegram.utils.filters.OSourceFilterUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import kotlin.collections.CollectionsKt;
import org.telegram.tlgen.*;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.OneUIUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.DialogsActivity;
import org.telegram.ui.TopicsFragment;

public final class FiltersShadowBanPreferencesActivity extends BasePreferencesActivity {
    private ActionBarMenuItem addItem;
    private EmptyFiltersView emptyView;
    private List<Long> shadowBanned = CollectionsKt.emptyList();
    private final HashMap<Integer, Long> idToPeer = new HashMap<>();

    public static boolean $r8$lambda$OdGRBU8EHVDtHO0EDQ33C0rcu6A(FiltersShadowBanPreferencesActivity filtersShadowBanPreferencesActivity, DialogsActivity dialogsActivity, ArrayList arrayList, CharSequence charSequence, boolean z, boolean z2, int i, int i2, TopicsFragment topicsFragment) {
        if (arrayList != null && !arrayList.isEmpty()) {
            OSourceFilterUtils.addShadowBan(((MessagesStorage.TopicKey) arrayList.get(0)).dialogId);
            OSourceFilterCacheController.rebuildCache();
            dialogsActivity.finishFragment();
            filtersShadowBanPreferencesActivity.getListView().adapter.update(true);
        }
        return true;
    }

    public static void $r8$lambda$q9JQCwxRsinDxM59MUvXFL4PXxk(final FiltersShadowBanPreferencesActivity filtersShadowBanPreferencesActivity, View view) {
        Bundle bundle = new Bundle();
        bundle.putInt("dialogsType", 667);
        bundle.putBoolean("onlySelect", true);
        bundle.putBoolean("canSelectTopics", false);
        bundle.putBoolean("allowSwitchAccount", true);
        bundle.putBoolean("checkCanWrite", false);
        DialogsActivity dialogsActivity = new DialogsActivity(bundle);
        dialogsActivity.setDelegate(new DialogsActivity.DialogsActivityDelegate() {
            @Override
            public final boolean didSelectDialogs(DialogsActivity dialogsActivity2, ArrayList arrayList, CharSequence charSequence, boolean z, boolean z2, int i, int i2, TopicsFragment topicsFragment) {
                return FiltersShadowBanPreferencesActivity.$r8$lambda$OdGRBU8EHVDtHO0EDQ33C0rcu6A(filtersShadowBanPreferencesActivity, dialogsActivity2, arrayList, charSequence, z, z2, i, i2, topicsFragment);
            }
        });
        filtersShadowBanPreferencesActivity.presentFragment(dialogsActivity);
    }

    @Override
    public View createView(Context context) {
        View viewCreateView = super.createView(context);
        ActionBarMenuItem actionBarMenuItemAddItem = this.actionBar.createMenu().addItem(0, R.drawable.msg_add);
        actionBarMenuItemAddItem.setContentDescription(LocaleController.getString(R.string.Add));
        actionBarMenuItemAddItem.setVisibility(0);
        actionBarMenuItemAddItem.setTag(null);
        actionBarMenuItemAddItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                FiltersShadowBanPreferencesActivity.$r8$lambda$q9JQCwxRsinDxM59MUvXFL4PXxk(FiltersShadowBanPreferencesActivity.this, view);
            }
        });
        this.addItem = actionBarMenuItemAddItem;
        return viewCreateView;
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        String string;
        this.shadowBanned = CollectionsKt.sorted(OSourceFilterUtils.getShadowBanList());
        this.idToPeer.clear();
        if (this.shadowBanned.isEmpty()) {
            EmptyFiltersView emptyFiltersView = this.emptyView;
            if (emptyFiltersView == null) {
                emptyFiltersView = new EmptyFiltersView(getContext(), this.resourceProvider);
                this.emptyView = emptyFiltersView;
            }
            items.add(UItem.asFullscreenCustom(emptyFiltersView, 0, true).setTransparent(true));
            return;
        }
        items.add(UItem.asHeader(LocaleController.getString(R.string.RegexFiltersHeader)));
        int i = 0;
        for (Object obj : this.shadowBanned) {
            int i2 = i + 1;
            if (i < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            long jLongValue = ((Number) obj).longValue();
            int i3 = i + OneUIUtilities.ONE_UI_4_0;
            this.idToPeer.put(Integer.valueOf(i3), Long.valueOf(jLongValue));
            TLObject dialogInAnyWay = OSourceMessageUtils.getDialogInAnyWay(jLongValue, Integer.valueOf(UserConfig.selectedAccount), false);
            if (dialogInAnyWay instanceof TLGen_Chat) {
                string = LocaleController.getString(R.string.ProfileChannel);
            } else if (dialogInAnyWay instanceof TLGen_User) {
                string = LocaleController.getString(((TLGen_User) dialogInAnyWay).bot ? R.string.StarsSubscriptionBot : R.string.NotificationHiddenChatUserName);
            } else {
                string = null;
            }
            items.add(UItem.asOSourcePeerCell(i3, jLongValue, null, string));
            i = i2;
        }
    }

    @Override
    public String getTitle() {
        return LocaleController.getString(R.string.FiltersShadowBan);
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        Long l;
        int i = item.id;
        if (i < 40000 || (l = this.idToPeer.get(Integer.valueOf(i))) == null) {
            return;
        }
        ShadowBanPopup.show(this, view, x, y, l.longValue());
    }
}
