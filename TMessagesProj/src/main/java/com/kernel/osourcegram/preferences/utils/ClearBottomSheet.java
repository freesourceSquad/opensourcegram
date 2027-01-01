package com.kernel.osourcegram.preferences.utils;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.utils.OSourceLog;
import com.kernel.osourcegram.utils.OSourceUtils;
import java.util.concurrent.CountDownLatch;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.CacheControlActivity;
import org.telegram.ui.Cells.CheckBoxCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Components.BottomSheetWithRecyclerListView;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.CombinedDrawable;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.NestedSizeNotifierLayout;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.LaunchActivity;

public class ClearBottomSheet extends BottomSheetWithRecyclerListView {
    private final long attachmentsSize;
    private CacheControlActivity.ClearCacheButton button;
    CheckBoxCell[] checkBoxes;
    private final BaseFragment fragment;
    LinearLayout linearLayout;
    private final Runnable recalculateAttachments;

    public static void $r8$lambda$wF09MXPNUUSsqti710zQK9xXKWc(MessagesStorage messagesStorage, CountDownLatch countDownLatch) {
        try {
            messagesStorage.getDatabase().executeFast("DELETE FROM messages_v2").stepThis().dispose();
        } catch (Exception e) {
            OSourceLog.e(e);
        }
        try {
            messagesStorage.getDatabase().executeFast("DELETE FROM messages_topics").stepThis().dispose();
        } catch (Exception e2) {
            OSourceLog.e(e2);
        }
        try {
            messagesStorage.getDatabase().executeFast("DELETE FROM messages_holes").stepThis().dispose();
        } catch (Exception e3) {
            OSourceLog.e(e3);
        }
        try {
            messagesStorage.getDatabase().executeFast("DELETE FROM messages_holes_topics").stepThis().dispose();
        } catch (Exception e4) {
            OSourceLog.e(e4);
        }
        try {
            messagesStorage.getDatabase().executeFast("DELETE FROM dialogs").stepThis().dispose();
        } catch (Exception e5) {
            OSourceLog.e(e5);
        }
        countDownLatch.countDown();
    }

