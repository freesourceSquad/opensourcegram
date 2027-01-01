package com.kernel.osourcegram.preferences.utils;

import android.view.View;
import com.kernel.osourcegram.controllers.OSourceFilterCacheController;
import com.kernel.osourcegram.utils.filters.OSourceFilterUtils;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.ActionBarMenuSubItem;
import org.telegram.ui.ActionBar.ActionBarPopupWindow;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.ProfileActivity;

public abstract class ShadowBanPopup {
    public static void $r8$lambda$2wQ_04tVK_qHZmSIavmh21oy9MQ(long j, BaseFragment baseFragment, ActionBarPopupWindow actionBarPopupWindow, View view) {
        OSourceFilterUtils.removeShadowBan(j);
        OSourceFilterCacheController.rebuildCache();
        baseFragment.onResume();
        actionBarPopupWindow.dismiss();
    }

    public static void $r8$lambda$OswqXr1xfKnNBE_1tkvn5CO35nA(ActionBarPopupWindow actionBarPopupWindow, BaseFragment baseFragment, long j, View view) {
        actionBarPopupWindow.dismiss();
        baseFragment.presentFragment(ChatActivity.of(j));
    }
    public static void m2584$r8$lambda$YYJoFaXfZ52w37_UOX9nZaO_VE(ActionBarPopupWindow actionBarPopupWindow, BaseFragment baseFragment, long j, View view) {
        actionBarPopupWindow.dismiss();
        baseFragment.presentFragment(ProfileActivity.of(j));
    }

    private static ActionBarPopupWindow.ActionBarPopupWindowLayout createPopupLayout(ActionBarPopupWindow.ActionBarPopupWindowLayout actionBarPopupWindowLayout, final ActionBarPopupWindow actionBarPopupWindow, final BaseFragment baseFragment, final long j) {
        actionBarPopupWindowLayout.setFitItems(true);
        TLObject userOrChat = MessagesController.getInstance(baseFragment.getCurrentAccount()).getUserOrChat(j);
        if (userOrChat instanceof TLGen_User) {
            ActionBarMenuItem.addItem(actionBarPopupWindowLayout, R.drawable.msg_openprofile, LocaleController.getString(R.string.OpenProfile), false, baseFragment.getResourceProvider()).setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    ShadowBanPopup.m2584$r8$lambda$YYJoFaXfZ52w37_UOX9nZaO_VE(actionBarPopupWindow, baseFragment, j, view);
                }
            });
        } else if (userOrChat instanceof TLGen_Chat) {
            boolean zIsChannelAndNotMegaGroup = ChatObject.isChannelAndNotMegaGroup((TLGen_Chat) userOrChat);
            ActionBarMenuItem.addItem(actionBarPopupWindowLayout, zIsChannelAndNotMegaGroup ? R.drawable.msg_channel : R.drawable.msg_discussion, LocaleController.getString(zIsChannelAndNotMegaGroup ? R.string.OpenChannel2 : R.string.OpenGroup2), false, baseFragment.getResourceProvider()).setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    ShadowBanPopup.$r8$lambda$OswqXr1xfKnNBE_1tkvn5CO35nA(actionBarPopupWindow, baseFragment, j, view);
                }
            });
        }
        ActionBarMenuSubItem actionBarMenuSubItemAddItem = ActionBarMenuItem.addItem(actionBarPopupWindowLayout, R.drawable.msg_delete, LocaleController.getString(R.string.Delete), false, baseFragment.getResourceProvider());
        actionBarMenuSubItemAddItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                ShadowBanPopup.$r8$lambda$2wQ_04tVK_qHZmSIavmh21oy9MQ(j, baseFragment, actionBarPopupWindow, view);
            }
        });
        int color = Theme.getColor(Theme.key_text_RedBold);
        actionBarMenuSubItemAddItem.setColors(color, color);
        return actionBarPopupWindowLayout;
    }

    public static void show(BaseFragment baseFragment, View view, float f, float f2, long j) {
        if (baseFragment.getFragmentView() == null) {
            return;
        }
        ActionBarPopupWindow.ActionBarPopupWindowLayout actionBarPopupWindowLayout = new ActionBarPopupWindow.ActionBarPopupWindowLayout(baseFragment.getContext());
        ActionBarPopupWindow actionBarPopupWindow = new ActionBarPopupWindow(actionBarPopupWindowLayout, -2, -2);
        ActionBarPopupWindow.ActionBarPopupWindowLayout actionBarPopupWindowLayoutCreatePopupLayout = createPopupLayout(actionBarPopupWindowLayout, actionBarPopupWindow, baseFragment, j);
        actionBarPopupWindow.setPauseNotifications(true);
        actionBarPopupWindow.setDismissAnimationDuration(220);
        actionBarPopupWindow.setOutsideTouchable(true);
        actionBarPopupWindow.setClippingEnabled(true);
        actionBarPopupWindow.setAnimationStyle(R.style.PopupContextAnimation);
        actionBarPopupWindow.setFocusable(true);
        actionBarPopupWindowLayoutCreatePopupLayout.measure(View.MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(1000.0f), Integer.MIN_VALUE), View.MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(1000.0f), Integer.MIN_VALUE));
        actionBarPopupWindow.setInputMethodMode(2);
        actionBarPopupWindow.getContentView().setFocusableInTouchMode(true);
        while (view != baseFragment.getFragmentView()) {
            if (view.getParent() == null) {
                return;
            }
            f += view.getX();
            f2 += view.getY();
            view = (View) view.getParent();
        }
        actionBarPopupWindow.showAtLocation(baseFragment.getFragmentView(), 0, (int) (f - (actionBarPopupWindowLayoutCreatePopupLayout.getMeasuredWidth() / 2.0f)), (int) (f2 + (actionBarPopupWindowLayoutCreatePopupLayout.getMeasuredHeight() / 2.0f)));
        actionBarPopupWindow.dimBehind();
    }
}
