package com.kernel.osourcegram.preferences;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.core.content.ContextCompat;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.exteragram.messenger.plugins.PluginsConstants;
import com.kernel.osourcegram.utils.OSourceLog;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;
import kotlin.text.StringsKt;
import me.vkryl.android.animator.FactorAnimator;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Adapters.SearchAdapterHelper;
import org.telegram.ui.Cells.GraySectionCell;
import org.telegram.ui.Cells.GroupCreateUserCell;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.ColoredImageSpan;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.FlickerLoadingView;
import org.telegram.ui.Components.FragmentFloatingButton;
import org.telegram.ui.Components.FragmentSearchField;
import org.telegram.ui.Components.FragmentSpansContainer;
import org.telegram.ui.Components.GroupCreateSpan;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.StickerEmptyView;
import org.telegram.ui.Components.inset.WindowAnimatedInsetsProvider;
import org.telegram.ui.HeaderShadowView;
import org.telegram.ui.LaunchActivity;

public final class SaveExclusionsSelectActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate, FactorAnimator.Target, View.OnClickListener, WindowAnimatedInsetsProvider.Listener {
    private static final int CHATS_START_ROW;
    public static final Companion INSTANCE = new Companion(null);
    private static final int ROW_CHATS_HEADER;
    private static final List<Companion.Category> categories;
    private View actionBarBackgroundView;
    private Adapter adapter;
    private GroupCreateSpan currentDeletingSpan;
    private StickerEmptyView emptyView;
    private FragmentFloatingButton floatingButton;
    private HeaderShadowView headerShadowView;
    private int imeInsetAnimatedHeight;
    private final int initialFlags;
    private final Collection<Long> initialIds;
    private LinearLayoutManager layoutManager;
    private RecyclerListView listView;
    private int maxSize;
    private int navigationBarHeight;
    private final Function2<ArrayList<Long>, Integer, Unit> onDone;
    private FragmentSearchField searchField;
    private boolean searchWas;
    private boolean searching;
    private FragmentSpansContainer spansContainer;
    private final String titleText;
    private final FactorAnimator animatorSelectorContainerHeight = new FactorAnimator(0, this, CubicBezierInterpolator.EASE_OUT_QUINT, 350);
    private final HashMap<Companion.Category, GroupCreateSpan> categorySpans = new HashMap<>();
    private final ArrayList<Long> hiddenIds = new ArrayList<>();

    private static final class ScaledIcon extends DrawableWrapper {
        private final Drawable icon;
        private final float scale;

        ScaledIcon(Drawable icon, float scale) {
            super(icon);
            this.icon = icon;
            this.scale = scale;
        }

        @Override
        public int getIntrinsicWidth() {
            return (int) (icon.getIntrinsicWidth() * scale);
        }

        @Override
        public int getIntrinsicHeight() {
            return (int) (icon.getIntrinsicHeight() * scale);
        }
    }

    public final class Adapter extends RecyclerListView.SelectionAdapter {
        private final Context context;
        private Runnable searchRunnable;
        private boolean searching;
        private final ArrayList<TLObject> chats = new ArrayList<>();
        private ArrayList<Object> searchResult = new ArrayList<>();
        private ArrayList<CharSequence> searchResultNames = new ArrayList<>();
        private final SearchAdapterHelper searchAdapterHelper = new SearchAdapterHelper(false);

        public static void $r8$lambda$XAY8icbJt1dXMacxvsSgh6mBY_w(Adapter adapter, SaveExclusionsSelectActivity saveExclusionsSelectActivity, int i) {
            if (adapter.searchRunnable == null && !adapter.searchAdapterHelper.isSearchInProgress() && adapter.getItemCount() == 0) {
                StickerEmptyView stickerEmptyView = saveExclusionsSelectActivity.emptyView;
                if (stickerEmptyView == null) {
                    stickerEmptyView = null;
                }
                stickerEmptyView.showProgress(false, true);
            }
            adapter.notifyDataSetChanged();
        }
        public static void m2564$r8$lambda$foZTkt0YTphnwBfKlhK35GHQE(final Adapter adapter, final String str) {
            adapter.searchAdapterHelper.queryServerSearch(str, true, true, true, true, false, 0L, false, 0, 0);
            Runnable runnable = new Runnable() {
                @Override
                public final void run() {
                    adapter.searchLocal(str);
                }
            };
            adapter.searchRunnable = runnable;
            Utilities.searchQueue.postRunnable(runnable);
        }

        public static void $r8$lambda$v8UpBBD6IhRrZ7UMqxOp3HmbwZs(Adapter adapter, ArrayList arrayList, ArrayList arrayList2, SaveExclusionsSelectActivity saveExclusionsSelectActivity) {
            if (adapter.searching) {
                adapter.searchRunnable = null;
                adapter.searchResult = arrayList;
                adapter.searchResultNames = arrayList2;
                adapter.searchAdapterHelper.mergeResults(arrayList);
                adapter.notifyDataSetChanged();
                if (adapter.searchAdapterHelper.isSearchInProgress() || adapter.getItemCount() != 0) {
                    return;
                }
                StickerEmptyView stickerEmptyView = saveExclusionsSelectActivity.emptyView;
                (stickerEmptyView != null ? stickerEmptyView : null).showProgress(false, true);
            }
        }

        public Adapter(Context context) {
            TLGen_User user;
            this.context = context;
            boolean z = false;
            for (TLGen_Dialog dialog : SaveExclusionsSelectActivity.this.getMessagesController().getAllDialogs()) {
                if (DialogObject.isEncryptedDialog(dialog.id)) {
                    TLObject peer = SaveExclusionsSelectActivity.this.getPeer(dialog.id);
                    if (peer != null) {
                        this.chats.add(peer);
                    }
                } else {
                    boolean zIsUserDialog = DialogObject.isUserDialog(dialog.id);
                    SaveExclusionsSelectActivity saveExclusionsSelectActivity = SaveExclusionsSelectActivity.this;
                    if (zIsUserDialog) {
                        TLGen_User user2 = saveExclusionsSelectActivity.getMessagesController().getUser(Long.valueOf(dialog.id));
                        if (user2 != null) {
                            this.chats.add(user2);
                            if (UserObject.isUserSelf(user2)) {
                                z = true;
                            }
                        }
                    } else {
                        TLGen_Chat chat = saveExclusionsSelectActivity.getMessagesController().getChat(Long.valueOf(-dialog.id));
                        if (chat != null) {
                            this.chats.add(chat);
                        }
                    }
                }
            }
            if (!z && (user = SaveExclusionsSelectActivity.this.getMessagesController().getUser(Long.valueOf(SaveExclusionsSelectActivity.this.getUserConfig().clientUserId))) != null) {
                this.chats.add(0, user);
            }
            this.searchAdapterHelper.setAllowGlobalResults(false);
            SearchAdapterHelper searchAdapterHelper = this.searchAdapterHelper;
            final SaveExclusionsSelectActivity saveExclusionsSelectActivity2 = SaveExclusionsSelectActivity.this;
            searchAdapterHelper.setDelegate(new SearchAdapterHelper.SearchAdapterHelperDelegate() {
                @Override
                public final void onDataSetChanged(int i) {
                    SaveExclusionsSelectActivity.Adapter.$r8$lambda$XAY8icbJt1dXMacxvsSgh6mBY_w(Adapter.this, saveExclusionsSelectActivity2, i);
                }
            });
        }

        private final String getPublicUsername(TLObject obj) {
            if (obj instanceof TLGen_User) {
                return ((TLGen_User) obj).username;
            }
            if (obj instanceof TLGen_Chat) {
                return ChatObject.getPublicUsername((TLGen_Chat) obj);
            }
            return null;
        }

