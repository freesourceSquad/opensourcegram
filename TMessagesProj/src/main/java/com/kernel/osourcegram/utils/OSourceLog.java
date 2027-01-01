package com.kernel.osourcegram.utils;

import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.util.Locale;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.DispatchQueue;
import org.telegram.messenger.time.FastDateFormat;

public class OSourceLog {
    private static volatile OSourceLog Instance;
    private FastDateFormat dateFormat;
    private boolean initied;
    private DispatchQueue logQueue;
    private OutputStreamWriter streamWriter;

    public static void d(String str) {
        if (BuildVars.LOGS_ENABLED) {
            Log.d("OSourceGram", str);
            getInstance().ensureInitied();
            getInstance().writeLine("D", str);
        }
    }

    public static void e(String str) {
        if (BuildVars.LOGS_ENABLED) {
            Log.e("OSourceGram", str);
            getInstance().ensureInitied();
            getInstance().writeLine("E", str);
        }
    }

    public static void e(String str, Throwable th) {
        if (BuildVars.LOGS_ENABLED) {
            Log.e("OSourceGram", str, th);
            getInstance().ensureInitied();
            getInstance().writeThrowable(str, th);
        } else if (th != null) {
            th.printStackTrace();
        }
    }

    public static void e(Throwable th) {
        e(null, th);
    }

    private void ensureInitied() {
        init();
    }

    private static OSourceLog getInstance() {
        OSourceLog osourceLog;
        OSourceLog osourceLog2 = Instance;
        if (osourceLog2 != null) {
            return osourceLog2;
        }
        synchronized (OSourceLog.class) {
            try {
                osourceLog = Instance;
                if (osourceLog == null) {
                    osourceLog = new OSourceLog();
                    Instance = osourceLog;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return osourceLog;
    }

    private synchronized void init() {
        if (this.initied) {
            return;
        }
        Locale locale = Locale.US;
        this.dateFormat = FastDateFormat.getInstance("dd_MM_yyyy_HH_mm_ss.SSS", locale);
        String str = FastDateFormat.getInstance("dd_MM_yyyy_HH_mm_ss", locale).format(System.currentTimeMillis());
        try {
            File logsDir = AndroidUtilities.getLogsDir();
            if (logsDir == null) {
                return;
            }
            File file = new File(logsDir, str + "_osourcegram.txt");
            this.logQueue = new DispatchQueue("osourceLogQueue");
            file.createNewFile();
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream(file));
            this.streamWriter = outputStreamWriter;
            outputStreamWriter.write("-----start log " + str + "-----\n");
            this.streamWriter.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.initied = true;
    }
    public void onWriteLine0(long j, String str, String str2) {
        try {
            this.streamWriter.write(this.dateFormat.format(j) + " " + str + "/OSourceGram: " + str2 + "\n");
            this.streamWriter.flush();
        } catch (Exception unused) {
        }
    }
    public void onWriteThrowable1(String str, long j, Throwable th) {
        final String prefix = this.dateFormat.format(j) + " E/OSourceGram: ";
        try {
            if (str != null) {
                this.streamWriter.write(prefix + str + "\n");
            }
            this.streamWriter.write(prefix + th + "\n");
            for (StackTraceElement element : th.getStackTrace()) {
                this.streamWriter.write(prefix + "\tat " + element + "\n");
            }
            final Throwable cause = th.getCause();
            if (cause != null) {
                this.streamWriter.write(prefix + "Caused by " + cause + "\n");
                for (StackTraceElement element : cause.getStackTrace()) {
                    this.streamWriter.write(prefix + "\tat " + element + "\n");
                }
            }
            this.streamWriter.flush();
        } catch (Exception ignore) {
        }
    }

    public static void w(String str) {
        if (BuildVars.LOGS_ENABLED) {
            Log.w("OSourceGram", str);
            getInstance().ensureInitied();
            getInstance().writeLine("W", str);
        }
    }

    private void writeLine(final String str, final String str2) {
        if (this.streamWriter == null || this.logQueue == null) {
            return;
        }
        final long jCurrentTimeMillis = System.currentTimeMillis();
        this.logQueue.postRunnable(new Runnable() {
            @Override
            public final void run() {
                OSourceLog.this.onWriteLine0(jCurrentTimeMillis, str, str2);
            }
        });
    }

    private void writeThrowable(final String str, final Throwable th) {
        if (this.streamWriter == null || this.logQueue == null) {
            return;
        }
        if (th != null) {
            final long jCurrentTimeMillis = System.currentTimeMillis();
            this.logQueue.postRunnable(new Runnable() {
                @Override
                public final void run() {
                    OSourceLog.this.onWriteThrowable1(str, jCurrentTimeMillis, th);
                }
            });
        } else {
            writeLine("E", str == null ? "null" : str);
        }
    }
}
