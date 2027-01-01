package com.kernel.osourcegram.preferences;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.util.Consumer;
import androidx.recyclerview.widget.RecyclerView;
import com.exteragram.messenger.pillstack.ui.PillStackPreferencesActivity;
import com.exteragram.messenger.plugins.PluginsConstants;
import com.exteragram.messenger.preferences.BasePreferencesActivity;
import com.exteragram.messenger.preferences.appearance.AppNavigationPreferencesActivity;
import com.exteragram.messenger.preferences.chats.ChatsPreferencesActivity;
import com.exteragram.messenger.utils.network.RemoteUtils;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.preferences.components.DeletedMessagePreviewCell;
import com.kernel.osourcegram.ui.AlertUtils;
import com.kernel.osourcegram.utils.OSourceMessageUtils;
import java.util.ArrayList;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.text.StringsKt;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.TextCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Components.ColoredImageSpan;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.Switch;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.PeerColorActivity;
import org.telegram.ui.Stories.recorder.HintView2;

public final class CustomizationPreferencesActivity extends BasePreferencesActivity {
    private static final int[] deletedMarkIcons = {R.drawable.msg_block, R.drawable.osource_trash_bin_preview, R.drawable.osource_cross_preview, R.drawable.osource_eye_crossed_preview};
    private PeerColorActivity.PeerColorGrid colorPicker;
    private CharSequence[] deletedMarks;
    private DeletedMessagesCell deletedMessagesCell;
    private HintView2 keepAliveServiceHint;

    public final class DeletedMessagesCell extends FrameLayout {
        private final DeletedMessagePreviewCell messagesCell;

        public DeletedMessagesCell(Context context) {
            super(context);
            setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            setWillNotDraw(false);
            DeletedMessagePreviewCell deletedMessagePreviewCell = new DeletedMessagePreviewCell(context, CustomizationPreferencesActivity.this.parentLayout);
            this.messagesCell = deletedMessagePreviewCell;
            deletedMessagePreviewCell.setImportantForAccessibility(4);
            addView(deletedMessagePreviewCell, LayoutHelper.createFrame(-1, -2.0f, 51, 0.0f, 0.0f, 0.0f, 0.0f));
        }

        public final void animateSemiTransparency(boolean newValue) {
            this.messagesCell.animateSemiTransparency(newValue);
        }

        @Override
        public void invalidate() {
            super.invalidate();
            this.messagesCell.invalidate();
        }

        public final void invalidateTime() {
            this.messagesCell.invalidateTime();
        }
    }