        private final CharSequence highlightUsername(String objectUserName) {
            String lastFoundUsername = this.searchAdapterHelper.getLastFoundUsername();
            if (StringsKt.startsWith(lastFoundUsername, "@", false)) {
                lastFoundUsername = lastFoundUsername.substring(1);
            }
            SpannableStringBuilder spannableStringBuilderAppend = new SpannableStringBuilder("@").append((CharSequence) objectUserName);
            int iIndexOfIgnoreCase = AndroidUtilities.indexOfIgnoreCase(objectUserName, lastFoundUsername);
            if (iIndexOfIgnoreCase != -1) {
                int length = lastFoundUsername.length();
                if (iIndexOfIgnoreCase == 0) {
                    length++;
                } else {
                    iIndexOfIgnoreCase++;
                }
                spannableStringBuilderAppend.setSpan(new ForegroundColorSpan(SaveExclusionsSelectActivity.this.getThemedColor(Theme.key_windowBackgroundWhiteBlueText4)), iIndexOfIgnoreCase, length + iIndexOfIgnoreCase, 33);
            }
            return spannableStringBuilderAppend;
        }
        public final void searchLocal(String query) {
            TLObject user;
            String lowerCase;
            String publicUsername;
            List list;
            Iterator<TLObject> it;
            String str;
            CharSequence charSequenceGenerateSearchName;
            String lowerCase2 = StringsKt.trim((CharSequence) query).toString().toLowerCase(Locale.ROOT);
            if (lowerCase2.length() == 0) {
                updateSearchResults(new ArrayList<>(), new ArrayList<>());
                return;
            }
            String translitString = LocaleController.getInstance().getTranslitString(lowerCase2);
            String str2 = null;
            if (Intrinsics.areEqual(lowerCase2, translitString) || translitString == null || translitString.length() == 0) {
                translitString = null;
            }
            List listListOfNotNull = CollectionsKt.listOfNotNull((Object[]) new String[]{lowerCase2, translitString});
            ArrayList<Object> arrayList = new ArrayList<>();
            ArrayList<CharSequence> arrayList2 = new ArrayList<>();
            Iterator<TLObject> it2 = this.chats.iterator();
            while (it2.hasNext()) {
                TLObject next = it2.next();
                if (next instanceof TLRPC.EncryptedChat) {
                    user = SaveExclusionsSelectActivity.this.getMessagesController().getUser(Long.valueOf(((TLRPC.EncryptedChat) next).user_id));
                } else {
                    user = next;
                }
                boolean z = user instanceof TLGen_User;
                if (z) {
                    TLGen_User user2 = (TLGen_User) user;
                    lowerCase = (UserObject.isUserSelf(user2) ? LocaleController.getString(R.string.SavedMessages) : ContactsController.formatName(user2.first_name, user2.last_name)).toLowerCase(Locale.ROOT);
                    publicUsername = UserObject.getPublicUsername(user2);
                } else if (user instanceof TLGen_Chat) {
                    TLGen_Chat chat = (TLGen_Chat) user;
                    lowerCase = chat.title.toLowerCase(Locale.ROOT);
                    publicUsername = ChatObject.getPublicUsername(chat);
                } else {
                    continue;
                }
                String translitString2 = LocaleController.getInstance().getTranslitString(lowerCase);
                if (Intrinsics.areEqual(lowerCase, translitString2)) {
                    translitString2 = str2;
                }
                for (Object variant : listListOfNotNull) {
                    final String str3 = (String) variant;
                    final boolean nameMatches = StringsKt.startsWith(lowerCase, str3, false) || StringsKt.contains(lowerCase, " " + str3, false)
                            || translitString2 != null && (StringsKt.startsWith(translitString2, str3, false) || StringsKt.contains(translitString2, " " + str3, false));
                    if (nameMatches) {
                        if (z && UserObject.isUserSelf((TLGen_User) user)) {
                            arrayList2.add(AndroidUtilities.generateSearchName(LocaleController.getString(R.string.SavedMessages), null, str3));
                        } else if (z) {
                            final TLGen_User user3 = (TLGen_User) user;
                            arrayList2.add(AndroidUtilities.generateSearchName(user3.first_name, user3.last_name, str3));
                        } else {
                            arrayList2.add(AndroidUtilities.generateSearchName(((TLGen_Chat) user).title, null, str3));
                        }
                        arrayList.add(next);
                        break;
                    }
                    if (publicUsername != null && StringsKt.startsWith(publicUsername, str3, false)) {
                        arrayList2.add(AndroidUtilities.generateSearchName("@".concat(publicUsername), null, "@" + str3));
                        arrayList.add(next);
                        break;
                    }
                }
            }
            updateSearchResults(arrayList, arrayList2);
        }

