package com.kernel.osourcegram.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.exteragram.messenger.utils.chats.GlassMenuHelper;
import com.exteragram.messenger.utils.system.VibratorUtils;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.OSourceGhostExclusions;
import com.kernel.osourcegram.OSourceSaveExclusions;
import com.kernel.osourcegram.preferences.FiltersListPreferencesActivity;
import com.kernel.osourcegram.utils.OSourceLocalDatabaseUtils;
import java.util.ArrayList;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBarMenuSubItem;
import org.telegram.ui.ActionBar.ActionBarPopupWindow;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.AlertsCreator;
import org.telegram.ui.Components.AnimatedFloat;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.PopupSwipeBackLayout;

public class ActionsPopupWrapper {
    private View clearDeletedSeparator;
    private AnimatorSet detailAnimator;
    private int detailDetailHeight;
    private int detailMainHeight;
    private boolean detailOpen;
    private final LinearLayout detailOptionsContainer;
    private final LinearLayout detailPage;
    private float detailProgress;
    private int detailWidth;
    private boolean filteringSwitched = false;
    private final ChatActivity fragment;
    private boolean hideClearDeletedSeparatorUntilFilteringShown;
    private final LinearLayout mainPage;
    private final Theme.ResourcesProvider resourcesProvider;
    public FrameLayout swipeBack;
    private final PopupSwipeBackLayout swipeBackLayout;
    private ActionBarMenuSubItem switchFilteringItem;

    public static class Item {
        int color;
        int id;
        int resId;
        String subtitle;
        String title;

        public Item(int i, int i2, String str, String str2) {
            this.id = i;
            this.resId = i2;
            this.title = str;
            this.subtitle = str2;
        }

        public Item(int i, int i2, String str, String str2, int i3) {
            this.id = i;
            this.resId = i2;
            this.title = str;
            this.subtitle = str2;
            this.color = i3;
        }
    }
    public static void m2589$r8$lambda$dd9TTOe7P0_7ORraI_xkBypVpA(ChatActivity chatActivity, long j) {
        boolean z = chatActivity.getUserConfig().clientUserId == j;
        long osourceDeletedMessagesTopicId = chatActivity.getOSourceDeletedMessagesTopicId();
        chatActivity.getOSourceMessagesController().clearDeletedFromDialog(j, chatActivity.getMergeDialogId(), osourceDeletedMessagesTopicId == 0 ? null : z ? null : Long.valueOf(osourceDeletedMessagesTopicId));
        chatActivity.getMessagesController().sortDialogs(null);
        chatActivity.getNotificationCenter().postNotificationName(NotificationCenter.dialogsNeedReload, new Object[0]);
        chatActivity.finishFragment();
    }

