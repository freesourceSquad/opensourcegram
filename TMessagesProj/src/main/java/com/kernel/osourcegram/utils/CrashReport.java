/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.kernel.osourcegram.utils;

import static org.telegram.messenger.LocaleController.getString;

import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.LaunchActivity;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/** Tells after a crash what it was. Nothing is sent anywhere: the text can only be copied. */
public final class CrashReport {

    private static final int MAX_CHARS = 30_000;
    private static final long MAX_AGE = 3L * 24 * 60 * 60 * 1000;
    private static final String KEY_SHOWN = "shown_until";

    private static boolean loading, loaded;
    private static volatile boolean frozenOnly;
    private static String report;

    private CrashReport() {
    }

    private static File getFile() {
        return new File(ApplicationLoader.applicationContext.getFilesDir(), "last_crash.txt");
    }

    private static SharedPreferences preferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences("crash_report", Context.MODE_PRIVATE);
    }

    /** From the handler of the crash: the process is about to die. */
    public static void save(Thread thread, String stackTrace) {
        try (FileOutputStream stream = new FileOutputStream(getFile())) {
            stream.write(("Thread: " + thread.getName() + "\n" + stackTrace).getBytes(StandardCharsets.UTF_8));
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    /** From each onResume of the client. */
    public static void check() {
        if (loaded) {
            show();
        } else if (!loading) {
            loading = true;
            Utilities.globalQueue.postRunnable(() -> {
                String text = null;
                try {
                    text = load();
                } catch (Throwable e) {
                    FileLog.e(e);
                }
                final String result = text;
                AndroidUtilities.runOnUIThread(() -> {
                    loaded = true;
                    report = result;
                    show();
                });
            }, 2000);
        }
    }

    private static String load() throws Exception {
        final StringBuilder text = new StringBuilder();
        final long since = Math.max(preferences().getLong(KEY_SHOWN, 0), System.currentTimeMillis() - MAX_AGE);
        if (Build.VERSION.SDK_INT >= 30) {
            appendExits(text, since);
        }
        final File file = getFile();
        if (file.exists()) {
            text.append(new Date(file.lastModified())).append('\n');
            try (InputStream stream = new FileInputStream(file)) {
                append(text, stream);
            }
        }
        final boolean crashed = text.length() != 0;
        final File freeze = FreezeWatch.getFile();
        if (freeze.exists()) {
            try (InputStream stream = new FileInputStream(freeze)) {
                append(text, stream);
            }
            // read once: a freeze of this run gets a file of its own
            freeze.delete();
        }
        if (text.length() == 0) {
            return null;
        }
        frozenOnly = !crashed;
        return "OSourceGram " + ApplicationLoader.applicationContext.getPackageManager().getPackageInfo(ApplicationLoader.applicationContext.getPackageName(), 0).versionName
            + ", Android " + Build.VERSION.RELEASE + " (" + Build.VERSION.SDK_INT + "), " + Build.MANUFACTURER + " " + Build.MODEL + "\n\n" + text;
    }

    /** What the system knows: also the crashes of the native code, and those it makes itself. */
    @androidx.annotation.RequiresApi(30)
    private static void appendExits(StringBuilder text, long since) {
        final Context context = ApplicationLoader.applicationContext;
        final ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        final List<ApplicationExitInfo> exits = manager.getHistoricalProcessExitReasons(context.getPackageName(), 0, 20);
        int count = 0;
        for (ApplicationExitInfo exit : exits) {
            final int reason = exit.getReason();
            final boolean anr = reason == ApplicationExitInfo.REASON_ANR;
            if (exit.getTimestamp() <= since || !context.getPackageName().equals(exit.getProcessName())
                || !anr && reason != ApplicationExitInfo.REASON_CRASH && reason != ApplicationExitInfo.REASON_CRASH_NATIVE) {
                continue;
            }
            text.append(new Date(exit.getTimestamp())).append(": ")
                .append(anr ? "ANR" : reason == ApplicationExitInfo.REASON_CRASH ? "crash" : "native crash, signal " + exit.getStatus())
                .append(", importance ").append(exit.getImportance()).append(", rss ").append(exit.getRss() / 1024).append(" MB\n")
                .append(exit.getDescription()).append("\n");
            if (anr && count == 0) { // the trace of a native crash isn't a text
                try (InputStream stream = exit.getTraceInputStream()) {
                    if (stream != null) {
                        append(text, stream);
                    }
                } catch (Throwable e) {
                    FileLog.e(e);
                }
            }
            text.append('\n');
            if (++count == 5) {
                break;
            }
        }
    }

    private static void append(StringBuilder text, InputStream stream) throws Exception {
        final BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        final int end = text.length() + MAX_CHARS;
        String line;
        while (text.length() < end && (line = reader.readLine()) != null) {
            text.append(line).append('\n');
        }
    }

    private static void show() {
        final BaseFragment fragment = LaunchActivity.getLastFragment();
        if (report == null || ApplicationLoader.mainInterfacePaused || SharedConfig.appLocked || AndroidUtilities.needShowPasscode(false)
            || fragment == null || fragment.getParentActivity() == null || fragment.getVisibleDialog() != null) {
            return; // on the next onResume
        }
        final String text = report;
        final AlertDialog dialog = new AlertDialog.Builder(fragment.getParentActivity(), fragment.getResourceProvider())
            .setTitle(getString(frozenOnly ? R.string.FreezeReportTitle : R.string.CrashReportTitle))
            .setMessage(getString(R.string.CrashReportText))
            .setPositiveButton(getString(R.string.Copy), (d, which) -> AndroidUtilities.addToClipboard(text))
            .setNegativeButton(getString(R.string.Close), null)
            .create();
        if (fragment.showDialog(dialog) == null) {
            return;
        }
        report = null;
        preferences().edit().putLong(KEY_SHOWN, System.currentTimeMillis()).apply();
        getFile().delete();
    }
}