    public enum ItemId {
        MESSAGES_PREVIEW,
        SEMI_TRANSPARENT,
        DELETED_ICON,
        DELETED_ICON_COLOR,
        APP_NAVIGATION_SETTINGS,
        PILL_STACK,
        GESTURES,
        KEEP_ALIVE,
        LOCAL_PREMIUM,
        DISPLAY_GHOST_STATUS,
        DISABLE_ADS;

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
                iArr[ItemId.SEMI_TRANSPARENT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[ItemId.DELETED_ICON.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[ItemId.APP_NAVIGATION_SETTINGS.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[ItemId.PILL_STACK.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[ItemId.GESTURES.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[ItemId.KEEP_ALIVE.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr[ItemId.LOCAL_PREMIUM.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                iArr[ItemId.DISPLAY_GHOST_STATUS.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                iArr[ItemId.DISABLE_ADS.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public static void $r8$lambda$9bBLZswTiVIO_C4Cg5I_jWBDAZM(AlertDialog.Builder builder, CustomizationPreferencesActivity customizationPreferencesActivity, View view) {
        builder.getDismissRunnable().run();
        customizationPreferencesActivity.updateDeletedIcon(((Integer) view.getTag()).intValue());
    }
    public static void r8lambda_BchDOnmqWVCfSJI6xieun2bdT0(PeerColorActivity.PeerColorGrid peerColorGrid, CustomizationPreferencesActivity customizationPreferencesActivity, Integer num) {
        peerColorGrid.setSelected(num.intValue(), true);
        OSourceConfig.setDeletedIconColor(num.intValue());
        OSourceMessageUtils.reinitializeIcons();
        DeletedMessagesCell deletedMessagesCell = customizationPreferencesActivity.deletedMessagesCell;
        if (deletedMessagesCell != null) {
            deletedMessagesCell.invalidateTime();
        }
    }

    public static void $r8$lambda$DbODhm2ZD7VD2Te2xY5yb00TLCM(CustomizationPreferencesActivity customizationPreferencesActivity) {
        customizationPreferencesActivity.hideKeepAliveServiceHint();
        customizationPreferencesActivity.getMessagesController().openByUserName(RemoteUtils.getStringConfigValue("fcm_channel", "ayugramfcm"), customizationPreferencesActivity, 1);
    }

    private final CharSequence getDeletedIconPreview() {
        Drawable deletedIconPreviewDrawable = OSourceMessageUtils.getDeletedIconPreviewDrawable();
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder(StringsKt.repeat("\u200b", OSourceConfig.getDeletedIcon() + 1));
        if (deletedIconPreviewDrawable != null) {
            ColoredImageSpan coloredImageSpan = new ColoredImageSpan(deletedIconPreviewDrawable);
            coloredImageSpan.setOverrideColor(Theme.getColor(Theme.key_chat_inTimeText, this.resourceProvider));
            coloredImageSpan.setTranslateX(-AndroidUtilities.dp(7.0f));
            spannableStringBuilder.setSpan(coloredImageSpan, 0, 1, 33);
        }
        return spannableStringBuilder;
    }
    public final void hideKeepAliveServiceHint() {
        HintView2 hintView2 = this.keepAliveServiceHint;
        if (hintView2 == null || !hintView2.shown()) {
            return;
        }
        hintView2.hide();
    }

    private final void showDeletedIconDialog() {
        if (getParentActivity() == null) {
            return;
        }
        CharSequence[] charSequenceArr = this.deletedMarks;
        if (charSequenceArr == null) {
            charSequenceArr = null;
        }
        final AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), this.resourceProvider);
        builder.setTitle(LocaleController.getString(R.string.DeletedMarkText));
        LinearLayout linearLayout = new LinearLayout(getContext());
        linearLayout.setOrientation(1);
        builder.setView(linearLayout);
        PorterDuffColorFilter porterDuffColorFilter = new PorterDuffColorFilter(Theme.getColor(Theme.key_chat_inTimeText, this.resourceProvider), PorterDuff.Mode.SRC_IN);
        int color = Theme.getColor(Theme.key_dialogTextBlack, this.resourceProvider);
        int length = charSequenceArr.length;
        for (int i = 0; i < length; i++) {
            FrameLayout frameLayout = new FrameLayout(getContext());
            frameLayout.setPadding(AndroidUtilities.dp(23.0f), 0, AndroidUtilities.dp(23.0f), 0);
            frameLayout.setTag(Integer.valueOf(i));
            frameLayout.setBackground(Theme.createSelectorDrawable(Theme.getColor(Theme.key_dialogButtonSelector, this.resourceProvider), 2));
            ImageView imageView = new ImageView(getContext());
            imageView.setScaleType(ImageView.ScaleType.CENTER);
            int i2 = deletedMarkIcons[i];
            if (i2 != 0) {
                imageView.setImageResource(i2);
                imageView.setColorFilter(porterDuffColorFilter);
            } else {
                imageView.setVisibility(4);
            }
            frameLayout.addView(imageView, LayoutHelper.createFrame(-2, 40, (LocaleController.isRTL ? 5 : 3) | 16));
            TextView textView = new TextView(getContext());
            textView.setLines(1);
            textView.setSingleLine(true);
            textView.setEllipsize(TextUtils.TruncateAt.END);
            textView.setTextColor(color);
            textView.setTextSize(1, 16.0f);
            textView.setTypeface(AndroidUtilities.getTypeface(AndroidUtilities.TYPEFACE_ROBOTO_REGULAR));
            textView.setText(charSequenceArr[i]);
            textView.setPadding(LocaleController.isRTL ? 0 : AndroidUtilities.dp(46.0f), 0, LocaleController.isRTL ? AndroidUtilities.dp(46.0f) : 0, 0);
            frameLayout.addView(textView, LayoutHelper.createFrame(-2, -2, (LocaleController.isRTL ? 5 : 3) | 16));
            linearLayout.addView(frameLayout, LayoutHelper.createLinear(-1, 50));
            frameLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    CustomizationPreferencesActivity.$r8$lambda$9bBLZswTiVIO_C4Cg5I_jWBDAZM(builder, CustomizationPreferencesActivity.this, view);
                }
            });
        }
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        builder.show();
    }

    private final void toggleLocalPremium(UItem item, View anchorView, float touchedX, float touchedY) {
        toggleBooleanSettingAndRefresh(item, new Consumer() {
            @Override
            public final void accept(Object obj) {
                OSourceConfig.setLocalPremium(((Boolean) obj).booleanValue());
            }
        });
        getMessagesController().updatePremium(OSourceConfig.getLocalPremium());
        boolean z = false;
        NotificationCenter.getInstance(this.currentAccount).postNotificationName(NotificationCenter.currentUserPremiumStatusChanged, new Object[0]);
        NotificationCenter.getInstance(this.currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged, new Object[0]);
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.premiumStatusChangedGlobal, new Object[0]);
        getMediaDataController().loadPremiumPromo(false);
        getMediaDataController().loadReactions(false, null);
        if (OSourceConfig.getLocalPremium()) {
            while (anchorView != this.fragmentView) {
                Object parent = anchorView.getParent();
                if (parent == null) {
                    z = true;
                    break;
                } else {
                    touchedX += anchorView.getX();
                    touchedY += anchorView.getY();
                    anchorView = (View) parent;
                }
            }
            float top = touchedY + this.fragmentView.getTop();
            if (AndroidUtilities.isTablet()) {
                ViewGroup view = this.parentLayout.getView();
                touchedX += view.getX() + view.getPaddingLeft();
                top += view.getY() + view.getPaddingTop();
            }
            if (!z) {
                LaunchActivity.makeRipple(touchedX, top, 0.9f);
            }
            if (OSourceConfig.getSawLocalPremiumAlert()) {
                return;
            }
            AlertUtils.showLocalPremiumAlert(this);
        }
    }

    private final void updateDeletedIcon(int icon) {
        if (OSourceConfig.getDeletedIcon() == icon) {
            return;
        }
        OSourceConfig.setDeletedIcon(icon);
        this.parentLayout.rebuildAllFragmentViews(false, false);
        View viewFindViewByItemId = getListView().findViewByItemId(ItemId.DELETED_ICON.getId());
        TextCell textCell = viewFindViewByItemId instanceof TextCell ? (TextCell) viewFindViewByItemId : null;
        if (textCell != null) {
            textCell.setValue(getDeletedIconPreview(), false);
        }
        UniversalAdapter universalAdapter = getListView().adapter;
        if (universalAdapter != null) {
            universalAdapter.update(true);
        }
        DeletedMessagesCell deletedMessagesCell = this.deletedMessagesCell;
        if (deletedMessagesCell != null) {
            deletedMessagesCell.invalidateTime();
        }
    }

    @Override
    public View createView(Context context) {
        View viewCreateView = super.createView(context);
        FrameLayout frameLayout = (FrameLayout) viewCreateView;
        HintView2 rounding = new HintView2(getContext(), 1).setMultilineText(true).setTextAlign(Layout.Alignment.ALIGN_NORMAL).setDuration(3500L).setHideByTouch(true).useScale(true).setCloseButton(false).setRounding(8.0f);
        this.keepAliveServiceHint = rounding;
        rounding.setText(true ? AndroidUtilities.replaceSingleTag(LocaleController.getString(R.string.KeepAliveServiceNote), Theme.key_undo_cancelColor, 0, new Runnable() {
            @Override
            public final void run() {
                CustomizationPreferencesActivity.$r8$lambda$DbODhm2ZD7VD2Te2xY5yb00TLCM(CustomizationPreferencesActivity.this);
            }
        }) : "");
        rounding.setMaxWidthPx((int) HintView2.measureCorrectly(rounding.getText(), rounding.getTextPaint()));
        frameLayout.addView(rounding, LayoutHelper.createFrame(-1, 120.0f, 55, 16.0f, 0.0f, 0.0f, 0.0f));
        getListView().addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                HintView2 hintView2 = CustomizationPreferencesActivity.this.keepAliveServiceHint;
                if (hintView2 == null || !hintView2.isShown()) {
                    return;
                }
                hintView2.setTranslationY(Math.max(0.0f, hintView2.getTranslationY() - dy));
                CustomizationPreferencesActivity.this.hideKeepAliveServiceHint();
            }
        });
        return viewCreateView;
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(LocaleController.getString(R.string.CategoryCustomization)));
        if (this.deletedMessagesCell == null) {
            this.deletedMessagesCell = new DeletedMessagesCell(getContext());
        }
        items.add(UItem.asCustom(ItemId.MESSAGES_PREVIEW.getId(), this.deletedMessagesCell));
        items.add(this.uCheck(ItemId.SEMI_TRANSPARENT, LocaleController.getString(R.string.SemiTransparentDeletedMessages), OSourceConfig.getSemiTransparentDeletedMessages(), null, 0, true, "translucentDeletedMessages", true, 0));
        items.add(this.uButton(ItemId.DELETED_ICON, LocaleController.getString(R.string.DeletedMarkText), 0, getDeletedIconPreview(), null, null, true, "deletedMark", false, false, null));
        if (OSourceConfig.getDeletedIcon() != 0) {
            if (this.colorPicker == null) {
                final PeerColorActivity.PeerColorGrid peerColorGrid = new PeerColorActivity.PeerColorGrid(getContext(), 10, this.currentAccount, this.resourceProvider);
                int color = Theme.getColor(Theme.key_chat_inTimeText);
                int[] iArr = OSourceMessageUtils.deletedColors;
                peerColorGrid.setOverrideColors(new int[]{color, iArr[0], iArr[1], iArr[2], iArr[3], iArr[4], iArr[5], iArr[6]});
                peerColorGrid.setBackgroundColor(getThemedColor(Theme.key_windowBackgroundWhite));
                peerColorGrid.setSelected(OSourceConfig.getDeletedIconColor(), false);
                peerColorGrid.setDragSelectionEnabled(false);
                peerColorGrid.setOnColorClick(new Utilities.Callback() {
                    @Override
                    public final void run(Object obj) {
                        CustomizationPreferencesActivity.r8lambda_BchDOnmqWVCfSJI6xieun2bdT0(peerColorGrid, CustomizationPreferencesActivity.this, (Integer) obj);
                    }
                });
                peerColorGrid.setDivider(false);
                this.colorPicker = peerColorGrid;
            }
            items.add(UItem.asCustom(ItemId.DELETED_ICON_COLOR.getId(), this.colorPicker).setLinkAlias("deletedMarkColor", this));
        }
        items.add(UItem.asShadow());
        items.add(this.uButton(ItemId.APP_NAVIGATION_SETTINGS, LocaleController.getString(R.string.AppNavigation), R.drawable.msg_newphone, null, LocaleController.getString(R.string.AppNavigationInfo), null, false, null, false, false, null));
        items.add(this.uButton(ItemId.PILL_STACK, LocaleController.getString(R.string.PillStackPills), R.drawable.outline_header_search, null, LocaleController.getString(R.string.PillStackPillsInfo), null, false, null, false, false, null));
        items.add(this.uButton(ItemId.GESTURES, LocaleController.getString(R.string.Gestures), R.drawable.msg_reactions, null, LocaleController.getString(R.string.GesturesInfo), null, false, null, false, false, null));
        items.add(UItem.asShadow(LocaleController.getString(R.string.CustomizationOtherSectionsInfo)));
        items.add(UItem.asHeader(LocaleController.getString(R.string.QoLTogglesHeader)));
        items.add(this.uCheck(ItemId.KEEP_ALIVE, LocaleController.getString(R.string.KeepAliveService), OSourceConfig.getKeepAliveService(), null, 0, true, "keepAliveService", true, 0));
        items.add(this.uCheck(ItemId.LOCAL_PREMIUM, LocaleController.getString(R.string.LocalPremium), OSourceConfig.getLocalPremium(), null, 0, true, "localPremium", true, 0));
        items.add(this.uCheck(ItemId.DISABLE_ADS, LocaleController.getString(R.string.DisableAds), OSourceConfig.getDisableAds(), null, 0, true, "disableAds", true, 0));
        items.add(this.uCheck(ItemId.DISPLAY_GHOST_STATUS, LocaleController.getString(R.string.DisplayGhostStatus), OSourceConfig.getDisplayGhostStatus(), null, 0, true, "displayGhostStatus", true, 0));
        items.add(UItem.asShadow(LocaleController.getString(R.string.DisplayGhostStatusDescription)));
    }

