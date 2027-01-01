package com.kernel.osourcegram.preferences;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.StatFs;
import android.provider.DocumentsContract;
import android.text.Layout;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.util.Consumer;
import androidx.recyclerview.widget.RecyclerView;
import com.exteragram.messenger.DividerStyle;
import com.exteragram.messenger.ExteraConfig;
import com.exteragram.messenger.plugins.PluginsConstants;
import com.exteragram.messenger.preferences.BasePreferencesActivity;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.OSourceInfra;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.OSourceDatabaseCompat;
import com.kernel.osourcegram.database.OSourceDatabaseMerger;
import com.kernel.osourcegram.preferences.utils.ClearBottomSheet;
import com.kernel.osourcegram.preferences.utils.DatabaseImportExportBottomSheet;
import com.kernel.osourcegram.utils.OSourceLog;
import com.kernel.osourcegram.utils.android.AndroidPickerUtils;
import com.kernel.osourcegram.utils.android.StorageUtils;
import java.io.File;
import java.io.IOException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref;
import kotlin.text.StringsKt;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.MaxFileSizeCell;
import org.telegram.ui.Cells.TextCheckBoxCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Stories.recorder.HintView2;

public final class SpyPreferencesActivity extends BasePreferencesActivity implements DatabaseImportExportBottomSheet.Host {
    public static final Companion INSTANCE = new Companion(null);
    private HintView2 attachmentsHint;
    private int initialAttachmentsMaxSize;
    private OSourceDatabaseCompat.Entry pendingExportTarget;
    private boolean pendingMergeMode;
    private long totalDeviceSize = -1;
    private long attachmentsSize = -1;

    public static final class Companion {
        private Companion() {
        }

