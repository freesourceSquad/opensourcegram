package com.kernel.osourcegram.ui;

import org.telegram.utils.glass.positions.GlassPositionsMerger.Distance;
import org.telegram.ui.ActionBar.ServiceType;
import org.telegram.ui.ActionBar.ServiceFill;
import org.telegram.ui.Cells.Messages.ChatItemType;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.LayoutTransition;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.os.SystemClock;
import android.telephony.TelephonyManager;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextUtils;
import android.text.style.CharacterStyle;
import android.text.style.URLSpan;
import android.util.Property;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.collection.LongSparseArray;
import androidx.core.content.FileProvider;
import androidx.core.math.MathUtils;
import androidx.core.util.Pair;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.exteragram.messenger.components.MessageDetailsPopupWrapper;
import com.exteragram.messenger.utils.chats.ChatUtils;
import com.exteragram.messenger.utils.chats.ForwardContext;
import com.exteragram.messenger.utils.chats.GlassMenuHelper;
import com.exteragram.messenger.utils.system.VibratorUtils;
import com.exteragram.messenger.utils.ui.ChatHeaderUiHelper;
import com.google.android.gms.cast.MediaError;
import com.kernel.osourcegram.controllers.messages.MessageDeleteWrapper;
import com.kernel.osourcegram.database.entities.OSourceMessageBase;
import com.kernel.osourcegram.database.entities.DeletedMessageFull;
import com.kernel.osourcegram.database.entities.EditedMessage;
import com.kernel.osourcegram.utils.OSourceHistoryHook;
import com.kernel.osourcegram.utils.OSourceLog;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.jvm.internal.LongCompanionObject;
import me.vkryl.core.BitwiseUtils;
import me.vkryl.core.reference.ReferenceList;
import org.mvel2.MVEL;
import org.telegram.tlgen.*;
import org.telegram.PhoneFormat.PhoneFormat;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.AnimationNotificationsLocker;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.ChatMessageSharedResources;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.ImageReceiver;
import org.telegram.messenger.LiteMode;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.RichMessageLayout;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.browser.Browser;
import androidx.annotation.RequiresApi;
import org.telegram.utils.glass.GlassEngine;
import org.telegram.utils.glass.positions.GlassPositionsArray;
import org.telegram.utils.glass.positions.GlassPositionsMerger;
import org.telegram.utils.glass.source.GlassSource;
import org.telegram.messenger.utils.RectFMergeBounding;
import org.telegram.messenger.utils.tlutils.TLKeyboardHelper;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_iv;
import org.telegram.tgnet.tl.TL_keyboard;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.ActionBarMenuSubItem;
import org.telegram.ui.ActionBar.ActionBarPopupWindow;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BackDrawable;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ArticleViewer;
import org.telegram.ui.AspectRatioFrameLayout;
import org.telegram.ui.AvatarPreviewer;
import org.telegram.ui.Cells.ChatActionCell;
import org.telegram.ui.Cells.ChatLoadingCell;
import org.telegram.ui.Cells.ChatMessageCell;
import org.telegram.ui.Cells.ChatUnreadCell;
import org.telegram.ui.Cells.TextSelectionHelper;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.AlertsCreator;
import org.telegram.ui.Components.AnimatedEmojiDrawable;
import org.telegram.ui.Components.AnimatedEmojiSpan;
import org.telegram.ui.Components.AnimatedTextView;
import org.telegram.ui.Components.Bulletin;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.ChatAvatarContainer;
import org.telegram.ui.Components.ChatScrimPopupContainerLayout;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.EmbedBottomSheet;
import org.telegram.ui.Components.EmojiPacksAlert;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.MessageBackgroundDrawable;
import org.telegram.ui.Components.MessageContainsEmojiButton;
import org.telegram.utils.wallpaper.drawable.MotionBackgroundDrawable;
import org.telegram.ui.Components.PhonebookShareAlert;
import org.telegram.ui.Components.RadialProgressView;
import org.telegram.ui.Components.RecyclerAnimationScrollHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.ScrimOptions;
import org.telegram.ui.Components.ShareAlert;
import org.telegram.ui.Components.SizeNotifierFrameLayout;
import org.telegram.ui.Components.StickersAlert;
import org.telegram.ui.Components.URLSpanMono;
import org.telegram.ui.Components.URLSpanNoUnderline;
import org.telegram.ui.Components.URLSpanReplacement;
import org.telegram.ui.Components.URLSpanUserMention;
import org.telegram.ui.Components.UndoView;
import org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory;
import org.telegram.ui.Components.blur3.DownscaleScrollableNoiseSuppressor;
import org.telegram.ui.Components.blur3.capture.IBlur3Capture;
import org.telegram.ui.Components.blur3.drawable.color.BlurredBackgroundColorProviderThemed;
import org.telegram.ui.Components.blur3.drawable.color.impl.BlurredBackgroundProviderImpl;
import org.telegram.utils.glass.source.GlassSourceBitmap;
import org.telegram.utils.glass.source.GlassSourceColor;
import org.telegram.utils.glass.source.GlassSourceRenderNode;
import org.telegram.utils.glass.source.GlassSourceWrapped;
import org.telegram.ui.Components.blur3.utils.Blur3Utils;
import org.telegram.ui.Components.chat.ViewPositionWatcher;
import org.telegram.ui.Components.chat.WallpaperBitmapProvider;
import org.telegram.ui.Components.chat.layouts.ButtonOnClickListener;
import org.telegram.ui.Components.chat.layouts.ChatActivityFadeView;
import org.telegram.ui.Components.chat.layouts.ChatActivitySideControlsButtonsLayout;
import org.telegram.ui.Components.inset.WindowInsetsStateHolder;
import org.telegram.ui.Components.voip.VoIPHelper;
import org.telegram.ui.ContactAddActivity;
import org.telegram.ui.CountrySelectActivity;
import org.telegram.ui.DialogsActivity;
import org.telegram.ui.LanguageSelectActivity;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.LocationActivity;
import org.telegram.ui.NewContactBottomSheet;
import org.telegram.ui.PhotoViewer;
import org.telegram.ui.ProfileActivity;
import org.telegram.ui.ThemePreviewActivity;
import org.telegram.ui.TopicsFragment;
import org.telegram.ui.recyclerview.ChatListItemAnimator;
import org.telegram.ui.recyclerview.LinearSmoothScrollerCustom;
import org.telegram.utils.code.highlight.CodeHighlighting;

public class OSourceMessageHistory extends BaseFragment implements NotificationCenter.NotificationCenterDelegate, DialogsActivity.DialogsActivityDelegate, ForwardContext {
    private final ArrayList<View> actionModeViews;
    private AspectRatioFrameLayout aspectRatioFrameLayout;
    private ChatAvatarContainer avatarContainer;
    private ChatActivity chatActivity;
    private ChatActivityFadeView chatActivityFadeView;
    private ChatActivityAdapter chatAdapter;
    private LinearLayoutManager chatLayoutManager;
    private ChatListItemAnimator chatListItemAnimator;
    private ChatListRecyclerView chatListView;
    private final ArrayList<ChatMessageCell> chatMessageCellsCache;
    private RecyclerAnimationScrollHelper chatScrollHelper;
    private boolean checkTextureViewPosition;
    private ChatActivityFragmentView contentView;
    protected TLGen_Chat currentChat;
    protected TLRPC.EncryptedChat currentEncryptedChat;
    private boolean currentFloatingDateOnScreen;
    private boolean currentFloatingTopIsNotMessage;
    private final MessageObject currentMessageObject;
    protected TLGen_User currentUser;
    private TextView emptyView;
    private FrameLayout emptyViewContainer;
    private boolean endReached;
    private AnimatorSet floatingDateAnimation;
    private ChatActionCell floatingDateView;
    private final ForwardContext.ForwardParams forwardParams;
    private final ArrayList<MessageObject> forwardingMessages;
    private final BlurredBackgroundDrawableViewFactory glassBackgroundDrawableFactory;
    private final BlurredBackgroundDrawableViewFactory glassBackgroundDrawableFactoryFrosted;
    private final GlassSourceRenderNode glassBackgroundSourceFrostedRenderNode;
    private final GlassSourceRenderNode glassBackgroundSourceRenderNode;
    private int highlightMessageId;
    private boolean loading;
    private final IdentityHashMap<MessageObject, Long> messageHistoryKeys;
    protected ArrayList<MessageObject> messages;
    private final HashMap<String, ArrayList<MessageObject>> messagesByDays;
    private final LongSparseArray<MessageObject> messagesDict;
    private long minEventId;
    private int minRevisionDate;
    private long minRevisionFakeId;
    private final int mode;
    private final BlurredBackgroundDrawableViewFactory navbarContentDrawableFactory;
    private final GlassSourceWrapped navbarContentSourceWallpaper;
    private final AnimationNotificationsLocker notificationsLocker;
    private boolean pagedownHidden;
    private int pagedownScrollAccumulator;
    private boolean paused;
    private RadialProgressView progressBar;
    private FrameLayout progressView;
    private View progressView2;
    private final PhotoViewer.PhotoViewerProvider provider;
    private final int recommendedAdditionalSizeY;
    private FrameLayout roundVideoContainer;
    private Paint rowHighlightPaint;
    private final ServiceFill selectionFill = new ServiceFill(null);
    private long savedScrollMsgId;
    private int savedScrollOffset;
    private int savedScrollPosition;
    private AnimatorSet scrimAnimatorSet;
    private final BlurredBackgroundDrawableViewFactory scrimBlur3Factory;
    private final GlassSourceBitmap scrimBlur3SourceBitmap;
    private Paint scrimPaint;
    private float scrimPaintAlpha;
    private ActionBarPopupWindow scrimPopupWindow;
    private View scrimView;
    private int scrollToOffsetOnRecreate;
    private int scrollToPositionOnRecreate;
    private final DownscaleScrollableNoiseSuppressor scrollableViewNoiseSuppressor;
    private boolean scrollingFloatingDate;
    private boolean scrollingToHighlight;
    private ChatActivitySideControlsButtonsLayout searchButtonLayout;
    private ActionBarMenuItem searchItem;
    private String searchQuery;
    private boolean searchWas;
    private final LongSparseArray<MessageObject> selectedMessages;
    private AnimatedTextView selectedMessagesCountTextView;
    private MessageObject selectedObject;
    private boolean selectionMode;
    public ChatMessageSharedResources sharedResources;
    private OSourceMessageHistoryTextSelectionHelper textSelectionHelper;
    private final ChatActivity.ThemeDelegate theme;
    private final RectF tmpViewRectF;
    private final Long topicId;
    private UndoView undoView;
    private Runnable unselectRunnable;
    private TextureView videoTextureView;
    private boolean wasPaused;
    private final WindowInsetsStateHolder windowInsetsStateHolder;
    public class AnonymousClass2 implements LayoutTransition.TransitionListener {
        int counter;
        ViewTreeObserver.OnPreDrawListener onPreDrawListener;
        final ActionBarMenu val$actionMode;

        public AnonymousClass2(ActionBarMenu actionBarMenu) {
            this.val$actionMode = actionBarMenu;
        }
        public boolean onStartTransition0() {
            OSourceMessageHistory.this.actionBar.invalidate();
            return true;
        }

        @Override
        public void endTransition(LayoutTransition layoutTransition, ViewGroup viewGroup, View view, int i) {
            int i2 = this.counter - 1;
            this.counter = i2;
            if (i2 != 0 || this.onPreDrawListener == null) {
                return;
            }
            this.val$actionMode.getViewTreeObserver().removeOnPreDrawListener(this.onPreDrawListener);
            this.onPreDrawListener = null;
        }

