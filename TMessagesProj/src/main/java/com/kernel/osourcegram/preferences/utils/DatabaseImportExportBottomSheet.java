package com.kernel.osourcegram.preferences.utils;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.core.graphics.ColorUtils;
import com.kernel.osourcegram.controllers.OSourceMessagesController;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.OSourceDatabaseCompat;
import com.kernel.osourcegram.utils.android.StorageUtils;
import java.util.ArrayList;
import java.util.List;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLObject;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.RadioCell;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.ScaleStateListAnimator;

public class DatabaseImportExportBottomSheet extends BottomSheet {
    private final List<OSourceDatabaseCompat.Entry> compatTargets;
    private final boolean export;
    private ValueAnimator exportAnimator;
    private ImageView exportChevron;
    private boolean exportExpanded;
    private TextView exportHeaderText;
    private LinearLayout exportOptionsContainer;
    private final BaseFragment fragment;
    private boolean mergeMode;
    private final List<RadioCell> optionCells;
    private int selectedExportIndex;

    public interface Host {
        void onExportChosen(OSourceDatabaseCompat.Entry entry);

        void onImportChosen(boolean z);
    }

    public DatabaseImportExportBottomSheet(final BaseFragment baseFragment, final boolean z) {
        super(baseFragment.getParentActivity(), false, baseFragment.getResourceProvider());
        this.compatTargets = OSourceDatabaseCompat.recentTargets();
        this.optionCells = new ArrayList();
        this.selectedExportIndex = 0;
        this.mergeMode = false;
        this.exportExpanded = false;
        this.fragment = baseFragment;
        this.export = z;
        Activity parentActivity = baseFragment.getParentActivity();
        fixNavigationBar();
        FrameLayout frameLayout = new FrameLayout(parentActivity);
        LinearLayout linearLayout = new LinearLayout(parentActivity);
        linearLayout.setOrientation(1);
        frameLayout.addView(linearLayout);
        TextView textView = new TextView(parentActivity);
        textView.setGravity(1);
        textView.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        textView.setTextSize(1, 18.0f);
        textView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        textView.setText(LocaleController.getString(z ? R.string.ExportDataTitle : R.string.ImportDataTitle));
        linearLayout.addView(textView, LayoutHelper.createFrame(-1, -2.0f, 0, 20.0f, 20.0f, 20.0f, 0.0f));
        TextView textView2 = new TextView(parentActivity);
        textView2.setGravity(1);
        textView2.setTextSize(1, 13.0f);
        textView2.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteGrayText));
        textView2.setText(LocaleController.getString(z ? R.string.ExportDataDescription : R.string.ImportDataDescription));
        linearLayout.addView(textView2, LayoutHelper.createFrame(-1, -2.0f, 0, 21.0f, 6.0f, 21.0f, 4.0f));
        LinearLayout linearLayout2 = new LinearLayout(parentActivity);
        linearLayout2.setOrientation(1);
        if (z) {
            buildExportOptions(parentActivity, linearLayout2);
        } else {
            buildImportOptions(parentActivity, linearLayout2);
        }
        linearLayout.addView(linearLayout2, LayoutHelper.createFrame(-1, -2.0f, 0, 4.0f, 4.0f, 4.0f, 8.0f));
        TextView textView3 = new TextView(parentActivity);
        ScaleStateListAnimator.apply(textView3, 0.02f, 1.5f);
        textView3.setPadding(AndroidUtilities.dp(34.0f), 0, AndroidUtilities.dp(34.0f), 0);
        textView3.setGravity(17);
        textView3.setTextSize(1, 14.0f);
        textView3.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        textView3.setText(LocaleController.getString(z ? R.string.ExportDataConfirm : R.string.ImportDataConfirm));
        textView3.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DatabaseImportExportBottomSheet.this.onNew0(baseFragment, z, view);
            }
        });
        textView3.setTextColor(getThemedColor(Theme.key_featuredStickers_buttonText));
        int iDp = AndroidUtilities.dp(8.0f);
        int i = Theme.key_featuredStickers_addButton;
        textView3.setBackground(Theme.createSimpleSelectorRoundRectDrawable(iDp, getThemedColor(i), ColorUtils.setAlphaComponent(getThemedColor(Theme.key_windowBackgroundWhite), 120)));
        linearLayout.addView(textView3, LayoutHelper.createFrame(-1, 44.0f, 0, 16.0f, 8.0f, 16.0f, 6.0f));
        TextView textView4 = new TextView(parentActivity);
        ScaleStateListAnimator.apply(textView4, 0.02f, 1.5f);
        textView4.setGravity(17);
        textView4.setTextSize(1, 14.0f);
        textView4.setText(LocaleController.getString(z ? R.string.ExportDataCancel : R.string.ImportDataCancel));
        textView4.setTextColor(getThemedColor(i));
        textView4.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DatabaseImportExportBottomSheet.this.onNew1(view);
            }
        });
        linearLayout.addView(textView4, LayoutHelper.createFrame(-1, 44.0f, 0, 16.0f, 0.0f, 16.0f, 0.0f));
        ScrollView scrollView = new ScrollView(parentActivity);
        scrollView.addView(frameLayout);
        setCustomView(scrollView);
    }

    private void animateExportContainer(final boolean z) {
        ValueAnimator valueAnimator = this.exportAnimator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
        final ViewGroup.LayoutParams layoutParams = this.exportOptionsContainer.getLayoutParams();
        int width = ((View) this.exportOptionsContainer.getParent()).getWidth();
        this.exportOptionsContainer.measure(View.MeasureSpec.makeMeasureSpec(width, TLObject.FLAG_30), View.MeasureSpec.makeMeasureSpec(0, 0));
        int measuredHeight = this.exportOptionsContainer.getMeasuredHeight();
        if (width == 0 || measuredHeight == 0) {
            layoutParams.height = z ? -2 : 0;
            this.exportOptionsContainer.setVisibility(z ? 0 : 8);
            this.exportOptionsContainer.setLayoutParams(layoutParams);
            return;
        }
        this.exportOptionsContainer.setVisibility(0);
        ValueAnimator valueAnimatorOfInt = ValueAnimator.ofInt(z ? 0 : measuredHeight, z ? measuredHeight : 0);
        this.exportAnimator = valueAnimatorOfInt;
        valueAnimatorOfInt.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public final void onAnimationUpdate(ValueAnimator valueAnimator2) {
                DatabaseImportExportBottomSheet.this.onAnimateExportContainer4(layoutParams, valueAnimator2);
            }
        });
        this.exportAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animator) {
                if (!z) {
                    DatabaseImportExportBottomSheet.this.exportOptionsContainer.setVisibility(8);
                } else {
                    layoutParams.height = -2;
                    DatabaseImportExportBottomSheet.this.exportOptionsContainer.setLayoutParams(layoutParams);
                }
            }
        });
        this.exportAnimator.setDuration(240L);
        this.exportAnimator.setInterpolator(CubicBezierInterpolator.EASE_OUT_QUINT);
        this.exportAnimator.start();
    }

    private void buildExportOptions(Activity activity, LinearLayout linearLayout) {
        FrameLayout frameLayout = new FrameLayout(activity);
        frameLayout.setBackground(Theme.getSelectorDrawable(false));
        frameLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DatabaseImportExportBottomSheet.this.onBuildExportOptions2(view);
            }
        });
        TextView textView = new TextView(activity);
        this.exportHeaderText = textView;
        textView.setTextSize(1, 16.0f);
        this.exportHeaderText.setTextColor(getThemedColor(Theme.key_windowBackgroundWhiteBlackText));
        this.exportHeaderText.setSingleLine(true);
        this.exportHeaderText.setEllipsize(TextUtils.TruncateAt.END);
        this.exportHeaderText.setGravity((LocaleController.isRTL ? 5 : 3) | 16);
        this.exportHeaderText.setText(this.compatTargets.get(this.selectedExportIndex).label);
        TextView textView2 = this.exportHeaderText;
        boolean z = LocaleController.isRTL;
        frameLayout.addView(textView2, LayoutHelper.createFrame(-1, -1.0f, z ? 5 : 3, z ? 52.0f : 21.0f, 0.0f, z ? 21.0f : 52.0f, 0.0f));
        ImageView imageView = new ImageView(activity);
        this.exportChevron = imageView;
        imageView.setScaleType(ImageView.ScaleType.CENTER);
        this.exportChevron.setImageResource(R.drawable.arrow_more);
        this.exportChevron.setColorFilter(new PorterDuffColorFilter(getThemedColor(Theme.key_windowBackgroundWhiteGrayText), PorterDuff.Mode.SRC_IN));
        ImageView imageView2 = this.exportChevron;
        boolean z2 = LocaleController.isRTL;
        frameLayout.addView(imageView2, LayoutHelper.createFrame(24, 24.0f, (z2 ? 3 : 5) | 16, z2 ? 20.0f : 0.0f, 0.0f, z2 ? 0.0f : 20.0f, 0.0f));
        linearLayout.addView(frameLayout, LayoutHelper.createLinear(-1, 50));
        LinearLayout linearLayout2 = new LinearLayout(activity);
        this.exportOptionsContainer = linearLayout2;
        linearLayout2.setOrientation(1);
        this.exportOptionsContainer.setVisibility(8);
        linearLayout.addView(this.exportOptionsContainer, LayoutHelper.createLinear(-1, -2));
        for (int index = 0; index < this.compatTargets.size(); index++) {
            final int i = index;
            OSourceDatabaseCompat.Entry entry = this.compatTargets.get(i);
            RadioCell radioCell = new RadioCell(activity);
            radioCell.setText(entry.label, i == this.selectedExportIndex, i != this.compatTargets.size() - 1);
            radioCell.setOnClickListener(new View.OnClickListener() {
                @Override
                public final void onClick(View view) {
                    DatabaseImportExportBottomSheet.this.onBuildExportOptions3(i, view);
                }
            });
            this.optionCells.add(radioCell);
            this.exportOptionsContainer.addView(radioCell, LayoutHelper.createLinear(-1, -2));
        }
    }

    private void buildImportOptions(Activity activity, LinearLayout linearLayout) {
        RadioCell radioCell = new RadioCell(activity);
        radioCell.setText(LocaleController.getString(R.string.ImportModeReplace), true, true);
        radioCell.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DatabaseImportExportBottomSheet.this.onBuildImportOptions5(view);
            }
        });
        this.optionCells.add(radioCell);
        linearLayout.addView(radioCell, LayoutHelper.createLinear(-1, -2));
        RadioCell radioCell2 = new RadioCell(activity);
        radioCell2.setText(LocaleController.getString(R.string.ImportModeMerge), false, false);
        radioCell2.setOnClickListener(new View.OnClickListener() {
            @Override
            public final void onClick(View view) {
                DatabaseImportExportBottomSheet.this.onBuildImportOptions6(view);
            }
        });
        this.optionCells.add(radioCell2);
        linearLayout.addView(radioCell2, LayoutHelper.createLinear(-1, -2));
    }
    public void onAnimateExportContainer4(ViewGroup.LayoutParams layoutParams, ValueAnimator valueAnimator) {
        layoutParams.height = ((Integer) valueAnimator.getAnimatedValue()).intValue();
        this.exportOptionsContainer.setLayoutParams(layoutParams);
    }
    public void onBuildExportOptions2(View view) {
        setExportExpanded(!this.exportExpanded);
    }
    public void onBuildExportOptions3(int i, View view) {
        this.selectedExportIndex = i;
        refreshOptionCells();
        setExportExpanded(false);
    }
    public void onBuildImportOptions5(View view) {
        this.mergeMode = false;
        refreshOptionCells();
    }
    public void onBuildImportOptions6(View view) {
        this.mergeMode = true;
        refreshOptionCells();
    }
    public void onNew0(BaseFragment baseFragment, boolean z, View view) {
        dismiss();
        if (!(baseFragment instanceof Host)) {
            runLegacy();
            return;
        }
        Host host = (Host) baseFragment;
        if (z) {
            host.onExportChosen(this.compatTargets.get(this.selectedExportIndex));
        } else {
            host.onImportChosen(this.mergeMode);
        }
    }
    public void onNew1(View view) {
        dismiss();
    }
    public void onRunLegacy7(boolean z) {
        BaseFragment baseFragment = this.fragment;
        if (z) {
            BulletinFactory.of(baseFragment).createSimpleBulletin(R.raw.info, LocaleController.getString(this.export ? R.string.ExportDataSuccess : R.string.ImportDataSuccess)).show();
        } else {
            BulletinFactory.of(baseFragment).createErrorBulletin(LocaleController.getString(this.export ? R.string.ExportDataFailure : R.string.ImportDataFailure)).show();
        }
    }
    public void onRunLegacy8() {
        final boolean zExportDatabase = this.export ? OSourceData.exportDatabase() : OSourceData.importDatabase();
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                DatabaseImportExportBottomSheet.this.onRunLegacy7(zExportDatabase);
            }
        });
    }

    private void refreshOptionCells() {
        boolean z;
        int i = 0;
        while (i < this.optionCells.size()) {
            if (!this.export) {
                if (this.mergeMode == (i == 1)) {
                    z = true;
                } else {
                    z = false;
                }
            } else if (i == this.selectedExportIndex) {
                z = true;
            } else {
                z = false;
            }
            this.optionCells.get(i).setChecked(z, true);
            i++;
        }
    }

    private void runLegacy() {
        OSourceMessagesController.getInstance(UserConfig.selectedAccount).getExecutor().submit(new Runnable() {
            @Override
            public final void run() {
                DatabaseImportExportBottomSheet.this.onRunLegacy8();
            }
        });
    }

    private void setExportExpanded(boolean z) {
        if (this.exportExpanded == z) {
            return;
        }
        this.exportExpanded = z;
        this.exportChevron.animate().cancel();
        this.exportChevron.animate().rotation(z ? 180.0f : 0.0f).setDuration(240L).setInterpolator(CubicBezierInterpolator.EASE_OUT_QUINT).start();
        this.exportHeaderText.setText(z ? LocaleController.getString(R.string.ExportDataCompatHeader) : this.compatTargets.get(this.selectedExportIndex).label);
        animateExportContainer(z);
    }

    public void showIfPossible() {
        if (this.fragment instanceof Host) {
            show();
            return;
        }
        if (this.export) {
            show();
            return;
        }
        if (!OSourceData.canImportDatabase()) {
            BulletinFactory.of(this.fragment).createErrorBulletin(LocaleController.getString(R.string.ImportDataNotFound)).show();
        } else if (StorageUtils.arePermissionsGranted()) {
            show();
        } else {
            StorageUtils.ensureHasPermissions(this.fragment.getParentActivity());
        }
    }
}
