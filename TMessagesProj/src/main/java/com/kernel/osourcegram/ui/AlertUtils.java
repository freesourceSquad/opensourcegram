package com.kernel.osourcegram.ui;

import com.kernel.osourcegram.OSourceConfig;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

public abstract class AlertUtils {
    public static void m2601$r8$lambda$caF4N_HF5nZ9k0jA_qvsQpDUI8(BaseFragment baseFragment, AlertDialog.Builder builder) {
        if (OSourceConfig.getSawFirstLaunchAlert() || baseFragment.isPaused() || baseFragment.getVisibleDialog() != null) {
            return;
        }
        OSourceConfig.setSawFirstLaunchAlert(true);
        baseFragment.showDialog(builder.create());
    }

    public static void showExteraChatsAlert(final BaseFragment baseFragment, final String str) {
        if (baseFragment == null || baseFragment.getParentActivity() == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(baseFragment.getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.AppName));
        builder.setMessage(AndroidUtilities.replaceTags(LocaleController.getString(R.string.ExteraChatsAlert)));
        builder.setPositiveButton(LocaleController.getString(R.string.OK), new AlertDialog.OnButtonClickListener() {
            @Override
            public final void onClick(AlertDialog alertDialog, int i) {
                MessagesController.getInstance(UserConfig.selectedAccount).openByUserName(str, baseFragment, 1);
            }
        });
        OSourceConfig.setSawExteraChatsAlert(true);
        baseFragment.showDialog(builder.create());
    }

    public static void showFirstLaunchAlert(final BaseFragment baseFragment) {
        if (baseFragment == null || baseFragment.getParentActivity() == null) {
            return;
        }
        final AlertDialog.Builder builder = new AlertDialog.Builder(baseFragment.getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.AppName));
        builder.setMessage(AndroidUtilities.replaceTags(LocaleController.getString(R.string.FirstLaunchAlert)));
        builder.setPositiveButton(LocaleController.getString(R.string.OK), null);
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                AlertUtils.m2601$r8$lambda$caF4N_HF5nZ9k0jA_qvsQpDUI8(baseFragment, builder);
            }
        }, 2500L);
    }

    public static void showLocalPremiumAlert(final BaseFragment baseFragment) {
        if (baseFragment == null || baseFragment.getParentActivity() == null) {
            return;
        }
        final AlertDialog.Builder builder = new AlertDialog.Builder(baseFragment.getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.AppName));
        builder.setMessage(AndroidUtilities.replaceTags(LocaleController.getString(R.string.LocalPremiumAlert)));
        builder.setPositiveButton(LocaleController.getString(R.string.OK), null);
        OSourceConfig.setSawLocalPremiumAlert(true);
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                baseFragment.showDialog(builder.create());
            }
        }, 350L);
    }
}
