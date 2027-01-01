package com.kernel.osourcegram.utils.android;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Environment;
import com.exteragram.messenger.utils.system.SystemUtils;

public abstract class StorageUtils {
    public static boolean arePermissionsGranted() {
        if (SystemUtils.isStoragePermissionGranted()) {
            return Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager();
        }
        return false;
    }

    public static boolean ensureHasPermissions(Activity activity) {
        if (!SystemUtils.isStoragePermissionGranted()) {
            SystemUtils.requestStoragePermission(activity);
            return false;
        }
        if (Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager()) {
            return true;
        }
        activity.startActivity(new Intent("android.settings.MANAGE_ALL_FILES_ACCESS_PERMISSION"));
        return false;
    }
}
