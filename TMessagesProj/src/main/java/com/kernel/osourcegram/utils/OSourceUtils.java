package com.kernel.osourcegram.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Process;
import android.text.Html;
import android.text.SpannableString;
import com.exteragram.messenger.utils.text.LocaleUtils;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.LaunchActivity;

public class OSourceUtils {
    public static String generateRandomString(int i) {
        return Utilities.generateRandomString(i).toLowerCase();
    }

    public static CharSequence htmlToString(String str) {
        return LocaleUtils.formatWithURLs(new SpannableString(Html.fromHtml(str, 0)));
    }

    public static void killApplication(Activity activity) {
        activity.finishAndRemoveTask();
        Process.killProcess(Process.myPid());
    }

    public static void restartApplication() {
        BaseFragment safeLastFragment = LaunchActivity.getSafeLastFragment();
        if (safeLastFragment == null) {
            return;
        }
        Context context = safeLastFragment.getContext();
        Intent launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        Intent intentMakeRestartActivityTask = Intent.makeRestartActivityTask(launchIntentForPackage == null ? null : launchIntentForPackage.getComponent());
        intentMakeRestartActivityTask.setPackage(context.getPackageName());
        context.startActivity(intentMakeRestartActivityTask);
        Runtime.getRuntime().exit(0);
    }
}
