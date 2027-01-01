/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.kernel.osourcegram.utils;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * Writes down what the UI thread does when it stops answering. It writes while the client is still frozen:
 * such a client is usually closed by hand, and the system keeps nothing about that.
 * The report is shown by {@link CrashReport} at the next start and is not sent anywhere.
 */
public final class FreezeWatch {

    private static final long STEP = 1000, STEP_IN_BACKGROUND = 4000;
    private static final int STEPS_TO_REPORT = 5, STEPS_TO_REPEAT = 12;
    private static final int MAX_FRAMES = 60, MAX_THREAD_FRAMES = 25;

    private static boolean started;
    private static volatile boolean answered;

    private FreezeWatch() {
    }

    static File getFile() {
        return new File(ApplicationLoader.applicationContext.getFilesDir(), "last_freeze.txt");
    }

    public static synchronized void start() {
        if (started) {
            return;
        }
        started = true;
        final Thread thread = new Thread(FreezeWatch::watch, "FreezeWatch");
        thread.setDaemon(true);
        thread.start();
    }

    private static void watch() {
        final Handler handler = new Handler(Looper.getMainLooper());
        answered = true;
        int steps = 0;
        while (true) {
            final long step = ApplicationLoader.mainInterfacePaused ? STEP_IN_BACKGROUND : STEP;
            final long before = SystemClock.elapsedRealtime();
            try {
                Thread.sleep(step);
            } catch (InterruptedException e) {
                return;
            }
            try {
                if (answered) {
                    steps = 0;
                    answered = false;
                    handler.post(() -> answered = true);
                } else if (SystemClock.elapsedRealtime() - before > step + 1500) {
                    steps = 0; // the phone slept or the system stopped the whole process
                } else if (++steps == STEPS_TO_REPORT || steps == STEPS_TO_REPEAT) {
                    write(steps == STEPS_TO_REPEAT);
                }
            } catch (Throwable e) {
                FileLog.e(e);
            }
        }
    }

    private static void write(boolean append) throws Exception {
        final Thread main = Looper.getMainLooper().getThread();
        final StringBuilder text = new StringBuilder();
        text.append(new Date()).append(append ? ": still frozen" : ": the UI thread does not answer")
            .append(ApplicationLoader.mainInterfacePaused ? ", in background\n" : "\n");
        final Runtime runtime = Runtime.getRuntime();
        text.append("memory: ").append((runtime.totalMemory() - runtime.freeMemory()) >> 20).append(" of ")
            .append(runtime.maxMemory() >> 20).append(" MB\n");
        append(text, main, main.getStackTrace(), MAX_FRAMES);
        for (Map.Entry<Thread, StackTraceElement[]> entry : Thread.getAllStackTraces().entrySet()) {
            final Thread thread = entry.getKey();
            // also the waiting ones: the one that keeps the lock may wait itself
            if (thread != main && thread != Thread.currentThread() && isOurs(entry.getValue())) {
                append(text, thread, entry.getValue(), MAX_THREAD_FRAMES);
            }
        }
        text.append('\n');
        try (FileOutputStream stream = new FileOutputStream(getFile(), append)) {
            stream.write(text.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    /** Whether the thread does something of ours and not only waits for the next task. */
    private static boolean isOurs(StackTraceElement[] trace) {
        for (StackTraceElement element : trace) {
            final String name = element.getClassName();
            if ((name.startsWith("org.telegram.") || name.startsWith("com.kernel.") || name.startsWith("com.exteragram."))
                && !name.equals("org.telegram.messenger.DispatchQueue")) {
                return true;
            }
        }
        return false;
    }

    private static void append(StringBuilder text, Thread thread, StackTraceElement[] trace, int max) {
        text.append('"').append(thread.getName()).append("\" ").append(thread.getState()).append('\n');
        for (int i = 0; i < Math.min(max, trace.length); i++) {
            text.append("    at ").append(trace[i]).append('\n');
        }
    }
}