        private final void updateSearchResults(final ArrayList<Object> results, final ArrayList<CharSequence> names) {
            final SaveExclusionsSelectActivity saveExclusionsSelectActivity = SaveExclusionsSelectActivity.this;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    SaveExclusionsSelectActivity.Adapter.$r8$lambda$v8UpBBD6IhRrZ7UMqxOp3HmbwZs(Adapter.this, results, names, saveExclusionsSelectActivity);
                }
            });
        }

        @Override
        public int getItemCount() {
            int size;
            int size2;
            if (this.searching) {
                size = this.searchResult.size();
                size2 = this.searchAdapterHelper.getLocalServerSearch().size();
            } else {
                size = SaveExclusionsSelectActivity.CHATS_START_ROW;
                size2 = this.chats.size();
            }
            return size + size2;
        }

        @Override
        public int getItemViewType(int position) {
            if (this.searching) {
                return 1;
            }
            return (position == 0 || position == SaveExclusionsSelectActivity.ROW_CHATS_HEADER) ? 0 : 1;
        }

        public final boolean getSearching() {
            return this.searching;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return holder.getItemViewType() == 1;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            TLObject tLObject;
            CharSequence charSequenceHighlightUsername;
            int itemViewType = holder.getItemViewType();
            View view = holder.itemView;
            if (itemViewType == 0) {
                ((GraySectionCell) view).setText(LocaleController.getString(position == 0 ? R.string.FilterChatTypes : R.string.FilterChats));
                return;
            }
            GroupCreateUserCell groupCreateUserCell = (GroupCreateUserCell) view;
            CharSequence string = null;
            if (!this.searching && position < SaveExclusionsSelectActivity.ROW_CHATS_HEADER) {
                Companion.Category category = SaveExclusionsSelectActivity.INSTANCE.getCategories().get(position - 1);
                groupCreateUserCell.setObject(category.getKey(), LocaleController.getString(category.getTitle()), null);
            } else if (this.searching) {
                if (position < this.searchResult.size()) {
                    tLObject = (TLObject) this.searchResult.get(position);
                    charSequenceHighlightUsername = this.searchResultNames.get(position);
                    String publicUsername = getPublicUsername(tLObject);
                    if (tLObject instanceof TLRPC.EncryptedChat) {
                        string = charSequenceHighlightUsername;
                        charSequenceHighlightUsername = LocaleController.getString(R.string.AccDescrSecretChat);
                    } else if (TextUtils.isEmpty(publicUsername) || !charSequenceHighlightUsername.toString().startsWith("@" + publicUsername)) {
                        // The name matched, not the username.
                        string = charSequenceHighlightUsername;
                        charSequenceHighlightUsername = null;
                    }
                } else {
                    tLObject = this.searchAdapterHelper.getLocalServerSearch().get(position - this.searchResult.size());
                    String publicUsername2 = getPublicUsername(tLObject);
                    charSequenceHighlightUsername = !TextUtils.isEmpty(publicUsername2) ? highlightUsername(publicUsername2) : null;
                }
                groupCreateUserCell.setObject(tLObject, string, charSequenceHighlightUsername);
            } else {
                TLObject tLObject2 = this.chats.get(position - SaveExclusionsSelectActivity.CHATS_START_ROW);
                groupCreateUserCell.setObject(tLObject2, null, tLObject2 instanceof TLRPC.EncryptedChat ? LocaleController.getString(R.string.AccDescrSecretChat) : null);
            }
            groupCreateUserCell.setChecked(SaveExclusionsSelectActivity.this.isChecked(groupCreateUserCell.getObject()), false);
            groupCreateUserCell.setCheckBoxEnabled(true);
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new RecyclerListView.Holder(viewType == 0 ? new GraySectionCell(this.context) : new GroupCreateUserCell(this.context, 1, 0, true));
        }

        @Override
        public void onViewRecycled(RecyclerView.ViewHolder holder) {
            View view = holder.itemView;
            GroupCreateUserCell groupCreateUserCell = view instanceof GroupCreateUserCell ? (GroupCreateUserCell) view : null;
            if (groupCreateUserCell != null) {
                groupCreateUserCell.recycle();
            }
        }

        public final void searchDialogs(final String query) {
            Runnable runnable = this.searchRunnable;
            if (runnable != null) {
                Utilities.searchQueue.cancelRunnable(runnable);
            }
            this.searchRunnable = null;
            this.searchResult.clear();
            this.searchResultNames.clear();
            this.searchAdapterHelper.mergeResults(null);
            this.searchAdapterHelper.queryServerSearch(null, true, true, true, true, false, 0L, false, 0, 0);
            notifyDataSetChanged();
            if (TextUtils.isEmpty(query)) {
                return;
            }
            Runnable runnable2 = new Runnable() {
                @Override
                public final void run() {
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public final void run() {
                            SaveExclusionsSelectActivity.Adapter.m2564$r8$lambda$foZTkt0YTphnwBfKlhK35GHQE(Adapter.this, query);
                        }
                    });
                }
            };
            this.searchRunnable = runnable2;
            Utilities.searchQueue.postRunnable(runnable2, 300L);
        }

        public final void setSearching(boolean value) {
            if (this.searching == value) {
                return;
            }
            this.searching = value;
            notifyDataSetChanged();
        }
    }

    public static final class Companion {

        public static final class Category {
            private final int avatarType;
            private final int colorIndex;
            private final int flag;
            private final int icon;
            private final float iconScale;
            private final String key;
            private final int title;

            public Category(String str, int i, int i2, int i3, int i4, int i5, float f) {
                this.key = str;
                this.flag = i;
                this.title = i2;
                this.avatarType = i3;
                this.colorIndex = i4;
                this.icon = i5;
                this.iconScale = f;
            }

            public Category(String str, int i, int i2, int i3, int i4, int i5, float f, int i6, DefaultConstructorMarker defaultConstructorMarker) {
                this(str, i, i2, i3, (i6 & 16) != 0 ? -1 : i4, (i6 & 32) != 0 ? 0 : i5, (i6 & 64) != 0 ? 1.0f : f);
            }

            public final int getAvatarType() {
                return this.avatarType;
            }

            public final int getColorIndex() {
                return this.colorIndex;
            }

            public final int getFlag() {
                return this.flag;
            }

            public final int getIcon() {
                return this.icon;
            }

            public final float getIconScale() {
                return this.iconScale;
            }

            public final String getKey() {
                return this.key;
            }

            public final int getTitle() {
                return this.title;
            }
        }

        private Companion() {
        }

        public Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @JvmStatic
        public final Drawable createSecretChatLock(Context context, Theme.ResourcesProvider resourcesProvider) {
            Drawable drawableMutate;
            Drawable drawable = ContextCompat.getDrawable(context, R.drawable.list_secret);
            if (drawable == null || (drawableMutate = drawable.mutate()) == null) {
                return null;
            }
            drawableMutate.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_chats_secretIcon, resourcesProvider), PorterDuff.Mode.SRC_IN));
            return drawableMutate;
        }

        public final List<Category> getCategories() {
            return SaveExclusionsSelectActivity.categories;
        }

        @JvmStatic
        public final String setCategoryAvatar(Context context, String key, AvatarDrawable avatarDrawable, Theme.ResourcesProvider resourcesProvider) {
            Drawable drawable;
            Category category;
            Drawable drawableMutate;
            Iterator<Category> it = getCategories().iterator();
            do {
                drawable = null;
                if (!it.hasNext()) {
                    throw new java.util.NoSuchElementException("Collection contains no element matching the predicate.");
                }
                category = (Category) it.next();
            } while (!Intrinsics.areEqual(category.getKey(), key));
            avatarDrawable.setAvatarType(category.getAvatarType());
            if (category.getColorIndex() >= 0) {
                avatarDrawable.setColor(Theme.getColor(Theme.keys_avatar_background[category.getColorIndex()], resourcesProvider), Theme.getColor(Theme.keys_avatar_background2[category.getColorIndex()], resourcesProvider));
            }
            if (category.getIcon() != 0) {
                Drawable drawable2 = ContextCompat.getDrawable(context, category.getIcon());
                if (drawable2 != null && (drawableMutate = drawable2.mutate()) != null) {
                    drawableMutate.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_avatar_text, resourcesProvider), PorterDuff.Mode.SRC_IN));
                    drawable = drawableMutate;
                }
                if (drawable != null && category.getIconScale() != 1.0f) {
                    drawable = new ScaledIcon(drawable, category.getIconScale());
                }
                avatarDrawable.setCustomIcon(drawable);
            }
            return LocaleController.getString(category.getTitle());
        }

        @JvmStatic
        public final CharSequence withSecretChatLock(Context context, CharSequence name) {
            Drawable drawableMutate;
            Drawable drawable = ContextCompat.getDrawable(context, R.drawable.list_secret);
            if (drawable == null || (drawableMutate = drawable.mutate()) == null) {
                return name;
            }
            SpannableStringBuilder spannableStringBuilderAppend = new SpannableStringBuilder("l ").append(name);
            spannableStringBuilderAppend.setSpan(new ColoredImageSpan(drawableMutate), 0, 1, 33);
            return spannableStringBuilderAppend;
        }
    }

    public static void $r8$lambda$KK2G8fm7y2aIMvJA2hzwMAONj8A(SaveExclusionsSelectActivity saveExclusionsSelectActivity, View view) {
        FragmentSearchField fragmentSearchField = saveExclusionsSelectActivity.searchField;
        if (fragmentSearchField == null) {
            fragmentSearchField = null;
        }
        fragmentSearchField.editText.clearFocus();
        FragmentSearchField fragmentSearchField2 = saveExclusionsSelectActivity.searchField;
        if (fragmentSearchField2 == null) {
            fragmentSearchField2 = null;
        }
        fragmentSearchField2.editText.requestFocus();
        FragmentSearchField fragmentSearchField3 = saveExclusionsSelectActivity.searchField;
        AndroidUtilities.showKeyboard((fragmentSearchField3 != null ? fragmentSearchField3 : null).editText);
    }

    public static WindowInsetsCompat $r8$lambda$Wcr4FwuOYYrlhPziHh9NIK73icY(SaveExclusionsSelectActivity saveExclusionsSelectActivity, View view, WindowInsetsCompat windowInsetsCompat) {
        saveExclusionsSelectActivity.navigationBarHeight = AndroidUtilities.getDefaultWindowInsets(windowInsetsCompat, false).bottom;
        saveExclusionsSelectActivity.updateListViewPadding();
        saveExclusionsSelectActivity.updateFloatingButtonY();
        return WindowInsetsCompat.CONSUMED;
    }

    public static void m2560$r8$lambda$YWRBqnojeGWv7JN9MImIdeHdnI(ArrayList arrayList, SaveExclusionsSelectActivity saveExclusionsSelectActivity, ArrayList arrayList2, ArrayList arrayList3, Ref.ObjectRef objectRef, ArrayList arrayList4, Ref.ObjectRef objectRef2, CountDownLatch countDownLatch) {
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Object obj = arrayList.get(i);
            i++;
            TLRPC.EncryptedChat encryptedChat = saveExclusionsSelectActivity.getMessagesStorage().getEncryptedChat(((Number) obj).intValue());
            if (encryptedChat != null) {
                arrayList2.add(encryptedChat);
                if (saveExclusionsSelectActivity.getMessagesController().getUser(Long.valueOf(encryptedChat.user_id)) == null) {
                    arrayList3.add(Long.valueOf(encryptedChat.user_id));
                }
            }
        }
        if (!arrayList3.isEmpty()) {
            objectRef.element = saveExclusionsSelectActivity.getMessagesStorage().getUsers(arrayList3);
        }
        if (!arrayList4.isEmpty()) {
            objectRef2.element = saveExclusionsSelectActivity.getMessagesStorage().getChats(arrayList4);
        }
        countDownLatch.countDown();
    }

    static {
        int i = 0;
        int i2 = 0;
        List<Companion.Category> listListOf = CollectionsKt.listOf(new Companion.Category[]{new Companion.Category("osource_private_chats", 4, R.string.MessageSavingSaveMediaInPrivateChats, 4, 0, 0, 0.0f, 112, null), new Companion.Category("osource_secret_chats", 128, R.string.SaveExclusionsSecretChats, 0, 3, R.drawable.msg_filled_lockedrecord, 0.85f), new Companion.Category("osource_bot_dialogs", 1, R.string.SaveExclusionsBotDialogs, 8, 0, 0, 0.0f, 112, null), new Companion.Category("osource_private_groups", 64, R.string.MessageSavingSaveMediaInPrivateGroups, 6, 4, i, 0.0f, 96, null), new Companion.Category("osource_public_groups", 32, R.string.MessageSavingSaveMediaInPublicGroups, 6, i, 0, 0.0f, 112, null), new Companion.Category("osource_private_channels", 16, R.string.MessageSavingSaveMediaInPrivateChannels, 7, 6, i2, 0.0f, 96, null), new Companion.Category("osource_public_channels", 8, R.string.MessageSavingSaveMediaInPublicChannels, 7, i2, 0, 0.0f, 112, null), new Companion.Category("osource_bot_messages", 2, R.string.SaveExclusionsBotsInGroups, i2, 2, R.drawable.filled_premium_bots, 0.0f, 64, null)});
        categories = listListOf;
        ROW_CHATS_HEADER = listListOf.size() + 1;
        CHATS_START_ROW = listListOf.size() + 2;
    }

    public SaveExclusionsSelectActivity(String str, Collection<Long> collection, int i, Function2<ArrayList<Long>, Integer, Unit> function2) {
        this.titleText = str;
        this.initialIds = collection;
        this.initialFlags = i;
        this.onDone = function2;
    }

    private final GroupCreateSpan addSpan(Object obj) {
        FragmentSearchField fragmentSearchField = this.searchField;
        if (fragmentSearchField == null) {
            fragmentSearchField = null;
        }
        GroupCreateSpan groupCreateSpan = new GroupCreateSpan(fragmentSearchField.editText.getContext(), obj);
        FragmentSpansContainer fragmentSpansContainer = this.spansContainer;
        (fragmentSpansContainer != null ? fragmentSpansContainer : null).addSpan(groupCreateSpan);
        groupCreateSpan.setOnClickListener(this);
        return groupCreateSpan;
    }
    public final boolean checkDiscard(boolean invoked) {
        ArrayList<Long> selectedIds = getSelectedIds();
        if (getSelectedFlags() == this.initialFlags && selectedIds.size() == this.initialIds.size() && this.initialIds.containsAll(selectedIds)) {
            return true;
        }
        if (!invoked) {
            return false;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.FilterDiscardTitle));
        builder.setMessage(LocaleController.getString(R.string.SaveExclusionsDiscardAlert));
        builder.setPositiveButton(LocaleController.getString(R.string.ApplyTheme), new AlertDialog.OnButtonClickListener() {
            @Override
            public final void onClick(AlertDialog alertDialog, int i) {
                SaveExclusionsSelectActivity.this.onDonePressed();
            }
        });
        builder.setNegativeButton(LocaleController.getString(R.string.PassportDiscard), new AlertDialog.OnButtonClickListener() {
            @Override
            public final void onClick(AlertDialog alertDialog, int i) {
                SaveExclusionsSelectActivity.this.finishFragment();
            }
        });
        showDialog(builder.create());
        return false;
    }
    public final void checkVisibleRows() {
        RecyclerListView recyclerListView = this.listView;
        if (recyclerListView == null) {
            recyclerListView = null;
        }
        int childCount = recyclerListView.getChildCount();
        for (int i = 0; i < childCount; i++) {
            RecyclerListView recyclerListView2 = this.listView;
            if (recyclerListView2 == null) {
                recyclerListView2 = null;
            }
            View childAt = recyclerListView2.getChildAt(i);
            if (childAt instanceof GroupCreateUserCell) {
                GroupCreateUserCell groupCreateUserCell = (GroupCreateUserCell) childAt;
                groupCreateUserCell.setChecked(isChecked(groupCreateUserCell.getObject()), true);
            }
        }
    }
    public final void closeSearch() {
        this.searching = false;
        this.searchWas = false;
        Adapter adapter = this.adapter;
        if (adapter == null) {
            adapter = null;
        }
        adapter.setSearching(false);
        Adapter adapter2 = this.adapter;
        if (adapter2 == null) {
            adapter2 = null;
        }
        adapter2.searchDialogs(null);
        RecyclerListView recyclerListView = this.listView;
        (recyclerListView != null ? recyclerListView : null).setVerticalScrollBarEnabled(false);
    }

    @JvmStatic
    public static final Drawable createSecretChatLock(Context context, Theme.ResourcesProvider resourcesProvider) {
        return INSTANCE.createSecretChatLock(context, resourcesProvider);
    }

    private final Long getDialogId(Object obj) {
        if (obj instanceof TLGen_User) {
            return Long.valueOf(((TLGen_User) obj).id);
        }
        if (obj instanceof TLGen_Chat) {
            return Long.valueOf(-((TLGen_Chat) obj).id);
        }
        if (obj instanceof TLRPC.EncryptedChat) {
            return Long.valueOf(DialogObject.makeEncryptedDialogId(((TLRPC.EncryptedChat) obj).id));
        }
        return null;
    }
    public final TLObject getPeer(long dialogId) {
        TLRPC.EncryptedChat encryptedChat;
        if (DialogObject.isUserDialog(dialogId)) {
            return getMessagesController().getUser(Long.valueOf(dialogId));
        }
        if (DialogObject.isChatDialog(dialogId)) {
            return getMessagesController().getChat(Long.valueOf(-dialogId));
        }
        if (!DialogObject.isEncryptedDialog(dialogId) || (encryptedChat = getMessagesController().getEncryptedChat(Integer.valueOf(DialogObject.getEncryptedChatId(dialogId)))) == null || getMessagesController().getUser(Long.valueOf(encryptedChat.user_id)) == null) {
            return null;
        }
        return encryptedChat;
    }

    private final int getSelectedFlags() {
        Iterator<Companion.Category> it = this.categorySpans.keySet().iterator();
        int flag = 0;
        while (it.hasNext()) {
            flag |= it.next().getFlag();
        }
        return flag;
    }

    private final ArrayList<Long> getSelectedIds() {
        ArrayList<Long> arrayList = new ArrayList<>(this.hiddenIds);
        FragmentSpansContainer fragmentSpansContainer = this.spansContainer;
        if (fragmentSpansContainer == null) {
            fragmentSpansContainer = null;
        }
        int size = fragmentSpansContainer.selectedContacts.size();
        for (int i = 0; i < size; i++) {
            FragmentSpansContainer fragmentSpansContainer2 = this.spansContainer;
            if (fragmentSpansContainer2 == null) {
                fragmentSpansContainer2 = null;
            }
            arrayList.add(Long.valueOf(fragmentSpansContainer2.selectedContacts.keyAt(i)));
        }
        return arrayList;
    }
    public final boolean isChecked(Object obj) {
        if (obj instanceof String) {
            Set<Companion.Category> setKeySet = this.categorySpans.keySet();
            if (setKeySet != null && setKeySet.isEmpty()) {
                return false;
            }
            Iterator<Companion.Category> it = setKeySet.iterator();
            while (it.hasNext()) {
                if (Intrinsics.areEqual(((Companion.Category) it.next()).getKey(), obj)) {
                    return true;
                }
            }
            return false;
        }
        Long dialogId = getDialogId(obj);
        if (dialogId != null) {
            long jLongValue = dialogId.longValue();
            FragmentSpansContainer fragmentSpansContainer = this.spansContainer;
            if (fragmentSpansContainer == null) {
                fragmentSpansContainer = null;
            }
            if (fragmentSpansContainer.selectedContacts.indexOfKey(jLongValue) >= 0) {
                return true;
            }
        }
        return false;
    }

    private final void loadMissingPeers() {
        final ArrayList arrayList = new ArrayList();
        final ArrayList arrayList2 = new ArrayList();
        final ArrayList arrayList3 = new ArrayList();
        Iterator<Long> it = this.initialIds.iterator();
        while (it.hasNext()) {
            long jLongValue = it.next().longValue();
            if (DialogObject.isUserDialog(jLongValue) && getMessagesController().getUser(Long.valueOf(jLongValue)) == null) {
                arrayList.add(Long.valueOf(jLongValue));
            } else {
                if (DialogObject.isChatDialog(jLongValue)) {
                    long j = -jLongValue;
                    if (getMessagesController().getChat(Long.valueOf(j)) == null) {
                        arrayList2.add(Long.valueOf(j));
                    }
                }
                if (DialogObject.isEncryptedDialog(jLongValue)) {
                    TLRPC.EncryptedChat encryptedChat = getMessagesController().getEncryptedChat(Integer.valueOf(DialogObject.getEncryptedChatId(jLongValue)));
                    if (encryptedChat == null) {
                        arrayList3.add(Integer.valueOf(DialogObject.getEncryptedChatId(jLongValue)));
                    } else if (getMessagesController().getUser(Long.valueOf(encryptedChat.user_id)) == null) {
                        arrayList.add(Long.valueOf(encryptedChat.user_id));
                    }
                }
            }
        }
        if (arrayList.isEmpty() && arrayList2.isEmpty() && arrayList3.isEmpty()) {
            return;
        }
        final ArrayList arrayList4 = new ArrayList();
        final Ref.ObjectRef objectRef = new Ref.ObjectRef();
        objectRef.element = new ArrayList();
        final Ref.ObjectRef objectRef2 = new Ref.ObjectRef();
        objectRef2.element = new ArrayList();
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        getMessagesStorage().getStorageQueue().postRunnable(new Runnable() {
            @Override
            public final void run() {
                SaveExclusionsSelectActivity.m2560$r8$lambda$YWRBqnojeGWv7JN9MImIdeHdnI(arrayList3, SaveExclusionsSelectActivity.this, arrayList4, arrayList, objectRef, arrayList2, objectRef2, countDownLatch);
            }
        });
        try {
            countDownLatch.await(2, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            OSourceLog.e(e);
        }
        getMessagesController().putUsers((ArrayList) objectRef.element, true);
        getMessagesController().putChats((ArrayList) objectRef2.element, true);
        Iterator it2 = arrayList4.iterator();
        while (it2.hasNext()) {
            getMessagesController().putEncryptedChat((TLRPC.EncryptedChat) it2.next(), true);
        }
    }
    public final void onDonePressed() {
        this.onDone.invoke(getSelectedIds(), Integer.valueOf(getSelectedFlags()));
        finishFragment();
    }
    public final void onItemClick(View view) {
        Object next;
        if (view instanceof GroupCreateUserCell) {
            Object object = ((GroupCreateUserCell) view).getObject();
            if (object instanceof String) {
                Iterator<Companion.Category> it = categories.iterator();
                do {
                    if (!it.hasNext()) {
                        next = null;
                        break;
                    }
                    next = it.next();
                } while (!Intrinsics.areEqual(((Companion.Category) next).getKey(), object));
                Companion.Category category = (Companion.Category) next;
                if (category == null) {
                    return;
                }
                GroupCreateSpan groupCreateSpan = this.categorySpans.get(category);
                if (groupCreateSpan != null) {
                    FragmentSpansContainer fragmentSpansContainer = this.spansContainer;
                    (fragmentSpansContainer != null ? fragmentSpansContainer : null).removeSpan(groupCreateSpan);
                } else {
                    this.categorySpans.put(category, addSpan(category.getKey()));
                }
            } else {
                boolean z = object instanceof TLGen_User;
                if (!z && !(object instanceof TLGen_Chat) && !(object instanceof TLRPC.EncryptedChat)) {
                    return;
                }
                FragmentSpansContainer fragmentSpansContainer2 = this.spansContainer;
                if (fragmentSpansContainer2 == null) {
                    fragmentSpansContainer2 = null;
                }
                GroupCreateSpan groupCreateSpan2 = fragmentSpansContainer2.selectedContacts.get(getDialogId(object).longValue());
                if (groupCreateSpan2 != null) {
                    FragmentSpansContainer fragmentSpansContainer3 = this.spansContainer;
                    if (fragmentSpansContainer3 == null) {
                        fragmentSpansContainer3 = null;
                    }
                    fragmentSpansContainer3.removeSpan(groupCreateSpan2);
                } else {
                    if (z) {
                        getMessagesController().putUser((TLGen_User) object, !this.searching);
                    } else if (object instanceof TLGen_Chat) {
                        getMessagesController().putChat((TLGen_Chat) object, !this.searching);
                    }
                    addSpan(object);
                }
                if (this.searching || this.searchWas) {
                    FragmentSearchField fragmentSearchField = this.searchField;
                    if (fragmentSearchField == null) {
                        fragmentSearchField = null;
                    }
                    AndroidUtilities.showKeyboard(fragmentSearchField.editText);
                }
                FragmentSearchField fragmentSearchField2 = this.searchField;
                if (fragmentSearchField2 == null) {
                    fragmentSearchField2 = null;
                }
                if (fragmentSearchField2.editText.length() > 0) {
                    FragmentSearchField fragmentSearchField3 = this.searchField;
                    if (fragmentSearchField3 == null) {
                        fragmentSearchField3 = null;
                    }
                    fragmentSearchField3.editText.setText((CharSequence) null);
                }
            }
            checkVisibleRows();
        }
    }

    @JvmStatic
    public static final String setCategoryAvatar(Context context, String str, AvatarDrawable avatarDrawable, Theme.ResourcesProvider resourcesProvider) {
        return INSTANCE.setCategoryAvatar(context, str, avatarDrawable, resourcesProvider);
    }
    public final void updateFloatingButtonY() {
        FragmentFloatingButton fragmentFloatingButton = this.floatingButton;
        if (fragmentFloatingButton == null) {
            fragmentFloatingButton = null;
        }
        fragmentFloatingButton.setTranslationY(-Math.max(this.navigationBarHeight, this.imeInsetAnimatedHeight));
    }
    public final void updateHeaderY() {
        FragmentSearchField fragmentSearchField = this.searchField;
        if (fragmentSearchField == null) {
            fragmentSearchField = null;
        }
        fragmentSearchField.setTranslationY(this.animatorSelectorContainerHeight.getFactor());
        HeaderShadowView headerShadowView = this.headerShadowView;
        (headerShadowView != null ? headerShadowView : null).setTranslationY(AndroidUtilities.dp(48.0f) + this.animatorSelectorContainerHeight.getFactor());
    }
    public final void updateListViewPadding() {
        RecyclerListView recyclerListView = this.listView;
        if (recyclerListView == null) {
            recyclerListView = null;
        }
        recyclerListView.setPadding(0, AndroidUtilities.dp(48.0f) + this.actionBar.getMeasuredHeight() + ((int) this.animatorSelectorContainerHeight.getFactor()), 0, this.navigationBarHeight);
        StickerEmptyView stickerEmptyView = this.emptyView;
        (stickerEmptyView != null ? stickerEmptyView : null).setPadding(0, 0, 0, this.navigationBarHeight);
    }

    @JvmStatic
    public static final CharSequence withSecretChatLock(Context context, CharSequence charSequence) {
        return INSTANCE.withSecretChatLock(context, charSequence);
    }

    @Override
    public boolean canBeginSlide() {
        return checkDiscard(true);
    }

    @Override
    public ActionBar createActionBar(Context context) {
        ActionBar actionBarCreateActionBar = super.createActionBar(context);
        actionBarCreateActionBar.setAddToContainer(false);
        return actionBarCreateActionBar;
    }

    @Override
    public View createView(final Context context) {
        WindowAnimatedInsetsProvider rootAnimatedInsetsListener;
        this.searching = false;
        this.searchWas = false;
        this.categorySpans.clear();
        this.hiddenIds.clear();
        this.currentDeletingSpan = null;
        this.actionBar.setBackgroundColor(0);
        this.actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        this.actionBar.setAllowOverlayTitle(true);
        this.actionBar.setTitle(this.titleText);
        this.actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1 && SaveExclusionsSelectActivity.this.checkDiscard(true)) {
                    SaveExclusionsSelectActivity.this.finishFragment();
                }
            }
        });
        this.searchField = new FragmentSearchField(context, this.resourceProvider);
        FrameLayout frameLayout = new FrameLayout(context) {
            @Override
            public void dispatchDraw(Canvas canvas) {
                super.dispatchDraw(canvas);
                AndroidUtilities.drawNavigationBarProtection(canvas, this, SaveExclusionsSelectActivity.this.getThemedColor(Theme.key_windowBackgroundWhite), SaveExclusionsSelectActivity.this.navigationBarHeight);
            }

            @Override
            public void onLayout(boolean changed, int left, int top, int right, int bottom) {
                super.onLayout(changed, left, top, right, bottom);
                SaveExclusionsSelectActivity.this.updateFloatingButtonY();
                SaveExclusionsSelectActivity.this.updateHeaderY();
            }

            @Override
            public void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                SaveExclusionsSelectActivity.this.maxSize = AndroidUtilities.dp((AndroidUtilities.isTablet() || View.MeasureSpec.getSize(heightMeasureSpec) > View.MeasureSpec.getSize(widthMeasureSpec)) ? 144.0f : 56.0f);
                measureChildWithMargins(SaveExclusionsSelectActivity.this.actionBar, widthMeasureSpec, 0, heightMeasureSpec, 0);
                StickerEmptyView stickerEmptyView = SaveExclusionsSelectActivity.this.emptyView;
                if (stickerEmptyView == null) {
                    stickerEmptyView = null;
                }
                ((ViewGroup.MarginLayoutParams) stickerEmptyView.getLayoutParams()).topMargin = SaveExclusionsSelectActivity.this.actionBar.getMeasuredHeight() + AndroidUtilities.dp(48.0f);
                HeaderShadowView headerShadowView = SaveExclusionsSelectActivity.this.headerShadowView;
                if (headerShadowView == null) {
                    headerShadowView = null;
                }
                ((ViewGroup.MarginLayoutParams) headerShadowView.getLayoutParams()).topMargin = SaveExclusionsSelectActivity.this.actionBar.getMeasuredHeight();
                FragmentSearchField fragmentSearchField = SaveExclusionsSelectActivity.this.searchField;
                if (fragmentSearchField == null) {
                    fragmentSearchField = null;
                }
                ((ViewGroup.MarginLayoutParams) fragmentSearchField.getLayoutParams()).topMargin = SaveExclusionsSelectActivity.this.actionBar.getMeasuredHeight();
                FragmentSpansContainer fragmentSpansContainer = SaveExclusionsSelectActivity.this.spansContainer;
                if (fragmentSpansContainer == null) {
                    fragmentSpansContainer = null;
                }
                ((ViewGroup.MarginLayoutParams) fragmentSpansContainer.getLayoutParams()).topMargin = SaveExclusionsSelectActivity.this.actionBar.getMeasuredHeight();
                FragmentSpansContainer fragmentSpansContainer2 = SaveExclusionsSelectActivity.this.spansContainer;
                if (fragmentSpansContainer2 == null) {
                    fragmentSpansContainer2 = null;
                }
                fragmentSpansContainer2.getLayoutParams().height = SaveExclusionsSelectActivity.this.maxSize;
                View view = SaveExclusionsSelectActivity.this.actionBarBackgroundView;
                (view != null ? view : null).getLayoutParams().height = SaveExclusionsSelectActivity.this.actionBar.getMeasuredHeight() + AndroidUtilities.dp(53.0f) + SaveExclusionsSelectActivity.this.maxSize;
                SaveExclusionsSelectActivity.this.updateListViewPadding();
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            }
        };
        this.fragmentView = frameLayout;
        frameLayout.setFocusableInTouchMode(true);
        frameLayout.setDescendantFocusability(131072);
        FragmentSpansContainer fragmentSpansContainer = new FragmentSpansContainer(context, this.currentAccount) {
            @Override
            public void removeSpan(GroupCreateSpan span) {
                SaveExclusionsSelectActivity.this.categorySpans.values().remove(span);
                super.removeSpan(span);
            }
        };
        this.spansContainer = fragmentSpansContainer;
        fragmentSpansContainer.setDelegate(new FragmentSpansContainer.Delegate() {
            @Override
            public final void onAfterMeasure(int i) {
                SaveExclusionsSelectActivity saveExclusionsSelectActivity = SaveExclusionsSelectActivity.this;
                saveExclusionsSelectActivity.animatorSelectorContainerHeight.animateTo(Math.min(i, saveExclusionsSelectActivity.maxSize));
            }
        });
        FragmentSpansContainer fragmentSpansContainer2 = this.spansContainer;
        if (fragmentSpansContainer2 == null) {
            fragmentSpansContainer2 = null;
        }
        fragmentSpansContainer2.getSpansContainer().setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                SaveExclusionsSelectActivity.$r8$lambda$KK2G8fm7y2aIMvJA2hzwMAONj8A(SaveExclusionsSelectActivity.this, view);
            }
        });
        FragmentSearchField fragmentSearchField = this.searchField;
        if (fragmentSearchField == null) {
            fragmentSearchField = null;
        }
        fragmentSearchField.editText.setHint(LocaleController.getString(R.string.SearchForChats));
        FragmentSearchField fragmentSearchField2 = this.searchField;
        if (fragmentSearchField2 == null) {
            fragmentSearchField2 = null;
        }
        fragmentSearchField2.editText.setOnKeyListener(new View.OnKeyListener() {
            private boolean wasEmpty;

            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == 67) {
                    if (event.getAction() == 0) {
                        FragmentSearchField fragmentSearchField3 = SaveExclusionsSelectActivity.this.searchField;
                        this.wasEmpty = (fragmentSearchField3 != null ? fragmentSearchField3 : null).editText.length() == 0;
                    } else if (event.getAction() == 1 && this.wasEmpty) {
                        FragmentSpansContainer fragmentSpansContainer3 = SaveExclusionsSelectActivity.this.spansContainer;
                        if (fragmentSpansContainer3 == null) {
                            fragmentSpansContainer3 = null;
                        }
                        if (!fragmentSpansContainer3.allSpans.isEmpty()) {
                            FragmentSpansContainer fragmentSpansContainer4 = SaveExclusionsSelectActivity.this.spansContainer;
                            if (fragmentSpansContainer4 == null) {
                                fragmentSpansContainer4 = null;
                            }
                            FragmentSpansContainer fragmentSpansContainer5 = SaveExclusionsSelectActivity.this.spansContainer;
                            fragmentSpansContainer4.removeSpan((GroupCreateSpan) CollectionsKt.last((List) (fragmentSpansContainer5 != null ? fragmentSpansContainer5 : null).allSpans));
                            SaveExclusionsSelectActivity.this.checkVisibleRows();
                            return true;
                        }
                    }
                }
                return false;
            }
        });
        FragmentSearchField fragmentSearchField3 = this.searchField;
        if (fragmentSearchField3 == null) {
            fragmentSearchField3 = null;
        }
        fragmentSearchField3.editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) {
                FragmentSearchField fragmentSearchField4 = SaveExclusionsSelectActivity.this.searchField;
                if (fragmentSearchField4 == null) {
                    fragmentSearchField4 = null;
                }
                int length = fragmentSearchField4.editText.length();
                SaveExclusionsSelectActivity saveExclusionsSelectActivity = SaveExclusionsSelectActivity.this;
                if (length == 0) {
                    saveExclusionsSelectActivity.closeSearch();
                    return;
                }
                Adapter adapter = saveExclusionsSelectActivity.adapter;
                if (adapter == null) {
                    adapter = null;
                }
                if (!adapter.getSearching()) {
                    SaveExclusionsSelectActivity.this.searching = true;
                    SaveExclusionsSelectActivity.this.searchWas = true;
                    Adapter adapter2 = SaveExclusionsSelectActivity.this.adapter;
                    if (adapter2 == null) {
                        adapter2 = null;
                    }
                    adapter2.setSearching(true);
                    RecyclerListView recyclerListView = SaveExclusionsSelectActivity.this.listView;
                    if (recyclerListView == null) {
                        recyclerListView = null;
                    }
                    recyclerListView.setVerticalScrollBarEnabled(true);
                }
                Adapter adapter3 = SaveExclusionsSelectActivity.this.adapter;
                if (adapter3 == null) {
                    adapter3 = null;
                }
                FragmentSearchField fragmentSearchField5 = SaveExclusionsSelectActivity.this.searchField;
                if (fragmentSearchField5 == null) {
                    fragmentSearchField5 = null;
                }
                adapter3.searchDialogs(String.valueOf(fragmentSearchField5.editText.getText()));
                StickerEmptyView stickerEmptyView = SaveExclusionsSelectActivity.this.emptyView;
                (stickerEmptyView != null ? stickerEmptyView : null).showProgress(true, false);
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });
        FlickerLoadingView flickerLoadingView = new FlickerLoadingView(context);
        flickerLoadingView.setViewType(6);
        flickerLoadingView.showDate(false);
        StickerEmptyView stickerEmptyView = new StickerEmptyView(context, flickerLoadingView, 1);
        this.emptyView = stickerEmptyView;
        stickerEmptyView.addView(flickerLoadingView);
        StickerEmptyView stickerEmptyView2 = this.emptyView;
        if (stickerEmptyView2 == null) {
            stickerEmptyView2 = null;
        }
        stickerEmptyView2.showProgress(true, false);
        StickerEmptyView stickerEmptyView3 = this.emptyView;
        if (stickerEmptyView3 == null) {
            stickerEmptyView3 = null;
        }
        stickerEmptyView3.title.setText(LocaleController.getString(R.string.NoResult));
        StickerEmptyView stickerEmptyView4 = this.emptyView;
        if (stickerEmptyView4 == null) {
            stickerEmptyView4 = null;
        }
        frameLayout.addView(stickerEmptyView4);
        this.layoutManager = new LinearLayoutManager(context, 1, false);
        RecyclerListView recyclerListView = new RecyclerListView(context);
        this.listView = recyclerListView;
        StickerEmptyView stickerEmptyView5 = this.emptyView;
        if (stickerEmptyView5 == null) {
            stickerEmptyView5 = null;
        }
        recyclerListView.setEmptyView(stickerEmptyView5);
        Adapter adapter = new Adapter(context);
        this.adapter = adapter;
        RecyclerListView recyclerListView2 = this.listView;
        if (recyclerListView2 == null) {
            recyclerListView2 = null;
        }
        recyclerListView2.setAdapter(adapter);
        RecyclerListView recyclerListView3 = this.listView;
        if (recyclerListView3 == null) {
            recyclerListView3 = null;
        }
        LinearLayoutManager linearLayoutManager = this.layoutManager;
        if (linearLayoutManager == null) {
            linearLayoutManager = null;
        }
        recyclerListView3.setLayoutManager(linearLayoutManager);
        RecyclerListView recyclerListView4 = this.listView;
        if (recyclerListView4 == null) {
            recyclerListView4 = null;
        }
        recyclerListView4.setVerticalScrollBarEnabled(false);
        RecyclerListView recyclerListView5 = this.listView;
        if (recyclerListView5 == null) {
            recyclerListView5 = null;
        }
        recyclerListView5.setClipToPadding(false);
        RecyclerListView recyclerListView6 = this.listView;
        if (recyclerListView6 == null) {
            recyclerListView6 = null;
        }
        recyclerListView6.setVerticalScrollbarPosition(LocaleController.isRTL ? 1 : 2);
        RecyclerListView recyclerListView7 = this.listView;
        if (recyclerListView7 == null) {
            recyclerListView7 = null;
        }
        frameLayout.addView(recyclerListView7, LayoutHelper.createFrame(-1, -1.0f));
        RecyclerListView recyclerListView8 = this.listView;
        if (recyclerListView8 == null) {
            recyclerListView8 = null;
        }
        recyclerListView8.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
            @Override
            public final void onItemClick(View view, int i) {
                SaveExclusionsSelectActivity.this.onItemClick(view);
            }
        });
        RecyclerListView recyclerListView9 = this.listView;
        if (recyclerListView9 == null) {
            recyclerListView9 = null;
        }
        recyclerListView9.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                if (newState == 1) {
                    FragmentSearchField fragmentSearchField4 = SaveExclusionsSelectActivity.this.searchField;
                    if (fragmentSearchField4 == null) {
                        fragmentSearchField4 = null;
                    }
                    fragmentSearchField4.editText.hideActionMode();
                    FragmentSearchField fragmentSearchField5 = SaveExclusionsSelectActivity.this.searchField;
                    AndroidUtilities.hideKeyboard((fragmentSearchField5 != null ? fragmentSearchField5 : null).editText);
                }
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                boolean z = true;
                RecyclerListView recyclerListView10 = SaveExclusionsSelectActivity.this.listView;
                if (recyclerListView10 == null) {
                    recyclerListView10 = null;
                }
                View childAt = recyclerListView10.getChildAt(0);
                LinearLayoutManager linearLayoutManager2 = SaveExclusionsSelectActivity.this.layoutManager;
                if (linearLayoutManager2 == null) {
                    linearLayoutManager2 = null;
                }
                if (linearLayoutManager2.findFirstVisibleItemPosition() == 0) {
                    int top = childAt != null ? childAt.getTop() : 0;
                    RecyclerListView recyclerListView11 = SaveExclusionsSelectActivity.this.listView;
                    if (recyclerListView11 == null) {
                        recyclerListView11 = null;
                    }
                    z = top < recyclerListView11.getPaddingTop();
                }
                HeaderShadowView headerShadowView = SaveExclusionsSelectActivity.this.headerShadowView;
                (headerShadowView != null ? headerShadowView : null).setShadowVisible(z, true);
            }
        });
        RecyclerListView recyclerListView10 = this.listView;
        if (recyclerListView10 == null) {
            recyclerListView10 = null;
        }
        recyclerListView10.setAnimateEmptyView(true, 0);
        FragmentFloatingButton fragmentFloatingButton = new FragmentFloatingButton(context, this.resourceProvider);
        this.floatingButton = fragmentFloatingButton;
        fragmentFloatingButton.imageView.setImageResource(R.drawable.floating_check);
        FragmentFloatingButton fragmentFloatingButton2 = this.floatingButton;
        if (fragmentFloatingButton2 == null) {
            fragmentFloatingButton2 = null;
        }
        frameLayout.addView(fragmentFloatingButton2, FragmentFloatingButton.createDefaultLayoutParams());
        FragmentFloatingButton fragmentFloatingButton3 = this.floatingButton;
        if (fragmentFloatingButton3 == null) {
            fragmentFloatingButton3 = null;
        }
        fragmentFloatingButton3.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                SaveExclusionsSelectActivity.this.onDonePressed();
            }
        });
        FragmentFloatingButton fragmentFloatingButton4 = this.floatingButton;
        if (fragmentFloatingButton4 == null) {
            fragmentFloatingButton4 = null;
        }
        fragmentFloatingButton4.setContentDescription(LocaleController.getString(R.string.Done));
        View view = new View(context) {
            @Override
            public void onDraw(Canvas canvas) {
                int iDp = AndroidUtilities.dp(48.0f) + ((int) SaveExclusionsSelectActivity.this.animatorSelectorContainerHeight.getFactor());
                canvas.save();
                canvas.clipRect(0, 0, getMeasuredWidth(), SaveExclusionsSelectActivity.this.actionBar.getMeasuredHeight() + iDp);
                canvas.drawColor(SaveExclusionsSelectActivity.this.getThemedColor(Theme.key_actionBarDefault));
                canvas.restore();
            }
        };
        this.actionBarBackgroundView = view;
        frameLayout.addView(view, LayoutHelper.createFrame(-1, 0, 48));
        frameLayout.addView(this.actionBar);
        FragmentSearchField fragmentSearchField4 = this.searchField;
        if (fragmentSearchField4 == null) {
            fragmentSearchField4 = null;
        }
        frameLayout.addView(fragmentSearchField4, LayoutHelper.createFrame(-1, 40.0f, 48, 11.0f, 0.0f, 11.0f, 0.0f));
        FragmentSpansContainer fragmentSpansContainer3 = this.spansContainer;
        if (fragmentSpansContainer3 == null) {
            fragmentSpansContainer3 = null;
        }
        frameLayout.addView(fragmentSpansContainer3);
        HeaderShadowView headerShadowView = new HeaderShadowView(context, this.parentLayout);
        this.headerShadowView = headerShadowView;
        headerShadowView.setShadowVisible(false, false);
        HeaderShadowView headerShadowView2 = this.headerShadowView;
        if (headerShadowView2 == null) {
            headerShadowView2 = null;
        }
        frameLayout.addView(headerShadowView2, LayoutHelper.createFrame(-1, 5, 48));
        for (Companion.Category category : categories) {
            if ((this.initialFlags & category.getFlag()) != 0) {
                this.categorySpans.put(category, addSpan(category.getKey()));
            }
        }
        Iterator<Long> it = this.initialIds.iterator();
        while (it.hasNext()) {
            long jLongValue = it.next().longValue();
            TLObject peer = getPeer(jLongValue);
            if (peer != null) {
                addSpan(peer);
            } else {
                this.hiddenIds.add(Long.valueOf(jLongValue));
            }
        }
        FragmentSpansContainer fragmentSpansContainer4 = this.spansContainer;
        (fragmentSpansContainer4 != null ? fragmentSpansContainer4 : null).endAnimation();
        LaunchActivity launchActivity = LaunchActivity.instance;
        if (launchActivity != null && (rootAnimatedInsetsListener = launchActivity.getRootAnimatedInsetsListener()) != null) {
            rootAnimatedInsetsListener.subscribeToWindowInsetsAnimation(this);
        }
        ViewCompat.setOnApplyWindowInsetsListener(frameLayout, new OnApplyWindowInsetsListener() {
            @Override
            public final WindowInsetsCompat onApplyWindowInsets(View view2, WindowInsetsCompat windowInsetsCompat) {
                return SaveExclusionsSelectActivity.$r8$lambda$Wcr4FwuOYYrlhPziHh9NIK73icY(SaveExclusionsSelectActivity.this, view2, windowInsetsCompat);
            }
        });
        return frameLayout;
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id != NotificationCenter.updateInterfaces || this.listView == null) {
            return;
        }
        int iIntValue = ((Integer) args[0]).intValue();
        if (((MessagesController.UPDATE_MASK_AVATAR | MessagesController.UPDATE_MASK_NAME | MessagesController.UPDATE_MASK_STATUS) & iIntValue) != 0) {
            RecyclerListView recyclerListView = this.listView;
            if (recyclerListView == null) {
                recyclerListView = null;
            }
            int childCount = recyclerListView.getChildCount();
            for (int i = 0; i < childCount; i++) {
                RecyclerListView recyclerListView2 = this.listView;
                if (recyclerListView2 == null) {
                    recyclerListView2 = null;
                }
                View childAt = recyclerListView2.getChildAt(i);
                GroupCreateUserCell groupCreateUserCell = childAt instanceof GroupCreateUserCell ? (GroupCreateUserCell) childAt : null;
                if (groupCreateUserCell != null) {
                    groupCreateUserCell.update(iIntValue);
                }
            }
        }
    }

    @Override
    public boolean drawEdgeNavigationBar() {
        return false;
    }

    @Override
    public View getAnimatedInsetsTargetView() {
        return this.fragmentView;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    public void onAnimatedInsetsChanged(View view, WindowInsetsCompat insets) {
        this.imeInsetAnimatedHeight = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
        updateFloatingButtonY();
    }

    @Override
    public boolean onBackPressed(boolean invoked) {
        if (checkDiscard(invoked)) {
            return super.onBackPressed(invoked);
        }
        return false;
    }

    @Override
    public void onClick(View v) {
        GroupCreateSpan groupCreateSpan = (GroupCreateSpan) v;
        if (groupCreateSpan.isDeleting()) {
            this.currentDeletingSpan = null;
            FragmentSpansContainer fragmentSpansContainer = this.spansContainer;
            (fragmentSpansContainer != null ? fragmentSpansContainer : null).removeSpan(groupCreateSpan);
            checkVisibleRows();
            return;
        }
        GroupCreateSpan groupCreateSpan2 = this.currentDeletingSpan;
        if (groupCreateSpan2 != null) {
            groupCreateSpan2.cancelDeleteAnimation();
        }
        this.currentDeletingSpan = groupCreateSpan;
        groupCreateSpan.startDeleteAnimation();
    }

    @Override
    public void onFactorChanged(int id, float factor, float fraction, FactorAnimator callee) {
        if (id == 0) {
            RecyclerListView recyclerListView = this.listView;
            if (recyclerListView == null) {
                recyclerListView = null;
            }
            int paddingTop = recyclerListView.getPaddingTop();
            updateListViewPadding();
            updateHeaderY();
            View view = this.actionBarBackgroundView;
            if (view == null) {
                view = null;
            }
            view.invalidate();
            RecyclerListView recyclerListView2 = this.listView;
            if (recyclerListView2 == null) {
                recyclerListView2 = null;
            }
            int paddingTop2 = recyclerListView2.getPaddingTop();
            if (paddingTop2 != paddingTop) {
                HeaderShadowView headerShadowView = this.headerShadowView;
                if (headerShadowView == null) {
                    headerShadowView = null;
                }
                if (headerShadowView.isShadowVisible()) {
                    return;
                }
                RecyclerListView recyclerListView3 = this.listView;
                (recyclerListView3 != null ? recyclerListView3 : null).scrollBy(0, paddingTop - paddingTop2);
            }
        }
    }

    @Override
    public boolean onFragmentCreate() {
        loadMissingPeers();
        getNotificationCenter().addObserver(this, NotificationCenter.updateInterfaces);
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        WindowAnimatedInsetsProvider rootAnimatedInsetsListener;
        super.onFragmentDestroy();
        getNotificationCenter().removeObserver(this, NotificationCenter.updateInterfaces);
        LaunchActivity launchActivity = LaunchActivity.instance;
        if (launchActivity == null || (rootAnimatedInsetsListener = launchActivity.getRootAnimatedInsetsListener()) == null) {
            return;
        }
        rootAnimatedInsetsListener.unsubscribeFromWindowInsetsAnimation(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        AndroidUtilities.requestAdjustResize(getParentActivity(), this.classGuid);
    }
}