        @Override
        public void startTransition(LayoutTransition layoutTransition, ViewGroup viewGroup, View view, int i) {
            if (this.counter == 0 && this.onPreDrawListener == null) {
                this.onPreDrawListener = new ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public final boolean onPreDraw() {
                        return onStartTransition0();
                    }
                };
                this.val$actionMode.getViewTreeObserver().addOnPreDrawListener(this.onPreDrawListener);
            }
            this.counter++;
        }
    }
    public static class AnonymousClass22 {
        static final int[] $SwitchMap$org$telegram$ui$AvatarPreviewer$MenuItem;

        static {
            int[] iArr = new int[AvatarPreviewer.MenuItem.values().length];
            $SwitchMap$org$telegram$ui$AvatarPreviewer$MenuItem = iArr;
            try {
                iArr[AvatarPreviewer.MenuItem.SEND_MESSAGE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$org$telegram$ui$AvatarPreviewer$MenuItem[AvatarPreviewer.MenuItem.OPEN_PROFILE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }
    public class AnonymousClass9 extends ChatListItemAnimator {
        Runnable finishRunnable;
        int scrollAnimationIndex;

        public AnonymousClass9(ChatActivity chatActivity, RecyclerListView recyclerListView, Theme.ResourcesProvider resourcesProvider) {
            super(chatActivity, recyclerListView, resourcesProvider);
            this.scrollAnimationIndex = -1;
        }
        public void onOnAllAnimationsDone0() {
            if (this.scrollAnimationIndex != -1) {
                OSourceMessageHistory.this.getNotificationCenter().onAnimationFinish(this.scrollAnimationIndex);
                this.scrollAnimationIndex = -1;
            }
            if (BuildVars.LOGS_ENABLED) {
                OSourceLog.d("admin logs chatItemAnimator enable notifications");
            }
            OSourceMessageHistory.this.updateMessagesVisiblePart();
        }

        @Override
        public void onAllAnimationsDone() {
            super.onAllAnimationsDone();
            Runnable runnable = this.finishRunnable;
            if (runnable != null) {
                AndroidUtilities.cancelRunOnUIThread(runnable);
            }
            Runnable runnable2 = new Runnable() {
                @Override
                public final void run() {
                    onOnAllAnimationsDone0();
                }
            };
            this.finishRunnable = runnable2;
            AndroidUtilities.runOnUIThread(runnable2);
        }

        @Override
        public void onAnimationStart() {
            if (this.scrollAnimationIndex == -1) {
                this.scrollAnimationIndex = OSourceMessageHistory.this.getNotificationCenter().setAnimationInProgress(this.scrollAnimationIndex, null, false);
            }
            Runnable runnable = this.finishRunnable;
            if (runnable != null) {
                AndroidUtilities.cancelRunOnUIThread(runnable);
                this.finishRunnable = null;
            }
            if (BuildVars.LOGS_ENABLED) {
                OSourceLog.d("admin logs chatItemAnimator disable notifications");
            }
            OSourceMessageHistory.this.updateMessagesVisiblePart();
        }
    }

    public record OSourceLoadedMessage(MessageObject messageObject, long key, int dateKey) {
        public OSourceLoadedMessage {
            messageObject.skipOSourceFiltering = true;
        }
    }

    public class OSourceMessageHistoryTextSelectionHelper extends TextSelectionHelper.ChatListTextSelectionHelper {
        private OSourceMessageHistoryTextSelectionHelper() {
        }

        @Override
        public boolean canShowQuote() {
            return false;
        }

        @Override
        public int getParentBottomPadding() {
            if (OSourceMessageHistory.this.chatListView == null) {
                return 0;
            }
            return OSourceMessageHistory.this.chatListView.getPaddingBottom();
        }

        @Override
        public int getParentTopPadding() {
            if (OSourceMessageHistory.this.chatListView == null) {
                return 0;
            }
            return OSourceMessageHistory.this.chatListView.getPaddingTop();
        }

        @Override
        public Theme.ResourcesProvider getResourcesProvider() {
            return OSourceMessageHistory.this.theme;
        }

        @Override
        public int getThemedColor(int i) {
            return OSourceMessageHistory.this.getThemedColor(i);
        }
    }

    public class ChatActivityAdapter extends RecyclerView.Adapter {
        private int loadingUpRow;
        private final Context mContext;
        private int messagesEndRow;
        private int messagesStartRow;
        private int progressDialogAtMessageId;
        private int progressDialogAtMessageType;
        private String progressDialogBotButtonUrl;
        private Browser.Progress progressDialogCurrent;
        private CharacterStyle progressDialogLinkSpan;
        private int rowCount;
        public class AnonymousClass1 extends Browser.Progress {
            final ChatMessageCell val$cell;
            final int val$id;
            final CharacterStyle val$span;

            public AnonymousClass1(int i, CharacterStyle characterStyle, ChatMessageCell chatMessageCell) {
                this.val$id = i;
                this.val$span = characterStyle;
                this.val$cell = chatMessageCell;
            }
            public void onEnd0(int i) {
                if (ChatActivityAdapter.this.progressDialogAtMessageId == i) {
                    ChatActivityAdapter.this.resetProgressDialogLoading();
                }
            }

            @Override
            public void end(boolean z) {
                if (z) {
                    return;
                }
                final int i = this.val$id;
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public final void run() {
                        onEnd0(i);
                    }
                }, 240L);
            }

            @Override
            public void init() {
                ChatActivityAdapter.this.progressDialogAtMessageId = this.val$id;
                ChatActivityAdapter.this.progressDialogAtMessageType = 1;
                ChatActivityAdapter.this.progressDialogLinkSpan = this.val$span;
                this.val$cell.invalidate();
            }
        }
        public class AnonymousClass2 implements ChatMessageCell.ChatMessageCellDelegate {
            public static void m2720$r8$lambda$_drkwOUNT5ovaN3A30S86cf3O8(Browser.Progress progress, Utilities.Callback callback, TLGen_User user) {
                progress.end();
                callback.run(user);
            }

            public AnonymousClass2() {
            }
            public void onDidLongPressBotButton27(String str, TL_keyboard.TL_inlineButtonTypeCallback tL_inlineButtonTypeCallback, String str2, TL_keyboard.TL_inlineButtonTypeSwitchInline tL_inlineButtonTypeSwitchInline, TL_keyboard.TL_inlineButtonTypeUserProfile tL_inlineButtonTypeUserProfile, DialogInterface dialogInterface, int i) {
                if (i == 0) {
                    AndroidUtilities.addToClipboard(str);
                } else if (i == 1) {
                    AndroidUtilities.addToClipboard(ChatUtils.getInstance().getTextFromCallback(tL_inlineButtonTypeCallback.data));
                } else if (i == 2) {
                    AndroidUtilities.addToClipboard(str2);
                } else if (i == 3) {
                    AndroidUtilities.addToClipboard(tL_inlineButtonTypeSwitchInline.query);
                } else if (i == 4) {
                    AndroidUtilities.addToClipboard(String.valueOf(tL_inlineButtonTypeUserProfile.user_id));
                }
                if (OSourceMessageHistory.this.undoView != null) {
                    OSourceMessageHistory.this.undoView.showWithAction(0L, 58, (Runnable) null);
                }
            }
            public void onDidLongPressCopyButton28(String str, DialogInterface dialogInterface, int i) {
                AndroidUtilities.addToClipboard(str);
                BulletinFactory.of(OSourceMessageHistory.this).createCopyBulletin(LocaleController.formatString(R.string.ExactTextCopied, str)).show();
            }
            public void onDidLongPressUserAvatar5(ChatMessageCell chatMessageCell, TLGen_User user, AvatarPreviewer.MenuItem menuItem) {
                int i = AnonymousClass22.$SwitchMap$org$telegram$ui$AvatarPreviewer$MenuItem[menuItem.ordinal()];
                if (i == 1) {
                    openDialog(chatMessageCell, user);
                } else {
                    if (i != 2) {
                        return;
                    }
                    openProfile(user);
                }
            }
            public void onDidPressPhoneNumber11(String str) {
                if (OSourceMessageHistory.this.getParentActivity() == null) {
                    return;
                }
                try {
                    Intent intent = new Intent("android.intent.action.VIEW", Uri.fromParts("sms", str, null));
                    intent.putExtra("sms_body", ContactsController.getInstance(OSourceMessageHistory.this.currentAccount).getInviteText(1));
                    OSourceMessageHistory.this.getParentActivity().startActivityForResult(intent, MediaError.DetailedErrorCode.SEGMENT_UNKNOWN);
                } catch (Exception e) {
                    OSourceLog.e(e);
                }
            }
            public void onDidPressPhoneNumber12(String str) {
                Browser.openUrl(OSourceMessageHistory.this.getContext(), "tel:" + str);
            }
            public void onDidPressPhoneNumber13(String str) {
                AndroidUtilities.addToClipboard(str);
                BulletinFactory.of(OSourceMessageHistory.this).createCopyBulletin(LocaleController.getString(R.string.PhoneCopied)).show();
            }
            public void onDidPressPhoneNumber14(TLGen_User user) {
                OSourceMessageHistory.this.presentFragment(ChatActivity.of(user.id));
            }
            public void onDidPressPhoneNumber15(TLGen_User user, TLGen_UserFull userFull) {
                VoIPHelper.startCall(user, false, userFull != null && userFull.video_calls_available, OSourceMessageHistory.this.getParentActivity(), userFull, OSourceMessageHistory.this.getAccountInstance());
            }
            public void onDidPressPhoneNumber16(TLGen_User user, TLGen_UserFull userFull) {
                VoIPHelper.startCall(user, true, userFull != null && userFull.video_calls_available, OSourceMessageHistory.this.getParentActivity(), userFull, OSourceMessageHistory.this.getAccountInstance());
            }
            public void onDidPressPhoneNumber17(String str) {
                Browser.openUrl(OSourceMessageHistory.this.getContext(), "tel:" + str);
            }
            public void onDidPressPhoneNumber18(String str) {
                AndroidUtilities.addToClipboard(str);
                BulletinFactory.of(OSourceMessageHistory.this).createCopyBulletin(LocaleController.getString(R.string.PhoneCopied)).show();
            }
            public void onDidPressPhoneNumber19(ScrimOptions scrimOptions, TLGen_User user) {
                scrimOptions.dismiss();
                OSourceMessageHistory.this.presentFragment(ProfileActivity.of(user.id));
            }
            public void onDidPressPhoneNumber20(ChatMessageCell chatMessageCell, final String str, TLGen_Contact tL_contact, CharacterStyle characterStyle, final TLGen_User user) {
                final TLGen_UserFull userFull = user != null ? OSourceMessageHistory.this.getMessagesController().getUserFull(user.id) : null;
                final ItemOptions itemOptionsMakeOptions = ItemOptions.makeOptions((BaseFragment) OSourceMessageHistory.this, (View) chatMessageCell, true);
                final ScrimOptions scrimOptions = new ScrimOptions(OSourceMessageHistory.this.getContext(), OSourceMessageHistory.this.theme);
                itemOptionsMakeOptions.setOnDismiss(new OSourceMessageHistory$ChatActivityAdapter$2$$ExternalSyntheticLambda15(scrimOptions));
                final Utilities.Callback callback = new Utilities.Callback() {
                    @Override
                    public final void run(Object obj) {
                        onDidPressPhoneNumber7(user, str, (Boolean) obj);
                    }
                };
                final ItemOptions itemOptionsMakeSwipeback = itemOptionsMakeOptions.makeSwipeback();
                itemOptionsMakeSwipeback.add(R.drawable.ic_ab_back, LocaleController.getString(R.string.Back), itemOptionsMakeOptions::closeSwipeback);
                itemOptionsMakeSwipeback.addGap();
                itemOptionsMakeSwipeback.add(R.drawable.msg_addbot, LocaleController.getString(R.string.CreateNewContact), new Runnable() {
                    @Override
                    public final void run() {
                        onDidPressPhoneNumber8(itemOptionsMakeOptions, str);
                    }
                });
                itemOptionsMakeSwipeback.add(R.drawable.menu_contact_existing, LocaleController.getString(R.string.AddToExistingContact), new Runnable() {
                    @Override
                    public final void run() {
                        callback.run(Boolean.FALSE);
                    }
                });
                if (tL_contact == null && (user == null || !OSourceMessageHistory.this.getContactsController().contactsDict.containsKey(Long.valueOf(user.id)))) {
                    itemOptionsMakeOptions.add(R.drawable.msg_contact_add, LocaleController.getString(R.string.AddToContacts), new Runnable() {
                        @Override
                        public final void run() {
                            itemOptionsMakeOptions.openSwipeback(itemOptionsMakeSwipeback);
                        }
                    });
                    itemOptionsMakeOptions.addGap();
                }
                if (user == null) {
                    itemOptionsMakeOptions.add(R.drawable.menu_invit_telegram, LocaleController.getString(R.string.InviteToTelegramShort), new Runnable() {
                        @Override
                        public final void run() {
                            onDidPressPhoneNumber11(str);
                        }
                    });
                    itemOptionsMakeOptions.add(R.drawable.msg_calls_regular, LocaleController.getString(R.string.VoiceCallViaCarrier), new Runnable() {
                        @Override
                        public final void run() {
                            onDidPressPhoneNumber12(str);
                        }
                    });
                    itemOptionsMakeOptions.add(R.drawable.msg_copy, LocaleController.getString(R.string.CopyNumber), new Runnable() {
                        @Override
                        public final void run() {
                            onDidPressPhoneNumber13(str);
                        }
                    });
                    itemOptionsMakeOptions.addGap();
                    itemOptionsMakeOptions.addText(LocaleController.getString(R.string.NumberNotOnTelegram), 13);
                } else {
                    itemOptionsMakeOptions.add(R.drawable.msg_discussion, LocaleController.getString(R.string.SendMessage), new Runnable() {
                        @Override
                        public final void run() {
                            onDidPressPhoneNumber14(user);
                        }
                    });
                    if (!UserObject.isUserSelf(user)) {
                        itemOptionsMakeOptions.add(R.drawable.msg_calls, LocaleController.getString(R.string.VoiceCallViaTelegram), new Runnable() {
                            @Override
                            public final void run() {
                                onDidPressPhoneNumber15(user, userFull);
                            }
                        });
                        itemOptionsMakeOptions.add(R.drawable.msg_videocall, LocaleController.getString(R.string.VideoCallViaTelegram), new Runnable() {
                            @Override
                            public final void run() {
                                onDidPressPhoneNumber16(user, userFull);
                            }
                        });
                    }
                    itemOptionsMakeOptions.add(R.drawable.msg_calls_regular, LocaleController.getString(R.string.VoiceCallViaCarrier), new Runnable() {
                        @Override
                        public final void run() {
                            onDidPressPhoneNumber17(str);
                        }
                    });
                    itemOptionsMakeOptions.add(R.drawable.msg_copy, LocaleController.getString(R.string.CopyNumber), new Runnable() {
                        @Override
                        public final void run() {
                            onDidPressPhoneNumber18(str);
                        }
                    });
                    itemOptionsMakeOptions.addGap();
                    itemOptionsMakeOptions.addProfile(user, LocaleController.getString(R.string.ViewProfile), new Runnable() {
                        @Override
                        public final void run() {
                            onDidPressPhoneNumber19(scrimOptions, user);
                        }
                    });
                }
                scrimOptions.setItemOptions(itemOptionsMakeOptions);
                scrimOptions.setScrim(chatMessageCell, characterStyle, null);
                OSourceMessageHistory.this.showDialog(scrimOptions);
            }
            public void onDidPressPhoneNumber22(TLGen_Contact tL_contact, final Utilities.Callback callback) {
                final TLGen_User user = OSourceMessageHistory.this.getMessagesStorage().getUser(tL_contact.user_id);
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public final void run() {
                        callback.run(user);
                    }
                });
            }
            public void onDidPressPhoneNumber24(TLObject tLObject, String str, final Browser.Progress progress, final Utilities.Callback callback) {
                TLGen_User user;
                if (tLObject instanceof TLGen_contacts_ResolvedPeer) {
                    TLGen_contacts_ResolvedPeer tL_contacts_resolvedPeer = (TLGen_contacts_ResolvedPeer) tLObject;
                    OSourceMessageHistory.this.getMessagesController().putUsers(tL_contacts_resolvedPeer.users, false);
                    OSourceMessageHistory.this.getMessagesController().putChats(tL_contacts_resolvedPeer.chats, false);
                    long peerDialogId = DialogObject.getPeerDialogId(tL_contacts_resolvedPeer.peer);
                    if (peerDialogId >= 0) {
                        user = OSourceMessageHistory.this.getMessagesController().getUser(Long.valueOf(peerDialogId));
                    } else {
                        user = null;
                    }
                } else {
                    user = null;
                }
                if (user == null) {
                    Long l = Utilities.parseLong(str);
                    if (l.longValue() != 0) {
                        ChatUtils.getInstance().searchUserById(l, new Utilities.Callback() {
                            @Override
                            public final void run(Object obj) {
                                OSourceMessageHistory.ChatActivityAdapter.AnonymousClass2.m2720$r8$lambda$_drkwOUNT5ovaN3A30S86cf3O8(progress, callback, (TLGen_User) obj);
                            }
                        });
                        return;
                    }
                }
                progress.end();
                callback.run(user);
            }
            public void onDidPressPhoneNumber25(final String str, final Browser.Progress progress, final Utilities.Callback callback, final TLObject tLObject, TLRPC.TL_error tL_error) {
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public final void run() {
                        onDidPressPhoneNumber24(tLObject, str, progress, callback);
                    }
                });
            }
            public void onDidPressPhoneNumber26(int i) {
                OSourceMessageHistory.this.getConnectionsManager().cancelRequest(i, true);
            }
            public void onDidPressPhoneNumber7(TLGen_User user, String str, Boolean bool) {
                Intent intent;
                if (OSourceMessageHistory.this.getParentActivity() == null) {
                    return;
                }
                if (bool.booleanValue()) {
                    intent = new Intent("android.intent.action.INSERT");
                    intent.setType("vnd.android.cursor.dir/raw_contact");
                } else {
                    intent = new Intent("android.intent.action.INSERT_OR_EDIT");
                    intent.setType("vnd.android.cursor.item/contact");
                }
                if (user != null) {
                    intent.putExtra("name", ContactsController.formatName(user.first_name, user.last_name));
                }
                ArrayList<ContentValues> arrayList = new ArrayList<>();
                ContentValues contentValues = new ContentValues();
                contentValues.put("mimetype", "vnd.android.cursor.item/phone_v2");
                if (!str.startsWith("+")) {
                    TLGen_User currentUser = OSourceMessageHistory.this.getUserConfig().getCurrentUser();
                    HashMap map = new HashMap();
                    boolean z = false;
                    try {
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(ApplicationLoader.applicationContext.getResources().getAssets().open("countries.txt")));
                        while (true) {
                            String line = bufferedReader.readLine();
                            if (line == null) {
                                break;
                            }
                            String[] strArrSplit = line.split(";");
                            CountrySelectActivity.Country country = new CountrySelectActivity.Country();
                            country.name = strArrSplit[2];
                            String str2 = strArrSplit[0];
                            country.code = str2;
                            country.shortname = strArrSplit[1];
                            List arrayList2 = (List) map.get(str2);
                            if (arrayList2 == null) {
                                String str3 = strArrSplit[0];
                                arrayList2 = new ArrayList();
                                map.put(str3, arrayList2);
                            }
                            arrayList2.add(country);
                        }
                        bufferedReader.close();
                    } catch (Exception e) {
                        OSourceLog.e(e);
                    }
                    String str4 = currentUser.phone;
                    for (int i = 4; i >= 1; i--) {
                        List list = (List) map.get(str4.substring(0, i));
                        if (list != null && list.size() > 0) {
                            String str5 = ((CountrySelectActivity.Country) list.get(0)).code;
                            if (str5.endsWith(MVEL.VERSION_SUB) && str.startsWith(MVEL.VERSION_SUB)) {
                                str = str.substring(1);
                            }
                            str = "+" + str5 + str;
                            z = true;
                            break;
                        }
                    }
                    if (!z) {
                        Context context = ApplicationLoader.applicationContext;
                        String upperCase = context != null ? ((TelephonyManager) context.getSystemService(TelephonyManager.class)).getSimCountryIso().toUpperCase(Locale.US) : Locale.getDefault().getCountry();
                        if (upperCase.endsWith(MVEL.VERSION_SUB) && str.startsWith(MVEL.VERSION_SUB)) {
                            str = str.substring(1);
                        }
                        str = "+" + upperCase + str;
                    }
                }
                contentValues.put("data1", str);
                contentValues.put("data2", (Integer) 2);
                arrayList.add(contentValues);
                intent.putExtra("finishActivityOnSaveCompleted", true);
                intent.putParcelableArrayListExtra("data", arrayList);
                OSourceMessageHistory.this.getParentActivity().startActivity(intent);
            }
            public void onDidPressPhoneNumber8(ItemOptions itemOptions, String str) {
                itemOptions.dismiss();
                OSourceMessageHistory osourceMessageHistory = OSourceMessageHistory.this;
                new NewContactBottomSheet(osourceMessageHistory, osourceMessageHistory.getContext()).setInitialPhoneNumber(str, false).show();
            }
            public void onDidPressReplyMessage0(ChatActivity chatActivity, int i) {
                OSourceMessageHistory.this.finishFragment();
                chatActivity.scrollToMessageId(i, 0, true, 0, true, 0);
            }
            public void onDidPressUrl6(String str, DialogInterface dialogInterface, int i) {
                if (i == 0) {
                    Browser.openUrl((Context) OSourceMessageHistory.this.getParentActivity(), str, true);
                    return;
                }
                if (i == 1) {
                    if (str.startsWith("mailto:")) {
                        str = str.substring(7);
                    } else if (str.startsWith("tel:")) {
                        str = str.substring(4);
                    }
                    AndroidUtilities.addToClipboard(str);
                }
            }

            private void openDialog(ChatMessageCell chatMessageCell, TLGen_User user) {
                if (user != null) {
                    Bundle bundle = new Bundle();
                    bundle.putLong("user_id", user.id);
                    if (OSourceMessageHistory.this.getMessagesController().checkCanOpenChat(bundle, OSourceMessageHistory.this)) {
                        OSourceMessageHistory.this.presentFragment(new ChatActivity(bundle));
                    }
                }
            }

            private void openProfile(TLGen_User user) {
                Bundle bundle = new Bundle();
                bundle.putLong("user_id", user.id);
                ProfileActivity profileActivity = new ProfileActivity(bundle);
                profileActivity.setPlayProfileAnimation(0);
                OSourceMessageHistory.this.presentFragment(profileActivity);
            }

            @Override
            public boolean canDrawOutboundsContent() {
                return false;
            }

            @Override
            public boolean canPerformActions() {
                return !OSourceMessageHistory.this.isSelectionMode();
            }

            @Override
            public boolean canPerformReply() {
                return true;
            }

            @Override
            public void didLongPress(ChatMessageCell chatMessageCell, float f, float f2) {
                if (OSourceMessageHistory.this.isTextSelectionActive()) {
                    return;
                }
                OSourceMessageHistory.this.startSelection(chatMessageCell, f, f2);
            }

            @Override
            public void didLongPressBotButton(ChatMessageCell chatMessageCell, TL_keyboard.KeyboardButtonProto keyboardButtonProto) {
                if (OSourceMessageHistory.this.isSelectionMode()) {
                    return;
                }
                TL_keyboard.TL_inlineButtonTypeCopy tL_inlineButtonTypeCopy = (TL_keyboard.TL_inlineButtonTypeCopy) TLKeyboardHelper.getType(keyboardButtonProto, TL_keyboard.TL_inlineButtonTypeCopy.class);
                final TL_keyboard.TL_inlineButtonTypeCallback tL_inlineButtonTypeCallback = (TL_keyboard.TL_inlineButtonTypeCallback) TLKeyboardHelper.getType(keyboardButtonProto, TL_keyboard.TL_inlineButtonTypeCallback.class);
                final TL_keyboard.TL_inlineButtonTypeSwitchInline tL_inlineButtonTypeSwitchInline = (TL_keyboard.TL_inlineButtonTypeSwitchInline) TLKeyboardHelper.getType(keyboardButtonProto, TL_keyboard.TL_inlineButtonTypeSwitchInline.class);
                final TL_keyboard.TL_inlineButtonTypeUserProfile tL_inlineButtonTypeUserProfile = (TL_keyboard.TL_inlineButtonTypeUserProfile) TLKeyboardHelper.getType(keyboardButtonProto, TL_keyboard.TL_inlineButtonTypeUserProfile.class);
                if (tL_inlineButtonTypeCopy != null || tL_inlineButtonTypeCallback != null || tL_inlineButtonTypeSwitchInline != null || tL_inlineButtonTypeUserProfile != null || TLKeyboardHelper.isType(keyboardButtonProto, TL_keyboard.TL_inlineButtonTypeGame.class) || TLKeyboardHelper.isType(keyboardButtonProto, TL_keyboard.TL_inlineButtonTypeUrl.class) || TLKeyboardHelper.isType(keyboardButtonProto, TL_keyboard.TL_inlineButtonTypeBuy.class) || TLKeyboardHelper.isType(keyboardButtonProto, TL_keyboard.TL_inlineButtonTypeUrlAuth.class) || TLKeyboardHelper.isType(keyboardButtonProto, TL_keyboard.TL_inlineButtonTypeWebView.class)) {
                    if (tL_inlineButtonTypeCopy != null) {
                        didLongPressCopyButton(tL_inlineButtonTypeCopy.copy_text);
                        return;
                    }
                    final String text = keyboardButtonProto.getText();
                    final String url = keyboardButtonProto.getUrl();
                    BottomSheet.Builder builder = new BottomSheet.Builder(OSourceMessageHistory.this.getParentActivity(), false, OSourceMessageHistory.this.theme);
                    builder.setTitle(text);
                    String string = LocaleController.getString(R.string.CopyTitle);
                    String string2 = null;
                    String string3 = (tL_inlineButtonTypeCallback == null || tL_inlineButtonTypeCallback.data == null) ? null : LocaleController.getString(R.string.CopyCallback);
                    String string4 = !TextUtils.isEmpty(url) ? LocaleController.getString(R.string.CopyLink) : null;
                    String string5 = (tL_inlineButtonTypeSwitchInline == null || tL_inlineButtonTypeSwitchInline.query == null) ? null : LocaleController.getString(R.string.CopyInlineQuery);
                    if (tL_inlineButtonTypeUserProfile != null && tL_inlineButtonTypeUserProfile.user_id != 0) {
                        string2 = LocaleController.getString(R.string.CopyID);
                    }
                    builder.setItems(new CharSequence[]{string, string3, string4, string5, string2}, new DialogInterface.OnClickListener() {
                        @Override
                        public final void onClick(DialogInterface dialogInterface, int i) {
                            onDidLongPressBotButton27(text, tL_inlineButtonTypeCallback, url, tL_inlineButtonTypeSwitchInline, tL_inlineButtonTypeUserProfile, dialogInterface, i);
                        }
                    });
                    OSourceMessageHistory.this.showDialog(builder.create());
                    try {
                        chatMessageCell.performHapticFeedback(VibratorUtils.getType(0), 1);
                    } catch (Exception unused) {
                    }
                }
            }

            public void didLongPressCopyButton(final String str) {
                if (OSourceMessageHistory.this.isSelectionMode()) {
                    return;
                }
                BottomSheet.Builder builder = new BottomSheet.Builder(OSourceMessageHistory.this.getParentActivity(), false, OSourceMessageHistory.this.theme);
                builder.setTitle(str);
                builder.setTitleMultipleLines(true);
                builder.setItems(new CharSequence[]{LocaleController.getString(R.string.Copy)}, new DialogInterface.OnClickListener() {
                    @Override
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        onDidLongPressCopyButton28(str, dialogInterface, i);
                    }
                });
                OSourceMessageHistory.this.showDialog(builder.create());
            }

            @Override
            public boolean didLongPressUserAvatar(final ChatMessageCell chatMessageCell, final TLGen_User user, float f, float f2) {
                if (OSourceMessageHistory.this.isSelectionMode()) {
                    return true;
                }
                if (user == null || user.id == UserConfig.getInstance(OSourceMessageHistory.this.currentAccount).getClientUserId()) {
                    return false;
                }
                AvatarPreviewer.MenuItem[] menuItemArr = {AvatarPreviewer.MenuItem.OPEN_PROFILE, AvatarPreviewer.MenuItem.SEND_MESSAGE};
                TLGen_UserFull userFull = OSourceMessageHistory.this.getMessagesController().getUserFull(user.id);
                AvatarPreviewer.Data dataOf = userFull != null ? AvatarPreviewer.Data.of(user, userFull, menuItemArr) : AvatarPreviewer.Data.of(user, OSourceMessageHistory.this.classGuid, menuItemArr);
                if (!AvatarPreviewer.canPreview(dataOf)) {
                    return false;
                }
                AvatarPreviewer avatarPreviewer = AvatarPreviewer.getInstance();
                OSourceMessageHistory osourceMessageHistory = OSourceMessageHistory.this;
                avatarPreviewer.show((ViewGroup) osourceMessageHistory.fragmentView, osourceMessageHistory.theme, dataOf, new AvatarPreviewer.Callback() {
                    @Override
                    public final void onMenuClick(AvatarPreviewer.MenuItem menuItem) {
                        onDidLongPressUserAvatar5(chatMessageCell, user, menuItem);
                    }
                });
                return true;
            }

            @Override
            public boolean didPressAnimatedEmoji(ChatMessageCell chatMessageCell, AnimatedEmojiSpan animatedEmojiSpan) {
                TLGen_InputStickerSet inputStickerSet;
                if (OSourceMessageHistory.this.processCellInteractionInSelectionMode(chatMessageCell, 0.0f, 0.0f)) {
                    return true;
                }
                if (OSourceMessageHistory.this.getMessagesController().premiumFeaturesBlocked() || animatedEmojiSpan == null || animatedEmojiSpan.standard) {
                    return false;
                }
                long documentId = animatedEmojiSpan.getDocumentId();
                TLRPC.Document documentFindDocument = animatedEmojiSpan.document;
                if (documentFindDocument == null) {
                    documentFindDocument = AnimatedEmojiDrawable.findDocument(OSourceMessageHistory.this.currentAccount, documentId);
                }
                if (documentFindDocument == null || (inputStickerSet = MessageObject.getInputStickerSet(documentFindDocument)) == null) {
                    return false;
                }
                ArrayList arrayList = new ArrayList(1);
                arrayList.add(inputStickerSet);
                OSourceMessageHistory osourceMessageHistory = OSourceMessageHistory.this;
                EmojiPacksAlert emojiPacksAlert = new EmojiPacksAlert(osourceMessageHistory, osourceMessageHistory.getParentActivity(), OSourceMessageHistory.this.theme, arrayList);
                emojiPacksAlert.setPreviewEmoji(documentFindDocument);
                emojiPacksAlert.setCalcMandatoryInsets(OSourceMessageHistory.this.contentView.getKeyboardHeight() > AndroidUtilities.dp(20.0f));
                OSourceMessageHistory.this.showDialog(emojiPacksAlert);
                return true;
            }

            @Override
            public void didPressChannelAvatar(ChatMessageCell chatMessageCell, TLGen_Chat chat, int i, float f, float f2, boolean z) {
                if (OSourceMessageHistory.this.processCellInteractionInSelectionMode(chatMessageCell, f, f2) || chat == null || chat == OSourceMessageHistory.this.currentChat) {
                    return;
                }
                Bundle bundle = new Bundle();
                bundle.putLong("chat_id", chat.id);
                if (i != 0) {
                    bundle.putInt("message_id", i);
                }
                if (MessagesController.getInstance(OSourceMessageHistory.this.currentAccount).checkCanOpenChat(bundle, OSourceMessageHistory.this)) {
                    OSourceMessageHistory.this.presentFragment(new ChatActivity(bundle), true);
                }
            }

            @Override
            public void didPressCodeCopy(ChatMessageCell chatMessageCell, MessageObject.TextLayoutBlock textLayoutBlock) {
                StaticLayout staticLayout;
                if (OSourceMessageHistory.this.processCellInteractionInSelectionMode(chatMessageCell, 0.0f, 0.0f) || textLayoutBlock == null || (staticLayout = textLayoutBlock.textLayout) == null || staticLayout.getText() == null) {
                    return;
                }
                String string = textLayoutBlock.textLayout.getText().toString();
                SpannableString spannableString = new SpannableString(string);
                spannableString.setSpan(new CodeHighlighting.Span(false, 0, null, textLayoutBlock.language, string), 0, spannableString.length(), 33);
                AndroidUtilities.addToClipboard(spannableString);
                BulletinFactory.of(OSourceMessageHistory.this).createCopyBulletin(LocaleController.getString(R.string.CodeCopied)).show();
            }

            @Override
            public void didPressImage(ChatMessageCell chatMessageCell, float f, float f2, boolean z) {
                int i;
                File file;
                if (OSourceMessageHistory.this.processCellInteractionInSelectionMode(chatMessageCell, f, f2)) {
                    return;
                }
                MessageObject messageObject = chatMessageCell.getMessageObject();
                if (messageObject.getInputStickerSet() != null) {
                    OSourceMessageHistory.this.showDialog(new StickersAlert(OSourceMessageHistory.this.getParentActivity(), OSourceMessageHistory.this, messageObject.getInputStickerSet(), null, null, false));
                    return;
                }
                if (messageObject.isVideo() || (i = messageObject.type) == 1 || ((i == 0 && !messageObject.isWebpageDocument()) || messageObject.isGif())) {
                    PhotoViewer.getInstance().setParentActivity(OSourceMessageHistory.this);
                    PhotoViewer.getInstance().openPhoto(messageObject, (ChatActivity) null, 0L, 0L, 0L, OSourceMessageHistory.this.provider);
                    return;
                }
                int i2 = messageObject.type;
                File pathToMessage = null;
                if (i2 == 3) {
                    try {
                        String str = messageObject.messageOwner.attachPath;
                        if (str != null && str.length() != 0) {
                            pathToMessage = new File(messageObject.messageOwner.attachPath);
                        }
                        if (pathToMessage == null || !pathToMessage.exists()) {
                            pathToMessage = OSourceMessageHistory.this.getFileLoader().getPathToMessage(messageObject.messageOwner);
                        }
                        Intent intent = new Intent("android.intent.action.VIEW");
                        intent.setFlags(1);
                        intent.setDataAndType(FileProvider.getUriForFile(OSourceMessageHistory.this.getParentActivity(), ApplicationLoader.getApplicationId() + ".provider", pathToMessage), "video/mp4");
                        OSourceMessageHistory.this.getParentActivity().startActivityForResult(intent, MediaError.DetailedErrorCode.SEGMENT_UNKNOWN);
                        return;
                    } catch (Exception unused) {
                        OSourceMessageHistory.this.alertUserOpenError(messageObject);
                        return;
                    }
                }
                if (i2 == 4) {
                    if (AndroidUtilities.isMapsInstalled(OSourceMessageHistory.this)) {
                        LocationActivity locationActivity = new LocationActivity(0);
                        locationActivity.setMessageObject(messageObject);
                        OSourceMessageHistory.this.presentFragment(locationActivity);
                        return;
                    }
                    return;
                }
                if (i2 == 9 || i2 == 0) {
                    if (messageObject.getDocumentName().toLowerCase().endsWith("attheme")) {
                        String str2 = messageObject.messageOwner.attachPath;
                        if (str2 == null || str2.length() == 0) {
                            file = null;
                        } else {
                            file = new File(messageObject.messageOwner.attachPath);
                            if (!file.exists()) {
                                file = null;
                            }
                        }
                        if (file == null) {
                            File pathToMessage2 = OSourceMessageHistory.this.getFileLoader().getPathToMessage(messageObject.messageOwner);
                            if (pathToMessage2.exists()) {
                                file = pathToMessage2;
                            }
                        }
                        if (OSourceMessageHistory.this.chatLayoutManager != null) {
                            int iFindFirstVisibleItemPosition = OSourceMessageHistory.this.chatLayoutManager.findFirstVisibleItemPosition();
                            ChatActivityAdapter chatActivityAdapter = ChatActivityAdapter.this;
                            if (iFindFirstVisibleItemPosition > 0) {
                                OSourceMessageHistory.this.scrollToPositionOnRecreate = iFindFirstVisibleItemPosition;
                                RecyclerListView.Holder holder = (RecyclerListView.Holder) OSourceMessageHistory.this.chatListView.findViewHolderForAdapterPosition(OSourceMessageHistory.this.scrollToPositionOnRecreate);
                                ChatActivityAdapter chatActivityAdapter2 = ChatActivityAdapter.this;
                                if (holder != null) {
                                    OSourceMessageHistory osourceMessageHistory = OSourceMessageHistory.this;
                                    osourceMessageHistory.scrollToOffsetOnRecreate = osourceMessageHistory.getScrollingOffsetForView(holder.itemView);
                                } else {
                                    OSourceMessageHistory.this.scrollToPositionOnRecreate = -1;
                                }
                            } else {
                                OSourceMessageHistory.this.scrollToPositionOnRecreate = -1;
                            }
                        }
                        Theme.ThemeInfo themeInfoApplyThemeFile = Theme.applyThemeFile(file, messageObject.getDocumentName(), null, true);
                        ChatActivityAdapter chatActivityAdapter3 = ChatActivityAdapter.this;
                        if (themeInfoApplyThemeFile != null) {
                            OSourceMessageHistory.this.presentFragment(new ThemePreviewActivity(themeInfoApplyThemeFile));
                            return;
                        }
                        OSourceMessageHistory.this.scrollToPositionOnRecreate = -1;
                    }
                    try {
                        AndroidUtilities.openForView(messageObject, OSourceMessageHistory.this.getParentActivity(), null, false);
                    } catch (Exception unused2) {
                        OSourceMessageHistory.this.alertUserOpenError(messageObject);
                    }
                }
            }

            @Override
            public void didPressInstantButton(ChatMessageCell chatMessageCell, int i) {
                TLGen_WebPage webPage;
                if (OSourceMessageHistory.this.processCellInteractionInSelectionMode(chatMessageCell, 0.0f, 0.0f)) {
                    return;
                }
                MessageObject messageObject = chatMessageCell.getMessageObject();
                if (i == 0) {
                    TLRPC.MessageMedia messageMedia = messageObject.messageOwner.media;
                    if (messageMedia == null || (webPage = messageMedia.webpage) == null || webPage.cached_page == null) {
                        return;
                    }
                    ArticleViewer.getInstance().setParentActivity(OSourceMessageHistory.this.getParentActivity(), OSourceMessageHistory.this);
                    ArticleViewer.getInstance().open(messageObject);
                    return;
                }
                if (i == 5) {
                    OSourceMessageHistory osourceMessageHistory = OSourceMessageHistory.this;
                    TLGen_User user = osourceMessageHistory.getMessagesController().getUser(Long.valueOf(messageObject.messageOwner.media.user_id));
                    TLRPC.MessageMedia messageMedia2 = messageObject.messageOwner.media;
                    osourceMessageHistory.openVCard(user, messageMedia2.vcard, messageMedia2.first_name, messageMedia2.last_name);
                    return;
                }
                TLRPC.MessageMedia messageMedia3 = messageObject.messageOwner.media;
                if (messageMedia3 == null || messageMedia3.webpage == null) {
                    return;
                }
                Browser.openUrl(OSourceMessageHistory.this.getParentActivity(), messageObject.messageOwner.media.webpage.url);
            }

            @Override
            public void didPressOther(ChatMessageCell chatMessageCell, float f, float f2) {
                boolean zIsSelectionMode = OSourceMessageHistory.this.isSelectionMode();
                ChatActivityAdapter chatActivityAdapter = ChatActivityAdapter.this;
                if (zIsSelectionMode) {
                    OSourceMessageHistory.this.processRowSelect(chatMessageCell, f, f2);
                } else {
                    OSourceMessageHistory.this.createMenu(chatMessageCell);
                }
            }

            public void didPressPhoneNumber(final ChatMessageCell chatMessageCell, final CharacterStyle characterStyle, final String str) {
                if (OSourceMessageHistory.this.processCellInteractionInSelectionMode(chatMessageCell, 0.0f, 0.0f)) {
                    return;
                }
                final Browser.Progress progressMakeProgressForLink = ChatActivityAdapter.this.makeProgressForLink(chatMessageCell, characterStyle);
                final TLGen_Contact tL_contact = OSourceMessageHistory.this.getContactsController().contactsByPhone.get(PhoneFormat.stripExceptNumbers(str));
                final Utilities.Callback callback = new Utilities.Callback() {
                    @Override
                    public final void run(Object obj) {
                        onDidPressPhoneNumber20(chatMessageCell, str, tL_contact, characterStyle, (TLGen_User) obj);
                    }
                };
                if (tL_contact != null) {
                    TLGen_User user = OSourceMessageHistory.this.getMessagesController().getUser(Long.valueOf(tL_contact.user_id));
                    if (user != null) {
                        callback.run(user);
                        return;
                    } else {
                        OSourceMessageHistory.this.getMessagesStorage().getStorageQueue().postRunnable(new Runnable() {
                            @Override
                            public final void run() {
                                onDidPressPhoneNumber22(tL_contact, callback);
                            }
                        });
                        return;
                    }
                }
                TLMethod_contacts_resolvePhone tL_contacts_resolvePhone = new TLMethod_contacts_resolvePhone();
                tL_contacts_resolvePhone.phone = PhoneFormat.stripExceptNumbers(str);
                final int iSendRequest = OSourceMessageHistory.this.getConnectionsManager().sendRequest(tL_contacts_resolvePhone, new RequestDelegate() {
                    @Override
                    public final void run(TLObject tLObject, TLRPC.TL_error tL_error) {
                        onDidPressPhoneNumber25(str, progressMakeProgressForLink, callback, tLObject, tL_error);
                    }
                });
                progressMakeProgressForLink.onCancel(new Runnable() {
                    @Override
                    public final void run() {
                        onDidPressPhoneNumber26(iSendRequest);
                    }
                });
                progressMakeProgressForLink.init();
            }

            @Override
            public void didPressReplyMessage(ChatMessageCell chatMessageCell, final int i, float f, float f2, boolean z) {
                MessageObject messageObject;
                TLRPC.Message message;
                ChatMessageCell chatMessageCell2;
                MessageObject messageObject2;
                if (OSourceMessageHistory.this.processCellInteractionInSelectionMode(chatMessageCell, f, f2) || z || (messageObject = chatMessageCell.getMessageObject()) == null || (message = messageObject.messageOwner) == null || message.reply_to == null) {
                    return;
                }
                long dialogId = OSourceMessageHistory.this.getDialogId();
                TLGen_Peer peer = messageObject.messageOwner.reply_to.reply_to_peer_id;
                if (peer != null) {
                    dialogId = DialogObject.getPeerDialogId(peer);
                }
                long j = dialogId;
                if (j != OSourceMessageHistory.this.getDialogId()) {
                    LaunchActivity launchActivity = LaunchActivity.instance;
                    if (launchActivity != null) {
                        launchActivity.openMessage(j, i, null, null, messageObject.getId(), -1, null, null);
                        return;
                    }
                    return;
                }
                int i2 = 0;
                while (true) {
                    if (i2 >= OSourceMessageHistory.this.messages.size()) {
                        i2 = -1;
                        break;
                    } else if (OSourceMessageHistory.this.messages.get(i2).getId() == i) {
                        break;
                    } else {
                        i2++;
                    }
                }
                ChatActivityAdapter chatActivityAdapter = ChatActivityAdapter.this;
                if (i2 < 0) {
                    final ChatActivity chatActivity = OSourceMessageHistory.this.chatActivity;
                    if (chatActivity == null) {
                        return;
                    }
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public final void run() {
                            onDidPressReplyMessage0(chatActivity, i);
                        }
                    }, 300L);
                    OSourceMessageHistory.this.finishPreviewFragment();
                    return;
                }
                OSourceMessageHistory.this.highlightMessageId = i;
                int i3 = OSourceMessageHistory.this.chatAdapter.messagesStartRow + i2;
                int i4 = 0;
                while (true) {
                    int childCount = OSourceMessageHistory.this.chatListView.getChildCount();
                    ChatActivityAdapter chatActivityAdapter2 = ChatActivityAdapter.this;
                    if (i4 >= childCount) {
                        OSourceMessageHistory.this.scrollingToHighlight = true;
                        LinearSmoothScrollerCustom linearSmoothScrollerCustom = new LinearSmoothScrollerCustom(OSourceMessageHistory.this.chatListView.getContext(), 0);
                        linearSmoothScrollerCustom.setTargetPosition(i3);
                        OSourceMessageHistory.this.chatLayoutManager.startSmoothScroll(linearSmoothScrollerCustom);
                        OSourceMessageHistory.this.chatListView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                            @Override
                            public void onScrollStateChanged(RecyclerView recyclerView, int i5) {
                                if (i5 != 0) {
                                    return;
                                }
                                OSourceMessageHistory.this.chatListView.removeOnScrollListener(this);
                                OSourceMessageHistory.this.scrollingToHighlight = false;
                                OSourceMessageHistory.this.highlightMessageOnScreen(i);
                            }
                        });
                        return;
                    }
                    View childAt = OSourceMessageHistory.this.chatListView.getChildAt(i4);
                    if ((childAt instanceof ChatMessageCell) && (messageObject2 = (chatMessageCell2 = (ChatMessageCell) childAt).getMessageObject()) != null && messageObject2.getId() == i) {
                        chatMessageCell2.setHighlighted(true);
                        int top = (childAt.getTop() - OSourceMessageHistory.this.chatListView.getPaddingTop()) - ((((OSourceMessageHistory.this.chatListView.getMeasuredHeight() - OSourceMessageHistory.this.chatListView.getPaddingTop()) - OSourceMessageHistory.this.chatListView.getPaddingBottom()) - childAt.getHeight()) / 2);
                        if (top != 0) {
                            OSourceMessageHistory.this.chatListView.smoothScrollBy(0, top);
                        }
                        OSourceMessageHistory.this.startMessageUnhighlight();
                        return;
                    }
                    i4++;
                }
            }

            @Override
            public void didPressSideButton(ChatMessageCell chatMessageCell) {
                if (OSourceMessageHistory.this.processCellInteractionInSelectionMode(chatMessageCell, 0.0f, 0.0f) || OSourceMessageHistory.this.getParentActivity() == null) {
                    return;
                }
                final MessageObject messageObject = chatMessageCell.getMessageObject();
                TLRPC.Message message = messageObject.messageOwner;
                final boolean z = message.osourceDeleted;
                message.osourceDeleted = true;
                ShareAlert shareAlertCreateShareAlert = ShareAlert.createShareAlert(ChatActivityAdapter.this.mContext, messageObject, null, ChatObject.isChannel(OSourceMessageHistory.this.currentChat) && !OSourceMessageHistory.this.currentChat.megagroup, null, false);
                OSourceMessageHistory.this.showDialog(shareAlertCreateShareAlert);
                final Runnable runnable = new Runnable() {
                    @Override
                    public final void run() {
                        messageObject.messageOwner.osourceDeleted = z;
                    }
                };
                shareAlertCreateShareAlert.setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public final void onDismiss(DialogInterface dialogInterface) {
                        AndroidUtilities.runOnUIThread(runnable);
                    }
                });
                shareAlertCreateShareAlert.setOnHideListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public final void onDismiss(DialogInterface dialogInterface) {
                        AndroidUtilities.runOnUIThread(runnable);
                    }
                });
                shareAlertCreateShareAlert.setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override
                    public final void onCancel(DialogInterface dialogInterface) {
                        AndroidUtilities.runOnUIThread(runnable);
                    }
                });
            }

            @Override
            public void didPressUrl(ChatMessageCell chatMessageCell, CharacterStyle characterStyle, boolean z) {
                TLGen_WebPage webPage;
                if (OSourceMessageHistory.this.processCellInteractionInSelectionMode(chatMessageCell, 0.0f, 0.0f) || characterStyle == null) {
                    return;
                }
                MessageObject messageObject = chatMessageCell.getMessageObject();
                if (characterStyle instanceof URLSpanMono) {
                    ((URLSpanMono) characterStyle).copyToClipboard();
                    if (AndroidUtilities.shouldShowClipboardToast()) {
                        try {
                            Toast.makeText(OSourceMessageHistory.this.getParentActivity(), LocaleController.getString(R.string.TextCopied), 0).show();
                        } catch (Exception unused) {
                        }
                    }
                } else if (characterStyle instanceof URLSpanUserMention) {
                    Long l = Utilities.parseLong(((URLSpanUserMention) characterStyle).getURL());
                    long jLongValue = l.longValue();
                    ChatActivityAdapter chatActivityAdapter = ChatActivityAdapter.this;
                    if (jLongValue > 0) {
                        TLGen_User user = MessagesController.getInstance(OSourceMessageHistory.this.currentAccount).getUser(l);
                        if (user != null) {
                            MessagesController.getInstance(OSourceMessageHistory.this.currentAccount).openChatOrProfileWith(user, null, OSourceMessageHistory.this, 0, false);
                        }
                    } else {
                        TLGen_Chat chat = MessagesController.getInstance(OSourceMessageHistory.this.currentAccount).getChat(Long.valueOf(-jLongValue));
                        if (chat != null) {
                            MessagesController.getInstance(OSourceMessageHistory.this.currentAccount).openChatOrProfileWith(null, chat, OSourceMessageHistory.this, 0, false);
                        }
                    }
                } else if (characterStyle instanceof URLSpanNoUnderline) {
                    String url = ((URLSpanNoUnderline) characterStyle).getURL();
                    if (url != null && url.startsWith("tel:")) {
                        didPressPhoneNumber(chatMessageCell, characterStyle, url.substring(4));
                        if (z) {
                            chatMessageCell.resetPressedLink(-1);
                        }
                    } else if (url.startsWith("@")) {
                        MessagesController.getInstance(OSourceMessageHistory.this.currentAccount).openByUserName(url.substring(1), OSourceMessageHistory.this, 0);
                    } else if (url.startsWith("#")) {
                        DialogsActivity dialogsActivity = new DialogsActivity(null);
                        dialogsActivity.setSearchString(url);
                        OSourceMessageHistory.this.presentFragment(dialogsActivity);
                    }
                } else {
                    final String url2 = ((URLSpan) characterStyle).getURL();
                    if (z) {
                        BottomSheet.Builder builder = new BottomSheet.Builder(OSourceMessageHistory.this.getParentActivity());
                        builder.setTitle(url2);
                        builder.setItems(new CharSequence[]{LocaleController.getString(R.string.Open), LocaleController.getString(R.string.Copy)}, new DialogInterface.OnClickListener() {
                            @Override
                            public final void onClick(DialogInterface dialogInterface, int i) {
                                onDidPressUrl6(url2, dialogInterface, i);
                            }
                        });
                        OSourceMessageHistory.this.showDialog(builder.create());
                    } else if (characterStyle instanceof URLSpanReplacement) {
                        OSourceMessageHistory.this.showOpenUrlAlert(((URLSpanReplacement) characterStyle).getURL(), true);
                    } else {
                        TLRPC.MessageMedia messageMedia = messageObject.messageOwner.media;
                        if ((messageMedia instanceof TLRPC.TL_messageMediaWebPage) && (webPage = messageMedia.webpage) != null && webPage.cached_page != null) {
                            String lowerCase = url2.toLowerCase();
                            String lowerCase2 = messageObject.messageOwner.media.webpage.url.toLowerCase();
                            if ((Browser.isTelegraphUrl(lowerCase, false) || lowerCase.contains("t.me/iv")) && (lowerCase.contains(lowerCase2) || lowerCase2.contains(lowerCase))) {
                                ArticleViewer.getInstance().setParentActivity(OSourceMessageHistory.this.getParentActivity(), OSourceMessageHistory.this);
                                ArticleViewer.getInstance().open(messageObject);
                                return;
                            }
                        }
                        Browser.openUrl((Context) OSourceMessageHistory.this.getParentActivity(), url2, true);
                    }
                }
                if (z) {
                    chatMessageCell.resetPressedLink(-1);
                }
            }

            @Override
            public void didPressUserAvatar(ChatMessageCell chatMessageCell, TLGen_User user, float f, float f2, boolean z) {
                if (OSourceMessageHistory.this.processCellInteractionInSelectionMode(chatMessageCell, f, f2) || user == null || user.id == UserConfig.getInstance(OSourceMessageHistory.this.currentAccount).getClientUserId()) {
                    return;
                }
                openProfile(user);
            }

            @Override
            public boolean doNotShowLoadingReply(MessageObject messageObject) {
                return true;
            }

            @Override
            public void forceUpdate(ChatMessageCell chatMessageCell, boolean z) {
                MessageObject primaryMessageObject;
                if (OSourceMessageHistory.this.isSelectionMode() || chatMessageCell == null || (primaryMessageObject = chatMessageCell.getPrimaryMessageObject()) == null) {
                    return;
                }
                primaryMessageObject.forceUpdate = true;
                OSourceMessageHistory.this.updateMessageAnimatedInternal(primaryMessageObject, false);
            }

            @Override
            public TextSelectionHelper.ChatListTextSelectionHelper getTextSelectionHelper() {
                return OSourceMessageHistory.this.textSelectionHelper;
            }

            @Override
            public boolean hasSelectedMessages() {
                return OSourceMessageHistory.this.selectedMessages.size() > 0;
            }

            @Override
            public void needOpenWebView(MessageObject messageObject, String str, String str2, String str3, String str4, int i, int i2) {
                if (OSourceMessageHistory.this.isSelectionMode()) {
                    return;
                }
                OSourceMessageHistory osourceMessageHistory = OSourceMessageHistory.this;
                EmbedBottomSheet.show(osourceMessageHistory, messageObject, osourceMessageHistory.provider, str2, str3, str4, str, i, i2, false);
            }

            @Override
            public boolean needPlayMessage(ChatMessageCell chatMessageCell, MessageObject messageObject, boolean z) {
                if (OSourceMessageHistory.this.isSelectionMode()) {
                    return false;
                }
                if (messageObject.isVoice() || messageObject.isRoundVideo()) {
                    boolean zPlayMessage = MediaController.getInstance().playMessage(messageObject, z);
                    MediaController.getInstance().setVoiceMessagesPlaylist(null, false);
                    return zPlayMessage;
                }
                if (messageObject.isMusic()) {
                    return MediaController.getInstance().setPlaylist(OSourceMessageHistory.this.messages, messageObject, 0L);
                }
                return false;
            }

            @Override
            public boolean openArticlePhoto(ChatMessageCell chatMessageCell, TL_iv.PageBlock pageBlock) {
                return OSourceMessageHistory.this.openArticlePhoto(chatMessageCell, pageBlock);
            }
        }

        public ChatActivityAdapter(Context context) {
            this.mContext = context;
        }
        public Browser.Progress makeProgressForLink(ChatMessageCell chatMessageCell, CharacterStyle characterStyle) {
            Browser.Progress progress = this.progressDialogCurrent;
            if (progress != null) {
                progress.cancel(true);
                this.progressDialogCurrent = null;
            }
            if (characterStyle == null || chatMessageCell == null || chatMessageCell.getMessageObject() == null) {
                this.progressDialogCurrent = null;
                return null;
            }
            AnonymousClass1 anonymousClass1 = new AnonymousClass1(chatMessageCell.getMessageObject().getId(), characterStyle, chatMessageCell);
            this.progressDialogCurrent = anonymousClass1;
            return anonymousClass1;
        }
        public void resetProgressDialogLoading() {
            this.progressDialogLinkSpan = null;
            this.progressDialogAtMessageId = 0;
            this.progressDialogAtMessageType = -1;
            this.progressDialogBotButtonUrl = null;
            this.progressDialogCurrent = null;
        }

        @Override
        public int getItemCount() {
            return this.rowCount;
        }

        @Override
        public long getItemId(int i) {
            return -1L;
        }

        @Override
        public int getItemViewType(int i) {
            int i2 = this.messagesStartRow;
            if (i < i2 || i >= this.messagesEndRow) {
                return 4;
            }
            return OSourceMessageHistory.this.messages.get(i - i2).contentType.viewType();
        }

        public MessageObject getMessageObject(int i) {
            int i2 = this.messagesStartRow;
            if (i < i2 || i >= this.messagesEndRow) {
                return null;
            }
            return OSourceMessageHistory.this.messages.get(i - i2);
        }

        @Override
        public void notifyDataSetChanged() {
            updateRows();
            try {
                super.notifyDataSetChanged();
            } catch (Exception e) {
                OSourceLog.e(e);
            }
        }

        @Override
        public void notifyItemChanged(int i) {
            updateRows();
            try {
                super.notifyItemChanged(i);
            } catch (Exception e) {
                OSourceLog.e(e);
            }
        }

        @Override
        public void notifyItemInserted(int i) {
            updateRows();
            try {
                super.notifyItemInserted(i);
            } catch (Exception e) {
                OSourceLog.e(e);
            }
        }

        @Override
        public void notifyItemMoved(int i, int i2) {
            updateRows();
            try {
                super.notifyItemMoved(i, i2);
            } catch (Exception e) {
                OSourceLog.e(e);
            }
        }

        @Override
        public void notifyItemRangeChanged(int i, int i2) {
            updateRows();
            try {
                super.notifyItemRangeChanged(i, i2);
            } catch (Exception e) {
                OSourceLog.e(e);
            }
        }

        @Override
        public void notifyItemRangeInserted(int i, int i2) {
            updateRows();
            try {
                super.notifyItemRangeInserted(i, i2);
            } catch (Exception e) {
                OSourceLog.e(e);
            }
        }

        @Override
        public void notifyItemRangeRemoved(int i, int i2) {
            updateRows();
            try {
                super.notifyItemRangeRemoved(i, i2);
            } catch (Exception e) {
                OSourceLog.e(e);
            }
        }

        @Override
        public void notifyItemRemoved(int i) {
            updateRows();
            try {
                super.notifyItemRemoved(i);
            } catch (Exception e) {
                OSourceLog.e(e);
            }
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
            boolean z;
            boolean z2;
            if (i == this.loadingUpRow) {
                ((ChatLoadingCell) viewHolder.itemView).setProgressVisible(false);
                return;
            }
            int i2 = this.messagesStartRow;
            if (i < i2 || i >= this.messagesEndRow) {
                return;
            }
            MessageObject messageObject = OSourceMessageHistory.this.messages.get(i - i2);
            View view = viewHolder.itemView;
            if (!(view instanceof ChatMessageCell)) {
                if (view instanceof ChatActionCell) {
                    ChatActionCell chatActionCell = (ChatActionCell) view;
                    chatActionCell.setMessageObject(messageObject);
                    chatActionCell.setAlpha(1.0f);
                    return;
                }
                return;
            }
            ChatMessageCell chatMessageCell = (ChatMessageCell) view;
            chatMessageCell.isChat = OSourceMessageHistory.this.mode == 2 && OSourceMessageHistory.this.currentChat != null;
            TLGen_User user = OSourceMessageHistory.this.currentUser;
            chatMessageCell.isBot = user != null && user.bot;
            int i3 = i - 1;
            int i4 = i + 1;
            int itemViewType = getItemViewType(i3);
            int itemViewType2 = getItemViewType(i4);
            if ((messageObject.messageOwner.reply_markup instanceof TLRPC.TL_replyInlineMarkup) || itemViewType != viewHolder.getItemViewType()) {
                z = false;
            } else {
                MessageObject messageObject2 = OSourceMessageHistory.this.messages.get(i3 - this.messagesStartRow);
                if (messageObject2.isOutOwner() == messageObject.isOutOwner() && messageObject2.getFromChatId() == messageObject.getFromChatId() && Math.abs(messageObject2.messageOwner.date - messageObject.messageOwner.date) <= 300) {
                    z = true;
                } else {
                    z = false;
                }
            }
            if (itemViewType2 == viewHolder.getItemViewType()) {
                MessageObject messageObject3 = OSourceMessageHistory.this.messages.get(i4 - this.messagesStartRow);
                z2 = !(messageObject3.messageOwner.reply_markup instanceof TLRPC.TL_replyInlineMarkup) && messageObject3.isOutOwner() == messageObject.isOutOwner() && messageObject3.getFromChatId() == messageObject.getFromChatId() && Math.abs(messageObject3.messageOwner.date - messageObject.messageOwner.date) <= 300;
            } else {
                z2 = false;
            }
            chatMessageCell.setMessageObject(messageObject, null, z, z2, false);
            chatMessageCell.setHighlighted(OSourceMessageHistory.this.highlightMessageId != Integer.MAX_VALUE && messageObject.getId() == OSourceMessageHistory.this.highlightMessageId);
            chatMessageCell.setHighlightedText(null);
            OSourceMessageHistory.this.updateCellSelection(chatMessageCell, false);
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            View chatUnreadCell;
            View chatMessageCell;
            boolean z = false;
            if (i == 0) {
                if (OSourceMessageHistory.this.chatMessageCellsCache.isEmpty()) {
                    chatMessageCell = new ChatMessageCell(this.mContext, OSourceMessageHistory.this.currentAccount);
                } else {
                    View view = (View) OSourceMessageHistory.this.chatMessageCellsCache.get(0);
                    OSourceMessageHistory.this.chatMessageCellsCache.remove(0);
                    chatMessageCell = view;
                }
                ChatMessageCell chatMessageCell2 = (ChatMessageCell) chatMessageCell;
                chatMessageCell2.setIgnoreDeletedAlpha(true);
                chatMessageCell2.setResourcesProvider(OSourceMessageHistory.this.theme);
                chatMessageCell2.setDelegate(new AnonymousClass2());
                chatMessageCell2.setAllowAssistant(true);
                chatUnreadCell = chatMessageCell;
            } else if (i == 1) {
                ChatActionCell chatActionCell = new ChatActionCell(this.mContext, z, OSourceMessageHistory.this.theme) {
                    @Override
                    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo accessibilityNodeInfo) {
                        super.onInitializeAccessibilityNodeInfo(accessibilityNodeInfo);
                        accessibilityNodeInfo.setVisibleToUser(true);
                    }
                };
                chatActionCell.setDelegate(new ChatActionCell.ChatActionCellDelegate() {
                    @Override
                    public void didClickImage(ChatActionCell chatActionCell2) {
                        if (OSourceMessageHistory.this.isSelectionMode()) {
                            OSourceMessageHistory.this.processRowSelect(chatActionCell2, 0.0f, 0.0f);
                            return;
                        }
                        MessageObject messageObject = chatActionCell2.getMessageObject();
                        PhotoViewer.getInstance().setParentActivity(OSourceMessageHistory.this);
                        TLRPC.PhotoSize closestPhotoSizeWithSize = FileLoader.getClosestPhotoSizeWithSize(messageObject.photoThumbs, 640);
                        if (closestPhotoSizeWithSize == null) {
                            PhotoViewer.getInstance().openPhoto(messageObject, (ChatActivity) null, 0L, 0L, 0L, OSourceMessageHistory.this.provider);
                        } else {
                            PhotoViewer.getInstance().openPhoto(closestPhotoSizeWithSize.location, ImageLocation.getForPhoto(closestPhotoSizeWithSize, messageObject.messageOwner.action.photo), OSourceMessageHistory.this.provider);
                        }
                    }

                    @Override
                    public boolean didLongPress(ChatActionCell chatActionCell2, float f, float f2) {
                        boolean zIsSelectionMode = OSourceMessageHistory.this.isSelectionMode();
                        ChatActivityAdapter chatActivityAdapter = ChatActivityAdapter.this;
                        if (!zIsSelectionMode) {
                            return OSourceMessageHistory.this.createMenu(chatActionCell2);
                        }
                        OSourceMessageHistory.this.processRowSelect(chatActionCell2, f, f2);
                        return true;
                    }

                    @Override
                    public void didPressReplyMessage(ChatActionCell chatActionCell2, int i2) {
                    }

                    @Override
                    public BaseFragment getBaseFragment() {
                        return OSourceMessageHistory.this;
                    }

                    @Override
                    public long getDialogId() {
                        return OSourceMessageHistory.this.getDialogId();
                    }

                    @Override
                    public void needOpenUserProfile(long j) {
                        if (j < 0) {
                            Bundle bundle = new Bundle();
                            bundle.putLong("chat_id", -j);
                            if (MessagesController.getInstance(OSourceMessageHistory.this.currentAccount).checkCanOpenChat(bundle, OSourceMessageHistory.this)) {
                                OSourceMessageHistory.this.presentFragment(new ChatActivity(bundle), true);
                                return;
                            }
                            return;
                        }
                        if (j != UserConfig.getInstance(OSourceMessageHistory.this.currentAccount).getClientUserId()) {
                            ProfileActivity profileActivity = new ProfileActivity(new Bundle());
                            profileActivity.setPlayProfileAnimation(0);
                            OSourceMessageHistory.this.presentFragment(profileActivity);
                        }
                    }
                });
                chatUnreadCell = chatActionCell;
            } else {
                chatUnreadCell = i == 2 ? new ChatUnreadCell(this.mContext, OSourceMessageHistory.this.theme) : new ChatLoadingCell(this.mContext, OSourceMessageHistory.this.contentView, OSourceMessageHistory.this.theme);
            }
            chatUnreadCell.setLayoutParams(new RecyclerView.LayoutParams(-1, -2));
            return new RecyclerListView.Holder(chatUnreadCell);
        }

        @Override
        public void onViewAttachedToWindow(final RecyclerView.ViewHolder viewHolder) {
            final View view = viewHolder.itemView;
            if ((view instanceof ChatMessageCell) || (view instanceof ChatActionCell)) {
                view.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        view.getViewTreeObserver().removeOnPreDrawListener(this);
                        int measuredHeight = OSourceMessageHistory.this.chatListView.getMeasuredHeight();
                        int top = view.getTop();
                        view.getBottom();
                        int i = top >= 0 ? 0 : -top;
                        int measuredHeight2 = view.getMeasuredHeight();
                        if (measuredHeight2 > measuredHeight) {
                            measuredHeight2 = i + measuredHeight;
                        }
                        View view2 = viewHolder.itemView;
                        if (view2 instanceof ChatMessageCell) {
                            ((ChatMessageCell) view).setVisiblePart(i, measuredHeight2 - i, OSourceMessageHistory.this.contentView.getHeightWithKeyboard() - OSourceMessageHistory.this.chatListView.getTop(), 0.0f, (view.getY() + OSourceMessageHistory.this.actionBar.getMeasuredHeight()) - OSourceMessageHistory.this.contentView.getBackgroundTranslationY(), OSourceMessageHistory.this.contentView.getMeasuredWidth(), OSourceMessageHistory.this.contentView.getBackgroundSizeY(), 0, 0, 0);
                        } else if ((view2 instanceof ChatActionCell) && OSourceMessageHistory.this.actionBar != null && OSourceMessageHistory.this.contentView != null) {
                            View view3 = view;
                            ((ChatActionCell) view3).setVisiblePart((view3.getY() + OSourceMessageHistory.this.actionBar.getMeasuredHeight()) - OSourceMessageHistory.this.contentView.getBackgroundTranslationY(), OSourceMessageHistory.this.contentView.getBackgroundSizeY());
                        }
                        OSourceMessageHistory.this.updateMessagesVisiblePart();
                        return true;
                    }
                });
            }
            View view2 = viewHolder.itemView;
            if (view2 instanceof ChatMessageCell) {
                ChatMessageCell chatMessageCell = (ChatMessageCell) view2;
                chatMessageCell.setBackgroundDrawable(null);
                chatMessageCell.setCheckPressed(true, false);
                chatMessageCell.setHighlighted(false);
                OSourceMessageHistory.this.updateCellSelection(chatMessageCell, false);
            }
        }

        public void updateRows() {
            this.rowCount = 0;
            if (OSourceMessageHistory.this.messages.isEmpty()) {
                this.loadingUpRow = -1;
                this.messagesStartRow = -1;
                this.messagesEndRow = -1;
                return;
            }
            int i = this.rowCount;
            this.messagesStartRow = i;
            int size = i + OSourceMessageHistory.this.messages.size();
            this.rowCount = size;
            this.messagesEndRow = size;
            if (OSourceMessageHistory.this.endReached) {
                this.loadingUpRow = -1;
                return;
            }
            int i2 = this.rowCount;
            this.rowCount = i2 + 1;
            this.loadingUpRow = i2;
        }
    }

    public class ChatActivityFragmentView extends SizeNotifierFrameLayout {
        public ChatActivityFragmentView(Context context) {
            super(context);
        }

        public void drawList(Canvas canvas, RectF rectF) {
            long jUptimeMillis = SystemClock.uptimeMillis();
            if (OSourceMessageHistory.this.chatListView.hasActiveEdgeEffects()) {
                canvas.save();
                canvas.clipRect(rectF);
                drawChild(canvas, OSourceMessageHistory.this.chatListView, jUptimeMillis);
                canvas.restore();
                return;
            }
            canvas.save();
            canvas.clipRect(rectF);
            canvas.translate(0.0f, OSourceMessageHistory.this.chatListView.getY());
            OSourceMessageHistory.this.chatListView.drawChatBackgroundElements(canvas, rectF);
            int i = 0;
            while (true) {
                int childCount = OSourceMessageHistory.this.chatListView.getChildCount();
                OSourceMessageHistory osourceMessageHistory = OSourceMessageHistory.this;
                if (i >= childCount) {
                    osourceMessageHistory.chatListView.drawChatForegroundElements(canvas, rectF);
                    canvas.restore();
                    return;
                }
                View childAt = osourceMessageHistory.chatListView.getChildAt(i);
                if (!OSourceMessageHistory.this.quickRejectChild(childAt, rectF)) {
                    if (childAt instanceof ChatMessageCell) {
                        canvas.save();
                        canvas.translate(childAt.getX(), childAt.getY());
                        ChatMessageCell chatMessageCell = (ChatMessageCell) childAt;
                        if (chatMessageCell.drawBackgroundInParent()) {
                            canvas.save();
                            canvas.translate(0.0f, chatMessageCell.starsPriceTopPadding);
                            chatMessageCell.drawBackgroundInternal(canvas, true);
                            canvas.restore();
                        }
                        canvas.restore();
                        OSourceMessageHistory.this.chatListView.drawChild(canvas, childAt, jUptimeMillis);
                        if (chatMessageCell.hasOutboundsContent()) {
                            canvas.save();
                            canvas.translate(chatMessageCell.getX(), chatMessageCell.getY());
                            chatMessageCell.drawOutboundsContent(canvas);
                            canvas.restore();
                        }
                    } else {
                        boolean z = childAt instanceof ChatActionCell;
                        OSourceMessageHistory osourceMessageHistory2 = OSourceMessageHistory.this;
                        if (z) {
                            osourceMessageHistory2.chatListView.drawChild(canvas, childAt, jUptimeMillis);
                            canvas.save();
                            canvas.translate(childAt.getX(), childAt.getY());
                            ((ChatActionCell) childAt).drawOutboundsContent(canvas);
                            canvas.restore();
                        } else {
                            osourceMessageHistory2.chatListView.drawChild(canvas, childAt, jUptimeMillis);
                        }
                    }
                }
                i++;
            }
        }

        @Override
        public void onSizeChanged(int i, int i2, int i3, int i4) {
            super.onSizeChanged(i, i2, i3, i4);
            Blur3Utils.checkBitmapSourceMatrixScale(OSourceMessageHistory.this.scrimBlur3SourceBitmap, OSourceMessageHistory.this.fragmentView);
            OSourceMessageHistory.this.scrimBlur3Factory.invalidateAllLinkedViews();
        }
    }

    public class ChatArticlePhotoViewerProvider extends PhotoViewer.EmptyPhotoViewerProvider {
        private final List<TL_iv.PageBlock> blocks;
        private final int[] tempCoords = new int[2];

        public ChatArticlePhotoViewerProvider(List<TL_iv.PageBlock> list) {
            this.blocks = list;
        }

        @Override
        public PhotoViewer.PlaceProviderObject getPlaceForPhoto(MessageObject messageObject, TLRPC.FileLocation fileLocation, int i, boolean z, boolean z2) {
            ImageReceiver imageReceiverFindMediaImageReceiver;
            ChatMessageCell chatMessageCell;
            MessageObject messageObject2;
            RichMessageLayout richMessageLayout;
            if (OSourceMessageHistory.this.chatListView != null && i >= 0 && i < this.blocks.size()) {
                TL_iv.PageBlock pageBlock = this.blocks.get(i);
                int childCount = OSourceMessageHistory.this.chatListView.getChildCount();
                for (int i2 = 0; i2 < childCount; i2++) {
                    View childAt = OSourceMessageHistory.this.chatListView.getChildAt(i2);
                    if (!(childAt instanceof ChatMessageCell) || (messageObject2 = (chatMessageCell = (ChatMessageCell) childAt).getMessageObject()) == null || (richMessageLayout = messageObject2.richLayout) == null) {
                        imageReceiverFindMediaImageReceiver = null;
                    } else {
                        int[] iArr = new int[2];
                        imageReceiverFindMediaImageReceiver = richMessageLayout.findMediaImageReceiver(pageBlock, iArr);
                        if (imageReceiverFindMediaImageReceiver != null) {
                            childAt.getLocationInWindow(this.tempCoords);
                            int[] iArr2 = this.tempCoords;
                            iArr2[0] = iArr2[0] + chatMessageCell.getTextX() + iArr[0];
                            int[] iArr3 = this.tempCoords;
                            iArr3[1] = iArr3[1] + chatMessageCell.getTextY() + iArr[1];
                        }
                    }
                    if (imageReceiverFindMediaImageReceiver != null) {
                        PhotoViewer.PlaceProviderObject placeProviderObject = new PhotoViewer.PlaceProviderObject();
                        int[] iArr4 = this.tempCoords;
                        placeProviderObject.viewX = iArr4[0];
                        placeProviderObject.viewY = iArr4[1];
                        placeProviderObject.parentView = OSourceMessageHistory.this.chatListView;
                        placeProviderObject.imageReceiver = imageReceiverFindMediaImageReceiver;
                        placeProviderObject.thumb = imageReceiverFindMediaImageReceiver.getBitmapSafe();
                        placeProviderObject.radius = imageReceiverFindMediaImageReceiver.getRoundRadius(true);
                        placeProviderObject.isEvent = true;
                        return placeProviderObject;
                    }
                }
            }
            return null;
        }
    }

    public abstract class ChatListRecyclerView extends RecyclerListView {
        public ChatListRecyclerView(Context context, Theme.ResourcesProvider resourcesProvider) {
            super(context, resourcesProvider);
        }

        public void drawChatBackgroundElements(Canvas canvas, RectF rectF) {
        }

        public void drawChatForegroundElements(Canvas canvas, RectF rectF) {
        }
    }
    public static void m2604$r8$lambda$5Swa_snlgl0QGaqxz8qg4qSDOo(ArrayList arrayList, MessagesController messagesController, ArrayList arrayList2) {
        if (!arrayList.isEmpty()) {
            messagesController.putUsers(arrayList, true);
        }
        if (arrayList2.isEmpty()) {
            return;
        }
        messagesController.putChats(arrayList2, true);
    }

    public static boolean $r8$lambda$n6k4uvA2_7wlfeIkBGgg0jwrw9Q(View view, MotionEvent motionEvent) {
        return true;
    }

    public static boolean $r8$lambda$wqgXW7xa1Hx1RCYoxmvUneRon8Y(View view, MotionEvent motionEvent) {
        return true;
    }

    /** The edit history of one message. */
    public OSourceMessageHistory(ChatActivity chatActivity, TLGen_Chat chat, TLGen_User user, MessageObject messageObject, ChatActivity.ThemeDelegate themeDelegate) {
        this(1, chatActivity, chat, user, messageObject, null, null, themeDelegate);
    }

    /** All deleted messages of a dialog or topic. */
    public OSourceMessageHistory(ChatActivity chatActivity, TLGen_Chat chat, TLGen_User user, TLRPC.EncryptedChat encryptedChat, long topicId, ChatActivity.ThemeDelegate themeDelegate) {
        this(2, chatActivity, chat, user, null, encryptedChat, topicId, themeDelegate);
    }

    private BlurredBackgroundDrawableViewFactory createGlassFactory(GlassSource source) {
        final BlurredBackgroundDrawableViewFactory factory = new BlurredBackgroundDrawableViewFactory(source);
        factory.setGlassEngine(glassEngine);
        return factory;
    }

    @RequiresApi(api = Build.VERSION_CODES.S)
    private GlassSourceRenderNode createGlassNode(int drawType) {
        final GlassSourceRenderNode node = new GlassSourceRenderNode(this.navbarContentSourceWallpaper);
        node.setScrollableNoiseSuppressor(this.scrollableViewNoiseSuppressor, drawType);
        node.setUnderSource(this.navbarContentSourceWallpaper);
        return node;
    }

    private OSourceMessageHistory(int mode, ChatActivity chatActivity, TLGen_Chat chat, TLGen_User user, MessageObject messageObject, TLRPC.EncryptedChat encryptedChat, Long topicId, ChatActivity.ThemeDelegate themeDelegate) {
        GlassSourceBitmap blurredBackgroundSourceBitmap = new GlassSourceBitmap();
        this.scrimBlur3SourceBitmap = blurredBackgroundSourceBitmap;
        BlurredBackgroundDrawableViewFactory blurredBackgroundDrawableViewFactory = new BlurredBackgroundDrawableViewFactory(blurredBackgroundSourceBitmap);
        this.scrimBlur3Factory = blurredBackgroundDrawableViewFactory;
        this.chatMessageCellsCache = new ArrayList<>();
        this.notificationsLocker = new AnimationNotificationsLocker(new int[]{NotificationCenter.chatInfoDidLoad, NotificationCenter.dialogsNeedReload, NotificationCenter.closeChats, NotificationCenter.messagesDidLoad, NotificationCenter.botKeyboardDidLoad});
        this.messagesDict = new LongSparseArray<>();
        this.messagesByDays = new HashMap<>();
        this.messages = new ArrayList<>();
        this.selectedMessages = new LongSparseArray<>();
        this.messageHistoryKeys = new IdentityHashMap<>();
        this.forwardingMessages = new ArrayList<>();
        this.actionModeViews = new ArrayList<>();
        this.forwardParams = new ForwardContext.ForwardParams();
        this.provider = new PhotoViewer.EmptyPhotoViewerProvider() {
            @Override
            public PhotoViewer.PlaceProviderObject getPlaceForPhoto(MessageObject messageObject2, TLRPC.FileLocation fileLocation, int i, boolean z, boolean z2) {
                ChatActionCell chatActionCell;
                MessageObject messageObject3;
                MessageObject messageObject4;
                int childCount = OSourceMessageHistory.this.chatListView.getChildCount();
                int i2 = 0;
                while (true) {
                    ImageReceiver photoImage = null;
                    if (i2 >= childCount) {
                        return null;
                    }
                    View childAt = OSourceMessageHistory.this.chatListView.getChildAt(i2);
                    if (childAt instanceof ChatMessageCell) {
                        ChatMessageCell chatMessageCell = (ChatMessageCell) childAt;
                        if (messageObject2 != null && (messageObject4 = chatMessageCell.getMessageObject()) != null && messageObject4.getId() == messageObject2.getId()) {
                            photoImage = chatMessageCell.getPhotoImage();
                        }
                    } else if ((childAt instanceof ChatActionCell) && (messageObject3 = (chatActionCell = (ChatActionCell) childAt).getMessageObject()) != null) {
                        if (messageObject2 == null) {
                            if (fileLocation != null && messageObject3.photoThumbs != null) {
                                for (int i3 = 0; i3 < messageObject3.photoThumbs.size(); i3++) {
                                    TLRPC.FileLocation fileLocation2 = messageObject3.photoThumbs.get(i3).location;
                                    if (fileLocation2.volume_id == fileLocation.volume_id && fileLocation2.local_id == fileLocation.local_id) {
                                        photoImage = chatActionCell.getPhotoImage();
                                        break;
                                    }
                                }
                            }
                        } else if (messageObject3.getId() == messageObject2.getId()) {
                            photoImage = chatActionCell.getPhotoImage();
                        }
                    }
                    if (photoImage != null) {
                        int[] iArr = new int[2];
                        childAt.getLocationInWindow(iArr);
                        PhotoViewer.PlaceProviderObject placeProviderObject = new PhotoViewer.PlaceProviderObject();
                        placeProviderObject.viewX = iArr[0];
                        placeProviderObject.viewY = iArr[1];
                        placeProviderObject.parentView = OSourceMessageHistory.this.chatListView;
                        placeProviderObject.imageReceiver = photoImage;
                        placeProviderObject.thumb = photoImage.getBitmapSafe();
                        placeProviderObject.radius = photoImage.getRoundRadius(true);
                        placeProviderObject.isEvent = true;
                        return placeProviderObject;
                    }
                    i2++;
                }
            }
        };
        this.highlightMessageId = Integer.MAX_VALUE;
        this.scrollToPositionOnRecreate = -1;
        this.scrollToOffsetOnRecreate = 0;
        this.paused = true;
        this.wasPaused = false;
        this.searchQuery = "";
        this.scrimPaintAlpha = 0.0f;
        this.windowInsetsStateHolder = new WindowInsetsStateHolder(new Runnable() {
            @Override
            public final void run() {
                OSourceMessageHistory.this.checkInsets();
            }
        });
        glassEngine.setGlassInvalidationListener(this::invalidateMergedVisibleBlurredPositionsAndSourcesImpl);
        glassEngine.setPositionsMerger(new GlassPositionsMerger(Distance.INFINITE, Distance.dp(48)));

        this.navbarContentSourceWallpaper = new GlassSourceWrapped();
        this.navbarContentDrawableFactory = createGlassFactory(this.navbarContentSourceWallpaper);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && SharedConfig.chatBlurEnabled()) {
            final boolean liquidGlass = LiteMode.isEnabled(LiteMode.FLAG_LIQUID_GLASS);
            this.scrollableViewNoiseSuppressor = new DownscaleScrollableNoiseSuppressor();
            glassEngine.addNoiseSuppressor(this.scrollableViewNoiseSuppressor);
            this.glassBackgroundSourceFrostedRenderNode = createGlassNode(DownscaleScrollableNoiseSuppressor.DRAW_FROSTED_GLASS);
            this.glassBackgroundDrawableFactoryFrosted = createGlassFactory(this.glassBackgroundSourceFrostedRenderNode);
            this.glassBackgroundDrawableFactoryFrosted.setOutset(AndroidUtilities.dp(liquidGlass ? 8 : 48));
            this.glassBackgroundDrawableFactoryFrosted.setLiquidGlassEffectAllowed(liquidGlass);
            if (liquidGlass) {
                this.glassBackgroundSourceRenderNode = createGlassNode(DownscaleScrollableNoiseSuppressor.DRAW_GLASS);
                this.glassBackgroundDrawableFactory = createGlassFactory(this.glassBackgroundSourceRenderNode);
                this.glassBackgroundDrawableFactory.setOutset(AndroidUtilities.dp(8));
                this.glassBackgroundDrawableFactory.setLiquidGlassEffectAllowed(true);
                this.recommendedAdditionalSizeY = 0;
            } else {
                this.glassBackgroundSourceRenderNode = null;
                this.glassBackgroundDrawableFactory = this.glassBackgroundDrawableFactoryFrosted;
                this.recommendedAdditionalSizeY = AndroidUtilities.dp(48);
            }
        } else {
            this.scrollableViewNoiseSuppressor = null;
            this.recommendedAdditionalSizeY = 0;
            this.glassBackgroundSourceRenderNode = null;
            this.glassBackgroundSourceFrostedRenderNode = null;
            this.glassBackgroundDrawableFactory = createGlassFactory(this.navbarContentSourceWallpaper);
            this.glassBackgroundDrawableFactoryFrosted = createGlassFactory(this.navbarContentSourceWallpaper);
        }
        this.savedScrollPosition = -1;
        this.tmpViewRectF = new RectF();
        this.chatActivity = chatActivity;
        this.currentChat = chat;
        this.currentUser = user;
        this.currentMessageObject = messageObject;
        this.currentEncryptedChat = encryptedChat;
        this.topicId = topicId;
        this.mode = mode;
        this.theme = themeDelegate;
    }

    public void alertUserOpenError(MessageObject messageObject) {
        if (getParentActivity() == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.AppName));
        builder.setPositiveButton(LocaleController.getString(R.string.OK), null);
        if (messageObject.type == 3) {
            builder.setMessage(LocaleController.getString(R.string.NoPlayerInstalled));
        } else {
            builder.setMessage(LocaleController.formatString(R.string.NoHandleAppInstalled, messageObject.getDocument().mime_type));
        }
        showDialog(builder.create());
    }

    private void attachLoadedReply(MessageObject messageObject, MessageObject messageObject2) {
        TLRPC.Message message;
        TLRPC.MessageReplyHeader messageReplyHeader;
        if (messageObject == null || (message = messageObject.messageOwner) == null || (messageReplyHeader = message.reply_to) == null || messageObject2 == null) {
            return;
        }
        TLRPC.Message message2 = messageObject2.messageOwner;
        message.replyMessage = message2;
        if (messageReplyHeader.reply_to_peer_id == null) {
            messageReplyHeader.reply_to_peer_id = message2.peer_id;
        }
        messageObject.replyMessageObject = messageObject2;
        messageObject.applyTimestampsHighlightForReplyMsg();
    }

    private LongSparseArray<MessageObject> buildLoadedReplyIndex() {
        int realId;
        LongSparseArray<MessageObject> longSparseArray = new LongSparseArray<>();
        ArrayList<MessageObject> arrayList = this.messages;
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            MessageObject messageObject = arrayList.get(i);
            i++;
            MessageObject messageObject2 = messageObject;
            if (messageObject2 != null && messageObject2.messageOwner != null && messageObject2.contentType != ChatItemType.ACTION && !messageObject2.isDateObject && (realId = messageObject2.getRealId()) > 0) {
                longSparseArray.put(realId, messageObject2);
            }
        }
        return longSparseArray;
    }
    public void checkInsets() {
        this.chatListView.setPadding(0, this.recommendedAdditionalSizeY + AndroidUtilities.statusBarHeight + ActionBar.getCurrentActionBarHeight() + AndroidUtilities.dp(4.0f), 0, this.recommendedAdditionalSizeY + ((int) this.windowInsetsStateHolder.getAnimatedMaxBottomInset()));
        updatePagedownButtonPosition();
    }
    public void checkScrollForLoad(boolean z) {
        int iFindLastVisibleItemPosition;
        LinearLayoutManager linearLayoutManager = this.chatLayoutManager;
        if (linearLayoutManager == null || this.paused || (iFindLastVisibleItemPosition = linearLayoutManager.findLastVisibleItemPosition()) == -1) {
            return;
        }
        if (iFindLastVisibleItemPosition < this.chatLayoutManager.getItemCount() - (z ? 25 : 5) || this.loading || this.endReached || this.scrollingToHighlight) {
            return;
        }
        loadMessages(false);
    }
    public void closeMenu() {
        ActionBarPopupWindow actionBarPopupWindow = this.scrimPopupWindow;
        if (actionBarPopupWindow != null) {
            actionBarPopupWindow.dismiss();
        }
        dimBehindView(null, false);
    }

    /* JADX WARN: Code duplicated, block: B:26:0x004b A[PHI: r1
      0x004b: PHI (r1v3 androidx.collection.LongSparseArray<org.telegram.messenger.MessageObject>) = 
      (r1v1 androidx.collection.LongSparseArray<org.telegram.messenger.MessageObject>)
      (r1v4 androidx.collection.LongSparseArray<org.telegram.messenger.MessageObject>)
     binds: [B:18:0x0034, B:24:0x0045] A[DONT_GENERATE, DONT_INLINE]] */
    private ArrayList<MessageObject> collectMissingReplies(int i) {
        TLRPC.Message message;
        ArrayList<MessageObject> arrayList = new ArrayList<>();
        LongSparseArray<MessageObject> longSparseArrayBuildLoadedReplyIndex = null;
        while (i < this.messages.size()) {
            MessageObject messageObject = this.messages.get(i);
            if (messageObject != null && (message = messageObject.messageOwner) != null && message.reply_to != null && !messageObject.isReplyToStory() && !hasResolvedReply(messageObject)) {
                if (messageObject.messageOwner.reply_to.reply_to_peer_id != null) {
                    arrayList.add(messageObject);
                } else {
                    if (this.mode != 2 && longSparseArrayBuildLoadedReplyIndex == null) {
                        longSparseArrayBuildLoadedReplyIndex = buildLoadedReplyIndex();
                    }
                    MessageObject messageObjectFindLoadedReply = findLoadedReply(longSparseArrayBuildLoadedReplyIndex, messageObject);
                    if (messageObjectFindLoadedReply != null) {
                        attachLoadedReply(messageObject, messageObjectFindLoadedReply);
                    } else {
                        arrayList.add(messageObject);
                    }
                }
            }
            i++;
        }
        return arrayList;
    }

    private void createActionMode() {
        if (this.selectedMessagesCountTextView != null || getContext() == null) {
            return;
        }
        ActionBarMenu actionBarMenuCreateActionMode = this.actionBar.createActionMode();
        LayoutTransition layoutTransition = new LayoutTransition();
        layoutTransition.setDuration(380L);
        CubicBezierInterpolator cubicBezierInterpolator = CubicBezierInterpolator.EASE_OUT_QUINT;
        layoutTransition.setInterpolator(2, cubicBezierInterpolator);
        layoutTransition.setInterpolator(0, cubicBezierInterpolator);
        layoutTransition.setInterpolator(4, cubicBezierInterpolator);
        layoutTransition.setInterpolator(1, cubicBezierInterpolator);
        layoutTransition.setInterpolator(3, cubicBezierInterpolator);
        layoutTransition.addTransitionListener(new AnonymousClass2(actionBarMenuCreateActionMode));
        actionBarMenuCreateActionMode.setLayoutTransition(layoutTransition);
        AnimatedTextView animatedTextView = new AnimatedTextView(actionBarMenuCreateActionMode.getContext(), true, true, true);
        this.selectedMessagesCountTextView = animatedTextView;
        animatedTextView.setTextSize(AndroidUtilities.dp(18.0f));
        this.selectedMessagesCountTextView.setTypeface(AndroidUtilities.bold());
        this.selectedMessagesCountTextView.setTextColor(getThemedColor(Theme.key_actionBarActionModeDefaultIcon));
        this.selectedMessagesCountTextView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return OSourceMessageHistory.$r8$lambda$n6k4uvA2_7wlfeIkBGgg0jwrw9Q(view, motionEvent);
            }
        });
        this.selectedMessagesCountTextView.setEllipsizeByGradient(true);
        this.selectedMessagesCountTextView.setRightPadding(AndroidUtilities.dp(8.0f));
        this.selectedMessagesCountTextView.getDrawable().setOverrideFullWidth(AndroidUtilities.dp(300.0f));
        actionBarMenuCreateActionMode.addView(this.selectedMessagesCountTextView, LayoutHelper.createLinear(0, -1, 1.0f, 85, 0, 5, 0));
        ActionBar actionBar = this.actionBar;
        Objects.requireNonNull(actionBar);
        actionBarMenuCreateActionMode.setOnLayoutListener(new OSourceMessageHistory$$ExternalSyntheticLambda12(actionBar));
        this.actionModeViews.add(actionBarMenuCreateActionMode.addItemWithWidth(21, R.drawable.msg_forward, AndroidUtilities.dp(48.0f), LocaleController.getString(R.string.Forward)));
        this.actionModeViews.add(actionBarMenuCreateActionMode.addItemWithWidth(19, R.drawable.msg_delete, AndroidUtilities.dp(48.0f), LocaleController.getString(R.string.Delete)));
    }
    public boolean createMenu(View view) {
        return createMenu(view, 0.0f, 0.0f);
    }

    private boolean createMenu(final View view, final float f, final float f2) {
        MessageObject messageObject;
        if (view instanceof ChatMessageCell) {
            messageObject = ((ChatMessageCell) view).getMessageObject();
        } else {
            messageObject = view instanceof ChatActionCell ? ((ChatActionCell) view).getMessageObject() : null;
        }
        if (messageObject == null || messageObject.type == 10) {
            return false;
        }
        int messageType = getMessageType(messageObject);
        this.selectedObject = messageObject;
        if (getParentActivity() == null) {
            return false;
        }
        if (this.scrimPopupWindow != null) {
            closeMenu();
            return false;
        }
        final ArrayList arrayList = new ArrayList();
        final ArrayList arrayList2 = new ArrayList();
        final ArrayList arrayList3 = new ArrayList();
        if (this.chatActivity.canSendMessage()) {
            arrayList.add(LocaleController.getString(R.string.Reply));
            arrayList2.add(20);
            arrayList3.add(Integer.valueOf(R.drawable.menu_reply));
        }
        arrayList.add(LocaleController.getString(R.string.Forward));
        arrayList2.add(21);
        arrayList3.add(Integer.valueOf(R.drawable.msg_forward));
        MessageObject messageObject2 = this.selectedObject;
        if (messageObject2.type == 0 || messageObject2.caption != null) {
            arrayList.add(LocaleController.getString(R.string.Copy));
            arrayList3.add(Integer.valueOf(R.drawable.msg_copy));
            arrayList2.add(3);
        }
        if (messageType == 3) {
            TLRPC.MessageMedia messageMedia = this.selectedObject.messageOwner.media;
            if ((messageMedia instanceof TLRPC.TL_messageMediaWebPage) && MessageObject.isNewGifDocument(messageMedia.webpage.document)) {
                arrayList.add(LocaleController.getString(R.string.SaveToGIFs));
                arrayList3.add(Integer.valueOf(R.drawable.msg_gif));
                arrayList2.add(11);
            }
        } else if (messageType == 4) {
            if (this.selectedObject.isVideo()) {
                arrayList.add(LocaleController.getString(R.string.SaveToGallery));
                arrayList3.add(Integer.valueOf(R.drawable.msg_gallery));
                arrayList2.add(4);
                arrayList.add(LocaleController.getString(R.string.ShareFile));
                arrayList3.add(Integer.valueOf(R.drawable.msg_share));
                arrayList2.add(6);
            } else if (this.selectedObject.isMusic()) {
                arrayList.add(LocaleController.getString(R.string.SaveToMusic));
                arrayList3.add(Integer.valueOf(R.drawable.msg_download));
                arrayList2.add(10);
                arrayList.add(LocaleController.getString(R.string.ShareFile));
                arrayList3.add(Integer.valueOf(R.drawable.msg_share));
                arrayList2.add(6);
            } else if (this.selectedObject.getDocument() != null) {
                if (MessageObject.isNewGifDocument(this.selectedObject.getDocument())) {
                    arrayList.add(LocaleController.getString(R.string.SaveToGIFs));
                    arrayList3.add(Integer.valueOf(R.drawable.msg_gif));
                    arrayList2.add(11);
                }
                arrayList.add(LocaleController.getString(R.string.SaveToDownloads));
                arrayList3.add(Integer.valueOf(R.drawable.msg_download));
                arrayList2.add(10);
                arrayList.add(LocaleController.getString(R.string.ShareFile));
                arrayList3.add(Integer.valueOf(R.drawable.msg_share));
                arrayList2.add(6);
            } else {
                arrayList.add(LocaleController.getString(R.string.SaveToGallery));
                arrayList3.add(Integer.valueOf(R.drawable.msg_gallery));
                arrayList2.add(4);
            }
        } else if (messageType == 5) {
            arrayList.add(LocaleController.getString(R.string.ApplyLocalizationFile));
            arrayList3.add(Integer.valueOf(R.drawable.msg_language));
            arrayList2.add(5);
            arrayList.add(LocaleController.getString(R.string.SaveToDownloads));
            arrayList3.add(Integer.valueOf(R.drawable.msg_download));
            arrayList2.add(10);
            arrayList.add(LocaleController.getString(R.string.ShareFile));
            arrayList3.add(Integer.valueOf(R.drawable.msg_share));
            arrayList2.add(6);
        } else if (messageType == 10) {
            arrayList.add(LocaleController.getString(R.string.ApplyThemeFile));
            arrayList3.add(Integer.valueOf(R.drawable.msg_theme));
            arrayList2.add(5);
            arrayList.add(LocaleController.getString(R.string.SaveToDownloads));
            arrayList3.add(Integer.valueOf(R.drawable.msg_download));
            arrayList2.add(10);
            arrayList.add(LocaleController.getString(R.string.ShareFile));
            arrayList3.add(Integer.valueOf(R.drawable.msg_share));
            arrayList2.add(6);
        } else if (messageType == 6) {
            arrayList.add(LocaleController.getString(R.string.SaveToGallery));
            arrayList3.add(Integer.valueOf(R.drawable.msg_gallery));
            arrayList2.add(7);
            arrayList.add(LocaleController.getString(R.string.SaveToDownloads));
            arrayList3.add(Integer.valueOf(R.drawable.msg_download));
            arrayList2.add(10);
            arrayList.add(LocaleController.getString(R.string.ShareFile));
            arrayList3.add(Integer.valueOf(R.drawable.msg_share));
            arrayList2.add(6);
        } else if (messageType == 7) {
            if (this.selectedObject.isMask()) {
                arrayList.add(LocaleController.getString(R.string.AddToMasks));
            } else {
                arrayList.add(LocaleController.getString(R.string.AddToStickers));
            }
            arrayList3.add(Integer.valueOf(R.drawable.msg_sticker));
            arrayList2.add(9);
        } else if (messageType == 8) {
            long j = this.selectedObject.messageOwner.media.user_id;
            TLGen_User user = j != 0 ? MessagesController.getInstance(this.currentAccount).getUser(Long.valueOf(j)) : null;
            if (user != null && user.id != UserConfig.getInstance(this.currentAccount).getClientUserId() && ContactsController.getInstance(this.currentAccount).contactsDict.get(Long.valueOf(user.id)) == null) {
                arrayList.add(LocaleController.getString(R.string.AddContactTitle));
                arrayList3.add(Integer.valueOf(R.drawable.msg_addcontact));
                arrayList2.add(15);
            }
            if (!TextUtils.isEmpty(this.selectedObject.messageOwner.media.phone_number)) {
                arrayList.add(LocaleController.getString(R.string.Copy));
                arrayList3.add(Integer.valueOf(R.drawable.msg_copy));
                arrayList2.add(16);
                arrayList.add(LocaleController.getString(R.string.Call));
                arrayList3.add(Integer.valueOf(R.drawable.msg_calls));
                arrayList2.add(17);
            }
        }
        if (this.mode == 2) {
            MessageObject messageObject3 = this.selectedObject;
            if (messageObject3.messageOwner != null && ((messageObject3.isEdited() || this.selectedObject.messageOwner.edit_date != 0) && getOSourceMessagesController().hasAnyRevisions(getDialogId(), this.selectedObject.messageOwner.id))) {
                arrayList.add(LocaleController.getString(R.string.EditsHistoryMenuText));
                arrayList2.add(133801);
                arrayList3.add(Integer.valueOf(R.drawable.msg_log));
            }
            arrayList.add(LocaleController.getString(R.string.ShowInChat));
            arrayList2.add(18);
            arrayList3.add(Integer.valueOf(R.drawable.msg_view_file));
            arrayList.add(LocaleController.getString(R.string.Delete));
            arrayList2.add(19);
            arrayList3.add(Integer.valueOf(R.drawable.msg_delete));
        }
        arrayList.add(LocaleController.getString(R.string.Details));
        arrayList2.add(Integer.valueOf(204));
        arrayList3.add(Integer.valueOf(R.drawable.msg_info));
        new Runnable() {
            @Override
            public final void run() {
                OSourceMessageHistory.this.onCreateMenu17(arrayList2, arrayList, arrayList3, view, f, f2);
            }
        }.run();
        return true;
    }

    private MessageObject createMessageObjectForEdited(OSourceMessageBase osourceMessageBase) {
        TLRPC.TL_message tL_message = new TLRPC.TL_message();
        getOSourceMapper().map(osourceMessageBase, tL_message);
        getOSourceMapper().mapMedia(osourceMessageBase, tL_message);
        tL_message.date = osourceMessageBase.entityCreateDate;
        tL_message.edit_hide = this.mode == 1;
        if (osourceMessageBase.documentType == 3 && Objects.equals(osourceMessageBase.mediaPath, FileLoader.getInstance(this.currentAccount).getPathToMessage(this.currentMessageObject.messageOwner).getAbsolutePath())) {
            tL_message.media.document = this.currentMessageObject.messageOwner.media.document;
        }
        TLRPC.Message message = this.currentMessageObject.messageOwner;
        TLRPC.MessageReplyHeader messageReplyHeader = message.reply_to;
        if (messageReplyHeader != null) {
            tL_message.replyMessage = message.replyMessage;
            tL_message.reply_to = messageReplyHeader;
        }
        int i = osourceMessageBase.messageId;
        tL_message.id = i;
        tL_message.local_id = i;
        MessageObject messageObject = new MessageObject(getCurrentAccount(), tL_message, false, true);
        messageObject.updateTranslation();
        return messageObject;
    }
    public TextureView createTextureView(boolean z) {
        if (this.parentLayout == null) {
            return null;
        }
        if (this.roundVideoContainer == null) {
            FrameLayout frameLayout = new FrameLayout(getParentActivity()) {
                @Override
                public void setTranslationY(float f) {
                    super.setTranslationY(f);
                    OSourceMessageHistory.this.contentView.invalidate();
                }
            };
            this.roundVideoContainer = frameLayout;
            frameLayout.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, AndroidUtilities.roundPlayingMessageSize(false, false), AndroidUtilities.roundPlayingMessageSize(false, false));
                }
            });
            this.roundVideoContainer.setClipToOutline(true);
            this.roundVideoContainer.setWillNotDraw(false);
            AspectRatioFrameLayout aspectRatioFrameLayout = new AspectRatioFrameLayout(getParentActivity());
            this.aspectRatioFrameLayout = aspectRatioFrameLayout;
            aspectRatioFrameLayout.setBackgroundColor(0);
            if (z) {
                this.roundVideoContainer.addView(this.aspectRatioFrameLayout, LayoutHelper.createFrame(-1, -1, 17));
            }
            TextureView textureView = new TextureView(getParentActivity());
            this.videoTextureView = textureView;
            textureView.setOpaque(false);
            this.aspectRatioFrameLayout.addView(this.videoTextureView, LayoutHelper.createFrame(-1, -1.0f));
        }
        if (this.roundVideoContainer.getParent() == null) {
            this.contentView.addView(this.roundVideoContainer, 1, new FrameLayout.LayoutParams(AndroidUtilities.roundPlayingMessageSize(false, false), AndroidUtilities.roundPlayingMessageSize(false, false)));
        }
        this.aspectRatioFrameLayout.setDrawingReady(false);
        return this.videoTextureView;
    }
    public void deleteSelectedMessages() {
        ArrayList<Long> selectedKeysSorted = getSelectedKeysSorted();
        if (selectedKeysSorted.isEmpty()) {
            return;
        }
        int i = 0;
        if (this.mode == 2) {
            MessageDeleteWrapper messageDeleteWrapperWrapDelete = getOSourceMessagesController().wrapDelete();
            int size = selectedKeysSorted.size();
            while (i < size) {
                Long l = selectedKeysSorted.get(i);
                i++;
                messageDeleteWrapperWrapDelete.deleteMessage(getDialogId(), l.intValue());
            }
            messageDeleteWrapperWrapDelete.commit();
        } else {
            int size2 = selectedKeysSorted.size();
            while (i < size2) {
                Long l2 = selectedKeysSorted.get(i);
                i++;
                getOSourceMessagesController().deleteRevision(getDialogId(), l2.longValue());
            }
        }
        hideActionMode();
        loadMessages(true);
    }
    public void dimBehindView(View view, final boolean z) {
        if (z) {
            this.scrimView = view;
        }
        this.contentView.invalidate();
        this.chatListView.invalidate();
        AnimatorSet animatorSet = this.scrimAnimatorSet;
        if (animatorSet != null) {
            animatorSet.removeAllListeners();
            this.scrimAnimatorSet.cancel();
        }
        float f = z ? 0.2f : 0.0f;
        this.scrimAnimatorSet = new AnimatorSet();
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(this.scrimPaintAlpha, f);
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                OSourceMessageHistory.this.onDimBehindView12(valueAnimator);
            }
        });
        ChatActivitySideControlsButtonsLayout chatActivitySideControlsButtonsLayout = this.searchButtonLayout;
        if (chatActivitySideControlsButtonsLayout != null) {
            this.scrimAnimatorSet.playTogether(valueAnimatorOfFloat, ObjectAnimator.ofFloat(chatActivitySideControlsButtonsLayout, View.ALPHA, z ? 0.0f : 1.0f));
        } else {
            this.scrimAnimatorSet.playTogether(valueAnimatorOfFloat);
        }
        this.scrimAnimatorSet.setInterpolator(CubicBezierInterpolator.DEFAULT);
        this.scrimAnimatorSet.setDuration(z ? 150L : 220L);
        this.scrimAnimatorSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animator) {
                if (z) {
                    return;
                }
                OSourceMessageHistory.this.scrimView = null;
                OSourceMessageHistory.this.contentView.invalidate();
                OSourceMessageHistory.this.chatListView.invalidate();
            }
        });
        this.scrimAnimatorSet.start();
    }
    public void drawRowSelectionBackground(Canvas canvas, ChatMessageCell chatMessageCell) {
        ChatActivityFragmentView chatActivityFragmentView;
        MessageBackgroundDrawable backgroundDrawable = chatMessageCell.getBackgroundDrawable();
        if (backgroundDrawable != null) {
            if (backgroundDrawable.isAnimationInProgress() || chatMessageCell.isDrawingSelectionBackground()) {
                ChatListRecyclerView chatListRecyclerView = this.chatListView;
                int measuredWidth = chatListRecyclerView == null ? chatMessageCell.getMeasuredWidth() : chatListRecyclerView.getMeasuredWidth();
                int top = chatMessageCell.getTop();
                int bottom = chatMessageCell.getBottom();
                if (!chatMessageCell.isHighlighted() && !chatMessageCell.isHighlightedAnimated()) {
                    int y = (int) chatMessageCell.getY();
                    int measuredHeight = chatMessageCell.getMeasuredHeight();
                    canvas.save();
                    int i = measuredHeight + y;
                    canvas.clipRect(0, y, measuredWidth, i);
                    Paint historyThemedPaint = getHistoryThemedPaint("paintChatMessageBackgroundSelected");
                    if (this.theme == null || Theme.getActiveTheme().isDark() || historyThemedPaint == null || this.contentView == null) {
                        backgroundDrawable.setCustomPaint(null);
                        backgroundDrawable.setColor(getThemedColor(Theme.key_chat_selectedBackground));
                    } else {
                        this.selectionFill.setPosition(measuredWidth, this.contentView.getBackgroundSizeY(), chatMessageCell.getX(), this.actionBar.getMeasuredHeight() - this.contentView.getBackgroundTranslationY());
                        backgroundDrawable.setCustomPaint(this.selectionFill.getPaint(ServiceType.MESSAGE_SELECTED, 1f));
                    }
                    backgroundDrawable.setBounds(0, y, measuredWidth, i);
                    backgroundDrawable.draw(canvas);
                    canvas.restore();
                    return;
                }
                canvas.save();
                if (chatMessageCell.getTranslationY() != 0.0f) {
                    canvas.translate(0.0f, chatMessageCell.getTranslationY());
                }
                Paint historyThemedPaint2 = getHistoryThemedPaint("paintChatMessageBackgroundSelected");
                if (Theme.getActiveTheme().isDark() || historyThemedPaint2 == null) {
                    if (this.rowHighlightPaint == null) {
                        this.rowHighlightPaint = new Paint(1);
                    }
                    historyThemedPaint2 = this.rowHighlightPaint;
                    historyThemedPaint2.setColor(getThemedColor(Theme.key_chat_selectedBackground));
                } else {
                    ChatActivity.ThemeDelegate themeDelegate = this.theme;
                    if (themeDelegate != null && (chatActivityFragmentView = this.contentView) != null) {
                        this.selectionFill.setPosition(measuredWidth, chatActivityFragmentView.getBackgroundSizeY(), chatMessageCell.getX(), this.actionBar.getMeasuredHeight() - this.contentView.getBackgroundTranslationY());
                        historyThemedPaint2 = this.selectionFill.getPaint(ServiceType.MESSAGE_SELECTED, 1f);
                    }
                }
                Paint paint = historyThemedPaint2;
                int alpha = paint.getAlpha();
                paint.setAlpha((int) (alpha * chatMessageCell.getHighlightAlpha() * chatMessageCell.getAlpha()));
                canvas.drawRect(0.0f, top, measuredWidth, bottom, paint);
                paint.setAlpha(alpha);
                canvas.restore();
            }
        }
    }

    private void fillMessagesCount() {
        if (this.mode != 2) {
            return;
        }
        Utilities.globalQueue.postRunnable(new Runnable() {
            @Override
            public final void run() {
                OSourceMessageHistory.this.onFillMessagesCount2();
            }
        });
    }

    private MessageObject findLoadedReply(LongSparseArray<MessageObject> longSparseArray, MessageObject messageObject) {
        int i;
        TLRPC.MessageReplyHeader messageReplyHeader = messageObject.messageOwner.reply_to;
        if (messageReplyHeader == null || messageReplyHeader.reply_to_peer_id != null || (i = messageReplyHeader.reply_to_msg_id) <= 0) {
            return null;
        }
        final MessageObject reply = this.mode == 2 ? this.messagesDict.get(i) : longSparseArray != null ? longSparseArray.get(i) : null;
        return reply == messageObject ? null : reply;
    }

    private void finishForwardSelection() {
        this.forwardingMessages.clear();
        if (isSelectionMode()) {
            hideActionMode();
        }
    }

    private TLGen_Chat getChatForHeader(long j) {
        TLGen_Chat chat = getMessagesController().getChat(Long.valueOf(j));
        if (chat != null) {
            return chat;
        }
        TLGen_Chat chat2 = getMessagesStorage().getChat(j);
        if (chat2 != null) {
            getMessagesController().putChat(chat2, true);
        }
        return chat2;
    }

    private String getDateKey(OSourceLoadedMessage osourceLoadedMessage) {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        gregorianCalendar.setTimeInMillis(((long) osourceLoadedMessage.dateKey) * 1000);
        int i = gregorianCalendar.get(6);
        return String.format("%d_%02d_%02d", Integer.valueOf(gregorianCalendar.get(1)), Integer.valueOf(gregorianCalendar.get(2)), Integer.valueOf(i));
    }

    private String getDateKey(MessageObject messageObject) {
        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        gregorianCalendar.setTimeInMillis(((long) messageObject.messageOwner.date) * 1000);
        int i = gregorianCalendar.get(6);
        return String.format("%d_%02d_%02d", Integer.valueOf(gregorianCalendar.get(1)), Integer.valueOf(gregorianCalendar.get(2)), Integer.valueOf(i));
    }
    public long getDialogId() {
        int i = this.mode;
        if (i == 1) {
            return this.currentMessageObject.messageOwner.dialog_id;
        }
        if (i != 2) {
            throw new IllegalStateException("Unknown mode");
        }
        TLRPC.EncryptedChat encryptedChat = this.currentEncryptedChat;
        if (encryptedChat != null) {
            return DialogObject.makeEncryptedDialogId(encryptedChat.id);
        }
        TLGen_Chat chat = this.currentChat;
        return chat != null ? -chat.id : this.currentUser.id;
    }
    public long getHistoryKey(MessageObject messageObject) {
        Long l = this.messageHistoryKeys.get(messageObject);
        return l == null ? messageObject.getId() : l.longValue();
    }

    private Paint getHistoryThemedPaint(String str) {
        ChatActivity.ThemeDelegate themeDelegate = this.theme;
        Paint paint = themeDelegate == null ? null : themeDelegate.getPaint(str);
        return paint != null ? paint : Theme.getThemePaint(str);
    }

    public MessageObject getMessageAtAdapterPosition(int i) {
        int i2;
        ChatActivityAdapter chatActivityAdapter = this.chatAdapter;
        if (chatActivityAdapter == null || i < chatActivityAdapter.messagesStartRow || i >= this.chatAdapter.messagesEndRow || (i2 = i - this.chatAdapter.messagesStartRow) < 0 || i2 >= this.messages.size()) {
            return null;
        }
        return this.messages.get(i2);
    }

    private int getMessageType(MessageObject messageObject) {
        int i;
        String str;
        if (messageObject == null || (i = messageObject.type) == 6) {
            return -1;
        }
        if (i == 10 || i == 11 || i == 16) {
            return messageObject.getId() == 0 ? -1 : 1;
        }
        if (messageObject.isVoice()) {
            return 2;
        }
        if (messageObject.isSticker() || messageObject.isAnimatedSticker()) {
            TLGen_InputStickerSet inputStickerSet = messageObject.getInputStickerSet();
            if (inputStickerSet instanceof TLGen_InputStickerSet_inputStickerSetID) {
                if (!MediaDataController.getInstance(this.currentAccount).isStickerPackInstalled(inputStickerSet.id)) {
                    return 7;
                }
            } else if ((inputStickerSet instanceof TLGen_InputStickerSet_inputStickerSetShortName) && !MediaDataController.getInstance(this.currentAccount).isStickerPackInstalled(inputStickerSet.short_name)) {
                return 7;
            }
        } else if ((!messageObject.isRoundVideo() || (messageObject.isRoundVideo() && BuildVars.DEBUG_VERSION)) && ((messageObject.messageOwner.media instanceof TLRPC.TL_messageMediaPhoto) || messageObject.getDocument() != null || messageObject.isMusic() || messageObject.isVideo())) {
            String str2 = messageObject.messageOwner.attachPath;
            boolean z = (str2 == null || str2.length() == 0 || !new File(messageObject.messageOwner.attachPath).exists()) ? false : true;
            if ((z || !getFileLoader().getPathToMessage(messageObject.messageOwner).exists()) ? z : true) {
                if (messageObject.getDocument() == null || (str = messageObject.getDocument().mime_type) == null) {
                    return 4;
                }
                if (messageObject.getDocumentName().toLowerCase().endsWith("attheme")) {
                    return 10;
                }
                if (str.endsWith("/xml")) {
                    return 5;
                }
                return (str.endsWith("/png") || str.endsWith("/jpg") || str.endsWith("/jpeg")) ? 6 : 4;
            }
        } else {
            if (messageObject.type == 12) {
                return 8;
            }
            if (messageObject.isMediaEmpty()) {
                return 3;
            }
        }
        return 2;
    }
    public int getScrollingOffsetForView(View view) {
        return (this.chatListView.getMeasuredHeight() - view.getBottom()) - this.chatListView.getPaddingBottom();
    }

    private ArrayList<Long> getSelectedKeysSorted() {
        ArrayList<Long> arrayList = new ArrayList<>();
        for (int i = 0; i < this.selectedMessages.size(); i++) {
            arrayList.add(Long.valueOf(this.selectedMessages.keyAt(i)));
        }
        Collections.sort(arrayList);
        return arrayList;
    }
    public ArrayList<MessageObject> getSelectedMessagesSorted() {
        ArrayList<MessageObject> arrayList = new ArrayList<>();
        ArrayList<Long> selectedKeysSorted = getSelectedKeysSorted();
        int size = selectedKeysSorted.size();
        int i = 0;
        while (i < size) {
            Long l = selectedKeysSorted.get(i);
            i++;
            MessageObject messageObject = this.selectedMessages.get(l.longValue());
            if (messageObject != null) {
                arrayList.add(messageObject);
            }
        }
        return arrayList;
    }

    private TLGen_User getUserForHeader(long j) {
        TLGen_User user = getMessagesController().getUser(Long.valueOf(j));
        if (user != null) {
            return user;
        }
        TLGen_User user2 = getMessagesStorage().getUser(j);
        if (user2 != null) {
            getMessagesController().putUser(user2, true);
        }
        return user2;
    }


    private boolean hasResolvedReply(MessageObject messageObject) {
        return (messageObject.replyMessageObject == null && messageObject.messageOwner.replyMessage == null) ? false : true;
    }
    public void hideActionMode() {
        this.selectionMode = false;
        OSourceMessageHistoryTextSelectionHelper osourceMessageHistoryTextSelectionHelper = this.textSelectionHelper;
        if (osourceMessageHistoryTextSelectionHelper != null) {
            osourceMessageHistoryTextSelectionHelper.clear(true);
        }
        ActionBar actionBar = this.actionBar;
        if (actionBar != null && actionBar.isActionModeShowed()) {
            this.actionBar.hideActionMode();
        }
        this.selectedMessages.clear();
        updateSelectionVisibleRows();
    }
    public void hideFloatingDateView(boolean z) {
        if (this.floatingDateView.getTag() == null || this.currentFloatingDateOnScreen) {
            return;
        }
        if (!this.scrollingFloatingDate || this.currentFloatingTopIsNotMessage) {
            this.floatingDateView.setTag(null);
            if (!z) {
                AnimatorSet animatorSet = this.floatingDateAnimation;
                if (animatorSet != null) {
                    animatorSet.cancel();
                    this.floatingDateAnimation = null;
                }
                this.floatingDateView.setAlpha(0.0f);
                return;
            }
            AnimatorSet animatorSet2 = new AnimatorSet();
            this.floatingDateAnimation = animatorSet2;
            animatorSet2.setDuration(150L);
            this.floatingDateAnimation.playTogether(ObjectAnimator.ofFloat(this.floatingDateView, "alpha", 0.0f));
            this.floatingDateAnimation.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animator) {
                    if (animator.equals(OSourceMessageHistory.this.floatingDateAnimation)) {
                        OSourceMessageHistory.this.floatingDateAnimation = null;
                    }
                }
            });
            this.floatingDateAnimation.setStartDelay(500L);
            this.floatingDateAnimation.start();
        }
    }
    public void highlightMessageOnScreen(int i) {
        ChatMessageCell chatMessageCell;
        MessageObject messageObject;
        for (int i2 = 0; i2 < this.chatListView.getChildCount(); i2++) {
            View childAt = this.chatListView.getChildAt(i2);
            if ((childAt instanceof ChatMessageCell) && (messageObject = (chatMessageCell = (ChatMessageCell) childAt).getMessageObject()) != null && messageObject.getId() == i) {
                chatMessageCell.setHighlighted(true);
                startMessageUnhighlight();
                return;
            }
        }
    }

    private void invalidateMergedVisibleBlurredPositionsAndSourcesImpl(int flags) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || this.scrollableViewNoiseSuppressor == null || this.contentView == null || this.chatListView == null) {
            return;
        }
        if (BitwiseUtils.hasFlag(flags, GlassEngine.FLAG_INVALIDATED_POSITIONS)) {
            final GlassPositionsArray positions = glassEngine.getAllVisibleDrawablesWithDisplayListPositionsMerged();
            positions.clip(0, this.chatListView.getY(), this.contentView.getWidth(), this.chatListView.getY() + this.chatListView.getHeight());
            this.scrollableViewNoiseSuppressor.setupRenderNodes(positions);
        }
        this.scrollableViewNoiseSuppressor.invalidateResultRenderNodes(this.contentView::drawList, this.contentView.getWidth(), this.contentView.getHeight());
    }
    public boolean isSelectableMessage(MessageObject messageObject) {
        return (messageObject == null || messageObject.isDateObject || messageObject.type == 10) ? false : true;
    }
    public boolean isSelectionMode() {
        return this.selectionMode;
    }

    private boolean isSelectionUiActive() {
        if (this.selectionMode || this.selectedMessages.size() > 0) {
            return true;
        }
        ActionBar actionBar = this.actionBar;
        return actionBar != null && actionBar.isActionModeShowed();
    }
    public boolean isTextSelectionActive() {
        OSourceMessageHistoryTextSelectionHelper osourceMessageHistoryTextSelectionHelper = this.textSelectionHelper;
        if (osourceMessageHistoryTextSelectionHelper != null) {
            return osourceMessageHistoryTextSelectionHelper.isTryingSelect() || this.textSelectionHelper.isInSelectionMode();
        }
        return false;
    }
    public void onCreateMenu13(int i, ArrayList arrayList, Integer num, ActionBarPopupWindow.ActionBarPopupWindowLayout actionBarPopupWindowLayout, ActionBarMenuSubItem actionBarMenuSubItem, View view) {
        if (this.selectedObject == null || i >= arrayList.size()) {
            return;
        }
        processSelectedOption(num.intValue(), arrayList, actionBarPopupWindowLayout, actionBarMenuSubItem);
    }
    public void onCreateMenu14(ActionBarPopupWindow.ActionBarPopupWindowLayout actionBarPopupWindowLayout, int i, View view) {
        if (this.selectedObject == null || getParentActivity() == null) {
            return;
        }
        actionBarPopupWindowLayout.getSwipeBack().openForeground(i);
    }
    public void onCreateMenu15(ArrayList arrayList, View view) {
        EmojiPacksAlert emojiPacksAlert = new EmojiPacksAlert(this, getParentActivity(), this.theme, arrayList);
        closeMenu();
        showDialog(emojiPacksAlert);
    }
    public void onCreateMenu16(View view) {
        closeMenu();
    }
    public void onCreateMenu17(ArrayList arrayList, ArrayList arrayList2, ArrayList arrayList3, View view, float f, float f2) {
        int i;
        int y;
        int i2;
        final OSourceMessageHistory osourceMessageHistory = this;
        final ArrayList arrayList4 = arrayList;
        if (arrayList4.isEmpty()) {
            return;
        }
        final ActionBarPopupWindow.ActionBarPopupWindowLayout actionBarPopupWindowLayout2 = new ActionBarPopupWindow.ActionBarPopupWindowLayout(osourceMessageHistory.getParentActivity(), R.drawable.popup_fixed_alert, osourceMessageHistory.theme, 1);
        float f3 = 200.0f;
        actionBarPopupWindowLayout2.setMinimumWidth(AndroidUtilities.dp(200.0f));
        Rect rect = new Rect();
        osourceMessageHistory.getParentActivity().getResources().getDrawable(R.drawable.popup_fixed_alert).mutate().getPadding(rect);
        actionBarPopupWindowLayout2.setBackgroundColor(osourceMessageHistory.getThemedColor(Theme.key_actionBarDefaultSubmenuBackground));
        boolean zIsEnabled = GlassMenuHelper.isEnabled(osourceMessageHistory.currentAccount, osourceMessageHistory.theme);
        int iSeparatorColor = GlassMenuHelper.separatorColor(zIsEnabled, osourceMessageHistory.theme);
        if (zIsEnabled) {
            GlassMenuHelper.applyToPopup(osourceMessageHistory.scrimBlur3Factory, osourceMessageHistory.theme, actionBarPopupWindowLayout2);
        }
        int size = arrayList2.size();
        for (int index = 0; index < size; index++) {
            final int i3 = index;
            if (arrayList4.get(i3) == null) {
                actionBarPopupWindowLayout2.addView((View) new ActionBarPopupWindow.GapView(osourceMessageHistory.getContext(), osourceMessageHistory.theme), LayoutHelper.createLinear(-1, 8));
                i2 = i3;
            } else {
                final ActionBarMenuSubItem actionBarMenuSubItem = new ActionBarMenuSubItem(osourceMessageHistory.getParentActivity(), i3 == 0, i3 == size + (-1), osourceMessageHistory.theme);
                actionBarMenuSubItem.setMinimumWidth(AndroidUtilities.dp(f3));
                actionBarMenuSubItem.setTextAndIcon((CharSequence) arrayList2.get(i3), ((Integer) arrayList3.get(i3)).intValue());
                final Integer num = (Integer) arrayList4.get(i3);
                actionBarPopupWindowLayout2.addView(actionBarMenuSubItem);
                View.OnClickListener onClickListener = new View.OnClickListener() {
                    @Override
                    public final void onClick(View view2) {
                        OSourceMessageHistory.this.onCreateMenu13(i3, arrayList4, num, actionBarPopupWindowLayout2, actionBarMenuSubItem, view2);
                    }
                };
                i2 = i3;
                actionBarMenuSubItem.setOnClickListener(onClickListener);
                if (num.intValue() == 204) {
                    final int iAddViewToSwipeBack = actionBarPopupWindowLayout2.addViewToSwipeBack(new MessageDetailsPopupWrapper(this, actionBarPopupWindowLayout2.getSwipeBack(), osourceMessageHistory.selectedObject, osourceMessageHistory.theme) {
                        @Override
                        public void copy(String str) {
                            if (AndroidUtilities.addToClipboard(str)) {
                                BulletinFactory.of(OSourceMessageHistory.this).createCopyBulletin(LocaleController.getString(R.string.TextCopied)).show();
                            }
                        }
                    }.swipeBack);
                    actionBarMenuSubItem.setRightIcon(R.drawable.msg_arrowright);
                    actionBarMenuSubItem.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public final void onClick(View view2) {
                            OSourceMessageHistory.this.onCreateMenu14(actionBarPopupWindowLayout2, iAddViewToSwipeBack, view2);
                        }
                    });
                }
            }
        }
        ActionBarPopupWindow.ActionBarPopupWindowLayout actionBarPopupWindowLayout3 = actionBarPopupWindowLayout2;
        MessageObject messageObject = osourceMessageHistory.selectedObject;
        if (messageObject.contentType == ChatItemType.MESSAGE) {
            CharSequence charSequence = messageObject.messageText;
            AnimatedEmojiSpan[] animatedEmojiSpanArr = charSequence instanceof Spanned ? (AnimatedEmojiSpan[]) ((Spanned) charSequence).getSpans(0, charSequence.length(), AnimatedEmojiSpan.class) : null;
            CharSequence charSequence2 = osourceMessageHistory.selectedObject.caption;
            AnimatedEmojiSpan[] animatedEmojiSpanArr2 = charSequence2 instanceof Spanned ? (AnimatedEmojiSpan[]) ((Spanned) charSequence2).getSpans(0, charSequence2.length(), AnimatedEmojiSpan.class) : null;
            int length = (animatedEmojiSpanArr == null ? 0 : animatedEmojiSpanArr.length) + (animatedEmojiSpanArr2 == null ? 0 : animatedEmojiSpanArr2.length);
            if (length > 0) {
                final ArrayList arrayList5 = new ArrayList();
                int length2 = animatedEmojiSpanArr == null ? 0 : animatedEmojiSpanArr.length;
                int i4 = 0;
                while (i4 < length) {
                    AnimatedEmojiSpan animatedEmojiSpan = i4 < length2 ? animatedEmojiSpanArr[i4] : animatedEmojiSpanArr2[i4 - length2];
                    if (animatedEmojiSpan != null && !animatedEmojiSpan.standard) {
                        TLRPC.Document documentFindDocument = animatedEmojiSpan.document;
                        if (documentFindDocument == null) {
                            documentFindDocument = AnimatedEmojiDrawable.findDocument(osourceMessageHistory.currentAccount, animatedEmojiSpan.documentId);
                        }
                        TLGen_InputStickerSet inputStickerSet = MessageObject.getInputStickerSet(documentFindDocument);
                        if (inputStickerSet != null) {
                            int i5 = 0;
                            while (true) {
                                if (i5 >= arrayList5.size()) {
                                    arrayList5.add(inputStickerSet);
                                    break;
                                } else if (((TLGen_InputStickerSet) arrayList5.get(i5)).id == inputStickerSet.id) {
                                    break;
                                } else {
                                    i5++;
                                }
                            }
                        }
                    } else {
                        length2 = length2;
                    }
                    i4++;
                    length2 = length2;
                }
                if (!arrayList5.isEmpty() && !getMessagesController().premiumFeaturesBlocked()) {
                    ActionBarPopupWindow.GapView gapView = new ActionBarPopupWindow.GapView(osourceMessageHistory.contentView.getContext(), osourceMessageHistory.theme);
                    gapView.setDividerVisible(false);
                    actionBarPopupWindowLayout3.addView((View) gapView, LayoutHelper.createLinear(-1, 8));
                    MessageContainsEmojiButton messageContainsEmojiButton = new MessageContainsEmojiButton(osourceMessageHistory.currentAccount, osourceMessageHistory.contentView.getContext(), osourceMessageHistory.theme, arrayList5, 0);
                    messageContainsEmojiButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public final void onClick(View view2) {
                            OSourceMessageHistory.this.onCreateMenu15(arrayList5, view2);
                        }
                    });
                    actionBarPopupWindowLayout3.addView((View) messageContainsEmojiButton, LayoutHelper.createLinear(-1, -2));
                    actionBarPopupWindowLayout3.precalculateHeight();
                }
            }
        }
        if (zIsEnabled) {
            GlassMenuHelper.applyToGaps(actionBarPopupWindowLayout3, iSeparatorColor);
        }
        if (actionBarPopupWindowLayout3.getSwipeBack() != null) {
            actionBarPopupWindowLayout3.getSwipeBack().setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view2) {
                    OSourceMessageHistory.this.onCreateMenu16(view2);
                }
            });
        }
        ChatScrimPopupContainerLayout chatScrimPopupContainerLayout = new ChatScrimPopupContainerLayout(osourceMessageHistory.contentView.getContext()) {
            @Override
            public boolean dispatchKeyEvent(KeyEvent keyEvent) {
                if (keyEvent.getKeyCode() == 4 && keyEvent.getRepeatCount() == 0) {
                    OSourceMessageHistory.this.closeMenu();
                }
                return super.dispatchKeyEvent(keyEvent);
            }

            @Override
            public boolean dispatchTouchEvent(MotionEvent motionEvent) {
                boolean zDispatchTouchEvent = super.dispatchTouchEvent(motionEvent);
                if (motionEvent.getAction() == 0 && !zDispatchTouchEvent) {
                    OSourceMessageHistory.this.closeMenu();
                }
                return zDispatchTouchEvent;
            }
        };
        chatScrimPopupContainerLayout.addView(actionBarPopupWindowLayout3, LayoutHelper.createLinearRelatively(-2.0f, -2.0f, 3, 0.0f, 0.0f, 0.0f, 0.0f));
        chatScrimPopupContainerLayout.setPopupWindowLayout(actionBarPopupWindowLayout3);
        int i6 = -2;
        ActionBarPopupWindow actionBarPopupWindow = new ActionBarPopupWindow(chatScrimPopupContainerLayout, i6, i6) {
            @Override
            public void dismiss() {
                super.dismiss();
                if (OSourceMessageHistory.this.scrimPopupWindow != this) {
                    return;
                }
                Bulletin.hideVisible();
                OSourceMessageHistory.this.scrimPopupWindow = null;
                OSourceMessageHistory.this.dimBehindView(null, false);
            }
        };
        osourceMessageHistory.scrimPopupWindow = actionBarPopupWindow;
        actionBarPopupWindow.setPauseNotifications(true);
        osourceMessageHistory.scrimPopupWindow.setDismissAnimationDuration(220);
        osourceMessageHistory.scrimPopupWindow.setOutsideTouchable(true);
        osourceMessageHistory.scrimPopupWindow.setClippingEnabled(true);
        osourceMessageHistory.scrimPopupWindow.setAnimationStyle(R.style.PopupContextAnimation);
        osourceMessageHistory.scrimPopupWindow.setFocusable(true);
        chatScrimPopupContainerLayout.measure(View.MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(1000.0f), Integer.MIN_VALUE), View.MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(1000.0f), Integer.MIN_VALUE));
        osourceMessageHistory.scrimPopupWindow.setInputMethodMode(2);
        osourceMessageHistory.scrimPopupWindow.setSoftInputMode(48);
        osourceMessageHistory.scrimPopupWindow.getContentView().setFocusableInTouchMode(true);
        actionBarPopupWindowLayout3.setFitItems(true);
        int left = (((view.getLeft() + ((int) f)) - chatScrimPopupContainerLayout.getMeasuredWidth()) + rect.left) - AndroidUtilities.dp(28.0f);
        if (left < AndroidUtilities.dp(6.0f)) {
            left = AndroidUtilities.dp(6.0f);
        } else if (left > (osourceMessageHistory.chatListView.getMeasuredWidth() - AndroidUtilities.dp(6.0f)) - chatScrimPopupContainerLayout.getMeasuredWidth()) {
            left = (osourceMessageHistory.chatListView.getMeasuredWidth() - AndroidUtilities.dp(6.0f)) - chatScrimPopupContainerLayout.getMeasuredWidth();
        }
        if (AndroidUtilities.isTablet()) {
            int[] iArr = new int[2];
            osourceMessageHistory.fragmentView.getLocationInWindow(iArr);
            i = 0;
            left += iArr[0];
        } else {
            i = 0;
        }
        int height = osourceMessageHistory.contentView.getHeight();
        int measuredHeight = chatScrimPopupContainerLayout.getMeasuredHeight() + AndroidUtilities.dp(48.0f);
        int iMeasureKeyboardHeight = osourceMessageHistory.contentView.measureKeyboardHeight();
        if (iMeasureKeyboardHeight > AndroidUtilities.dp(20.0f)) {
            height += iMeasureKeyboardHeight;
        }
        if (measuredHeight < height) {
            y = (int) (osourceMessageHistory.chatListView.getY() + view.getTop() + f2);
            if ((measuredHeight - rect.top) - rect.bottom > AndroidUtilities.dp(240.0f)) {
                y += AndroidUtilities.dp(240.0f) - measuredHeight;
            }
            if (y < osourceMessageHistory.chatListView.getY() + AndroidUtilities.dp(24.0f)) {
                y = (int) (osourceMessageHistory.chatListView.getY() + AndroidUtilities.dp(24.0f));
            } else {
                int i7 = height - measuredHeight;
                if (y > i7 - AndroidUtilities.dp(8.0f)) {
                    y = i7 - AndroidUtilities.dp(8.0f);
                }
            }
        } else {
            y = osourceMessageHistory.inBubbleMode ? i : AndroidUtilities.statusBarHeight;
        }
        chatScrimPopupContainerLayout.setMaxHeight(height - y);
        if (zIsEnabled) {
            GlassMenuHelper.captureBlur(osourceMessageHistory.scrimBlur3SourceBitmap, osourceMessageHistory.scrimBlur3Factory, osourceMessageHistory.fragmentView);
        }
        osourceMessageHistory.scrimPopupWindow.showAtLocation(osourceMessageHistory.chatListView, 51, left, y);
        osourceMessageHistory.dimBehindView(view, true);
    }
    public boolean onCreateView10(View view, int i, float f, float f2) {
        return !isTextSelectionActive() && startSelectionAtPosition(view, i, f, f2);
    }
    public void onCreateView11(int i, View view) {
        if (i == 1) {
            onPageDownClicked();
        }
    }
    public void onCreateView9(View view, int i, float f, float f2) {
        OSourceMessageHistoryTextSelectionHelper osourceMessageHistoryTextSelectionHelper = this.textSelectionHelper;
        if (osourceMessageHistoryTextSelectionHelper == null || !osourceMessageHistoryTextSelectionHelper.isInSelectionMode()) {
            OSourceMessageHistoryTextSelectionHelper osourceMessageHistoryTextSelectionHelper2 = this.textSelectionHelper;
            if (osourceMessageHistoryTextSelectionHelper2 != null) {
                osourceMessageHistoryTextSelectionHelper2.cancelTextSelectionRunnable();
            }
            if (isSelectionMode()) {
                processRowSelect(view, f, f2);
            } else {
                createMenu(view, f, f2);
            }
        }
    }
    public void onDidSelectDialogs18(ArrayList arrayList, CharSequence charSequence, boolean z, int i, int i2, ArrayList arrayList2, DialogsActivity dialogsActivity, HashMap map) {
        long j;
        finishForwardSelection();
        for (int i3 = 0; i3 < arrayList.size(); i3++) {
            long j2 = ((MessagesStorage.TopicKey) arrayList.get(i3)).dialogId;
            long jLongValue = map == null ? 0L : ((Long) map.get(Long.valueOf(j2))).longValue();
            if (TextUtils.isEmpty(charSequence)) {
                j = jLongValue;
            } else {
                j = jLongValue;
                SendMessagesHelper.SendMessageParams sendMessageParamsOf = SendMessagesHelper.SendMessageParams.of(charSequence.toString(), j2, null, null, null, true, null, null, null, z, i, i2, null, false);
                sendMessageParamsOf.payStars = j;
                getSendMessagesHelper().sendMessage(sendMessageParamsOf);
            }
            getSendMessagesHelper().sendMessage(arrayList2, j2, false, false, z, i, i2, null, -1, j, 0L, null);
        }
        dialogsActivity.finishFragment();
        showForwardedUndo(arrayList, arrayList2.size());
    }
    public void onDimBehindView12(ValueAnimator valueAnimator) {
        this.scrimPaintAlpha = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        ChatActivityFragmentView chatActivityFragmentView = this.contentView;
        if (chatActivityFragmentView != null) {
            chatActivityFragmentView.invalidate();
        }
    }
    public void onFillMessagesCount1(String str) {
        ChatAvatarContainer chatAvatarContainer = this.avatarContainer;
        if (chatAvatarContainer != null) {
            chatAvatarContainer.setSubtitle(str);
        }
    }
    public void onFillMessagesCount2() {
        final String pluralString = LocaleController.formatPluralString("messages", getOSourceMessagesController().getDeletedCount(getDialogId(), this.topicId.longValue(), this.searchQuery), new Object[0]);
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                OSourceMessageHistory.this.onFillMessagesCount1(pluralString);
            }
        });
    }
    public void onLoadMessages5() {
        saveScrollPosition(false);
        this.chatAdapter.notifyDataSetChanged();
    }
    public void onLoadMessages6(ArrayList arrayList) {
        this.chatListItemAnimator.setShouldAnimateEnterFromBottom(false);
        int size = this.messages.size();
        MessageObject messageObject = this.messages.isEmpty() ? null : this.messages.get(size - 1);
        int size2 = arrayList.size();
        boolean z = false;
        int i = 0;
        while (i < size2) {
            Object obj = arrayList.get(i);
            i++;
            OSourceLoadedMessage osourceLoadedMessage = (OSourceLoadedMessage) obj;
            if (this.messagesDict.indexOfKey(osourceLoadedMessage.key) < 0) {
                if (this.mode != 1) {
                    this.minEventId = Math.min(this.minEventId, osourceLoadedMessage.key);
                } else if (osourceLoadedMessage.dateKey < this.minRevisionDate || (osourceLoadedMessage.dateKey == this.minRevisionDate && osourceLoadedMessage.key < this.minRevisionFakeId)) {
                    this.minRevisionDate = osourceLoadedMessage.dateKey;
                    this.minRevisionFakeId = osourceLoadedMessage.key;
                }
                if (osourceLoadedMessage.messageObject.contentType != ChatItemType.HIDDEN) {
                    this.messagesDict.put(osourceLoadedMessage.key, osourceLoadedMessage.messageObject);
                    this.messageHistoryKeys.put(osourceLoadedMessage.messageObject, Long.valueOf(osourceLoadedMessage.key));
                    String dateKey = getDateKey(osourceLoadedMessage);
                    ArrayList<MessageObject> arrayList2 = this.messagesByDays.get(dateKey);
                    if (arrayList2 == null) {
                        arrayList2 = new ArrayList<>();
                        this.messagesByDays.put(dateKey, arrayList2);
                        TLRPC.TL_message tL_message = new TLRPC.TL_message();
                        tL_message.message = LocaleController.formatDateChat(osourceLoadedMessage.dateKey);
                        tL_message.id = 0;
                        tL_message.date = osourceLoadedMessage.dateKey;
                        MessageObject messageObject2 = new MessageObject(this.currentAccount, tL_message, false, false);
                        messageObject2.type = 10;
                        messageObject2.contentType = ChatItemType.ACTION;
                        messageObject2.isDateObject = true;
                        this.messages.add(osourceLoadedMessage.messageObject);
                        this.messages.add(messageObject2);
                    } else if (this.messages.isEmpty()) {
                        this.messages.add(osourceLoadedMessage.messageObject);
                    } else {
                        ArrayList<MessageObject> arrayList3 = this.messages;
                        if (arrayList3.get(arrayList3.size() - 1).isDateObject) {
                            ArrayList<MessageObject> arrayList4 = this.messages;
                            MessageObject messageObject3 = arrayList4.get(arrayList4.size() - 1);
                            ArrayList<MessageObject> arrayList5 = this.messages;
                            arrayList5.remove(arrayList5.size() - 1);
                            this.messages.add(osourceLoadedMessage.messageObject);
                            this.messages.add(messageObject3);
                        } else {
                            this.messages.add(osourceLoadedMessage.messageObject);
                        }
                    }
                    arrayList2.add(osourceLoadedMessage.messageObject);
                }
                z = true;
            }
        }
        ArrayList<MessageObject> arrayListCollectMissingReplies = collectMissingReplies(size);
        if (!arrayListCollectMissingReplies.isEmpty()) {
            MediaDataController.getInstance(this.currentAccount).loadReplyMessagesForMessages(arrayListCollectMissingReplies, getDialogId(), 0, 0L, new Runnable() {
                @Override
                public final void run() {
                    OSourceMessageHistory.this.onLoadMessages5();
                }
            }, getClassGuid(), null);
        }
        int size3 = this.messages.size() - size;
        this.loading = false;
        if (!z) {
            this.endReached = true;
        }
        AndroidUtilities.updateViewVisibilityAnimated(this.progressView, false, 0.3f, true);
        this.chatListView.setEmptyView(this.emptyViewContainer);
        boolean z2 = this.chatAdapter.getItemCount() > size;
        if (messageObject != null) {
            int i2 = size - 1;
            if (this.messages.get(i2) != messageObject) {
                this.chatAdapter.notifyItemChanged(i2);
            }
        }
        if (size3 != 0) {
            this.chatAdapter.notifyItemRangeInserted(size, size3);
        }
        boolean z3 = this.endReached;
        if (z3 && z2) {
            this.chatAdapter.notifyItemRemoved(this.messages.size());
        } else if (!z3 && !z2) {
            this.chatAdapter.notifyItemInserted(this.messages.size());
        }
        if (z) {
            glassEngine.invalidate();
        }
    }
    public void onLoadMessages7(int i, long j, int i2) {
        final ArrayList<OSourceLoadedMessage> arrayListLoadEdits = this.mode == 1 ? loadEdits(i, j) : loadDeleted(i2);
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                OSourceMessageHistory.this.onLoadMessages6(arrayListLoadEdits);
            }
        });
    }
    public void onProcessSelectedOption19(ChatActivity chatActivity, int i) {
        finishFragment();
        chatActivity.scrollToMessageId(i, 0, true, 0, true, 0);
    }
    public void onProcessSelectedOption20(MessageObject messageObject, ChatActivity chatActivity) {
        finishFragment();
        messageObject.messageOwner.osourceDeleted = true;
        chatActivity.showFieldPanelForReply(messageObject);
    }
    public void onShowOpenUrlAlert22(String str, AlertDialog alertDialog, int i) {
        Browser.openUrl((Context) getParentActivity(), str, true);
    }
    public void onStartMessageUnhighlight21() {
        this.highlightMessageId = Integer.MAX_VALUE;
        for (int i = 0; i < this.chatListView.getChildCount(); i++) {
            View childAt = this.chatListView.getChildAt(i);
            if (childAt instanceof ChatMessageCell) {
                ((ChatMessageCell) childAt).setHighlighted(false);
            }
        }
        this.unselectRunnable = null;
    }

    private ArrayList<OSourceLoadedMessage> loadDeleted(int i) {
        final MessagesController messagesController = getMessagesController();
        MessagesStorage messagesStorage = getMessagesStorage();
        List<DeletedMessageFull> messagesForScroll = getOSourceMessagesController().getMessagesForScroll(getDialogId(), this.topicId.longValue(), this.searchQuery, i, 25);
        if (messagesForScroll.isEmpty()) {
            return new ArrayList<>();
        }
        LongSparseArray longSparseArray = new LongSparseArray();
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (DeletedMessageFull deletedMessageFull : messagesForScroll) {
            if (!OSourceHistoryHook.isEmpty(deletedMessageFull.message)) {
                TLRPC.TL_message map = OSourceHistoryHook.map(deletedMessageFull, this.currentAccount);
                MessagesStorage.addUsersAndChatsFromMessage(map, arrayList, arrayList2, null);
                longSparseArray.put(deletedMessageFull.message.messageId, map);
            }
        }
        OSourceHistoryHook.QuadroResult entities = OSourceHistoryHook.getEntities(messagesStorage, arrayList, arrayList2);
        Pair<LongSparseArray<TLGen_User>, LongSparseArray<TLGen_Chat>> dicts = entities.getDicts();
        final ArrayList<TLGen_User> users = entities.getUsers();
        final ArrayList<TLGen_Chat> chats = entities.getChats();
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                OSourceMessageHistory.m2604$r8$lambda$5Swa_snlgl0QGaqxz8qg4qSDOo(users, messagesController, chats);
            }
        });
        ArrayList<OSourceLoadedMessage> arrayList3 = new ArrayList<>();
        ArrayList arrayList4 = new ArrayList();
        for (int i2 = 0; i2 < longSparseArray.size(); i2++) {
            long jKeyAt = longSparseArray.keyAt(i2);
            MessageObject messageObject = new MessageObject(this.currentAccount, (TLRPC.Message) longSparseArray.get(jKeyAt), dicts.first, dicts.second, false, true);
            messageObject.updateTranslation();
            arrayList3.add(new OSourceLoadedMessage(messageObject, jKeyAt, messageObject.messageOwner.date));
            arrayList4.add(messageObject);
        }
        Collections.sort(arrayList3, new Comparator() {
            @Override
            public final int compare(Object obj, Object obj2) {
                return Long.compare(((OSourceMessageHistory.OSourceLoadedMessage) obj2).key, ((OSourceMessageHistory.OSourceLoadedMessage) obj).key);
            }
        });
        OSourceHistoryHook.fixReplies(this.currentAccount, arrayList4, null, getOSourceMessagesController(), entities.getDicts(), getMessagesStorage());
        return arrayList3;
    }

    private ArrayList<OSourceLoadedMessage> loadEdits(int i, long j) {
        ArrayList<OSourceLoadedMessage> arrayList = new ArrayList<>();
        for (EditedMessage editedMessage : getOSourceMessagesController().getRevisions(getDialogId(), this.currentMessageObject.getRealId(), i, j, 25)) {
            MessageObject messageObjectCreateMessageObjectForEdited = createMessageObjectForEdited(editedMessage);
            if (messageObjectCreateMessageObjectForEdited.contentType != ChatItemType.HIDDEN) {
                arrayList.add(new OSourceLoadedMessage(messageObjectCreateMessageObjectForEdited, editedMessage.fakeId, editedMessage.entityCreateDate));
            }
        }
        return arrayList;
    }
    public void loadMessages(boolean z) {
        final int i;
        final int i2;
        ChatActivityAdapter chatActivityAdapter;
        if (this.loading) {
            return;
        }
        this.loading = true;
        long j = LongCompanionObject.MAX_VALUE;
        if (z) {
            this.minEventId = LongCompanionObject.MAX_VALUE;
            this.minRevisionDate = Integer.MAX_VALUE;
            this.minRevisionFakeId = LongCompanionObject.MAX_VALUE;
            FrameLayout frameLayout = this.progressView;
            if (frameLayout != null) {
                AndroidUtilities.updateViewVisibilityAnimated(frameLayout, true, 0.3f, true);
                this.emptyViewContainer.setVisibility(4);
                this.chatListView.setEmptyView(null);
            }
            this.messagesDict.clear();
            this.messageHistoryKeys.clear();
            this.messages.clear();
            this.messagesByDays.clear();
            this.selectedMessages.clear();
            this.selectionMode = false;
            OSourceMessageHistoryTextSelectionHelper osourceMessageHistoryTextSelectionHelper = this.textSelectionHelper;
            if (osourceMessageHistoryTextSelectionHelper != null) {
                osourceMessageHistoryTextSelectionHelper.clear(true);
            }
            fillMessagesCount();
        }
        updateEmptyPlaceholder();
        if (z && (chatActivityAdapter = this.chatAdapter) != null) {
            chatActivityAdapter.notifyDataSetChanged();
        }
        if (z || this.messages.isEmpty()) {
            i = Integer.MAX_VALUE;
            i2 = Integer.MAX_VALUE;
        } else {
            int i3 = (int) this.minEventId;
            int i4 = this.minRevisionDate;
            j = this.minRevisionFakeId;
            i = i4;
            i2 = i3;
        }
        final long j2 = j;
        ChatUtils.utilsQueue.postRunnable(new Runnable() {
            @Override
            public final void run() {
                OSourceMessageHistory.this.onLoadMessages7(i, j2, i2);
            }
        });
    }

    private void onPageDownClicked() {
        if (this.chatListView == null || this.chatAdapter == null || this.messages.isEmpty()) {
            return;
        }
        this.pagedownHidden = true;
        updatePagedownButtonVisibility(true);
        this.chatScrollHelper.setScrollDirection(0);
        this.chatScrollHelper.scrollToPosition(0, 0, true, true);
    }
    public boolean openArticlePhoto(ChatMessageCell chatMessageCell, TL_iv.PageBlock pageBlock) {
        MessageObject messageObject;
        TLRPC.Message message;
        TLGen_RichMessage richMessage;
        if (chatMessageCell == null || pageBlock == null || getParentActivity() == null || (messageObject = chatMessageCell.getMessageObject()) == null || (message = messageObject.messageOwner) == null || messageObject.richLayout == null || (richMessage = message.rich_message) == null) {
            return false;
        }
        ArrayList arrayList = new ArrayList();
        messageObject.richLayout.collectMediaBlocks(arrayList);
        int iIndexOf = arrayList.indexOf(pageBlock);
        if (iIndexOf < 0) {
            return false;
        }
        PhotoViewer photoViewer = PhotoViewer.getInstance();
        photoViewer.setParentActivity(this);
        return photoViewer.openPhoto(iIndexOf, new ChatActivity.ChatArticlePageBlocksAdapter(richMessage, arrayList, messageObject), new ChatArticlePhotoViewerProvider(arrayList));
    }
    public void openForward(ArrayList<MessageObject> arrayList) {
        if (arrayList == null || arrayList.isEmpty()) {
            return;
        }
        this.forwardingMessages.clear();
        int size = arrayList.size();
        int i = 0;
        boolean z = false;
        int i2 = 0;
        while (i2 < size) {
            MessageObject messageObject = arrayList.get(i2);
            i2++;
            MessageObject messageObject2 = messageObject;
            messageObject2.messageOwner.osourceDeleted = true;
            this.forwardingMessages.add(messageObject2);
            if (messageObject2.isTodo()) {
                i = 3;
            } else if (messageObject2.isPoll()) {
                i = messageObject2.isPublicPoll() ? 2 : 1;
            }
            if (messageObject2.isInvoice()) {
                z = true;
            }
        }
        Bundle bundle = new Bundle();
        bundle.putBoolean("onlySelect", true);
        bundle.putInt("dialogsType", 3);
        bundle.putInt("messagesCount", this.forwardingMessages.size());
        bundle.putInt("hasPoll", i);
        if (ChatObject.isMonoForum(this.currentChat) && ChatObject.canManageMonoForum(this.currentAccount, this.currentChat)) {
            long j = this.currentChat.linked_monoforum_id;
            if (j != 0) {
                bundle.putLong("forward_into_channel", -j);
            }
        }
        bundle.putBoolean("hasInvoice", z);
        bundle.putBoolean("canSelectTopics", true);
        writeForwardParams(bundle);
        DialogsActivity dialogsActivity = new DialogsActivity(bundle);
        dialogsActivity.setDelegate(this);
        presentFragment(dialogsActivity, true);
    }

    private void positionRoundVideoTexture(ChatMessageCell chatMessageCell) {
        ImageReceiver photoImage = chatMessageCell.getPhotoImage();
        int iRoundPlayingMessageSize = AndroidUtilities.roundPlayingMessageSize(false, false);
        this.roundVideoContainer.setTranslationX(photoImage.getImageX() + chatMessageCell.getX());
        this.roundVideoContainer.setTranslationY((((chatMessageCell.getY() + chatMessageCell.getPaddingTop()) + photoImage.getImageY()) + this.chatListView.getY()) - this.roundVideoContainer.getTop());
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.roundVideoContainer.getLayoutParams();
        if (layoutParams.width != iRoundPlayingMessageSize || layoutParams.height != iRoundPlayingMessageSize) {
            layoutParams.height = iRoundPlayingMessageSize;
            layoutParams.width = iRoundPlayingMessageSize;
            this.aspectRatioFrameLayout.setResizeMode(0);
            this.roundVideoContainer.setLayoutParams(layoutParams);
        }
        float f = iRoundPlayingMessageSize;
        float f2 = ((AndroidUtilities.roundMessageInset * 2) + iRoundPlayingMessageSize) / f;
        float imageWidth = photoImage.getImageWidth() / f;
        this.roundVideoContainer.setPivotX(0.0f);
        this.roundVideoContainer.setPivotY(0.0f);
        this.roundVideoContainer.setScaleX(imageWidth);
        this.roundVideoContainer.setScaleY(imageWidth);
        this.videoTextureView.setScaleX(f2);
        this.videoTextureView.setScaleY(f2);
        this.fragmentView.invalidate();
        this.roundVideoContainer.invalidate();
    }
    public boolean processCellInteractionInSelectionMode(ChatMessageCell chatMessageCell, float f, float f2) {
        if (!isSelectionMode()) {
            return false;
        }
        OSourceMessageHistoryTextSelectionHelper osourceMessageHistoryTextSelectionHelper = this.textSelectionHelper;
        if (osourceMessageHistoryTextSelectionHelper != null && osourceMessageHistoryTextSelectionHelper.isInSelectionMode()) {
            return true;
        }
        processRowSelect(chatMessageCell, f, f2);
        return true;
    }
    public void processRowSelect(View view, float f, float f2) {
        MessageObject messageObject;
        OSourceMessageHistoryTextSelectionHelper osourceMessageHistoryTextSelectionHelper = this.textSelectionHelper;
        if (osourceMessageHistoryTextSelectionHelper != null) {
            osourceMessageHistoryTextSelectionHelper.cancelTextSelectionRunnable();
        }
        if (view instanceof ChatMessageCell) {
            ChatMessageCell chatMessageCell = (ChatMessageCell) view;
            messageObject = chatMessageCell.getMessageObject();
            chatMessageCell.setLastTouchCoords(f, f2);
        } else {
            messageObject = view instanceof ChatActionCell ? ((ChatActionCell) view).getMessageObject() : null;
        }
        toggleMessageSelection(messageObject);
    }

    private void processSelectedOption(int i, ArrayList<Integer> arrayList, ActionBarPopupWindow.ActionBarPopupWindowLayout actionBarPopupWindowLayout, ActionBarMenuSubItem actionBarMenuSubItem) {
        File file;
        final MessageObject messageObject = this.selectedObject;
        if (messageObject == null) {
            return;
        }
        if (i != 3) {
            int i2 = 0;
            if (i == 4) {
                String string = messageObject.messageOwner.attachPath;
                if (string != null && string.length() > 0 && !new File(string).exists()) {
                    string = null;
                }
                if (string == null || string.length() == 0) {
                    string = getFileLoader().getPathToMessage(this.selectedObject.messageOwner).toString();
                }
                int i3 = this.selectedObject.type;
                if (i3 == 3 || i3 == 1) {
                    if ((Build.VERSION.SDK_INT <= 28 || BuildVars.NO_SCOPED_STORAGE) && getParentActivity().checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != 0) {
                        getParentActivity().requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 4);
                        this.selectedObject = null;
                        return;
                    }
                    MediaController.saveFile(string, getParentActivity(), this.selectedObject.type == 3 ? 1 : 0, null, null);
                }
            } else if (i == 5) {
                String str = messageObject.messageOwner.attachPath;
                if (str == null || str.length() == 0) {
                    file = null;
                } else {
                    file = new File(this.selectedObject.messageOwner.attachPath);
                    if (!file.exists()) {
                        file = null;
                    }
                }
                if (file == null) {
                    File pathToMessage = getFileLoader().getPathToMessage(this.selectedObject.messageOwner);
                    if (pathToMessage.exists()) {
                        file = pathToMessage;
                    }
                }
                if (file != null) {
                    if (file.getName().toLowerCase().endsWith("attheme")) {
                        LinearLayoutManager linearLayoutManager = this.chatLayoutManager;
                        if (linearLayoutManager != null) {
                            int iFindFirstVisibleItemPosition = linearLayoutManager.findFirstVisibleItemPosition();
                            if (iFindFirstVisibleItemPosition > 0) {
                                this.scrollToPositionOnRecreate = iFindFirstVisibleItemPosition;
                                RecyclerListView.Holder holder = (RecyclerListView.Holder) this.chatListView.findViewHolderForAdapterPosition(iFindFirstVisibleItemPosition);
                                if (holder != null) {
                                    this.scrollToOffsetOnRecreate = getScrollingOffsetForView(holder.itemView);
                                } else {
                                    this.scrollToPositionOnRecreate = -1;
                                }
                            } else {
                                this.scrollToPositionOnRecreate = -1;
                            }
                        }
                        Theme.ThemeInfo themeInfoApplyThemeFile = Theme.applyThemeFile(file, this.selectedObject.getDocumentName(), null, true);
                        if (themeInfoApplyThemeFile != null) {
                            presentFragment(new ThemePreviewActivity(themeInfoApplyThemeFile));
                        } else {
                            this.scrollToPositionOnRecreate = -1;
                            if (getParentActivity() == null) {
                                this.selectedObject = null;
                                return;
                            }
                            AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                            builder.setTitle(LocaleController.getString(R.string.AppName));
                            builder.setMessage(LocaleController.getString(R.string.IncorrectTheme));
                            builder.setPositiveButton(LocaleController.getString(R.string.OK), null);
                            showDialog(builder.create());
                        }
                    } else if (LocaleController.getInstance().applyLanguageFile(file, this.currentAccount)) {
                        presentFragment(new LanguageSelectActivity());
                    } else {
                        if (getParentActivity() == null) {
                            this.selectedObject = null;
                            return;
                        }
                        AlertDialog.Builder builder2 = new AlertDialog.Builder(getParentActivity());
                        builder2.setTitle(LocaleController.getString(R.string.AppName));
                        builder2.setMessage(LocaleController.getString(R.string.IncorrectLocalization));
                        builder2.setPositiveButton(LocaleController.getString(R.string.OK), null);
                        showDialog(builder2.create());
                    }
                }
            } else if (i == 6) {
                String string2 = messageObject.messageOwner.attachPath;
                if (string2 != null && string2.length() > 0 && !new File(string2).exists()) {
                    string2 = null;
                }
                if (string2 == null || string2.length() == 0) {
                    string2 = getFileLoader().getPathToMessage(this.selectedObject.messageOwner).toString();
                }
                Intent intent = new Intent("android.intent.action.SEND");
                intent.setType(this.selectedObject.getDocument().mime_type);
                try {
                    intent.putExtra("android.intent.extra.STREAM", FileProvider.getUriForFile(getParentActivity(), ApplicationLoader.getApplicationId() + ".provider", new File(string2)));
                    intent.setFlags(1);
                } catch (Exception unused) {
                    intent.putExtra("android.intent.extra.STREAM", Uri.fromFile(new File(string2)));
                }
                try {
                    getParentActivity().startActivityForResult(Intent.createChooser(intent, LocaleController.getString(R.string.ShareFile)), MediaError.DetailedErrorCode.SEGMENT_UNKNOWN);
                } catch (Exception unused2) {
                }
            } else if (i == 7) {
                String string3 = messageObject.messageOwner.attachPath;
                if (string3 != null && string3.length() > 0 && !new File(string3).exists()) {
                    string3 = null;
                }
                if (string3 == null || string3.length() == 0) {
                    string3 = getFileLoader().getPathToMessage(this.selectedObject.messageOwner).toString();
                }
                if ((Build.VERSION.SDK_INT <= 28 || BuildVars.NO_SCOPED_STORAGE) && getParentActivity().checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != 0) {
                    getParentActivity().requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 4);
                    this.selectedObject = null;
                    return;
                }
                MediaController.saveFile(string3, getParentActivity(), 0, null, null);
            } else if (i != 133801) {
                switch (i) {
                    case 9:
                        showDialog(new StickersAlert(getParentActivity(), this, this.selectedObject.getInputStickerSet(), null, null, false));
                        break;
                    case 10:
                        if ((Build.VERSION.SDK_INT <= 28 || BuildVars.NO_SCOPED_STORAGE) && getParentActivity().checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != 0) {
                            getParentActivity().requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 4);
                            this.selectedObject = null;
                            return;
                        }
                        String documentFileName = FileLoader.getDocumentFileName(this.selectedObject.getDocument());
                        if (TextUtils.isEmpty(documentFileName)) {
                            documentFileName = this.selectedObject.getFileName();
                        }
                        String string4 = this.selectedObject.messageOwner.attachPath;
                        if (string4 != null && string4.length() > 0 && !new File(string4).exists()) {
                            string4 = null;
                        }
                        if (string4 == null || string4.length() == 0) {
                            string4 = getFileLoader().getPathToMessage(this.selectedObject.messageOwner).toString();
                        }
                        MediaController.saveFile(string4, getParentActivity(), this.selectedObject.isMusic() ? 3 : 2, documentFileName, this.selectedObject.getDocument() != null ? this.selectedObject.getDocument().mime_type : "");
                        break;
                    case 11:
                        MessagesController.getInstance(this.currentAccount).saveGif(this.selectedObject, messageObject.getDocument());
                        break;
                    default:
                        switch (i) {
                            case 15:
                                Bundle bundle = new Bundle();
                                bundle.putLong("user_id", this.selectedObject.messageOwner.media.user_id);
                                bundle.putString("phone", this.selectedObject.messageOwner.media.phone_number);
                                bundle.putBoolean("addContact", true);
                                presentFragment(new ContactAddActivity(bundle));
                                break;
                            case 16:
                                AndroidUtilities.addToClipboard(messageObject.messageOwner.media.phone_number);
                                BulletinFactory.of(this).createCopyBulletin(LocaleController.getString(R.string.PhoneCopied)).show();
                                break;
                            case 17:
                                try {
                                    Intent intent2 = new Intent("android.intent.action.DIAL", Uri.parse("tel:" + this.selectedObject.messageOwner.media.phone_number));
                                    intent2.addFlags(268435456);
                                    getParentActivity().startActivityForResult(intent2, MediaError.DetailedErrorCode.SEGMENT_UNKNOWN);
                                } catch (Exception e) {
                                    OSourceLog.e(e);
                                }
                                break;
                            case 18:
                                final int id = messageObject.getId();
                                final ChatActivity chatActivity = this.chatActivity;
                                AndroidUtilities.runOnUIThread(new Runnable() {
                                    @Override
                                    public final void run() {
                                        OSourceMessageHistory.this.onProcessSelectedOption19(chatActivity, id);
                                    }
                                }, 300L);
                                finishPreviewFragment();
                                break;
                            case 19:
                                getOSourceMessagesController().wrapDelete().deleteMessage(getDialogId(), this.selectedObject.getId()).commit();
                                int iIndexOf = this.messages.indexOf(this.selectedObject);
                                if (iIndexOf >= 0) {
                                    ArrayList<MessageObject> arrayList2 = this.messagesByDays.get(getDateKey(this.selectedObject));
                                    if (arrayList2 != null && arrayList2.size() == 1) {
                                        i2 = 1;
                                    }
                                    this.messages.remove(iIndexOf);
                                    if (arrayList2 != null) {
                                        arrayList2.remove(this.selectedObject);
                                    }
                                    ChatActivityAdapter chatActivityAdapter = this.chatAdapter;
                                    chatActivityAdapter.notifyItemRemoved(chatActivityAdapter.messagesStartRow + iIndexOf);
                                    if (i2 != 0) {
                                        this.messages.remove(iIndexOf);
                                        ChatActivityAdapter chatActivityAdapter2 = this.chatAdapter;
                                        chatActivityAdapter2.notifyItemRemoved(chatActivityAdapter2.messagesStartRow + iIndexOf);
                                    }
                                    fillMessagesCount();
                                }
                                break;
                            case 20:
                                final ChatActivity chatActivity2 = this.chatActivity;
                                AndroidUtilities.runOnUIThread(new Runnable() {
                                    @Override
                                    public final void run() {
                                        OSourceMessageHistory.this.onProcessSelectedOption20(messageObject, chatActivity2);
                                    }
                                }, 300L);
                                finishPreviewFragment();
                                break;
                            case 21:
                                ArrayList<MessageObject> arrayList3 = new ArrayList<>();
                                arrayList3.add(this.selectedObject);
                                openForward(arrayList3);
                                break;
                        }
                        break;
                }
            } else {
                presentFragment(new OSourceMessageHistory(this.chatActivity, this.currentChat, this.currentUser, messageObject, this.theme));
            }
        } else {
            AndroidUtilities.addToClipboard(ChatUtils.getInstance().getMessageText(this.selectedObject, null));
            BulletinFactory.of(this).createCopyBulletin(LocaleController.getString(R.string.MessageCopied)).show();
        }
        if (i != 204) {
            closeMenu();
            this.selectedObject = null;
        }
    }
    public boolean quickRejectChild(View view, RectF rectF) {
        if (rectF == null || this.chatListView == null || view == null) {
            return false;
        }
        this.tmpViewRectF.set(view.getX(), view.getY() + this.chatListView.getY(), view.getX() + view.getWidth(), view.getY() + this.chatListView.getY() + view.getHeight());
        return !this.tmpViewRectF.intersect(rectF);
    }

    private boolean setupMonoForumDeletedHeader() {
        TLGen_Chat chatForHeader;
        if (this.mode != 2 || !ChatObject.isMonoForum(this.currentChat)) {
            return false;
        }
        long jLongValue = this.topicId.longValue();
        Long l = this.topicId;
        if (jLongValue > 0) {
            TLGen_User userForHeader = getUserForHeader(l.longValue());
            if (userForHeader != null) {
                this.avatarContainer.setTitle(ContactsController.formatName(userForHeader));
                fillMessagesCount();
                this.avatarContainer.setUserAvatar(userForHeader);
                return true;
            }
        } else if (l.longValue() < 0 && (chatForHeader = getChatForHeader(-this.topicId.longValue())) != null) {
            this.avatarContainer.setTitle(chatForHeader.title);
            fillMessagesCount();
            this.avatarContainer.setChatAvatar(chatForHeader);
            return true;
        }
        long j = this.currentChat.linked_monoforum_id;
        TLGen_Chat chatForHeader2 = j != 0 ? getChatForHeader(j) : null;
        if (chatForHeader2 == null) {
            chatForHeader2 = this.currentChat;
        }
        this.avatarContainer.setTitle(chatForHeader2.title);
        fillMessagesCount();
        this.avatarContainer.setChatAvatar(chatForHeader2);
        return true;
    }

    private void showActionMode() {
        this.selectionMode = true;
        createActionMode();
        this.actionBar.showActionMode(true, null, null, null, null, null, 0);
        updateActionModeTitle(false);
    }

    private void showForwardedUndo(ArrayList<MessagesStorage.TopicKey> arrayList, int i) {
        if (this.undoView == null) {
            return;
        }
        if (arrayList.size() != 1) {
            this.undoView.showWithAction(0L, 53, Integer.valueOf(i), Integer.valueOf(arrayList.size()), (Runnable) null, (Runnable) null);
        } else {
            if (BulletinFactory.of(this).showForwardedBulletinWithTag(arrayList.get(0).dialogId, i)) {
                return;
            }
            this.undoView.showWithAction(arrayList.get(0).dialogId, 53, Integer.valueOf(i));
        }
    }
    public void startMessageUnhighlight() {
        Runnable runnable = this.unselectRunnable;
        if (runnable != null) {
            AndroidUtilities.cancelRunOnUIThread(runnable);
        }
        Runnable runnable2 = new Runnable() {
            @Override
            public final void run() {
                OSourceMessageHistory.this.onStartMessageUnhighlight21();
            }
        };
        this.unselectRunnable = runnable2;
        AndroidUtilities.runOnUIThread(runnable2, 1000L);
    }

    private void startMultiselect(int i) {
        MessageObject messageAtAdapterPosition = getMessageAtAdapterPosition(i);
        if (isSelectableMessage(messageAtAdapterPosition)) {
            final boolean z = this.selectedMessages.indexOfKey(getHistoryKey(messageAtAdapterPosition)) < 0;
            final LongSparseArray longSparseArray = new LongSparseArray();
            for (int i2 = 0; i2 < this.selectedMessages.size(); i2++) {
                longSparseArray.put(this.selectedMessages.keyAt(i2), this.selectedMessages.valueAt(i2));
            }
            this.chatListView.startMultiselect(i, false, new RecyclerListView.onMultiSelectionChanged() {
                @Override
                public boolean canSelect(int i3) {
                    MessageObject messageAtAdapterPosition2 = OSourceMessageHistory.this.getMessageAtAdapterPosition(i3);
                    if (!OSourceMessageHistory.this.isSelectableMessage(messageAtAdapterPosition2)) {
                        return false;
                    }
                    boolean z2 = longSparseArray.indexOfKey(OSourceMessageHistory.this.getHistoryKey(messageAtAdapterPosition2)) >= 0;
                    boolean z3 = z;
                    return !(z3 || z2) || (z3 && z2);
                }

                @Override
                public int checkPosition(int i3, boolean z2) {
                    return i3;
                }

                @Override
                public void getPaddings(int[] iArr) {
                    iArr[0] = OSourceMessageHistory.this.chatListView == null ? 0 : OSourceMessageHistory.this.chatListView.getPaddingTop();
                    iArr[1] = OSourceMessageHistory.this.chatListView != null ? OSourceMessageHistory.this.chatListView.getPaddingBottom() : 0;
                }

                @Override
                public boolean limitReached() {
                    return false;
                }

                @Override
                public void onSelectionChanged(int i3, boolean z2, float f, float f2) {
                    MessageObject messageAtAdapterPosition2 = OSourceMessageHistory.this.getMessageAtAdapterPosition(i3);
                    if (OSourceMessageHistory.this.isSelectableMessage(messageAtAdapterPosition2)) {
                        if (z) {
                            z2 = !z2;
                        }
                        long historyKey = OSourceMessageHistory.this.getHistoryKey(messageAtAdapterPosition2);
                        if (!z2 || OSourceMessageHistory.this.selectedMessages.indexOfKey(historyKey) < 0) {
                            if (z2 || OSourceMessageHistory.this.selectedMessages.indexOfKey(historyKey) >= 0) {
                                RecyclerView.ViewHolder viewHolderFindViewHolderForAdapterPosition = OSourceMessageHistory.this.chatListView.findViewHolderForAdapterPosition(i3);
                                OSourceMessageHistory osourceMessageHistory = OSourceMessageHistory.this;
                                if (viewHolderFindViewHolderForAdapterPosition != null) {
                                    osourceMessageHistory.processRowSelect(viewHolderFindViewHolderForAdapterPosition.itemView, f, f2);
                                } else {
                                    osourceMessageHistory.toggleMessageSelection(messageAtAdapterPosition2);
                                }
                            }
                        }
                    }
                }

                @Override
                public void scrollBy(int i3) {
                    OSourceMessageHistory.this.chatListView.scrollBy(0, i3);
                }
            });
        }
    }
    public void startSelection(ChatMessageCell chatMessageCell, float f, float f2) {
        MessageObject messageObject = chatMessageCell == null ? null : chatMessageCell.getMessageObject();
        if (isSelectableMessage(messageObject)) {
            ChatListRecyclerView chatListRecyclerView = this.chatListView;
            int childAdapterPosition = chatListRecyclerView == null ? -1 : chatListRecyclerView.getChildAdapterPosition(chatMessageCell);
            if (childAdapterPosition == -1 || !startSelectionAtPosition(chatMessageCell, childAdapterPosition, f, f2)) {
                chatMessageCell.setLastTouchCoords(f, f2);
                if (!isSelectionMode()) {
                    showActionMode();
                }
                toggleMessageSelection(messageObject);
            }
        }
    }

    private boolean startSelectionAtPosition(View view, int i, float f, float f2) {
        MessageObject messageAtAdapterPosition = getMessageAtAdapterPosition(i);
        if (!isSelectableMessage(messageAtAdapterPosition)) {
            return false;
        }
        if (!isSelectionMode()) {
            showActionMode();
        }
        if (view instanceof ChatMessageCell) {
            ChatMessageCell chatMessageCell = (ChatMessageCell) view;
            chatMessageCell.setLastTouchCoords(f, f2);
            toggleMessageSelection(chatMessageCell.getMessageObject());
        } else {
            toggleMessageSelection(messageAtAdapterPosition);
        }
        startMultiselect(i);
        return true;
    }
    public void toggleMessageSelection(MessageObject messageObject) {
        if (isSelectableMessage(messageObject)) {
            long historyKey = getHistoryKey(messageObject);
            int iIndexOfKey = this.selectedMessages.indexOfKey(historyKey);
            LongSparseArray<MessageObject> longSparseArray = this.selectedMessages;
            if (iIndexOfKey >= 0) {
                longSparseArray.remove(historyKey);
            } else {
                longSparseArray.put(historyKey, messageObject);
            }
            if (this.selectedMessages.size() == 0) {
                hideActionMode();
            } else {
                updateActionModeTitle(true);
                updateSelectionVisibleRows();
            }
        }
    }

    private void updateActionModeTitle(boolean z) {
        if (this.selectedMessagesCountTextView == null || this.selectedMessages.size() == 0) {
            return;
        }
        this.selectedMessagesCountTextView.setText(LocaleController.formatPluralString("MessagesSelected", this.selectedMessages.size(), new Object[0]), z);
    }
    public void updateAvatarContainerVisibility() {
        ActionBar actionBar;
        if (this.avatarContainer == null || (actionBar = this.actionBar) == null) {
            return;
        }
        float actionModeFactor = 1.0f - actionBar.getActionModeFactor();
        float fLerp = AndroidUtilities.lerp(0.95f, 1.0f, actionModeFactor);
        this.avatarContainer.setScaleX(fLerp);
        this.avatarContainer.setScaleY(fLerp);
        this.avatarContainer.setAlpha(actionModeFactor);
        this.avatarContainer.setVisibility(actionModeFactor > 0.0f ? 0 : 8);
    }
    public void updateCellSelection(ChatMessageCell chatMessageCell, boolean z) {
        MessageObject messageObject = chatMessageCell.getMessageObject();
        boolean zIsSelectionMode = isSelectionMode();
        boolean z2 = zIsSelectionMode && messageObject != null && this.selectedMessages.indexOfKey(getHistoryKey(messageObject)) >= 0;
        chatMessageCell.setCheckBoxVisible(zIsSelectionMode, z);
        chatMessageCell.setDrawSelectionBackground(z2);
        chatMessageCell.setChecked(z2, z2, z);
        chatMessageCell.setCheckPressed(!zIsSelectionMode, z2);
    }

    private void updateEmptyPlaceholder() {
        TextView textView = this.emptyView;
        if (textView == null) {
            return;
        }
        textView.setPadding(AndroidUtilities.dp(8.0f), AndroidUtilities.dp(5.0f), AndroidUtilities.dp(8.0f), AndroidUtilities.dp(5.0f));
        this.emptyView.setText(AndroidUtilities.replaceTags(LocaleController.getString(R.string.NoResult)));
    }
    @SuppressLint({"NotifyDataSetChanged"})
    public void updateMessageAnimatedInternal(MessageObject messageObject, boolean z) {
        if (this.chatAdapter == null || this.fragmentView == null) {
            return;
        }
        if (z) {
            messageObject.forceUpdate = true;
            messageObject.reactionsChanged = true;
        }
        int iIndexOf = this.messages.indexOf(messageObject);
        if (iIndexOf >= 0) {
            ChatActivityAdapter chatActivityAdapter = this.chatAdapter;
            chatActivityAdapter.notifyItemChanged(chatActivityAdapter.messagesStartRow + iIndexOf);
        }
    }
    public void updateMessagesVisiblePart() {
        ChatListRecyclerView chatListRecyclerView = this.chatListView;
        if (chatListRecyclerView == null) {
            return;
        }
        int childCount = chatListRecyclerView.getChildCount();
        int measuredHeight = this.chatListView.getMeasuredHeight();
        int i = Integer.MAX_VALUE;
        boolean z = false;
        int i2 = Integer.MAX_VALUE;
        boolean z2 = false;
        View view = null;
        View view2 = null;
        View view3 = null;
        for (int i3 = 0; i3 < childCount; i3++) {
            View childAt = this.chatListView.getChildAt(i3);
            if (childAt instanceof ChatMessageCell) {
                ChatMessageCell chatMessageCell = (ChatMessageCell) childAt;
                int top = chatMessageCell.getTop();
                chatMessageCell.getBottom();
                int i4 = top >= 0 ? 0 : -top;
                int measuredHeight2 = chatMessageCell.getMeasuredHeight();
                if (measuredHeight2 > measuredHeight) {
                    measuredHeight2 = i4 + measuredHeight;
                }
                chatMessageCell.setVisiblePart(i4, measuredHeight2 - i4, this.contentView.getHeightWithKeyboard() - this.chatListView.getTop(), 0.0f, (childAt.getY() + this.actionBar.getMeasuredHeight()) - this.contentView.getBackgroundTranslationY(), this.contentView.getMeasuredWidth(), this.contentView.getBackgroundSizeY(), 0, 0, 0);
                chatMessageCell.invalidate();
                MessageObject messageObject = chatMessageCell.getMessageObject();
                if (this.roundVideoContainer != null && messageObject.isRoundVideo() && MediaController.getInstance().isPlayingMessage(messageObject)) {
                    positionRoundVideoTexture(chatMessageCell);
                    z2 = true;
                }
            } else if (childAt instanceof ChatActionCell) {
                ChatActionCell chatActionCell = (ChatActionCell) childAt;
                chatActionCell.setVisiblePart((childAt.getY() + this.actionBar.getMeasuredHeight()) - this.contentView.getBackgroundTranslationY(), this.contentView.getBackgroundSizeY());
                if (chatActionCell.hasGradientService()) {
                    chatActionCell.invalidate();
                }
            }
            if (childAt.getBottom() > this.chatListView.getPaddingTop()) {
                int bottom = childAt.getBottom();
                if (bottom < i) {
                    if ((childAt instanceof ChatMessageCell) || (childAt instanceof ChatActionCell)) {
                        view = childAt;
                    }
                    i = bottom;
                    view3 = childAt;
                }
                ChatListItemAnimator chatListItemAnimator = this.chatListItemAnimator;
                if ((chatListItemAnimator == null || (!chatListItemAnimator.willRemoved(childAt) && !this.chatListItemAnimator.willAddedFromAlpha(childAt))) && (childAt instanceof ChatActionCell) && ((ChatActionCell) childAt).getMessageObject().isDateObject) {
                    if (childAt.getAlpha() != 1.0f) {
                        childAt.setAlpha(1.0f);
                    }
                    if (bottom < i2) {
                        i2 = bottom;
                        view2 = childAt;
                    }
                }
            }
        }
        FrameLayout frameLayout = this.roundVideoContainer;
        if (frameLayout != null) {
            if (z2) {
                MediaController.getInstance().setCurrentVideoVisible(true);
            } else {
                frameLayout.setTranslationY((-AndroidUtilities.roundPlayingMessageSize(false, false)) - 100);
                this.fragmentView.invalidate();
                MessageObject playingMessageObject = MediaController.getInstance().getPlayingMessageObject();
                if (playingMessageObject != null && playingMessageObject.isRoundVideo() && this.checkTextureViewPosition) {
                    MediaController.getInstance().setCurrentVideoVisible(false);
                }
            }
        }
        if (view != null) {
            this.floatingDateView.setCustomDate((view instanceof ChatMessageCell ? ((ChatMessageCell) view).getMessageObject() : ((ChatActionCell) view).getMessageObject()).messageOwner.date, false, true);
        }
        this.currentFloatingDateOnScreen = false;
        if (!(view3 instanceof ChatMessageCell) && !(view3 instanceof ChatActionCell)) {
            z = true;
        }
        this.currentFloatingTopIsNotMessage = z;
        if (view2 == null) {
            hideFloatingDateView(true);
            this.floatingDateView.setTranslationY(0.0f);
            return;
        }
        if (view2.getTop() > this.chatListView.getPaddingTop() || this.currentFloatingTopIsNotMessage) {
            if (view2.getAlpha() != 1.0f) {
                view2.setAlpha(1.0f);
            }
            hideFloatingDateView(true ^ this.currentFloatingTopIsNotMessage);
        } else {
            if (view2.getAlpha() != 0.0f) {
                view2.setAlpha(0.0f);
            }
            AnimatorSet animatorSet = this.floatingDateAnimation;
            if (animatorSet != null) {
                animatorSet.cancel();
                this.floatingDateAnimation = null;
            }
            if (this.floatingDateView.getTag() == null) {
                this.floatingDateView.setTag(1);
            }
            if (this.floatingDateView.getAlpha() != 1.0f) {
                this.floatingDateView.setAlpha(1.0f);
            }
            this.currentFloatingDateOnScreen = true;
        }
        int bottom2 = view2.getBottom() - this.chatListView.getPaddingTop();
        if (bottom2 <= this.floatingDateView.getMeasuredHeight() || bottom2 >= this.floatingDateView.getMeasuredHeight() * 2) {
            this.floatingDateView.setTranslationY(0.0f);
        } else {
            ChatActionCell chatActionCell2 = this.floatingDateView;
            chatActionCell2.setTranslationY(((-chatActionCell2.getMeasuredHeight()) * 2) + bottom2);
        }
    }

    private void updatePagedownButtonPosition() {
        ChatActivitySideControlsButtonsLayout chatActivitySideControlsButtonsLayout = this.searchButtonLayout;
        if (chatActivitySideControlsButtonsLayout == null) {
            return;
        }
        chatActivitySideControlsButtonsLayout.setTranslationY(-this.windowInsetsStateHolder.getAnimatedMaxBottomInset());
    }
    public void updatePagedownButtonVisibility(boolean z) {
        if (this.searchButtonLayout == null || this.chatListView == null) {
            return;
        }
        boolean z2 = false;
        boolean z3 = !this.messages.isEmpty() && this.chatListView.canScrollVertically(1);
        if (!z3) {
            this.pagedownHidden = false;
        }
        if (z3 && !this.pagedownHidden) {
            z2 = true;
        }
        this.searchButtonLayout.showButton(1, z2, z);
    }
    public void updateSelectionVisibleRows() {
        ChatListRecyclerView chatListRecyclerView = this.chatListView;
        if (chatListRecyclerView == null) {
            return;
        }
        int childCount = chatListRecyclerView.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = this.chatListView.getChildAt(i);
            if (childAt instanceof ChatMessageCell) {
                updateCellSelection((ChatMessageCell) childAt, true);
            }
        }
    }

    private void updateTextureViewPosition() {
        boolean z;
        int childCount = this.chatListView.getChildCount();
        int i = 0;
        while (true) {
            if (i >= childCount) {
                z = false;
                break;
            }
            View childAt = this.chatListView.getChildAt(i);
            if (childAt instanceof ChatMessageCell) {
                ChatMessageCell chatMessageCell = (ChatMessageCell) childAt;
                MessageObject messageObject = chatMessageCell.getMessageObject();
                if (this.roundVideoContainer != null && messageObject.isRoundVideo() && MediaController.getInstance().isPlayingMessage(messageObject)) {
                    positionRoundVideoTexture(chatMessageCell);
                    z = true;
                    break;
                }
            }
            i++;
        }
        if (this.roundVideoContainer != null) {
            MessageObject playingMessageObject = MediaController.getInstance().getPlayingMessageObject();
            if (z) {
                MediaController.getInstance().setCurrentVideoVisible(true);
                return;
            }
            this.roundVideoContainer.setTranslationY((-AndroidUtilities.roundPlayingMessageSize(false, false)) - 100);
            this.fragmentView.invalidate();
            if (playingMessageObject == null || !playingMessageObject.isRoundVideo()) {
                return;
            }
            if (this.checkTextureViewPosition || MediaController.getInstance().isPiPShown()) {
                MediaController.getInstance().setCurrentVideoVisible(false);
            }
        }
    }

    public void applyScrolledPosition() {
        int i;
        if (this.chatListView == null || this.chatLayoutManager == null || (i = this.savedScrollPosition) < 0) {
            return;
        }
        if (this.savedScrollMsgId != 0) {
            for (int i2 = 0; i2 < this.chatAdapter.getItemCount(); i2++) {
                MessageObject messageObject = this.chatAdapter.getMessageObject(i2);
                if (messageObject != null && getHistoryKey(messageObject) == this.savedScrollMsgId) {
                    i = i2;
                    break;
                }
            }
        }
        this.chatLayoutManager.scrollToPositionWithOffset(i, this.savedScrollOffset, true);
        this.savedScrollPosition = -1;
        this.savedScrollMsgId = 0L;
    }

    @Override
    public boolean canBeginSlide() {
        if (isSelectionUiActive()) {
            return false;
        }
        OSourceMessageHistoryTextSelectionHelper osourceMessageHistoryTextSelectionHelper = this.textSelectionHelper;
        if (osourceMessageHistoryTextSelectionHelper == null || !osourceMessageHistoryTextSelectionHelper.isInSelectionMode()) {
            return super.canBeginSlide();
        }
        return false;
    }

    @Override
    public View createView(Context context) {
        TLGen_User user;
        TLGen_Chat chat;
        Paint paint = new Paint();
        this.scrimPaint = paint;
        paint.setColor(-16777216);
        this.sharedResources = new ChatMessageSharedResources(context);
        this.textSelectionHelper = new OSourceMessageHistoryTextSelectionHelper();
        if (this.chatMessageCellsCache.isEmpty()) {
            for (int i = 0; i < 8; i++) {
                this.chatMessageCellsCache.add(new ChatMessageCell(context, this.currentAccount));
            }
        }
        this.searchWas = false;
        this.hasOwnBackground = true;
        Theme.createChatResources(context, false);
        this.actionBar.setAddToContainer(false);
        this.actionBar.setCastShadows(false);
        this.actionBar.setBackground(null);
        this.actionBar.setOccupyStatusBar(!AndroidUtilities.isTablet());
        this.actionBar.setBackButtonDrawable(new BackDrawable(false));
        this.actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int i2) {
                if (i2 == -1) {
                    boolean zIsSelectionMode = OSourceMessageHistory.this.isSelectionMode();
                    OSourceMessageHistory osourceMessageHistory = OSourceMessageHistory.this;
                    if (zIsSelectionMode) {
                        osourceMessageHistory.hideActionMode();
                        return;
                    } else {
                        osourceMessageHistory.finishFragment();
                        return;
                    }
                }
                if (i2 == 21) {
                    OSourceMessageHistory osourceMessageHistory2 = OSourceMessageHistory.this;
                    osourceMessageHistory2.openForward(osourceMessageHistory2.getSelectedMessagesSorted());
                } else if (i2 == 19) {
                    OSourceMessageHistory.this.deleteSelectedMessages();
                }
            }
        });
        ChatAvatarContainer chatAvatarContainer = new ChatAvatarContainer(context, null, false, this.theme) {
            @Override
            public boolean canSearch() {
                return TextUtils.isEmpty(OSourceMessageHistory.this.searchQuery) && OSourceMessageHistory.this.mode == 2;
            }

            @Override
            public void openSearch() {
                OSourceMessageHistory.this.searchItem.openSearch(true);
                performHapticFeedback(0);
            }
        };
        this.avatarContainer = chatAvatarContainer;
        ChatHeaderUiHelper.setupGlassAvatarContainer(chatAvatarContainer);
        this.avatarContainer.setOccupyStatusBar(!AndroidUtilities.isTablet());
        this.avatarContainer.setEnabled(false);
        this.actionBar.addView(this.avatarContainer, 0, LayoutHelper.createFrame(-2, -1.0f, 51, ChatHeaderUiHelper.getAvatarContainerLeftMargin(false), 0.0f, 52.0f, 0.0f));
        this.actionBar.setOnActionModeFactorChangeListener(new Runnable() {
            @Override
            public final void run() {
                OSourceMessageHistory.this.updateAvatarContainerVisibility();
            }
        });
        if (this.mode == 2) {
            ActionBarMenuItem actionBarMenuItemSearchListener = this.actionBar.createMenu().addItem(0, R.drawable.outline_header_search).setIsSearchField(true).setActionBarMenuItemSearchListener(new ActionBarMenuItem.ActionBarMenuItemSearchListener() {
                @Override
                public void onSearchCollapse() {
                    OSourceMessageHistory.this.searchQuery = "";
                    OSourceMessageHistory.this.avatarContainer.setVisibility(0);
                    if (OSourceMessageHistory.this.searchWas) {
                        OSourceMessageHistory.this.searchWas = false;
                        OSourceMessageHistory.this.loadMessages(true);
                    }
                }

                @Override
                public void onSearchExpand() {
                    OSourceMessageHistory.this.avatarContainer.setVisibility(8);
                }

                @Override
                public void onSearchPressed(EditText editText) {
                    OSourceMessageHistory.this.searchWas = true;
                    OSourceMessageHistory.this.searchQuery = editText.getText().toString();
                    OSourceMessageHistory.this.loadMessages(true);
                }
            });
            this.searchItem = actionBarMenuItemSearchListener;
            actionBarMenuItemSearchListener.setSearchFieldHint(LocaleController.getString(R.string.Search));
            this.searchItem.setSearchPaddingStart(7);
        }
        boolean z = setupMonoForumDeletedHeader();
        if (!z && (chat = this.currentChat) != null) {
            this.avatarContainer.setTitle(chat.title);
            int i2 = this.mode;
            if (i2 == 1) {
                String name = ContactsController.formatName(getMessagesController().getUserOrChat(this.currentMessageObject.getSenderId()));
                if (Objects.equals(name, this.currentChat.title)) {
                    boolean zIsEmpty = TextUtils.isEmpty(this.currentMessageObject.messageOwner.post_author);
                    MessageObject messageObject = this.currentMessageObject;
                    name = !zIsEmpty ? messageObject.messageOwner.post_author : LocaleController.formatDateTime(messageObject.messageOwner.date, true);
                }
                this.avatarContainer.setSubtitle(name + " (" + this.currentMessageObject.getRealId() + ")");
            } else if (i2 == 2) {
                fillMessagesCount();
            }
            this.avatarContainer.setChatAvatar(this.currentChat);
        } else if (!z && (user = this.currentUser) != null) {
            this.avatarContainer.setTitle(UserObject.isUserSelf(user) ? LocaleController.getString(R.string.SavedMessages) : ContactsController.formatName(this.currentUser));
            int i3 = this.mode;
            if (i3 == 1) {
                this.avatarContainer.setSubtitle(LocaleController.formatDateTime(this.currentMessageObject.messageOwner.date, true));
            } else if (i3 == 2) {
                fillMessagesCount();
            }
            this.avatarContainer.setUserAvatar(this.currentUser);
        }
        ChatActivityFragmentView chatActivityFragmentView = new ChatActivityFragmentView(context) {
            private final WallpaperBitmapProvider wallpaperBitmapProvider = new WallpaperBitmapProvider();

            @Override
            public void dispatchDraw(Canvas canvas) {
                super.dispatchDraw(canvas);
                if (OSourceMessageHistory.this.scrimPaintAlpha > 0.0f) {
                    OSourceMessageHistory.this.scrimPaint.setAlpha((int) (OSourceMessageHistory.this.scrimPaintAlpha * 255.0f));
                    canvas.drawRect(0.0f, 0.0f, getMeasuredWidth(), getMeasuredHeight(), OSourceMessageHistory.this.scrimPaint);
                    if (OSourceMessageHistory.this.scrimView != null) {
                        int childCount = OSourceMessageHistory.this.chatListView.getChildCount();
                        for (int i4 = 0; i4 < childCount; i4++) {
                            View childAt = OSourceMessageHistory.this.chatListView.getChildAt(i4);
                            if (childAt == OSourceMessageHistory.this.scrimView) {
                                int iSave = canvas.save();
                                canvas.clipRect(OSourceMessageHistory.this.chatListView.getLeft(), (OSourceMessageHistory.this.chatListView.getY() + OSourceMessageHistory.this.chatListView.getPaddingTop()) - AndroidUtilities.dp(4.0f), OSourceMessageHistory.this.chatListView.getRight(), OSourceMessageHistory.this.chatListView.getBottom());
                                canvas.translate(OSourceMessageHistory.this.chatListView.getX() + childAt.getX(), OSourceMessageHistory.this.chatListView.getY() + childAt.getY());
                                childAt.draw(canvas);
                                if (childAt instanceof ChatMessageCell) {
                                    ChatMessageCell chatMessageCell = (ChatMessageCell) childAt;
                                    if (chatMessageCell.hasOutboundsContent()) {
                                        chatMessageCell.drawOutboundsContent(canvas);
                                    } else if (childAt instanceof ChatActionCell) {
                                        ((ChatActionCell) childAt).drawOutboundsContent(canvas);
                                    }
                                } else if (childAt instanceof ChatActionCell) {
                                    ((ChatActionCell) childAt).drawOutboundsContent(canvas);
                                }
                                canvas.restoreToCount(iSave);
                                break;
                            }
                        }
                    }
                    if (OSourceMessageHistory.this.searchButtonLayout == null || OSourceMessageHistory.this.searchButtonLayout.getAlpha() <= 0.0f) {
                        return;
                    }
                    int iSaveLayerAlpha = canvas.saveLayerAlpha(OSourceMessageHistory.this.searchButtonLayout.getX(), OSourceMessageHistory.this.searchButtonLayout.getY(), OSourceMessageHistory.this.searchButtonLayout.getX() + OSourceMessageHistory.this.searchButtonLayout.getWidth(), OSourceMessageHistory.this.searchButtonLayout.getY() + OSourceMessageHistory.this.searchButtonLayout.getHeight(), (int) (OSourceMessageHistory.this.searchButtonLayout.getAlpha() * 255.0f), 31);
                    canvas.translate(OSourceMessageHistory.this.searchButtonLayout.getX(), OSourceMessageHistory.this.searchButtonLayout.getY());
                    OSourceMessageHistory.this.searchButtonLayout.draw(canvas);
                    canvas.restoreToCount(iSaveLayerAlpha);
                }
            }

            @Override
            public boolean dispatchTouchEvent(MotionEvent motionEvent) {
                if (AvatarPreviewer.hasVisibleInstance()) {
                    AvatarPreviewer.getInstance().onTouchEvent(motionEvent);
                    return true;
                }
                if (OSourceMessageHistory.this.textSelectionHelper != null) {
                    TextSelectionHelper<?>.TextSelectionOverlay overlayView = OSourceMessageHistory.this.textSelectionHelper.getOverlayView(getContext());
                    motionEvent.offsetLocation(-overlayView.getX(), -overlayView.getY());
                    if (OSourceMessageHistory.this.textSelectionHelper.isInSelectionMode() && overlayView.onTouchEvent(motionEvent)) {
                        return true;
                    }
                    motionEvent.offsetLocation(overlayView.getX(), overlayView.getY());
                    if (overlayView.checkOnTap(motionEvent)) {
                        motionEvent.setAction(3);
                    }
                }
                return super.dispatchTouchEvent(motionEvent);
            }

            @Override
            protected Drawable getNewDrawable() {
                Drawable wallpaperDrawable = OSourceMessageHistory.this.theme.getWallpaperDrawable();
                return wallpaperDrawable != null ? wallpaperDrawable : super.getNewDrawable();
            }

            @Override
            public boolean isActionBarVisible() {
                return false;
            }

            @Override
            public boolean isStatusBarVisible() {
                return false;
            }

            @Override
            public void onAttachedToWindow() {
                super.onAttachedToWindow();
                MessageObject playingMessageObject = MediaController.getInstance().getPlayingMessageObject();
                if (playingMessageObject == null || !playingMessageObject.isRoundVideo() || playingMessageObject.eventId == 0 || playingMessageObject.getDialogId() != OSourceMessageHistory.this.getDialogId()) {
                    return;
                }
                MediaController.getInstance().setTextureView(OSourceMessageHistory.this.createTextureView(false), OSourceMessageHistory.this.aspectRatioFrameLayout, OSourceMessageHistory.this.roundVideoContainer, true);
            }

            @Override
            public void onLayout(boolean changed, int l, int t, int r, int b) {
                final ActionBar actionBar = OSourceMessageHistory.this.actionBar;
                final boolean actionBarVisible = actionBar.getVisibility() == View.VISIBLE;
                for (int index = 0; index < getChildCount(); index++) {
                    final View child = getChildAt(index);
                    if (child.getVisibility() == View.GONE) {
                        continue;
                    }
                    final FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) child.getLayoutParams();
                    final int width = child.getMeasuredWidth();
                    final int height = child.getMeasuredHeight();
                    final int gravity = lp.gravity == -1 ? 51 : lp.gravity;

                    final int left;
                    switch (gravity & 7) {
                        case 1:
                            left = (r - l - width) / 2 + lp.leftMargin - lp.rightMargin;
                            break;
                        case 5:
                            left = r - width - lp.rightMargin;
                            break;
                        default:
                            left = lp.leftMargin;
                            break;
                    }

                    int top;
                    switch (gravity & 112) {
                        case 48:
                            top = lp.topMargin + getPaddingTop();
                            if (child != actionBar && actionBarVisible) {
                                top += actionBar.getMeasuredHeight();
                            }
                            break;
                        case 16:
                            top = (b - t - height) / 2 + lp.topMargin - lp.bottomMargin;
                            break;
                        case 80:
                            top = b - t - height - lp.bottomMargin;
                            break;
                        default:
                            top = lp.topMargin;
                            break;
                    }
                    if (child == OSourceMessageHistory.this.emptyViewContainer) {
                        top -= AndroidUtilities.dp(24.0f) - (actionBarVisible ? actionBar.getMeasuredHeight() / 2 : 0);
                    } else if (child == actionBar) {
                        top -= getPaddingTop();
                    } else if (child == this.backgroundView || child == OSourceMessageHistory.this.chatActivityFadeView) {
                        top = 0;
                    } else if (child == OSourceMessageHistory.this.chatListView || child instanceof TextSelectionHelper.TextSelectionOverlay) {
                        top = -OSourceMessageHistory.this.recommendedAdditionalSizeY;
                    }
                    child.layout(left, top, left + width, top + height);
                }
                OSourceMessageHistory.this.updateMessagesVisiblePart();
                notifyHeightChanged();
            }

            @Override
            public void onMeasure(int i4, int i5) {
                int size = View.MeasureSpec.getSize(i4);
                int size2 = View.MeasureSpec.getSize(i5);
                if (OSourceMessageHistory.this.navbarContentSourceWallpaper.getSource() instanceof GlassSourceBitmap) {
                    ((GlassSourceBitmap) OSourceMessageHistory.this.navbarContentSourceWallpaper.getSource()).setParentSize(size, size2);
                }
                setMeasuredDimension(size, size2);
                int paddingTop = size2 - getPaddingTop();
                measureChildWithMargins(OSourceMessageHistory.this.actionBar, i4, 0, i5, 0);
                int measuredHeight = OSourceMessageHistory.this.actionBar.getMeasuredHeight();
                if (OSourceMessageHistory.this.actionBar.getVisibility() == 0) {
                    paddingTop -= measuredHeight;
                }
                int childCount = getChildCount();
                for (int i6 = 0; i6 < childCount; i6++) {
                    View childAt = getChildAt(i6);
                    if (childAt != null && childAt.getVisibility() != 8 && childAt != OSourceMessageHistory.this.actionBar) {
                        if (childAt == OSourceMessageHistory.this.chatListView || childAt == OSourceMessageHistory.this.progressView || (childAt instanceof TextSelectionHelper.TextSelectionOverlay)) {
                            childAt.measure(View.MeasureSpec.makeMeasureSpec(size, TLObject.FLAG_30), View.MeasureSpec.makeMeasureSpec((OSourceMessageHistory.this.recommendedAdditionalSizeY * 2) + Math.max(AndroidUtilities.dp(10.0f), View.MeasureSpec.getSize(i5)), TLObject.FLAG_30));
                        } else if (childAt == OSourceMessageHistory.this.emptyViewContainer) {
                            childAt.measure(View.MeasureSpec.makeMeasureSpec(size, TLObject.FLAG_30), View.MeasureSpec.makeMeasureSpec(paddingTop, TLObject.FLAG_30));
                        } else {
                            measureChildWithMargins(childAt, i4, 0, i5, 0);
                        }
                    }
                }
            }

            @Override
            public void onUpdateBackgroundDrawable(Drawable drawable) {
                super.onUpdateBackgroundDrawable(drawable);
                OSourceMessageHistory.this.navbarContentSourceWallpaper.setSource(this.wallpaperBitmapProvider.updateSourceFromBackgroundViewDrawable(drawable));
                if (OSourceMessageHistory.this.chatActivityFadeView != null) {
                    OSourceMessageHistory.this.chatActivityFadeView.invalidate();
                }
            }
        };
        this.fragmentView = chatActivityFragmentView;
        this.contentView = chatActivityFragmentView;
        ViewPositionWatcher viewPositionWatcher = new ViewPositionWatcher(this.contentView);
        this.glassBackgroundDrawableFactory.setSourceRootView(viewPositionWatcher, this.contentView);
        this.glassBackgroundDrawableFactoryFrosted.setSourceRootView(viewPositionWatcher, this.contentView);
        this.navbarContentDrawableFactory.setSourceRootView(viewPositionWatcher, this.contentView);
        this.scrimBlur3Factory.setSourceRootView(viewPositionWatcher, this.contentView);
        this.contentView.setOccupyStatusBar(!AndroidUtilities.isTablet());
        this.contentView.setBackgroundImage(this.theme.getWallpaperDrawable(), this.theme.isWallpaperMotion());
        this.actionBar.setupGlass(this.glassBackgroundDrawableFactory, BlurredBackgroundProviderImpl.topPanelChatActivity(this.theme), ChatObject.isForum(this.currentChat));
        ChatHeaderUiHelper.applyChatHeaderGlassStyle(this.actionBar);
        FrameLayout frameLayout = new FrameLayout(context);
        this.emptyViewContainer = frameLayout;
        frameLayout.setVisibility(4);
        this.contentView.addView(this.emptyViewContainer, LayoutHelper.createFrame(-1, -2, 17));
        this.emptyViewContainer.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return OSourceMessageHistory.$r8$lambda$wqgXW7xa1Hx1RCYoxmvUneRon8Y(view, motionEvent);
            }
        });
        TextView textView = new TextView(context);
        this.emptyView = textView;
        textView.setTextSize(1, 14.0f);
        this.emptyView.setGravity(17);
        TextView textView2 = this.emptyView;
        int i4 = Theme.key_chat_serviceText;
        textView2.setTextColor(getThemedColor(i4));
        this.emptyView.setBackground(Theme.createServiceDrawable(AndroidUtilities.dp(6.0f), this.emptyView, this.contentView));
        this.emptyView.setPadding(AndroidUtilities.dp(16.0f), AndroidUtilities.dp(16.0f), AndroidUtilities.dp(16.0f), AndroidUtilities.dp(16.0f));
        this.emptyViewContainer.addView(this.emptyView, LayoutHelper.createFrame(-2, -2.0f, 17, 16.0f, 0.0f, 16.0f, 0.0f));
        ChatListRecyclerView chatListRecyclerView = new ChatListRecyclerView(context, this.theme) {
            @Override
            public boolean drawChild(Canvas canvas, View view, long j) {
                ChatMessageCell chatMessageCell;
                ImageReceiver avatarImage;
                int y;
                int adapterPosition;
                boolean z2 = view instanceof ChatMessageCell;
                if (z2) {
                    OSourceMessageHistory.this.drawRowSelectionBackground(canvas, (ChatMessageCell) view);
                }
                boolean zDrawChild = super.drawChild(canvas, view, j);
                if (z2) {
                    ChatMessageCell chatMessageCell2 = (ChatMessageCell) view;
                    if (chatMessageCell2.hasOutboundsContent()) {
                        canvas.save();
                        canvas.translate(chatMessageCell2.getX(), chatMessageCell2.getY());
                        chatMessageCell2.drawOutboundsContent(canvas);
                        canvas.restore();
                    } else if (view instanceof ChatActionCell) {
                        ChatActionCell chatActionCell = (ChatActionCell) view;
                        canvas.save();
                        canvas.translate(chatActionCell.getX(), chatActionCell.getY());
                        chatActionCell.drawOutboundsContent(canvas);
                        canvas.restore();
                    }
                } else if (view instanceof ChatActionCell) {
                    ChatActionCell chatActionCell2 = (ChatActionCell) view;
                    canvas.save();
                    canvas.translate(chatActionCell2.getX(), chatActionCell2.getY());
                    chatActionCell2.drawOutboundsContent(canvas);
                    canvas.restore();
                }
                if (z2) {
                    ChatMessageCell chatMessageCell3 = (ChatMessageCell) view;
                    if (chatMessageCell3.shouldDrawBoundsAnimationInParent()) {
                        MessageObject.GroupedMessagePosition currentPosition = chatMessageCell3.getCurrentPosition();
                        float alpha = chatMessageCell3.shouldDrawAlphaLayer() ? chatMessageCell3.getAlpha() : 1.0f;
                        boolean z3 = currentPosition != null && (currentPosition.flags & 1) == 0;
                        canvas.save();
                        canvas.translate(chatMessageCell3.getLeft(), chatMessageCell3.getY());
                        chatMessageCell3.drawTime(canvas, alpha, true);
                        if (currentPosition == null || (currentPosition.minX == 0 && currentPosition.minY == 0 && chatMessageCell3.hasNameLayout())) {
                            chatMessageCell3.drawNamesLayout(canvas, alpha);
                        }
                        chatMessageCell3.drawCaptionLayout(canvas, z3, chatMessageCell3.shouldDrawAlphaLayer() ? chatMessageCell3.getCaptionAlpha() : 1.0f);
                        if (!z3) {
                            chatMessageCell3.drawReactionsLayout(canvas, chatMessageCell3.shouldDrawAlphaLayer() ? chatMessageCell3.getGroupAlpha() : 1.0f, null);
                        }
                        canvas.restore();
                    }
                }
                if (z2) {
                    ChatMessageCell chatMessageCell4 = (ChatMessageCell) view;
                    if (view.getTranslationY() != 0.0f) {
                        canvas.save();
                        canvas.translate(0.0f, view.getTranslationY());
                    }
                    chatMessageCell4.drawCheckBox(canvas);
                    if (view.getTranslationY() != 0.0f) {
                        canvas.restore();
                    }
                }
                if (z2 && (avatarImage = (chatMessageCell = (ChatMessageCell) view).getAvatarImage()) != null) {
                    if (chatMessageCell.getMessageObject().deleted) {
                        avatarImage.setVisible(false, false);
                        return zDrawChild;
                    }
                    int y2 = (int) view.getY();
                    if (chatMessageCell.drawPinnedBottom() && (adapterPosition = OSourceMessageHistory.this.chatListView.getChildViewHolder(view).getAdapterPosition()) >= 0) {
                        if (OSourceMessageHistory.this.chatListView.findViewHolderForAdapterPosition(adapterPosition - 1) != null) {
                            avatarImage.setVisible(false, false);
                            return zDrawChild;
                        }
                    }
                    float slidingOffsetX = chatMessageCell.getSlidingOffsetX() + chatMessageCell.getCheckBoxTranslation();
                    int y3 = ((int) view.getY()) + chatMessageCell.getLayoutHeight();
                    int measuredHeight = OSourceMessageHistory.this.chatListView.getMeasuredHeight() - OSourceMessageHistory.this.chatListView.getPaddingBottom();
                    if (y3 > measuredHeight) {
                        y3 = measuredHeight;
                    }
                    if (chatMessageCell.drawPinnedTop() && (adapterPosition = OSourceMessageHistory.this.chatListView.getChildViewHolder(view).getAdapterPosition()) >= 0) {
                        int i5 = 0;
                        int adapterPosition2 = adapterPosition;
                        while (i5 < 20) {
                            i5++;
                            adapterPosition2++;
                            RecyclerView.ViewHolder viewHolderFindViewHolderForAdapterPosition = OSourceMessageHistory.this.chatListView.findViewHolderForAdapterPosition(adapterPosition2);
                            if (viewHolderFindViewHolderForAdapterPosition == null) {
                                break;
                            }
                            y2 = viewHolderFindViewHolderForAdapterPosition.itemView.getTop();
                            View view2 = viewHolderFindViewHolderForAdapterPosition.itemView;
                            if (!(view2 instanceof ChatMessageCell)) {
                                break;
                            }
                            chatMessageCell = (ChatMessageCell) view2;
                            if (!chatMessageCell.drawPinnedTop()) {
                                break;
                            }
                        }
                    }
                    if (y3 - AndroidUtilities.dp(48.0f) < y2) {
                        y3 = y2 + AndroidUtilities.dp(48.0f);
                    }
                    if (!chatMessageCell.drawPinnedBottom() && y3 > (y = (int) (chatMessageCell.getY() + chatMessageCell.getMeasuredHeight()))) {
                        y3 = y;
                    }
                    canvas.save();
                    if (slidingOffsetX != 0.0f) {
                        canvas.translate(slidingOffsetX, 0.0f);
                    }
                    if (chatMessageCell.getCurrentMessagesGroup() != null && chatMessageCell.getCurrentMessagesGroup().transitionParams.backgroundChangeBounds) {
                        y3 = (int) (y3 - chatMessageCell.getTranslationY());
                    }
                    avatarImage.setImageY(y3 - AndroidUtilities.dp(44.0f));
                    if (chatMessageCell.shouldDrawAlphaLayer()) {
                        avatarImage.setAlpha(chatMessageCell.getAlpha());
                        canvas.scale(chatMessageCell.getScaleX(), chatMessageCell.getScaleY(), chatMessageCell.getX() + chatMessageCell.getPivotX(), chatMessageCell.getY() + (chatMessageCell.getHeight() >> 1));
                    } else {
                        avatarImage.setAlpha(1.0f);
                    }
                    avatarImage.setVisible(true, false);
                    avatarImage.draw(canvas);
                    canvas.restore();
                }
                return zDrawChild;
            }

            @Override
            public void onLayout(boolean z2, int i5, int i6, int i7, int i8) {
                OSourceMessageHistory.this.applyScrolledPosition();
                super.onLayout(z2, i5, i6, i7, i8);
            }

            @Override
            public void setTranslationY(float f) {
                if (f != getTranslationY()) {
                    super.setTranslationY(f);
                    OSourceMessageHistory.this.updateMessagesVisiblePart();
                }
            }
        };
        this.chatListView = chatListRecyclerView;
        chatListRecyclerView.setOnItemClickListener(new RecyclerListView.OnItemClickListenerExtended() {
            @Override
            public final void onItemClick(View view, int i5, float f, float f2) {
                OSourceMessageHistory.this.onCreateView9(view, i5, f, f2);
            }
        });
        this.chatListView.setOnItemLongClickListener(new RecyclerListView.OnItemLongClickListenerExtended() {
            @Override
            public final boolean onItemClick(View view, int i5, float f, float f2) {
                return OSourceMessageHistory.this.onCreateView10(view, i5, f, f2);
            }
        });
        this.chatListView.setTag(1);
        this.chatListView.setVerticalScrollBarEnabled(!SharedConfig.chatBlurEnabled());
        this.chatListView.setScrollBarStyle(33554432);
        this.chatListView.setDisableHighlightState(true);
        ChatListRecyclerView chatListRecyclerView2 = this.chatListView;
        ChatActivityAdapter chatActivityAdapter = new ChatActivityAdapter(context);
        this.chatAdapter = chatActivityAdapter;
        chatListRecyclerView2.setAdapter(chatActivityAdapter);
        this.chatListView.setClipToPadding(false);
        this.chatListView.setPadding(0, this.recommendedAdditionalSizeY + AndroidUtilities.statusBarHeight + ActionBar.getCurrentActionBarHeight() + AndroidUtilities.dp(4.0f), 0, this.recommendedAdditionalSizeY + AndroidUtilities.dp(3.0f));
        ChatListRecyclerView chatListRecyclerView3 = this.chatListView;
        AnonymousClass9 anonymousClass9 = new AnonymousClass9(null, this.chatListView, this.theme);
        this.chatListItemAnimator = anonymousClass9;
        chatListRecyclerView3.setItemAnimator(anonymousClass9);
        this.chatListView.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
            @Override
            public void onChildViewAttachedToWindow(View view) {
                if (view instanceof ChatMessageCell) {
                    OSourceMessageHistory.this.updateCellSelection((ChatMessageCell) view, false);
                }
            }

            @Override
            public void onChildViewDetachedFromWindow(View view) {
            }
        });
        this.chatListView.setLayoutAnimation(null);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(context) {
            @Override
            public void calculateExtraLayoutSpace(RecyclerView.State state, int[] iArr) {
                super.calculateExtraLayoutSpace(state, iArr);
                iArr[0] = Math.max(iArr[0], ActionBar.getCurrentActionBarHeight() + AndroidUtilities.statusBarHeight);
            }

            @Override
            public void smoothScrollToPosition(RecyclerView recyclerView, RecyclerView.State state, int i5) {
                LinearSmoothScrollerCustom linearSmoothScrollerCustom = new LinearSmoothScrollerCustom(recyclerView.getContext(), 1);
                linearSmoothScrollerCustom.setTargetPosition(i5);
                startSmoothScroll(linearSmoothScrollerCustom);
            }

            @Override
            public boolean supportsPredictiveItemAnimations() {
                return true;
            }
        };
        this.chatLayoutManager = linearLayoutManager;
        linearLayoutManager.setOrientation(1);
        this.chatLayoutManager.setReverseLayout(true);
        this.chatListView.setLayoutManager(this.chatLayoutManager);
        this.chatScrollHelper = new RecyclerAnimationScrollHelper(this.chatListView, this.chatLayoutManager);
        this.contentView.addView(this.chatListView, LayoutHelper.createFrame(-1, -1.0f));
        glassEngine.addScrolledView(this.chatListView);
        this.textSelectionHelper.setCallback(new TextSelectionHelper.Callback() {
            @Override
            public void onStateChanged(boolean z2) {
                OSourceMessageHistory.this.updatePagedownButtonVisibility(true);
            }

            @Override
            public void onTextCopied() {
                OSourceMessageHistory.this.hideActionMode();
                if (OSourceMessageHistory.this.undoView != null) {
                    OSourceMessageHistory.this.undoView.showWithAction(0L, 58, (Runnable) null);
                }
            }
        });
        TextSelectionHelper<?>.TextSelectionOverlay overlayView = this.textSelectionHelper.getOverlayView(context);
        if (overlayView.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlayView.getParent()).removeView(overlayView);
        }
        this.contentView.addView(overlayView);
        this.textSelectionHelper.setParentView(this.chatListView);
        this.chatListView.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int i5) {
                if (i5 == 1) {
                    OSourceMessageHistory.this.scrollingFloatingDate = true;
                    OSourceMessageHistory.this.checkTextureViewPosition = true;
                } else if (i5 == 0) {
                    OSourceMessageHistory.this.scrollingFloatingDate = false;
                    OSourceMessageHistory.this.checkTextureViewPosition = false;
                    OSourceMessageHistory.this.hideFloatingDateView(true);
                    if (OSourceMessageHistory.this.textSelectionHelper != null) {
                        OSourceMessageHistory.this.textSelectionHelper.stopScrolling();
                    }
                }
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int i5, int i6) {
                OSourceMessageHistory.this.chatListView.invalidate();
                if (i6 != 0 && OSourceMessageHistory.this.scrollingFloatingDate && !OSourceMessageHistory.this.currentFloatingTopIsNotMessage && OSourceMessageHistory.this.floatingDateView.getTag() == null) {
                    if (OSourceMessageHistory.this.floatingDateAnimation != null) {
                        OSourceMessageHistory.this.floatingDateAnimation.cancel();
                    }
                    OSourceMessageHistory.this.floatingDateView.setTag(1);
                    OSourceMessageHistory.this.floatingDateAnimation = new AnimatorSet();
                    OSourceMessageHistory.this.floatingDateAnimation.setDuration(150L);
                    OSourceMessageHistory.this.floatingDateAnimation.playTogether(ObjectAnimator.ofFloat(OSourceMessageHistory.this.floatingDateView, "alpha", 1.0f));
                    OSourceMessageHistory.this.floatingDateAnimation.addListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animator) {
                            if (animator.equals(OSourceMessageHistory.this.floatingDateAnimation)) {
                                OSourceMessageHistory.this.floatingDateAnimation = null;
                            }
                        }
                    });
                    OSourceMessageHistory.this.floatingDateAnimation.start();
                }
                if (OSourceMessageHistory.this.textSelectionHelper != null) {
                    OSourceMessageHistory.this.textSelectionHelper.onParentScrolled();
                }
                if (i6 > 0) {
                    OSourceMessageHistory.this.pagedownScrollAccumulator = 0;
                    OSourceMessageHistory.this.pagedownHidden = false;
                    OSourceMessageHistory.this.updatePagedownButtonVisibility(true);
                } else if (i6 < 0) {
                    OSourceMessageHistory.this.pagedownScrollAccumulator -= i6;
                    if (OSourceMessageHistory.this.pagedownScrollAccumulator > AndroidUtilities.dp(42.0f)) {
                        OSourceMessageHistory.this.pagedownHidden = true;
                        OSourceMessageHistory.this.updatePagedownButtonVisibility(true);
                    }
                }
                OSourceMessageHistory.this.checkScrollForLoad(true);
                OSourceMessageHistory.this.updateMessagesVisiblePart();
                if (OSourceMessageHistory.this.isSelectionMode()) {
                    OSourceMessageHistory.this.updateSelectionVisibleRows();
                }
            }
        });
        int i5 = this.scrollToPositionOnRecreate;
        if (i5 != -1) {
            this.chatLayoutManager.scrollToPositionWithOffset(i5, this.scrollToOffsetOnRecreate);
            this.scrollToPositionOnRecreate = -1;
        }
        ChatActivityFadeView chatActivityFadeView = new ChatActivityFadeView(context);
        this.chatActivityFadeView = chatActivityFadeView;
        chatActivityFadeView.setup(this.navbarContentDrawableFactory);
        ChatHeaderUiHelper.setupChatTopFade(this.chatActivityFadeView, this.actionBar, getThemedColor(ChatHeaderUiHelper.getChatFadeColorKey()), AndroidUtilities.statusBarHeight + ActionBar.getCurrentActionBarHeight() + AndroidUtilities.dp(2.0f));
        this.chatActivityFadeView.setFadeZoneBottom(AndroidUtilities.navigationBarHeight);
        this.chatActivityFadeView.setFadeHeightBottom(AndroidUtilities.dp(60.0f));
        this.contentView.addView(this.chatActivityFadeView, LayoutHelper.createFrame(-1, -1.0f));
        FrameLayout frameLayout2 = new FrameLayout(context);
        this.progressView = frameLayout2;
        frameLayout2.setVisibility(4);
        this.contentView.addView(this.progressView, LayoutHelper.createFrame(-1, -1, 51));
        View view = new View(context);
        this.progressView2 = view;
        view.setBackground(Theme.createServiceDrawable(AndroidUtilities.dp(18.0f), this.progressView2, this.contentView));
        this.progressView.addView(this.progressView2, LayoutHelper.createFrame(36, 36, 17));
        RadialProgressView radialProgressView = new RadialProgressView(context, this.theme);
        this.progressBar = radialProgressView;
        radialProgressView.setSize(AndroidUtilities.dp(28.0f));
        this.progressBar.setProgressColor(getThemedColor(i4));
        this.progressView.addView(this.progressBar, LayoutHelper.createFrame(32, 32, 17));
        ChatActionCell chatActionCell = new ChatActionCell(context, false, this.theme);
        this.floatingDateView = chatActionCell;
        chatActionCell.setAlpha(0.0f);
        this.floatingDateView.setImportantForAccessibility(2);
        this.contentView.addView(this.floatingDateView, LayoutHelper.createFrame(-2, -2.0f, 49, 0.0f, 4.0f, 0.0f, 0.0f));
        GlassSourceColor blurredBackgroundSourceColor = new GlassSourceColor();
        blurredBackgroundSourceColor.setColor(0);
        ChatActivitySideControlsButtonsLayout chatActivitySideControlsButtonsLayout = new ChatActivitySideControlsButtonsLayout(context, getResourceProvider(), new BlurredBackgroundColorProviderThemed(getResourceProvider(), Theme.key_chat_messagePanelBackground), new BlurredBackgroundDrawableViewFactory(blurredBackgroundSourceColor));
        this.searchButtonLayout = chatActivitySideControlsButtonsLayout;
        chatActivitySideControlsButtonsLayout.setOnClickListener(new ButtonOnClickListener() {
            @Override
            public final void onClick(int i6, View view2) {
                OSourceMessageHistory.this.onCreateView11(i6, view2);
            }
        });
        this.searchButtonLayout.setClipChildren(false);
        this.searchButtonLayout.setClipToPadding(false);
        this.contentView.setClipChildren(false);
        this.contentView.setClipToPadding(false);
        this.contentView.addView(this.searchButtonLayout, LayoutHelper.createFrame(57, 300.0f, 85, 0.0f, 0.0f, 0.0f, 0.0f));
        updatePagedownButtonPosition();
        this.contentView.addView(this.actionBar);
        this.chatAdapter.updateRows();
        if (this.loading && this.messages.isEmpty()) {
            AndroidUtilities.updateViewVisibilityAnimated(this.progressView, true, 0.3f, true);
            this.chatListView.setEmptyView(null);
        } else {
            AndroidUtilities.updateViewVisibilityAnimated(this.progressView, false, 0.3f, true);
            this.chatListView.setEmptyView(this.emptyViewContainer);
        }
        this.chatListView.setAnimateEmptyView(true, 1);
        UndoView undoView = new UndoView(context, null, false, this.theme);
        this.undoView = undoView;
        this.contentView.addView(undoView, LayoutHelper.createFrame(-1, -2.0f, 83, 8.0f, 0.0f, 8.0f, 8.0f));
        updateEmptyPlaceholder();
        return this.fragmentView;
    }

    @Override
    public void didReceivedNotification(int i, int i2, Object... objArr) {
        ChatMessageCell chatMessageCell;
        MessageObject messageObject;
        ChatMessageCell chatMessageCell2;
        MessageObject messageObject2;
        ChatMessageCell chatMessageCell3;
        MessageObject messageObject3;
        if (i == NotificationCenter.emojiLoaded) {
            ChatListRecyclerView chatListRecyclerView = this.chatListView;
            if (chatListRecyclerView != null) {
                chatListRecyclerView.invalidateViews();
                return;
            }
            return;
        }
        if (i == NotificationCenter.messagePlayingDidStart) {
            MessageObject messageObject4 = (MessageObject) objArr[0];
            if (messageObject4.isRoundVideo()) {
                MediaController.getInstance().setTextureView(createTextureView(true), this.aspectRatioFrameLayout, this.roundVideoContainer, true);
                updateTextureViewPosition();
            }
            ChatListRecyclerView chatListRecyclerView2 = this.chatListView;
            if (chatListRecyclerView2 != null) {
                int childCount = chatListRecyclerView2.getChildCount();
                for (int i3 = 0; i3 < childCount; i3++) {
                    View childAt = this.chatListView.getChildAt(i3);
                    if ((childAt instanceof ChatMessageCell) && (messageObject3 = (chatMessageCell3 = (ChatMessageCell) childAt).getMessageObject()) != null) {
                        if (messageObject3.isVoice() || messageObject3.isMusic()) {
                            chatMessageCell3.updateButtonState(false, true, false);
                        } else if (messageObject3.isRoundVideo()) {
                            chatMessageCell3.checkVideoPlayback(!messageObject4.equals(messageObject3), null);
                            if (!MediaController.getInstance().isPlayingMessage(messageObject3) && messageObject3.audioProgress != 0.0f) {
                                messageObject3.resetPlayingProgress();
                                chatMessageCell3.invalidate();
                            }
                            int childAdapterPosition = this.chatListView.getChildAdapterPosition(chatMessageCell3);
                            if (childAdapterPosition >= 0) {
                                if (MediaController.getInstance().isPlayingMessage(messageObject3)) {
                                    this.chatLayoutManager.scrollToPositionWithOffset(childAdapterPosition, (((this.chatListView.getMeasuredHeight() - this.chatListView.getPaddingTop()) - this.chatListView.getPaddingBottom()) / 2) - (AndroidUtilities.roundPlayingMessageSize(false, false) / 2), false);
                                }
                                this.chatAdapter.notifyItemChanged(childAdapterPosition);
                            }
                        }
                    }
                }
                return;
            }
            return;
        }
        if (i == NotificationCenter.messagePlayingDidReset || i == NotificationCenter.messagePlayingPlayStateChanged) {
            ChatListRecyclerView chatListRecyclerView3 = this.chatListView;
            if (chatListRecyclerView3 != null) {
                int childCount2 = chatListRecyclerView3.getChildCount();
                for (int i4 = 0; i4 < childCount2; i4++) {
                    View childAt2 = this.chatListView.getChildAt(i4);
                    if ((childAt2 instanceof ChatMessageCell) && (messageObject = (chatMessageCell = (ChatMessageCell) childAt2).getMessageObject()) != null) {
                        if (messageObject.isVoice() || messageObject.isMusic()) {
                            chatMessageCell.updateButtonState(false, true, false);
                        } else if (messageObject.isRoundVideo() && !MediaController.getInstance().isPlayingMessage(messageObject)) {
                            chatMessageCell.checkVideoPlayback(true, null);
                        }
                    }
                }
                return;
            }
            return;
        }
        if (i != NotificationCenter.messagePlayingProgressDidChanged) {
            if (i != NotificationCenter.didSetNewWallpapper || this.fragmentView == null) {
                return;
            }
            this.contentView.setBackgroundImage(Theme.getCachedWallpaper(), Theme.isWallpaperMotion());
            this.progressView2.invalidate();
            TextView textView = this.emptyView;
            if (textView != null) {
                textView.invalidate();
            }
            this.chatListView.invalidateViews();
            return;
        }
        Integer num = (Integer) objArr[0];
        ChatListRecyclerView chatListRecyclerView4 = this.chatListView;
        if (chatListRecyclerView4 != null) {
            int childCount3 = chatListRecyclerView4.getChildCount();
            for (int i5 = 0; i5 < childCount3; i5++) {
                View childAt3 = this.chatListView.getChildAt(i5);
                if ((childAt3 instanceof ChatMessageCell) && (messageObject2 = (chatMessageCell2 = (ChatMessageCell) childAt3).getMessageObject()) != null && messageObject2.getId() == num.intValue()) {
                    MessageObject playingMessageObject = MediaController.getInstance().getPlayingMessageObject();
                    if (playingMessageObject != null) {
                        messageObject2.audioProgress = playingMessageObject.audioProgress;
                        messageObject2.audioProgressSec = playingMessageObject.audioProgressSec;
                        messageObject2.audioPlayerDuration = playingMessageObject.audioPlayerDuration;
                        chatMessageCell2.updatePlayingMessageProgress();
                        return;
                    }
                    return;
                }
            }
        }
    }

    @Override
    public boolean didSelectDialogs(final DialogsActivity dialogsActivity, final ArrayList<MessagesStorage.TopicKey> arrayList, final CharSequence charSequence, boolean z, final boolean z2, final int i, final int i2, TopicsFragment topicsFragment) {
        final ArrayList<MessageObject> forwardingMessages = getForwardingMessages();
        if (arrayList == null || arrayList.isEmpty() || forwardingMessages.isEmpty()) {
            return false;
        }
        for (int i3 = 0; i3 < arrayList.size(); i3++) {
            TLGen_Chat chat = getMessagesController().getChat(Long.valueOf(-arrayList.get(i3).dialogId));
            if (chat != null) {
                for (int i4 = 0; i4 < forwardingMessages.size(); i4++) {
                    int iCanSendMessageToChat = SendMessagesHelper.canSendMessageToChat(chat, forwardingMessages.get(i4));
                    if (iCanSendMessageToChat != 0) {
                        AlertsCreator.showSendMediaAlert(iCanSendMessageToChat, dialogsActivity, null);
                        return false;
                    }
                }
            }
        }
        return !AlertsCreator.ensurePaidMessagesMultiConfirmationTopicKeys(this.currentAccount, arrayList, (!TextUtils.isEmpty(charSequence) ? 1 : 0) + forwardingMessages.size(), new Utilities.Callback() {
            @Override
            public final void run(Object obj) {
                OSourceMessageHistory.this.onDidSelectDialogs18(arrayList, charSequence, z2, i, i2, forwardingMessages, dialogsActivity, (HashMap) obj);
            }
        });
    }

    @Override
    public ForwardContext.ForwardParams getForwardParams() {
        return this.forwardParams;
    }

    public ArrayList<MessageObject> getForwardingMessages() {
        return !this.forwardingMessages.isEmpty() ? new ArrayList<>(this.forwardingMessages) : getSelectedMessagesSorted();
    }

    @Override
    public int getNavigationBarColor() {
        return getThemedColor(Theme.key_chat_messagePanelBackground);
    }

    @Override
    public int getThemedColor(int i) {
        return Theme.getColor(i, this.theme);
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    public boolean isSwipeBackEnabled(MotionEvent motionEvent) {
        if (isSelectionUiActive()) {
            return false;
        }
        OSourceMessageHistoryTextSelectionHelper osourceMessageHistoryTextSelectionHelper = this.textSelectionHelper;
        return (osourceMessageHistoryTextSelectionHelper == null || !osourceMessageHistoryTextSelectionHelper.isInSelectionMode()) && super.isSwipeBackEnabled(motionEvent);
    }

    @Override
    public boolean onBackPressed(boolean z) {
        OSourceMessageHistoryTextSelectionHelper osourceMessageHistoryTextSelectionHelper = this.textSelectionHelper;
        if (osourceMessageHistoryTextSelectionHelper != null && osourceMessageHistoryTextSelectionHelper.isInSelectionMode()) {
            if (z) {
                this.textSelectionHelper.clear();
            }
            return false;
        }
        if (isSelectionUiActive()) {
            if (z) {
                hideActionMode();
            }
            return false;
        }
        ActionBar actionBar = this.actionBar;
        if (actionBar == null || !actionBar.isSearchFieldVisible()) {
            return super.onBackPressed(z);
        }
        if (z) {
            this.actionBar.closeSearchField();
        }
        return false;
    }

    @Override
    public void onBecomeFullyHidden() {
        UndoView undoView = this.undoView;
        if (undoView != null) {
            undoView.hide(true, 0);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration configuration) {
        Dialog dialog = this.visibleDialog;
        if (dialog instanceof DatePickerDialog) {
            dialog.dismiss();
        }
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.emojiLoaded);
        NotificationCenter.getInstance(this.currentAccount).addObserver(this, NotificationCenter.messagePlayingDidStart);
        NotificationCenter.getInstance(this.currentAccount).addObserver(this, NotificationCenter.messagePlayingPlayStateChanged);
        NotificationCenter.getInstance(this.currentAccount).addObserver(this, NotificationCenter.messagePlayingDidReset);
        NotificationCenter.getInstance(this.currentAccount).addObserver(this, NotificationCenter.messagePlayingProgressDidChanged);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.didSetNewWallpapper);
        loadMessages(true);
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        dimBehindView(null, false);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.emojiLoaded);
        NotificationCenter.getInstance(this.currentAccount).removeObserver(this, NotificationCenter.messagePlayingDidStart);
        NotificationCenter.getInstance(this.currentAccount).removeObserver(this, NotificationCenter.messagePlayingPlayStateChanged);
        NotificationCenter.getInstance(this.currentAccount).removeObserver(this, NotificationCenter.messagePlayingDidReset);
        NotificationCenter.getInstance(this.currentAccount).removeObserver(this, NotificationCenter.messagePlayingProgressDidChanged);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.didSetNewWallpapper);
        this.notificationsLocker.unlock();
        OSourceMessageHistoryTextSelectionHelper osourceMessageHistoryTextSelectionHelper = this.textSelectionHelper;
        if (osourceMessageHistoryTextSelectionHelper != null) {
            osourceMessageHistoryTextSelectionHelper.cancelAllAnimators();
            this.textSelectionHelper.clear(true);
            this.textSelectionHelper = null;
        }
        this.chatActivity = null;
    }

    @Override
    public WindowInsetsCompat onInsetsInternal(View view, WindowInsetsCompat windowInsetsCompat) {
        this.windowInsetsStateHolder.setInsets(windowInsetsCompat);
        return WindowInsetsCompat.CONSUMED;
    }

    @Override
    public void onPause() {
        super.onPause();
        dimBehindView(null, false);
        ChatActivityFragmentView chatActivityFragmentView = this.contentView;
        if (chatActivityFragmentView != null) {
            chatActivityFragmentView.onPause();
        }
        UndoView undoView = this.undoView;
        if (undoView != null) {
            undoView.hide(true, 0);
        }
        this.paused = true;
        this.wasPaused = true;
        if (AvatarPreviewer.hasVisibleInstance()) {
            AvatarPreviewer.getInstance().close();
        }
        Bulletin.removeDelegate(this);
    }

    @Override
    public void onRemoveFromParent() {
        MediaController.getInstance().setTextureView(this.videoTextureView, null, null, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        ChatActivityFragmentView chatActivityFragmentView = this.contentView;
        if (chatActivityFragmentView != null) {
            chatActivityFragmentView.onResume();
        }
        this.paused = false;
        checkScrollForLoad(false);
        if (this.wasPaused) {
            this.wasPaused = false;
            ChatActivityAdapter chatActivityAdapter = this.chatAdapter;
            if (chatActivityAdapter != null) {
                chatActivityAdapter.notifyDataSetChanged();
            }
        }
        Bulletin.addDelegate(this, new Bulletin.Delegate() {
            @Override
            public int getBottomOffset(int i) {
                return OSourceMessageHistory.this.windowInsetsStateHolder.getCurrentNavigationBarInset();
            }
        });
    }

    @Override
    public void onTransitionAnimationEnd(boolean z, boolean z2) {
        if (z) {
            this.notificationsLocker.unlock();
        }
    }

    @Override
    public void onTransitionAnimationStart(boolean z, boolean z2) {
        if (z) {
            this.notificationsLocker.lock();
        }
    }

    public void openVCard(TLGen_User user, String str, String str2, String str3) {
        try {
            File sharingDirectory = AndroidUtilities.getSharingDirectory();
            sharingDirectory.mkdirs();
            File file = new File(sharingDirectory, "vcard.vcf");
            BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(file));
            bufferedWriter.write(str);
            bufferedWriter.close();
            showDialog(new PhonebookShareAlert(this, null, user, null, file, str2, str3));
        } catch (Exception e) {
            OSourceLog.e(e);
        }
    }

    public void saveScrollPosition(boolean z) {
        ChatListRecyclerView chatListRecyclerView = this.chatListView;
        if (chatListRecyclerView == null || this.chatLayoutManager == null || chatListRecyclerView.getChildCount() <= 0) {
            return;
        }
        int top = z ? Integer.MAX_VALUE : Integer.MIN_VALUE;
        View view = null;
        int i = -1;
        for (int i2 = 0; i2 < this.chatListView.getChildCount(); i2++) {
            View childAt = this.chatListView.getChildAt(i2);
            int childAdapterPosition = this.chatListView.getChildAdapterPosition(childAt);
            if (childAdapterPosition >= 0) {
                int top2 = childAt.getTop();
                if (z) {
                    if (top2 < top) {
                        top = childAt.getTop();
                        view = childAt;
                        i = childAdapterPosition;
                    }
                } else if (top2 > top) {
                    top = childAt.getTop();
                    view = childAt;
                    i = childAdapterPosition;
                }
            }
        }
        if (view != null) {
            this.savedScrollMsgId = view instanceof ChatMessageCell ? getHistoryKey(((ChatMessageCell) view).getMessageObject()) : view instanceof ChatActionCell ? getHistoryKey(((ChatActionCell) view).getMessageObject()) : 0L;
            this.savedScrollPosition = i;
            this.savedScrollOffset = getScrollingOffsetForView(view);
        }
    }

    public void showOpenUrlAlert(final String str, boolean z) {
        if (Browser.isInternalUrl(str, null) || !z) {
            Browser.openUrl((Context) getParentActivity(), str, true);
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.OpenUrlTitle));
        builder.setMessage(LocaleController.formatString(R.string.OpenUrlAlert2, str));
        builder.setPositiveButton(LocaleController.getString(R.string.Open), new AlertDialog.OnButtonClickListener() {
            @Override
            public final void onClick(AlertDialog alertDialog, int i) {
                OSourceMessageHistory.this.onShowOpenUrlAlert22(str, alertDialog, i);
            }
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }
}