        public Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }
        public final File copyUriToTemp(Uri uri) {
            try {
                File file = new File(ApplicationLoader.applicationContext.getCacheDir(), "osource-import-" + System.currentTimeMillis() + ".sqlite");
                InputStream inputStreamOpenInputStream = ApplicationLoader.applicationContext.getContentResolver().openInputStream(uri);
                try {
                    FileOutputStream fileOutputStream = new FileOutputStream(file);
                    try {
                        if (inputStreamOpenInputStream == null) {
                            file.delete();
                            CloseableKt.closeFinally(fileOutputStream, null);
                            CloseableKt.closeFinally(inputStreamOpenInputStream, null);
                            return null;
                        }
                        if (AndroidUtilities.copyFile(inputStreamOpenInputStream, fileOutputStream)) {
                            Unit unit = Unit.INSTANCE;
                            CloseableKt.closeFinally(fileOutputStream, null);
                            CloseableKt.closeFinally(inputStreamOpenInputStream, null);
                            return file;
                        }
                        file.delete();
                        CloseableKt.closeFinally(fileOutputStream, null);
                        CloseableKt.closeFinally(inputStreamOpenInputStream, null);
                        return null;
                    } catch (Throwable th) {
                        try {
                            throw th;
                        } catch (Throwable th2) {
                            CloseableKt.closeFinally(fileOutputStream, th);
                            throw th2;
                        }
                    }
                } catch (Throwable th3) {
                    try {
                        throw th3;
                    } catch (Throwable th4) {
                        CloseableKt.closeFinally(inputStreamOpenInputStream, th3);
                        throw th4;
                    }
                }
            } catch (Exception e) {
                OSourceLog.e(e);
                return null;
            }
        }
        public final String suggestedExportName() {
            return "osourcegram-db-" + new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date()) + ".sqlite";
        }
    }

    public enum ItemId {
        HEADER_ESSENTIALS,
        SAVE_DELETED,
        SAVE_HISTORY,
        SAVE_EXCLUSIONS,
        HEADER_READ,
        SAVE_READ_DATE,
        READ_DESC,
        HEADER_LOCAL_ONLINE,
        SAVE_LOCAL_ONLINE,
        LOCAL_ONLINE_DESC,
        HEADER_MEDIA,
        SAVE_MEDIA,
        SAVE_PATH,
        HEADER_MAXSIZE,
        MAXSIZE_SLIDE,
        MAXSIZE_DESC,
        EXPORT_DB,
        IMPORT_DB,
        CLEAR;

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
                iArr[ItemId.SAVE_DELETED.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[ItemId.SAVE_HISTORY.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[ItemId.SAVE_EXCLUSIONS.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[ItemId.SAVE_READ_DATE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[ItemId.SAVE_LOCAL_ONLINE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[ItemId.SAVE_MEDIA.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr[ItemId.SAVE_PATH.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                iArr[ItemId.EXPORT_DB.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                iArr[ItemId.IMPORT_DB.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                iArr[ItemId.CLEAR.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }
    public final class AnonymousClass1 implements View.OnLayoutChangeListener {
        final View $contentView;

        public static void $r8$lambda$HMHaWUSxclTR6g0MNToTdxagkdA(TextCheckCell textCheckCell, SpyPreferencesActivity spyPreferencesActivity, View view) {
            TextView valueTextView = textCheckCell.getValueTextView();
            int[] iArr = new int[2];
            valueTextView.getLocationInWindow(iArr);
            if (AndroidUtilities.isTablet()) {
                ViewGroup view2 = spyPreferencesActivity.getParentLayout().getView();
                iArr[0] = iArr[0] + ((int) (view2.getX() + view2.getPaddingLeft()));
                iArr[1] = iArr[1] - ((int) (view2.getY() + view2.getPaddingTop()));
            }
            HintView2 hintView2 = spyPreferencesActivity.attachmentsHint;
            if (hintView2 == null) {
                hintView2 = null;
            }
            hintView2.setTranslationY((iArr[1] + valueTextView.getHeight()) - ((FrameLayout) view).getTop());
            HintView2 hintView3 = spyPreferencesActivity.attachmentsHint;
            if (hintView3 == null) {
                hintView3 = null;
            }
            hintView3.setJointPx(0.0f, (valueTextView.getWidth() / 2.0f) - valueTextView.getPaddingLeft());
            HintView2 hintView4 = spyPreferencesActivity.attachmentsHint;
            (hintView4 != null ? hintView4 : null).show();
        }

        public AnonymousClass1(View view) {
            this.$contentView = view;
        }

        @Override
        public void onLayoutChange(View view, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7) {
            SpyPreferencesActivity.this.getListView().removeOnLayoutChangeListener(this);
            View viewFindViewByItemId = SpyPreferencesActivity.this.getListView().findViewByItemId(ItemId.SAVE_MEDIA.getId());
            final TextCheckCell textCheckCell = viewFindViewByItemId instanceof TextCheckCell ? (TextCheckCell) viewFindViewByItemId : null;
            if (textCheckCell == null) {
                return;
            }
            final SpyPreferencesActivity spyPreferencesActivity = SpyPreferencesActivity.this;
            final View view2 = this.$contentView;
            textCheckCell.post(new Runnable() {
                @Override
                public final void run() {
                    SpyPreferencesActivity.AnonymousClass1.$r8$lambda$HMHaWUSxclTR6g0MNToTdxagkdA(textCheckCell, spyPreferencesActivity, view2);
                }
            });
        }
    }
    public static void m2565$r8$lambda$0j3C0pGJpIG5to0xjEPud0N_DA(boolean z, SpyPreferencesActivity spyPreferencesActivity) {
        if (z) {
            BulletinFactory.of(spyPreferencesActivity).createSimpleBulletin(R.raw.info, LocaleController.getString(R.string.ExportDataSuccess)).show();
        } else {
            BulletinFactory.of(spyPreferencesActivity).createErrorBulletin(LocaleController.getString(R.string.ExportDataFailure)).show();
        }
    }

    public static void $r8$lambda$28mo9qSihimTtd2NtJs2bD9r_2I(TextCheckBoxCell[] textCheckBoxCellArr, MaxFileSizeCell[] maxFileSizeCellArr, BottomSheet.Builder builder, View view) {
        OSourceConfig.setSaveMediaInPrivateChats(textCheckBoxCellArr[0].isChecked());
        OSourceConfig.setSaveMediaInPublicChannels(textCheckBoxCellArr[1].isChecked());
        OSourceConfig.setSaveMediaInPrivateChannels(textCheckBoxCellArr[2].isChecked());
        OSourceConfig.setSaveMediaInPublicGroups(textCheckBoxCellArr[3].isChecked());
        OSourceConfig.setSaveMediaInPrivateGroups(textCheckBoxCellArr[4].isChecked());
        OSourceConfig.setSaveMediaOnCellularDataLimit(maxFileSizeCellArr[0].getSize());
        OSourceConfig.setSaveMediaOnWiFiLimit(maxFileSizeCellArr[1].getSize());
        builder.getDismissRunnable().run();
    }
    public static void m2566$r8$lambda$A1KzgEd_Gq_pW9X_4VDRQ8Q62Y(final SpyPreferencesActivity spyPreferencesActivity) {
        final long dirSize = Utilities.getDirSize(OSourceConfig.getSavePathJava().getAbsolutePath(), 0, true);
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                SpyPreferencesActivity.m2568$r8$lambda$F4IlpBiR0FjcqDTk2h6istAG0(spyPreferencesActivity, dirSize);
            }
        });
    }
    public static void m2567$r8$lambda$CCTQ6Elr02jGL2FiTRaEifgwRg(boolean z, SpyPreferencesActivity spyPreferencesActivity) {
        if (z) {
            BulletinFactory.of(spyPreferencesActivity).createSimpleBulletin(R.raw.info, LocaleController.getString(R.string.ImportDataSuccess)).show();
        } else {
            BulletinFactory.of(spyPreferencesActivity).createErrorBulletin(LocaleController.getString(R.string.ImportDataFailure)).show();
        }
    }

    public static void $r8$lambda$EhGGfK19JyB7XWyDms_wu4fz4Ik(Ref.BooleanRef booleanRef, Runnable runnable, Ref.ObjectRef objectRef, boolean z, SpyPreferencesActivity spyPreferencesActivity, int i) {
        booleanRef.element = true;
        AndroidUtilities.cancelRunOnUIThread(runnable);
        AlertDialog alertDialog = (AlertDialog) objectRef.element;
        if (alertDialog != null) {
            try {
                alertDialog.dismiss();
            } catch (Exception e) {
                OSourceLog.e(e);
            }
        }
        if (z) {
            BulletinFactory.of(spyPreferencesActivity).createSimpleBulletin(R.raw.info, LocaleController.formatString(R.string.ImportMergeSuccess, Integer.valueOf(i))).show();
        } else {
            BulletinFactory.of(spyPreferencesActivity).createErrorBulletin(LocaleController.getString(R.string.ImportDataFailure)).show();
        }
    }
    public static void m2568$r8$lambda$F4IlpBiR0FjcqDTk2h6istAG0(SpyPreferencesActivity spyPreferencesActivity, long j) {
        spyPreferencesActivity.attachmentsSize = j;
        if (spyPreferencesActivity.fragmentView != null) {
            spyPreferencesActivity.getListView().adapter.update(true);
        }
    }
    public static void m2569$r8$lambda$Y0ijfOXr9ZH1ZuMRaYPDKPMzQ(SpyPreferencesActivity spyPreferencesActivity, Integer num) {
        OSourceConfig.setSaveMediaMaxCacheSize(spyPreferencesActivity.getMaxSizeOptionsValues()[num.intValue()]);
        spyPreferencesActivity.getListView().adapter.update(true);
    }

    public static void $r8$lambda$YNh8TLymUZWoWDQ0MNiPXnLmrTk(Ref.IntRef intRef, int i, Ref.ObjectRef objectRef) {
        intRef.element = i;
        AlertDialog alertDialog = (AlertDialog) objectRef.element;
        if (alertDialog != null) {
            alertDialog.setProgress(i);
        }
    }
    public static void m2570$r8$lambda$iSW5ASq1ScFe0PVCCmx4oPU2UQ(final Ref.IntRef intRef, final Ref.ObjectRef objectRef, int i, int i2) {
        final int i3 = i2 == 0 ? 0 : (int) ((((long) i) * 100) / ((long) i2));
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                SpyPreferencesActivity.$r8$lambda$YNh8TLymUZWoWDQ0MNiPXnLmrTk(intRef, i3, objectRef);
            }
        });
    }
    public static void m2571$r8$lambda$jPXWlXR_rnW4tAUJXpPlPs43w(Uri uri, final SpyPreferencesActivity spyPreferencesActivity) {
        final File file = INSTANCE.copyUriToTemp(uri);
        boolean replaced = false;
        if (file != null) {
            try {
                replaced = OSourceData.replaceFromFile(file);
            } catch (Exception e) {
                OSourceLog.e(e);
            } finally {
                file.delete();
            }
        }
        final boolean success = replaced;
        AndroidUtilities.runOnUIThread(() -> SpyPreferencesActivity.m2567$r8$lambda$CCTQ6Elr02jGL2FiTRaEifgwRg(success, spyPreferencesActivity));
    }

    public static void $r8$lambda$n22iwvMhcd9liznOnCMo0quxh3c(Uri uri, final Ref.IntRef intRef, final Ref.ObjectRef objectRef, final Ref.BooleanRef booleanRef, final Runnable runnable, final SpyPreferencesActivity spyPreferencesActivity) {
        final File file = INSTANCE.copyUriToTemp(uri);
        boolean merged = false;
        int count = 0;
        if (file != null) {
            try {
                count = OSourceDatabaseMerger.merge(file, (i2, i3) -> SpyPreferencesActivity.m2570$r8$lambda$iSW5ASq1ScFe0PVCCmx4oPU2UQ(intRef, objectRef, i2, i3));
                merged = true;
            } catch (Exception e) {
                OSourceLog.e(e);
            } finally {
                file.delete();
            }
        }
        final boolean success = merged;
        final int mergedCount = count;
        AndroidUtilities.runOnUIThread(() -> SpyPreferencesActivity.$r8$lambda$EhGGfK19JyB7XWyDms_wu4fz4Ik(booleanRef, runnable, objectRef, success, spyPreferencesActivity, mergedCount));
    }

    public static void $r8$lambda$wrl_XDGqTYJopbkv75eiMcMcuVs(Ref.BooleanRef booleanRef, SpyPreferencesActivity spyPreferencesActivity, Activity activity, Ref.ObjectRef objectRef, Ref.IntRef intRef) {
        if (booleanRef.element || spyPreferencesActivity.getParentActivity() == null) {
            return;
        }
        AlertDialog alertDialog = new AlertDialog(activity, 2);
        objectRef.element = alertDialog;
        alertDialog.setMessage(LocaleController.getString(R.string.ImportMergeProgress));
        alertDialog.setCanCancel(false);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setProgress(intRef.element);
        alertDialog.show();
    }

    private static void exportDatabase(OSourceDatabaseCompat.Entry entry, Uri uri, SpyPreferencesActivity fragment) {
        boolean success = false;
        File file = null;
        try {
            file = OSourceData.exportToTemp(entry);
            try (FileInputStream input = new FileInputStream(file);
                 OutputStream output = ApplicationLoader.applicationContext.getContentResolver().openOutputStream(uri, "wt")) {
                if (output == null) {
                    throw new IOException("Failed to open output stream");
                }
                success = AndroidUtilities.copyFile(input, output);
            }
        } catch (Throwable e) {
            OSourceLog.e(e);
        } finally {
            if (file != null) {
                file.delete();
            }
        }
        final boolean result = success;
        AndroidUtilities.runOnUIThread(() -> m2565$r8$lambda$0j3C0pGJpIG5to0xjEPud0N_DA(result, fragment));
    }

    public static void $r8$lambda$y2MBsRcXnJ4biQCkgefaqRMZkNg(TextCheckBoxCell textCheckBoxCell, View view) {
        if (view.isEnabled()) {
            textCheckBoxCell.setChecked(!textCheckBoxCell.isChecked());
        }
    }
    public final void calculateAttachmentsSize() {
        Utilities.globalQueue.postRunnable(new Runnable() {
            @Override
            public final void run() {
                SpyPreferencesActivity.m2566$r8$lambda$A1KzgEd_Gq_pW9X_4VDRQ8Q62Y(SpyPreferencesActivity.this);
            }
        });
    }

    private final int getInitialMaxSizeIndex() {
        ArrayList<Integer> options = getOptions();
        int iIndexOf = options.indexOf(Integer.valueOf(OSourceConfig.getSaveMediaMaxCacheSize()));
        return iIndexOf < 0 ? options.size() - 1 : iIndexOf;
    }

    private final String getMaxSizeDescription() {
        boolean z = OSourceConfig.getSaveMediaMaxCacheSize() == Integer.MAX_VALUE;
        String string = LocaleController.getString(z ? R.string.AttachmentsFolderNoLimitDescription : R.string.AttachmentsFolderMaxSizeDescription);
        long j = this.attachmentsSize;
        if (j < 0) {
            return string;
        }
        String fileSize = AndroidUtilities.formatFileSize(j);
        return (z ? LocaleController.formatString(R.string.AttachmentsFolderUsageNoLimit, fileSize) : LocaleController.formatString(R.string.AttachmentsFolderUsage, fileSize, getMaxSizeLabel(OSourceConfig.getSaveMediaMaxCacheSize()))) + ' ' + string;
    }

    private final String getMaxSizeLabel(int size) {
        if (size == OSourceConstants.MAX_CACHE_SIZE_300_MB) {
            return "300 MB";
        }
        if (size == Integer.MAX_VALUE) {
            return LocaleController.getString(R.string.NoLimit);
        }
        return size + " GB";
    }

    private final String[] getMaxSizeOptionsLabels() {
        ArrayList<Integer> options = getOptions();
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(options, 10));
        int size = options.size();
        int i = 0;
        while (i < size) {
            Integer num = options.get(i);
            i++;
            arrayList.add(getMaxSizeLabel(num.intValue()));
        }
        return (String[]) arrayList.toArray(new String[0]);
    }

    private final int[] getMaxSizeOptionsValues() {
        return CollectionsKt.toIntArray(getOptions());
    }

    private final ArrayList<Integer> getOptions() {
        float f = ((int) ((this.totalDeviceSize / 1024) / 1024)) / 1000.0f;
        ArrayList<Integer> arrayListArrayListOf = CollectionsKt.arrayListOf(Integer.valueOf(OSourceConstants.MAX_CACHE_SIZE_300_MB), 1, 2);
        if (f > 5.0f) {
            arrayListArrayListOf.add(5);
        }
        if (f > 16.0f) {
            arrayListArrayListOf.add(16);
        }
        arrayListArrayListOf.add(Integer.MAX_VALUE);
        return arrayListArrayListOf;
    }
    public final void hideAttachmentHint() {
        HintView2 hintView2 = this.attachmentsHint;
        if (hintView2 == null) {
            hintView2 = null;
        }
        if (hintView2.shown()) {
            HintView2 hintView3 = this.attachmentsHint;
            (hintView3 != null ? hintView3 : null).hide();
            OSourceConfig.setSawSaveAttachmentsAlert(!OSourceConfig.getSawSaveAttachmentsAlert());
        }
    }

    private final void runExport(final Uri uri, final OSourceDatabaseCompat.Entry target) {
        if (uri == null) {
            return;
        }
        OSourceMessagesController.getInstance(UserConfig.selectedAccount).getExecutor().submit(new Runnable() {
            @Override
            public final void run() {
                exportDatabase(target, uri, SpyPreferencesActivity.this);
            }
        });
    }

    private final void runImport(final Uri uri, boolean merge) {
        if (uri == null) {
            return;
        }
        if (merge) {
            runMergeImport(uri);
        } else {
            OSourceMessagesController.getInstance(UserConfig.selectedAccount).getExecutor().submit(new Runnable() {
                @Override
                public final void run() {
                    SpyPreferencesActivity.m2571$r8$lambda$jPXWlXR_rnW4tAUJXpPlPs43w(uri, SpyPreferencesActivity.this);
                }
            });
        }
    }

    private final void runMergeImport(final Uri uri) {
        final Activity parentActivity = getParentActivity();
        if (parentActivity == null) {
            return;
        }
        final Ref.ObjectRef objectRef = new Ref.ObjectRef();
        final Ref.BooleanRef booleanRef = new Ref.BooleanRef();
        final Ref.IntRef intRef = new Ref.IntRef();
        final Runnable runnable = new Runnable() {
            @Override
            public final void run() {
                SpyPreferencesActivity.$r8$lambda$wrl_XDGqTYJopbkv75eiMcMcuVs(booleanRef, SpyPreferencesActivity.this, parentActivity, objectRef, intRef);
            }
        };
        AndroidUtilities.runOnUIThread(runnable, 1500L);
        OSourceMessagesController.getInstance(UserConfig.selectedAccount).getExecutor().submit(new Runnable() {
            @Override
            public final void run() {
                SpyPreferencesActivity.$r8$lambda$n22iwvMhcd9liznOnCMo0quxh3c(uri, intRef, objectRef, booleanRef, runnable, SpyPreferencesActivity.this);
            }
        });
    }

    private final void showClearDialog() {
        new ClearBottomSheet(this, Math.max(0L, this.attachmentsSize), new Runnable() {
            @Override
            public final void run() {
                SpyPreferencesActivity.this.calculateAttachmentsSize();
            }
        }).show();
    }

    private final void showMediaSavingBottomSheet() {
        Activity parentActivity = getParentActivity();
        if (parentActivity == null) {
            return;
        }
        hideAttachmentHint();
        final BottomSheet.Builder builder = new BottomSheet.Builder(parentActivity);
        builder.setApplyTopPadding(false);
        builder.setApplyBottomPadding(false);
        LinearLayout linearLayout = new LinearLayout(parentActivity);
        linearLayout.setOrientation(1);
        builder.setCustomView(linearLayout);
        HeaderCell headerCell = new HeaderCell(parentActivity, Theme.key_dialogTextBlue2, 21, 15, false);
        headerCell.setText(LocaleController.getString(R.string.MessageSavingSaveMedia).toUpperCase(Locale.getDefault()));
        linearLayout.addView(headerCell, LayoutHelper.createFrame(-1, -2.0f));
        final TextCheckBoxCell[] textCheckBoxCellArr = new TextCheckBoxCell[5];
        for (int i = 0; i < 5; i++) {
            final TextCheckBoxCell textCheckBoxCell = new TextCheckBoxCell(parentActivity, true, false);
            if (i == 0) {
                textCheckBoxCell.setTextAndCheck(LocaleController.getString(R.string.MessageSavingSaveMediaInPrivateChats), OSourceConfig.getSaveMediaInPrivateChats(), true);
            } else if (i == 1) {
                textCheckBoxCell.setTextAndCheck(LocaleController.getString(R.string.MessageSavingSaveMediaInPublicChannels), OSourceConfig.getSaveMediaInPublicChannels(), true);
            } else if (i == 2) {
                textCheckBoxCell.setTextAndCheck(LocaleController.getString(R.string.MessageSavingSaveMediaInPrivateChannels), OSourceConfig.getSaveMediaInPrivateChannels(), true);
            } else if (i != 3) {
                textCheckBoxCell.setTextAndCheck(LocaleController.getString(R.string.MessageSavingSaveMediaInPrivateGroups), OSourceConfig.getSaveMediaInPrivateGroups(), false);
            } else {
                textCheckBoxCell.setTextAndCheck(LocaleController.getString(R.string.MessageSavingSaveMediaInPublicGroups), OSourceConfig.getSaveMediaInPublicGroups(), true);
            }
            textCheckBoxCell.setBackgroundDrawable(Theme.getSelectorDrawable(false));
            textCheckBoxCell.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    SpyPreferencesActivity.$r8$lambda$y2MBsRcXnJ4biQCkgefaqRMZkNg(textCheckBoxCell, view);
                }
            });
            linearLayout.addView(textCheckBoxCell, LayoutHelper.createFrame(-1, 50.0f));
            textCheckBoxCellArr[i] = textCheckBoxCell;
        }
        if (ExteraConfig.getDividerStyle() == DividerStyle.LINE) {
            View view = new View(parentActivity);
            view.setBackgroundColor(Theme.getColor(Theme.key_divider));
            linearLayout.addView(view, new LinearLayout.LayoutParams(-1, 1));
        }
        final MaxFileSizeCell[] maxFileSizeCellArr = new MaxFileSizeCell[2];
        for (int i2 = 0; i2 < 2; i2++) {
            MaxFileSizeCell maxFileSizeCell = new MaxFileSizeCell(parentActivity);
            if (i2 == 0) {
                maxFileSizeCell.setText(LocaleController.getString(R.string.MaximumMediaSizeCellular));
                maxFileSizeCell.setSize(OSourceConfig.getSaveMediaOnCellularDataLimit());
            } else {
                maxFileSizeCell.setText(LocaleController.getString(R.string.MaximumMediaSizeWiFi));
                maxFileSizeCell.setSize(OSourceConfig.getSaveMediaOnWiFiLimit());
            }
            linearLayout.addView(maxFileSizeCell, LayoutHelper.createFrame(-1, 50.0f));
            maxFileSizeCellArr[i2] = maxFileSizeCell;
        }
        FrameLayout frameLayout = new FrameLayout(parentActivity);
        frameLayout.setPadding(AndroidUtilities.dp(8.0f), AndroidUtilities.dp(8.0f), AndroidUtilities.dp(8.0f), AndroidUtilities.dp(8.0f));
        linearLayout.addView(frameLayout, LayoutHelper.createLinear(-1, 52));
        TextView textView = new TextView(parentActivity);
        textView.setTextSize(1, 14.0f);
        int i3 = Theme.key_dialogTextBlue2;
        textView.setTextColor(Theme.getColor(i3));
        textView.setGravity(17);
        textView.setTypeface(AndroidUtilities.getTypeface(AndroidUtilities.TYPEFACE_ROBOTO_MEDIUM));
        textView.setText(LocaleController.getString(R.string.Cancel).toUpperCase(Locale.getDefault()));
        textView.setPadding(AndroidUtilities.dp(10.0f), 0, AndroidUtilities.dp(10.0f), 0);
        frameLayout.addView(textView, LayoutHelper.createFrame(-2, 36, 51));
        textView.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view2) {
                builder.getDismissRunnable().run();
            }
        });
        TextView textView2 = new TextView(parentActivity);
        textView2.setTextSize(1, 14.0f);
        textView2.setTextColor(Theme.getColor(i3));
        textView2.setGravity(17);
        textView2.setTypeface(AndroidUtilities.getTypeface(AndroidUtilities.TYPEFACE_ROBOTO_MEDIUM));
        textView2.setText(LocaleController.getString(R.string.Save).toUpperCase(Locale.getDefault()));
        textView2.setPadding(AndroidUtilities.dp(10.0f), 0, AndroidUtilities.dp(10.0f), 0);
        frameLayout.addView(textView2, LayoutHelper.createFrame(-2, 36, 53));
        textView2.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view2) {
                SpyPreferencesActivity.$r8$lambda$28mo9qSihimTtd2NtJs2bD9r_2I(textCheckBoxCellArr, maxFileSizeCellArr, builder, view2);
            }
        });
        showDialog(builder.create());
    }

    @Override
    public View createView(Context context) {
        View viewCreateView = super.createView(context);
        FrameLayout frameLayout = (FrameLayout) viewCreateView;
        HintView2 rounding = new HintView2(getContext(), 1).setMultilineText(true).setTextAlign(Layout.Alignment.ALIGN_NORMAL).setDuration(-1L).setHideByTouch(true).useScale(true).setCloseButton(false).setRounding(8.0f);
        this.attachmentsHint = rounding;
        if (rounding == null) {
            rounding = null;
        }
        rounding.setText(AndroidUtilities.replaceTags(LocaleController.getString(R.string.MessageSavingSaveMediaHintPopup)));
        HintView2 hintView2 = this.attachmentsHint;
        HintView2 hintView3 = hintView2 == null ? null : hintView2;
        if (hintView2 == null) {
            hintView2 = null;
        }
        CharSequence text = hintView2.getText();
        HintView2 hintView4 = this.attachmentsHint;
        if (hintView4 == null) {
            hintView4 = null;
        }
        hintView3.setMaxWidthPx(HintView2.cutInFancyHalf(text, hintView4.getTextPaint()));
        HintView2 hintView5 = this.attachmentsHint;
        frameLayout.addView(hintView5 != null ? hintView5 : null, LayoutHelper.createFrame(-1, 120.0f, 55, 16.0f, 0.0f, 0.0f, 0.0f));
        if (!OSourceConfig.getSawSaveAttachmentsAlert()) {
            getListView().addOnLayoutChangeListener(new AnonymousClass1(viewCreateView));
        }
        getListView().addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                HintView2 hintView6 = SpyPreferencesActivity.this.attachmentsHint;
                if (hintView6 == null) {
                    hintView6 = null;
                }
                if (hintView6.isShown()) {
                    HintView2 hintView7 = SpyPreferencesActivity.this.attachmentsHint;
                    if (hintView7 == null) {
                        hintView7 = null;
                    }
                    HintView2 hintView8 = SpyPreferencesActivity.this.attachmentsHint;
                    hintView7.setTranslationY(Math.max(0.0f, (hintView8 != null ? hintView8 : null).getTranslationY() - dy));
                    SpyPreferencesActivity.this.hideAttachmentHint();
                }
            }
        });
        calculateAttachmentsSize();
        return viewCreateView;
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        final SpyPreferencesActivity spyPreferencesActivity;
        items.add(UItem.asHeader(LocaleController.getString(R.string.SpyEssentialsHeader)));
        items.add(this.uCheck(ItemId.SAVE_DELETED, LocaleController.getString(R.string.SaveDeletedMessages), OSourceConfig.getSaveDeletedMessages(), null, 0, true, "saveDeletedMessages", true, 0));
        items.add(this.uCheck(ItemId.SAVE_HISTORY, LocaleController.getString(R.string.SaveMessagesHistory), OSourceConfig.getSaveMessagesHistory(), null, 0, true, "saveMessagesHistory", true, 0));
        boolean z = OSourceConfig.getSaveDeletedMessages() || OSourceConfig.getSaveMessagesHistory();
        if (z) {
            items.add(this.uButton(ItemId.SAVE_EXCLUSIONS, LocaleController.getString(R.string.SaveExclusions), R.drawable.msg_groups, null, null, null, true, "saveExclusions", false, true, null));
        }
        items.add(UItem.asShadow());
        if (z) {
            spyPreferencesActivity = this;
            items.add(spyPreferencesActivity.uCheck(ItemId.SAVE_MEDIA, LocaleController.getString(R.string.MessageSavingSaveMedia), OSourceConfig.getSaveMedia(), LocaleController.getString(R.string.MessageSavingSaveMediaHint), 0, true, "saveAttachments", false, 0));
            items.add(UItem.asButton(ItemId.SAVE_PATH.getId(), LocaleController.getString(R.string.MessageSavingSavePath), OSourceConfig.getSavePathFolder()));
            items.add(UItem.asSlideView(ItemId.MAXSIZE_SLIDE.getId(), spyPreferencesActivity.getMaxSizeOptionsLabels(), spyPreferencesActivity.getInitialMaxSizeIndex(), new Utilities.Callback() {
                @Override
                public final void run(Object obj) {
                    SpyPreferencesActivity.m2569$r8$lambda$Y0ijfOXr9ZH1ZuMRaYPDKPMzQ(SpyPreferencesActivity.this, (Integer) obj);
                }
            }).setText(LocaleController.getString(R.string.AttachmentsFolderMaxSizeHeader)).setSearchable(spyPreferencesActivity).setLinkAlias("saveMediaMaxCacheSize", spyPreferencesActivity));
            items.add(UItem.asShadow(spyPreferencesActivity.getMaxSizeDescription()));
        } else {
            spyPreferencesActivity = this;
        }
        items.add(spyPreferencesActivity.uCheck(ItemId.SAVE_READ_DATE, LocaleController.getString(R.string.SpySaveReadMarks), OSourceConfig.getSaveReadDate(), null, 0, true, "saveReadDate", true, 0));
        items.add(UItem.asShadow(LocaleController.getString(R.string.SpySaveReadMarksDescription)));
        items.add(this.uCheck(ItemId.SAVE_LOCAL_ONLINE, LocaleController.getString(R.string.SpySaveLocalOnline), OSourceConfig.getSaveLocalOnline(), null, 0, true, "saveLocalOnline", true, 0));
        items.add(UItem.asShadow(AndroidUtilities.replaceTags(LocaleController.getString(R.string.SpySaveLocalOnlineDescription))));
        items.add(this.uButton(ItemId.EXPORT_DB, LocaleController.getString(R.string.ExportDatabaseButton), R.drawable.msg_unarchive, null, null, null, true, "exportDatabase", false, false, null));
        items.add(this.uButton(ItemId.IMPORT_DB, LocaleController.getString(R.string.ImportDatabaseButton), R.drawable.msg_archive, null, null, null, true, "importDatabase", false, false, null));
        items.add(UItem.asShadow());
        items.add(this.uButton(ItemId.CLEAR, LocaleController.getString(R.string.Clear), R.drawable.msg_clear, null, null, null, true, "clearDatabase", true, false, null));
    }

    @Override
    public String getTitle() {
        return LocaleController.getString(R.string.CategorySpy);
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);
        if (requestCode == 6969 && resultCode == -1) {
            try {
                Uri data2 = data.getData();
                OSourceConfig.setSavePathValue(AndroidPickerUtils.getPath(getParentActivity(), DocumentsContract.buildDocumentUriUsingTree(data2, DocumentsContract.getTreeDocumentId(data2))));
                OSourceInfra.initializeAttachmentsFolder();
                calculateAttachmentsSize();
                getListView().adapter.update(true);
                return;
            } catch (Exception unused) {
                return;
            }
        }
        if (requestCode == 6970 && resultCode == -1 && data != null) {
            runExport(data.getData(), this.pendingExportTarget);
        } else if (requestCode == 6971 && resultCode == -1 && data != null) {
            runImport(data.getData(), this.pendingMergeMode);
        }
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        int i = item.id;
        if (i <= 0 || i > ItemId.getEntries().size()) {
            return;
        }
        ItemId itemId = ItemId.getEntries().get(item.id - 1);
        switch (WhenMappings.$EnumSwitchMapping$0[itemId.ordinal()]) {
            case 1:
                toggleBooleanSettingAndRefresh(item, new Consumer() {
                    @Override
                    public final void accept(Object obj) {
                        OSourceConfig.setSaveDeletedMessages(((Boolean) obj).booleanValue());
                    }
                });
                break;
            case 2:
                toggleBooleanSettingAndRefresh(item, new Consumer() {
                    @Override
                    public final void accept(Object obj) {
                        OSourceConfig.setSaveMessagesHistory(((Boolean) obj).booleanValue());
                    }
                });
                break;
            case 3:
                presentFragment(new SaveExclusionsPreferencesActivity());
                break;
            case 4:
                toggleBooleanSettingAndRefresh(item, new Consumer() {
                    @Override
                    public final void accept(Object obj) {
                        OSourceConfig.setSaveReadDate(((Boolean) obj).booleanValue());
                    }
                });
                break;
            case 5:
                toggleBooleanSettingAndRefresh(item, new Consumer() {
                    @Override
                    public final void accept(Object obj) {
                        OSourceConfig.setSaveLocalOnline(((Boolean) obj).booleanValue());
                    }
                });
                break;
            case 6:
                TextCheckCell textCheckCell = (TextCheckCell) view;
                if ((LocaleController.isRTL && x <= AndroidUtilities.dp(76.0f)) || (!LocaleController.isRTL && x >= textCheckCell.getMeasuredWidth() - AndroidUtilities.dp(76.0f))) {
                    OSourceConfig.setSaveMedia(!OSourceConfig.getSaveMedia());
                    textCheckCell.setChecked(OSourceConfig.getSaveMedia());
                } else if (OSourceConfig.getSaveMedia()) {
                    showMediaSavingBottomSheet();
                }
                break;
            case 7:
                if (StorageUtils.ensureHasPermissions(getParentActivity())) {
                    Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT_TREE");
                    intent.addCategory("android.intent.category.DEFAULT");
                    startActivityForResult(Intent.createChooser(intent, "Choose directory"), 6969);
                    break;
                }
                break;
            case 8:
            case 9:
                new DatabaseImportExportBottomSheet(this, itemId == ItemId.EXPORT_DB).showIfPossible();
                break;
            case 10:
                showClearDialog();
                break;
        }
    }

    @Override
    public void onExportChosen(OSourceDatabaseCompat.Entry target) {
        this.pendingExportTarget = target;
        try {
            Intent intent = new Intent("android.intent.action.CREATE_DOCUMENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType("application/octet-stream");
            intent.putExtra("android.intent.extra.TITLE", INSTANCE.suggestedExportName());
            startActivityForResult(intent, 6970);
        } catch (Exception e) {
            OSourceLog.e(e);
        }
    }

    @Override
    public boolean onFragmentCreate() {
        File file;
        this.initialAttachmentsMaxSize = OSourceConfig.getSaveMediaMaxCacheSize();
        ArrayList<File> rootDirs = AndroidUtilities.getRootDirs();
        File file2 = rootDirs.get(0);
        if (!TextUtils.isEmpty(SharedConfig.storageCacheDir)) {
            int size = rootDirs.size();
            int i = 0;
            while (true) {
                file = null;
                if (i >= size) {
                    break;
                }
                File file3 = rootDirs.get(i);
                i++;
                if (StringsKt.startsWith(file3.getAbsolutePath(), SharedConfig.storageCacheDir, false)) {
                    file = file3;
                    break;
                }
            }
            File file4 = file;
            if (file4 != null) {
                file2 = file4;
            }
        }
        try {
            StatFs statFs = new StatFs(file2.getPath());
            this.totalDeviceSize = statFs.getBlockCountLong() * statFs.getBlockSizeLong();
        } catch (Exception e) {
            OSourceLog.e(e);
        }
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        if (this.initialAttachmentsMaxSize != OSourceConfig.getSaveMediaMaxCacheSize()) {
            OSourceConfig.getPreferences().edit().putInt("last_attachments_tidyup", 0).apply();
            OSourceData.tidyUpAttachments();
        }
        super.onFragmentDestroy();
        hideAttachmentHint();
    }

    @Override
    public void onImportChosen(boolean merge) {
        this.pendingMergeMode = merge;
        try {
            Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType("*/*");
            startActivityForResult(intent, 6971);
        } catch (Exception e) {
            OSourceLog.e(e);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        hideAttachmentHint();
    }
}