    public ActionsPopupWrapper(ChatActivity chatActivity, final PopupSwipeBackLayout popupSwipeBackLayout, TLGen_User user, final TLGen_Chat chat, final long j, final Runnable runnable, ChatActivity.ThemeDelegate themeDelegate) {
        boolean z;
        int i;
        int i2;
        final TLGen_User user2 = user;
        final ChatActivity.ThemeDelegate themeDelegate2 = themeDelegate;
        final ChatActivity chatActivity2 = chatActivity;
        this.fragment = chatActivity2;
        this.swipeBackLayout = popupSwipeBackLayout;
        this.resourcesProvider = themeDelegate2;
        Activity parentActivity = chatActivity2.getParentActivity();
        final int scaledTouchSlop = ViewConfiguration.get(parentActivity).getScaledTouchSlop();
        this.swipeBack = new FrameLayout(parentActivity) {
            boolean decided;
            final Paint dimPaint = new Paint();
            float downX;
            float downY;
            boolean dragging;

            @Override
            public boolean drawChild(Canvas canvas, View view, long j2) {
                boolean zDrawChild = super.drawChild(canvas, view, j2);
                if (view == ActionsPopupWrapper.this.mainPage && ActionsPopupWrapper.this.detailProgress > 0.0f) {
                    this.dimPaint.setColor(-16777216);
                    this.dimPaint.setAlpha((int) (ActionsPopupWrapper.this.detailProgress * 64.0f));
                    canvas.drawRect(0.0f, 0.0f, getWidth(), getHeight(), this.dimPaint);
                }
                return zDrawChild;
            }

            @Override
            public void onDetachedFromWindow() {
                ActionsPopupWrapper.this.resetDetail();
                super.onDetachedFromWindow();
            }

            @Override
            public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
                if (!ActionsPopupWrapper.this.detailOpen || ActionsPopupWrapper.this.detailAnimator != null) {
                    return false;
                }
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == 0) {
                    this.downX = motionEvent.getX();
                    this.downY = motionEvent.getY();
                    this.dragging = false;
                    this.decided = false;
                } else if (actionMasked == 2 && !this.decided) {
                    float x = motionEvent.getX() - this.downX;
                    float y = motionEvent.getY() - this.downY;
                    if (Math.abs(x) > scaledTouchSlop || Math.abs(y) > scaledTouchSlop) {
                        this.decided = true;
                        if (x > 0.0f && x > Math.abs(y) * 1.5f) {
                            this.dragging = true;
                            return true;
                        }
                    }
                }
                return this.dragging;
            }