    @Override
    public String getTitle() {
        return LocaleController.getString(R.string.CategoryCustomization);
    }

    @Override
    public void initializeOptionStrings() {
        this.deletedMarks = new CharSequence[]{LocaleController.getString(R.string.DeletedMarkNothing), LocaleController.getString(R.string.DeletedMarkTrashBin), LocaleController.getString(R.string.DeletedMarkCross), LocaleController.getString(R.string.DeletedMarkEyeCrossed)};
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        HintView2 hintView2;
        int i = item.id;
        if (i <= 0 || i > ItemId.getEntries().size()) {
            return;
        }
        switch (WhenMappings.$EnumSwitchMapping$0[ItemId.getEntries().get(item.id - 1).ordinal()]) {
            case 1:
                toggleBooleanSettingAndRefresh(item, new Consumer() {
                    @Override
                    public final void accept(Object obj) {
                        OSourceConfig.setSemiTransparentDeletedMessages(((Boolean) obj).booleanValue());
                    }
                });
                DeletedMessagesCell deletedMessagesCell = this.deletedMessagesCell;
                if (deletedMessagesCell != null) {
                    deletedMessagesCell.animateSemiTransparency(OSourceConfig.getSemiTransparentDeletedMessages());
                }
                break;
            case 2:
                showDeletedIconDialog();
                break;
            case 3:
                presentFragment(new AppNavigationPreferencesActivity());
                break;
            case 4:
                presentFragment(new PillStackPreferencesActivity());
                break;
            case 5:
                final ChatsPreferencesActivity chatsPreferencesActivity = new ChatsPreferencesActivity();
                presentFragment(chatsPreferencesActivity);
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public final void run() {
                        chatsPreferencesActivity.scrollToItem(ChatsPreferencesActivity.ChatsItem.DOUBLE_TAP_ACTION.getId());
                    }
                });
                break;
            case 6:
                toggleBooleanSettingAndRefresh(item, new Consumer() {
                    @Override
                    public final void accept(Object obj) {
                        OSourceConfig.setKeepAliveService(((Boolean) obj).booleanValue());
                    }
                });
                if (true && (hintView2 = this.keepAliveServiceHint) != null && !hintView2.shown()) {
                    Switch checkBox = ((TextCheckCell) view).getCheckBox();
                    int[] iArr = new int[2];
                    checkBox.getLocationInWindow(iArr);
                    float width = iArr[0] + (checkBox.getWidth() / 2.0f);
                    if (AndroidUtilities.isTablet()) {
                        ViewGroup view2 = this.parentLayout.getView();
                        iArr[1] = iArr[1] - ((int) (view2.getY() + view2.getPaddingTop()));
                    }
                    HintView2 hintView3 = this.keepAliveServiceHint;
                    if (hintView3 != null) {
                        int[] iArr2 = new int[2];
                        hintView3.getLocationInWindow(iArr2);
                        hintView3.setTranslationY(((iArr[1] + checkBox.getHeight()) - this.fragmentView.getTop()) + AndroidUtilities.dp(4.0f));
                        hintView3.setJointPx(0.0f, width - iArr2[0]);
                        hintView3.show();
                    }
                    break;
                }
                break;
            case 7:
                toggleLocalPremium(item, view, x, y);
                break;
            case 8:
                toggleBooleanSettingAndRefresh(item, new Consumer() {
                    @Override
                    public final void accept(Object obj) {
                        OSourceConfig.setDisplayGhostStatus(((Boolean) obj).booleanValue());
                    }
                });
                NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.currentUserPremiumStatusChanged, new Object[0]);
                break;
            case 9:
                toggleBooleanSettingAndRefresh(item, new Consumer() {
                    @Override
                    public final void accept(Object obj) {
                        OSourceConfig.setDisableAds(((Boolean) obj).booleanValue());
                    }
                });
                break;
        }
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        hideKeepAliveServiceHint();
    }

    @Override
    public void onPause() {
        super.onPause();
        hideKeepAliveServiceHint();
    }
}