    public ClearBottomSheet(BaseFragment baseFragment, long j, Runnable runnable) {
        super(baseFragment, false, false, false, null);
        String string;
        long osourceDatabaseSize;
        this.checkBoxes = new CheckBoxCell[3];
        this.fragment = baseFragment;
        this.attachmentsSize = j;
        this.recalculateAttachments = runnable;
        this.allowNestedScroll = false;
        updateTitle();
        setAllowNestedScroll(true);
        this.topPadding = 0.2f;
        Context context = baseFragment.getContext();
        fixNavigationBar();
        setApplyBottomPadding(false);
        LinearLayout linearLayout = new LinearLayout(context);
        this.linearLayout = linearLayout;
        linearLayout.setOrientation(1);
        CheckBoxCell checkBoxCell = null;
        for (int index = 0; index < 3; index++) {
            final int i = index;
            int i3 = Theme.key_radioBackgroundChecked;
            if (i == 0) {
                string = LocaleController.getString(R.string.OSourceAttachments);
                osourceDatabaseSize = j;
            } else if (i == 1) {
                string = LocaleController.getString(R.string.OSourceDatabase);
                osourceDatabaseSize = OSourceData.getOSourceDatabaseSize();
            } else {
                string = LocaleController.getString(R.string.TelegramCacheDatabase);
                osourceDatabaseSize = 0;
            }
            CheckBoxCell checkBoxCell2 = new CheckBoxCell(context, 4, 21, null);
            checkBoxCell2.setTag(Integer.valueOf(i));
            checkBoxCell2.setBackgroundDrawable(Theme.getSelectorDrawable(false));
            this.linearLayout.addView(checkBoxCell2, LayoutHelper.createLinear(-1, 50));
            checkBoxCell2.setText(string, osourceDatabaseSize == 0 ? i == 2 ? null : "…" : AndroidUtilities.formatFileSize(osourceDatabaseSize), true, true);
            checkBoxCell2.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
            checkBoxCell2.setCheckBoxColor(i3, Theme.key_windowBackgroundWhiteGrayIcon, Theme.key_checkboxCheck);
            checkBoxCell2.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    ClearBottomSheet.this.onNew0(i, view);
                }
            });
            checkBoxCell2.setChecked(OSourceConfig.getPreferences().getBoolean("clearToggled_" + i, false), false);
            this.checkBoxes[i] = checkBoxCell2;
            checkBoxCell = checkBoxCell2;
        }
        checkBoxCell.setNeedDivider(false);
        createButton();
        this.linearLayout.addView(this.button, LayoutHelper.createLinear(-1, 72, 80));
        setButtonSize();
    }

    private void clearOSourceAttachments() {
        OSourceMessagesController.clearAttachments();
    }

    private void clearOSourceDatabase() {
        OSourceMessagesController.clear();
    }

    private void clearLocalDatabase() {
        final MessagesStorage messagesStorage = MessagesStorage.getInstance(UserConfig.selectedAccount);
        messagesStorage.clearLocalDatabase();
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        messagesStorage.getStorageQueue().postRunnable(new Runnable() {
            @Override
            public final void run() {
                ClearBottomSheet.$r8$lambda$wF09MXPNUUSsqti710zQK9xXKWc(messagesStorage, countDownLatch);
            }
        });
        try {
            countDownLatch.await();
        } catch (InterruptedException unused) {
        }
    }

    private void createButton() {
        CacheControlActivity.ClearCacheButton clearCacheButton = new CacheControlActivity.ClearCacheButton(getContext());
        this.button = clearCacheButton;
        clearCacheButton.button.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                ClearBottomSheet.this.onCreateButton5(view);
            }
        });
        setButtonSize();
    }

    private long getCurrentSize() {
        long j = this.checkBoxes[0].isChecked() ? this.attachmentsSize : 0L;
        return this.checkBoxes[1].isChecked() ? j + OSourceData.getOSourceDatabaseSize() : j;
    }
    public void onCreateButton2() {
        BulletinFactory.of(this.fragment).createSimpleBulletin(R.raw.info, LocaleController.getString(R.string.UtilityRestartRequired)).show();
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                OSourceUtils.killApplication(LaunchActivity.instance);
            }
        }, 5000L);
    }
    public void onCreateButton3() {
        BulletinFactory.of(this.fragment).createSimpleBulletin(R.raw.info, LocaleController.getString(R.string.Done)).show();
    }
    public void onCreateButton4() {
        if (this.checkBoxes[0].isChecked()) {
            clearOSourceAttachments();
        }
        if (this.checkBoxes[1].isChecked()) {
            clearOSourceDatabase();
        }
        if (this.checkBoxes[2].isChecked()) {
            clearLocalDatabase();
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public final void run() {
                    ClearBottomSheet.this.onCreateButton2();
                }
            });
        }
        if (this.checkBoxes[2].isChecked()) {
            return;
        }
        if (this.checkBoxes[0].isChecked()) {
            this.recalculateAttachments.run();
        }
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                ClearBottomSheet.this.onCreateButton3();
            }
        });
    }
    public void onCreateButton5(View view) {
        dismiss();
        OSourceMessagesController.getInstance(UserConfig.selectedAccount).getExecutor().submit(new Runnable() {
            @Override
            public final void run() {
                ClearBottomSheet.this.onCreateButton4();
            }
        });
    }
    public void onNew0(int i, View view) {
        CheckBoxCell checkBoxCell = (CheckBoxCell) view;
        checkBoxCell.setChecked(!checkBoxCell.isChecked(), true);
        OSourceConfig.getEditor().putBoolean("clearToggled_" + i, checkBoxCell.isChecked());
        OSourceConfig.getEditor().apply();
        setButtonSize();
    }

    private void setButtonSize() {
        if (this.button != null) {
            long currentSize = getCurrentSize();
            this.button.setSize(true, currentSize);
            if (currentSize > 0 || !this.checkBoxes[2].isChecked()) {
                return;
            }
            this.button.setDisabled(false);
        }
    }

    @Override
    public boolean canDismissWithSwipe() {
        return true;
    }

    @Override
    public boolean canDismissWithTouchOutside() {
        return true;
    }

    @Override
    public RecyclerListView.SelectionAdapter createAdapter(RecyclerListView recyclerListView) {
        return new RecyclerListView.SelectionAdapter() {
            @Override
            public int getItemCount() {
                return 1;
            }

            @Override
            public int getItemViewType(int i) {
                return i;
            }

            @Override
            public boolean isEnabled(RecyclerView.ViewHolder viewHolder) {
                return false;
            }

            @Override
            public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
            }

            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
                View view;
                if (i == 0) {
                    view = ClearBottomSheet.this.linearLayout;
                } else {
                    TextInfoPrivacyCell textInfoPrivacyCell = new TextInfoPrivacyCell(viewGroup.getContext());
                    textInfoPrivacyCell.setFixedSize(12);
                    CombinedDrawable combinedDrawable = new CombinedDrawable(new ColorDrawable(Theme.getColor(Theme.key_windowBackgroundGray)), Theme.getThemedDrawableByKey(viewGroup.getContext(), R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));
                    combinedDrawable.setFullsize(true);
                    textInfoPrivacyCell.setBackgroundDrawable(combinedDrawable);
                    view = textInfoPrivacyCell;
                }
                return new RecyclerListView.Holder(view);
            }
        };
    }

    @Override
    public CharSequence getTitle() {
        return LocaleController.getString(R.string.Clear);
    }

    @Override
    public void onViewCreated(FrameLayout frameLayout) {
        super.onViewCreated(frameLayout);
        this.recyclerListView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int i, int i2) {
                super.onScrolled(recyclerView, i, i2);
                ClearBottomSheet clearBottomSheet = ClearBottomSheet.this;
                NestedSizeNotifierLayout nestedSizeNotifierLayout = clearBottomSheet.nestedSizeNotifierLayout;
                if (nestedSizeNotifierLayout != null) {
                    clearBottomSheet.setShowShadow(!nestedSizeNotifierLayout.isPinnedToTop());
                }
            }
        });
        if (this.nestedSizeNotifierLayout != null) {
            createButton();
            frameLayout.addView(this.button, LayoutHelper.createFrame(-1, 72, 80));
        }
    }
}