            @Override
            public boolean onTouchEvent(MotionEvent motionEvent) {
                if (!ActionsPopupWrapper.this.detailOpen) {
                    return super.onTouchEvent(motionEvent);
                }
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked != 1) {
                    if (actionMasked == 2) {
                        if (this.dragging && ActionsPopupWrapper.this.detailWidth > 0) {
                            float fMax = Math.max(0.0f, motionEvent.getX() - this.downX);
                            ActionsPopupWrapper actionsPopupWrapper = ActionsPopupWrapper.this;
                            actionsPopupWrapper.applyDetailProgress(Math.max(0.0f, Math.min(1.0f, 1.0f - (fMax / actionsPopupWrapper.detailWidth))));
                        }
                        return true;
                    }
                    if (actionMasked != 3) {
                        return this.dragging;
                    }
                }
                if (this.dragging) {
                    ActionsPopupWrapper actionsPopupWrapper2 = ActionsPopupWrapper.this;
                    actionsPopupWrapper2.animateDetailTo(actionsPopupWrapper2.detailProgress < 0.5f ? 0.0f : 1.0f);
                }
                this.dragging = false;
                return true;
            }
        };
        LinearLayout linearLayout = new LinearLayout(parentActivity);
        this.mainPage = linearLayout;
        boolean z2 = true;
        linearLayout.setOrientation(1);
        LinearLayout linearLayout2 = new LinearLayout(parentActivity);
        this.detailPage = linearLayout2;
        linearLayout2.setOrientation(1);
        linearLayout2.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefaultSubmenuBackground, themeDelegate2));
        linearLayout2.setVisibility(8);
        this.swipeBack.addView(linearLayout, LayoutHelper.createFrame(-1, -2.0f));
        this.swipeBack.addView(linearLayout2, LayoutHelper.createFrame(-1, -1.0f));
        ActionBarMenuSubItem actionBarMenuSubItem = new ActionBarMenuSubItem((Context) parentActivity, true, false, (Theme.ResourcesProvider) themeDelegate2);
        actionBarMenuSubItem.setItemHeight(44);
        actionBarMenuSubItem.setTextAndIcon(LocaleController.getString(R.string.Back), R.drawable.msg_arrow_back);
        actionBarMenuSubItem.getTextView().setPadding(LocaleController.isRTL ? 0 : AndroidUtilities.dp(40.0f), 0, LocaleController.isRTL ? AndroidUtilities.dp(40.0f) : 0, 0);
        actionBarMenuSubItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                ActionsPopupWrapper.this.onNew0(popupSwipeBackLayout, view);
            }
        });
        linearLayout.addView(actionBarMenuSubItem, LayoutHelper.createLinear(-1, -2));
        ActionBarMenuSubItem actionBarMenuSubItem2 = new ActionBarMenuSubItem((Context) parentActivity, true, false, (Theme.ResourcesProvider) themeDelegate2);
        actionBarMenuSubItem2.setItemHeight(44);
        actionBarMenuSubItem2.setTextAndIcon(LocaleController.getString(R.string.Back), R.drawable.msg_arrow_back);
        actionBarMenuSubItem2.getTextView().setPadding(LocaleController.isRTL ? 0 : AndroidUtilities.dp(40.0f), 0, LocaleController.isRTL ? AndroidUtilities.dp(40.0f) : 0, 0);
        actionBarMenuSubItem2.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                ActionsPopupWrapper.this.onNew1(view);
            }
        });
        linearLayout2.addView(actionBarMenuSubItem2, LayoutHelper.createLinear(-1, -2));
        linearLayout2.addView(createGap(), LayoutHelper.createLinear(-1, 8));
        LinearLayout linearLayout3 = new LinearLayout(parentActivity);
        this.detailOptionsContainer = linearLayout3;
        linearLayout3.setOrientation(1);
        linearLayout2.addView(linearLayout3, LayoutHelper.createLinear(-1, -2));
        ScrollView scrollView = new ScrollView(parentActivity) {
            final AnimatedFloat alphaFloat = new AnimatedFloat(this, 350, CubicBezierInterpolator.EASE_OUT_QUINT);
            Drawable topShadowDrawable;
            private boolean wasCanScrollVertically;

            @Override
            public void dispatchDraw(Canvas canvas) {
                super.dispatchDraw(canvas);
                float f = this.alphaFloat.set(canScrollVertically(-1) ? 1.0f : 0.0f) * 0.5f;
                if (f > 0.0f) {
                    if (this.topShadowDrawable == null) {
                        this.topShadowDrawable = ContextCompat.getDrawable(getContext(), R.drawable.header_shadow);
                    }
                    Drawable drawable = this.topShadowDrawable;
                    if (drawable != null) {
                        drawable.setBounds(0, getScrollY(), getWidth(), getScrollY() + this.topShadowDrawable.getIntrinsicHeight());
                        this.topShadowDrawable.setAlpha((int) (f * 255.0f));
                        this.topShadowDrawable.draw(canvas);
                    }
                }
            }

            @Override
            public void onNestedScroll(View view, int i3, int i4, int i5, int i6) {
                super.onNestedScroll(view, i3, i4, i5, i6);
                boolean zCanScrollVertically = canScrollVertically(-1);
                if (this.wasCanScrollVertically != zCanScrollVertically) {
                    invalidate();
                    this.wasCanScrollVertically = zCanScrollVertically;
                }
            }
        };
        LinearLayout linearLayout4 = new LinearLayout(parentActivity);
        linearLayout4.setOrientation(1);
        scrollView.addView(linearLayout4);
        linearLayout4.addView(createGap(), LayoutHelper.createLinear(-1, 8));
        ArrayList arrayList = new ArrayList();
        if (OSourceConfig.getFiltersEnabled()) {
            if (user2 == null || user2.bot) {
                arrayList.add(new Item(OSourceConstants.OPTION_VIEW_FILTERS, R.drawable.msg_addfolder, LocaleController.getString(R.string.ViewFiltersMenuText), null));
            }
            if (OSourceConfig.getRegexFiltersInChats() || user2 == null || user2.bot) {
                arrayList.add(new Item(OSourceConstants.OPTION_SWITCH_FILTERING, R.drawable.msg_clear_recent, LocaleController.getString(R.string.ShowFilteredMessagesMenuText), null));
            }
        } else {
            z2 = true;
        }
        arrayList.add(new Item(OSourceConstants.OPTION_DELETED_HISTORY, R.drawable.msg_archive, LocaleController.getString(R.string.ViewDeletedMenuText), null));
        boolean z3 = (user2 == null || !UserObject.isDeleted(user2)) ? false : z2;
        if (!z3 && (OSourceConfig.getSaveDeletedMessages() || OSourceConfig.getSaveMessagesHistory())) {
            arrayList.add(new Item(OSourceConstants.OPTION_SAVING_EXCLUSION, R.drawable.msg_log, LocaleController.getString(R.string.SavingExclusionMenuText), null));
        }
        if (!ChatObject.isChannelAndNotMegaGroup(chat) && !UserObject.isUserSelf(user2) && !z3) {
            arrayList.add(new Item(OSourceConstants.OPTION_GHOST_READ_EXCLUSION, R.drawable.msg_view_file, LocaleController.getString(R.string.ReadExclusionMenuText), null));
            arrayList.add(new Item(OSourceConstants.OPTION_GHOST_TYPING_EXCLUSION, R.drawable.msg_edit, LocaleController.getString(R.string.TypingExclusionMenuText), null));
        }
        if (user2 != null && OSourceConfig.getShowScreenshot()) {
            arrayList.add(new Item(OSourceConstants.OPTION_DEBUG_SEND_SCREENSHOT, R.drawable.msg_camera, "Send Screenshot", null));
        }
        int size = arrayList.size();
        boolean z4 = false;
        int i3 = 0;
        while (true) {
            if (i3 >= size) {
                z = z2;
                break;
            }
            Object obj = arrayList.get(i3);
            i3++;
            int i4 = ((Item) obj).id;
            if (i4 == OSourceConstants.OPTION_SWITCH_FILTERING) {
                z4 = z2;
            } else if (i4 != OSourceConstants.OPTION_DELETED_HISTORY) {
                z = false;
                break;
            }
        }
        this.hideClearDeletedSeparatorUntilFilteringShown = (z && z4) ? z2 : false;
        if (!z || z4) {
            arrayList.add(null);
        }
        arrayList.add(new Item(OSourceConstants.OPTION_CLEAR_DELETED, R.drawable.msg_clear, LocaleController.getString(R.string.ClearDeletedMenuText), null, Theme.getColor(Theme.key_text_RedBold)));
        if (arrayList.get(arrayList.size() - 1) == null) {
            arrayList.remove(arrayList.size() - 1);
        }
        int size2 = arrayList.size();
        int i5 = 0;
        int i6 = 0;
        while (i6 < size2) {
            final Item item = (Item) arrayList.get(i6);
            i6++;
            if (item == null) {
                View viewCreateGap = createGap();
                this.clearDeletedSeparator = viewCreateGap;
                if (this.hideClearDeletedSeparatorUntilFilteringShown) {
                    i = 8;
                    viewCreateGap.setVisibility(8);
                } else {
                    i = 8;
                }
                linearLayout4.addView(this.clearDeletedSeparator, LayoutHelper.createLinear(-1, i));
                i5 = this.clearDeletedSeparator.getVisibility() != i ? i5 + 8 : i5;
            } else {
                final ActionBarMenuSubItem actionBarMenuSubItem3 = new ActionBarMenuSubItem((Context) parentActivity, false, false, (Theme.ResourcesProvider) themeDelegate2);
                actionBarMenuSubItem3.setTextAndIcon(item.title, item.resId);
                actionBarMenuSubItem3.setMinimumWidth(AndroidUtilities.dp(196.0f));
                int i7 = item.color;
                if (i7 != 0) {
                    actionBarMenuSubItem3.setColors(i7, i7);
                }
                int i8 = item.id;
                if (i8 == OSourceConstants.OPTION_SAVING_EXCLUSION || i8 == OSourceConstants.OPTION_GHOST_READ_EXCLUSION || i8 == OSourceConstants.OPTION_GHOST_TYPING_EXCLUSION) {
                    actionBarMenuSubItem3.setRightIcon(R.drawable.msg_arrowright);
                }
                linearLayout4.addView(actionBarMenuSubItem3, LayoutHelper.createLinear(-1, 48));
                int i9 = i5 + 48;
                String str = item.subtitle;
                if (str != null) {
                    actionBarMenuSubItem3.setSubtext(str);
                    actionBarMenuSubItem3.setItemHeight(56);
                    i2 = i5 + 56;
                } else {
                    i2 = i9;
                }
                LinearLayout linearLayout5 = linearLayout4;
                ArrayList arrayList2 = arrayList;
                actionBarMenuSubItem3.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public final void onClick(View view) {
                        ActionsPopupWrapper.this.onNew10(item, runnable, chatActivity2, j, themeDelegate2, actionBarMenuSubItem3, chat, user2, view);
                    }
                });
                if (item.id == OSourceConstants.OPTION_SWITCH_FILTERING) {
                    actionBarMenuSubItem3.setVisibility(8);
                    this.switchFilteringItem = actionBarMenuSubItem3;
                }
                actionBarMenuSubItem3.setTag(item);
                i5 = i2;
                linearLayout4 = linearLayout5;
                arrayList = arrayList2;
            }
        }
        if (i5 <= 436 || Math.abs(i5 - 436) <= 112) {
            this.mainPage.addView(scrollView, LayoutHelper.createLinear(-1, -2));
        } else {
            this.mainPage.addView(scrollView, LayoutHelper.createLinear(-1, 436));
        }
    }
    public void animateDetailTo(final float f) {
        AnimatorSet animatorSet = this.detailAnimator;
        if (animatorSet != null) {
            animatorSet.cancel();
            this.detailAnimator = null;
        }
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.detailProgress, f);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                ActionsPopupWrapper.this.onAnimateDetailTo12(valueAnimator);
            }
        });
        AnimatorSet animatorSet2 = new AnimatorSet();
        animatorSet2.playTogether(valueAnimatorOfFloat);
        animatorSet2.setDuration(300L);
        animatorSet2.setInterpolator(CubicBezierInterpolator.DEFAULT);
        animatorSet2.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animator) {
                ActionsPopupWrapper.this.detailAnimator = null;
                if (f <= 0.0f) {
                    ActionsPopupWrapper.this.resetDetail();
                }
            }
        });
        this.detailAnimator = animatorSet2;
        animatorSet2.start();
    }
    public void applyDetailProgress(float f) {
        this.detailProgress = f;
        this.mainPage.setTranslationX((-this.detailWidth) * 0.5f * f);
        float f2 = 1.0f - (0.05f * f);
        this.mainPage.setScaleX(f2);
        this.mainPage.setScaleY(f2);
        this.detailPage.setTranslationX(this.detailWidth * (1.0f - f));
        int iIndexOfChild = this.swipeBackLayout.indexOfChild(this.swipeBack);
        if (iIndexOfChild >= 0) {
            this.swipeBackLayout.setNewForegroundHeight(iIndexOfChild, AndroidUtilities.lerp(this.detailMainHeight, this.detailDetailHeight, f), false);
        }
        this.swipeBack.invalidate();
    }

    private void closeDetail() {
        animateDetailTo(0.0f);
    }

    private View createGap() {
        ActionBarPopupWindow.GapView gapView = new ActionBarPopupWindow.GapView(this.fragment.getContext(), this.resourcesProvider) {
            @Override
            public void setDividerVisible(boolean z) {
                super.setDividerVisible(false);
            }
        };
        gapView.setDividerVisible(false);
        return gapView;
    }
    public void onAnimateDetailTo12(ValueAnimator valueAnimator) {
        applyDetailProgress(((Float) valueAnimator.getAnimatedValue()).floatValue());
    }
    public void onNew0(PopupSwipeBackLayout popupSwipeBackLayout, View view) {
        if (this.detailOpen) {
            closeDetail();
        } else {
            popupSwipeBackLayout.closeForeground();
        }
    }
    public void onNew1(View view) {
        closeDetail();
    }
    public void onNew10(Item item, Runnable runnable, final ChatActivity chatActivity, final long j, ChatActivity.ThemeDelegate themeDelegate, final ActionBarMenuSubItem actionBarMenuSubItem, TLGen_Chat chat, TLGen_User user, View view) {
        int i = item.id;
        if (i == OSourceConstants.OPTION_CLEAR_DELETED) {
            runnable.run();
            AlertDialog alertDialogCreate = AlertsCreator.createSimpleAlert(chatActivity.getContext(), LocaleController.getString(R.string.ClearDeletedMessagesTitle), LocaleController.getString(R.string.ClearDeletedMessagesText), LocaleController.getString(R.string.ClearDeletedMessagesActionText), new Runnable() {
                @Override
                public final void run() {
                    ActionsPopupWrapper.m2589$r8$lambda$dd9TTOe7P0_7ORraI_xkBypVpA(chatActivity, j);
                }
            }, themeDelegate).create();
            alertDialogCreate.show();
            TextView textView = (TextView) alertDialogCreate.getButton(-1);
            if (textView != null) {
                textView.setTextColor(Theme.getColor(Theme.key_text_RedBold));
                return;
            }
            return;
        }
        if (i == OSourceConstants.OPTION_VIEW_FILTERS) {
            runnable.run();
            chatActivity.presentFragment(new FiltersListPreferencesActivity(Long.valueOf(j)));
            return;
        }
        if (i == OSourceConstants.OPTION_SWITCH_FILTERING) {
            chatActivity.switchHideFilteredMessages();
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    actionBarMenuSubItem.setText(LocaleController.getString(chatActivity.isHideFilteredMessages() ? R.string.ShowFilteredMessagesMenuText : R.string.HideFilteredMessagesMenuText));
                }
            }, 200L);
            return;
        }
        if (i == OSourceConstants.OPTION_DELETED_HISTORY) {
            runnable.run();
            chatActivity.presentFragment(new OSourceMessageHistory(chatActivity, chat, user, chatActivity.getCurrentEncryptedChat(), chatActivity.getOSourceDeletedMessagesTopicId(), themeDelegate));
            return;
        }
        if (i == OSourceConstants.OPTION_SAVING_EXCLUSION) {
            openDetail(new String[]{LocaleController.getString(R.string.ExclusionUseDefault), LocaleController.getString(R.string.ExclusionDontSave), LocaleController.getString(R.string.ExclusionAlwaysSave)}, new int[]{0, 1, 2}, new IntSupplier() {
                @Override
                public final int getAsInt() {
                    return OSourceSaveExclusions.getChatSavingType(j);
                }
            }, new IntConsumer() {
                @Override
                public final void accept(int i2) {
                    OSourceSaveExclusions.setChatSavingType(j, i2);
                }
            });
            return;
        }
        if (i == OSourceConstants.OPTION_GHOST_READ_EXCLUSION) {
            openDetail(new String[]{LocaleController.getString(R.string.ExclusionUseDefault), LocaleController.getString(R.string.ExclusionDontRead), LocaleController.getString(R.string.ExclusionAlwaysRead)}, new int[]{0, 1, 2}, new IntSupplier() {
                @Override
                public final int getAsInt() {
                    return OSourceGhostExclusions.getReadSettingsType(Long.valueOf(j));
                }
            }, new IntConsumer() {
                @Override
                public final void accept(int i2) {
                    OSourceGhostExclusions.saveReadException(Long.valueOf(j), Integer.valueOf(i2));
                }
            });
            return;
        }
        if (i == OSourceConstants.OPTION_GHOST_TYPING_EXCLUSION) {
            openDetail(new String[]{LocaleController.getString(R.string.ExclusionUseDefault), LocaleController.getString(R.string.ExclusionDontType), LocaleController.getString(R.string.ExclusionAlwaysType)}, new int[]{0, 1, 2}, new IntSupplier() {
                @Override
                public final int getAsInt() {
                    return OSourceGhostExclusions.getTypingSettingsType(Long.valueOf(j));
                }
            }, new IntConsumer() {
                @Override
                public final void accept(int i2) {
                    OSourceGhostExclusions.saveTypingException(Long.valueOf(j), Integer.valueOf(i2));
                }
            });
        } else if (i == OSourceConstants.OPTION_DEBUG_SEND_SCREENSHOT) {
            runnable.run();
            SendMessagesHelper.getInstance(chatActivity.getCurrentAccount()).sendScreenshotMessage(user, ((Integer) OSourceLocalDatabaseUtils.getMinAndMaxForDialog(chatActivity.getCurrentAccount(), j).second).intValue(), null);
        }
    }
    public void onOpenDetail11(IntSupplier intSupplier, int i, IntConsumer intConsumer, ArrayList arrayList, int[] iArr, View view) {
        int asInt = intSupplier.getAsInt();
        if (i != asInt) {
            intConsumer.accept(i);
            vibrate(this.fragment);
            asInt = intSupplier.getAsInt();
        }
        updateDetailCheckmarks(arrayList, iArr, asInt);
    }

    private void openDetail(String[] strArr, int[] iArr, final IntSupplier intSupplier, final IntConsumer intConsumer) {
        final int[] iArr2 = iArr;
        this.detailOptionsContainer.removeAllViews();
        Activity parentActivity = this.fragment.getParentActivity();
        ViewParent parent = this.swipeBackLayout.getParent();
        if (parent instanceof ActionBarPopupWindow.ActionBarPopupWindowLayout) {
            ActionBarPopupWindow.ActionBarPopupWindowLayout actionBarPopupWindowLayout = (ActionBarPopupWindow.ActionBarPopupWindowLayout) parent;
            if (actionBarPopupWindowLayout.getGlassBackgroundFactory() != null) {
                this.detailPage.setBackground(GlassMenuHelper.createFill(actionBarPopupWindowLayout.getGlassBackgroundFactory(), this.resourcesProvider, this.detailPage));
            } else {
                this.detailPage.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefaultSubmenuBackground, this.resourcesProvider));
            }
        } else {
            this.detailPage.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefaultSubmenuBackground, this.resourcesProvider));
        }
        int asInt = intSupplier.getAsInt();
        final ArrayList arrayList = new ArrayList(iArr2.length);
        int i = 0;
        while (true) {
            boolean z = true;
            if (i >= iArr2.length) {
                break;
            }
            ActionBarMenuSubItem actionBarMenuSubItem = new ActionBarMenuSubItem((Context) parentActivity, true, i == 0, i == iArr2.length - 1, this.resourcesProvider);
            actionBarMenuSubItem.setTextAndIcon(strArr[i], 0);
            actionBarMenuSubItem.setMinimumWidth(AndroidUtilities.dp(196.0f));
            if (iArr2[i] != asInt) {
                z = false;
            }
            actionBarMenuSubItem.setChecked(z);
            final int i2 = iArr2[i];
            actionBarMenuSubItem.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    ActionsPopupWrapper.this.onOpenDetail11(intSupplier, i2, intConsumer, arrayList, iArr2, view);
                }
            });
            this.detailOptionsContainer.addView(actionBarMenuSubItem, LayoutHelper.createLinear(-1, 48));
            arrayList.add(actionBarMenuSubItem);
            i++;
        }
        this.detailPage.setVisibility(0);
        int iDp = this.swipeBack.getWidth() == 0 ? AndroidUtilities.dp(196.0f) : this.swipeBack.getWidth();
        int iDp2 = AndroidUtilities.displaySize.x - AndroidUtilities.dp(40.0f);
        this.detailPage.measure(View.MeasureSpec.makeMeasureSpec(iDp2, Integer.MIN_VALUE), View.MeasureSpec.makeMeasureSpec(0, 0));
        int iMin = Math.min(iDp2, Math.max(iDp, this.detailPage.getMeasuredWidth()));
        if (this.swipeBack.getLayoutParams() != null) {
            this.swipeBack.getLayoutParams().width = iMin;
            this.swipeBack.requestLayout();
        }
        int height = this.swipeBack.getHeight();
        this.detailOpen = true;
        this.mainPage.setAlpha(1.0f);
        this.detailPage.measure(View.MeasureSpec.makeMeasureSpec(iMin, TLObject.FLAG_30), View.MeasureSpec.makeMeasureSpec(0, 0));
        int measuredHeight = this.detailPage.getMeasuredHeight();
        this.detailWidth = iMin;
        this.detailMainHeight = height;
        this.detailDetailHeight = measuredHeight;
        this.swipeBackLayout.setSwipeBackDisallowed(true);
        applyDetailProgress(0.0f);
        animateDetailTo(1.0f);
    }
    public void resetDetail() {
        if (this.detailPage == null || this.mainPage == null) {
            return;
        }
        AnimatorSet animatorSet = this.detailAnimator;
        if (animatorSet != null) {
            animatorSet.cancel();
            this.detailAnimator = null;
        }
        this.detailOpen = false;
        this.detailProgress = 0.0f;
        this.swipeBackLayout.setSwipeBackDisallowed(false);
        this.detailPage.setVisibility(8);
        this.detailPage.setTranslationX(this.swipeBack.getWidth() == 0 ? AndroidUtilities.dp(196.0f) : this.swipeBack.getWidth());
        this.mainPage.setTranslationX(0.0f);
        this.mainPage.setAlpha(1.0f);
        this.mainPage.setScaleX(1.0f);
        this.mainPage.setScaleY(1.0f);
        if (this.swipeBack.getLayoutParams() != null) {
            this.swipeBack.getLayoutParams().width = -2;
            this.swipeBack.getLayoutParams().height = -2;
        }
        int iIndexOfChild = this.swipeBackLayout.indexOfChild(this.swipeBack);
        if (iIndexOfChild >= 0) {
            this.swipeBackLayout.setNewForegroundHeight(iIndexOfChild, 0, false);
        }
        this.swipeBack.requestLayout();
    }

    private static void updateDetailCheckmarks(ArrayList<ActionBarMenuSubItem> arrayList, int[] iArr, int i) {
        for (int i2 = 0; i2 < arrayList.size(); i2++) {
            arrayList.get(i2).setChecked(iArr[i2] == i);
        }
    }

    private static void vibrate(BaseFragment baseFragment) {
        try {
            baseFragment.getFragmentView().performHapticFeedback(VibratorUtils.getType(3), 1);
        } catch (Exception unused) {
        }
    }

    public void resetSwitchFilteringVisibility() {
        View view;
        this.filteringSwitched = false;
        ActionBarMenuSubItem actionBarMenuSubItem = this.switchFilteringItem;
        if (actionBarMenuSubItem != null) {
            actionBarMenuSubItem.setVisibility(8);
        }
        if (!this.hideClearDeletedSeparatorUntilFilteringShown || (view = this.clearDeletedSeparator) == null) {
            return;
        }
        view.setVisibility(8);
    }

    public void updateSwitchFilteringVisibility() {
        ActionBarMenuSubItem actionBarMenuSubItem;
        if (this.filteringSwitched || (actionBarMenuSubItem = this.switchFilteringItem) == null) {
            return;
        }
        actionBarMenuSubItem.setVisibility(0);
        View view = this.clearDeletedSeparator;
        if (view != null) {
            view.setVisibility(0);
        }
        this.filteringSwitched = true;
    }
}
