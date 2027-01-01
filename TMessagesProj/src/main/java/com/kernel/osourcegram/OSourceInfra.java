package com.kernel.osourcegram;

import com.kernel.osourcegram.utils.OSourceLog;
import com.kernel.osourcegram.utils.OSourceUtils;
import com.kernel.osourcegram.utils.OSourceWorker;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.io.File;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;

public abstract class OSourceInfra {

    public static String getAppVersion() {
        return LocalDate.parse(BuildVars.OSOURCE_VERSION, DateTimeFormatter.ofPattern("yyyyMMdd")).format(DateTimeFormatter.ofPattern("yyyy.MM.dd"));
    }

    public static String getPackageVersion() {
        return "default";
    }

    public static String getVersionString() {
        return "OSourceGram" + (BuildVars.IS_LITE_VERSION ? " Lite" : "") + " " + BuildVars.OSOURCE_VERSION;
    }

    public static void init() {
        OSourceWorker.run();
        initializeAttachmentsFolder();
    }

    public static void initializeAttachmentsFolder() {
        File file = new File(OSourceConfig.getSavePathJava(), ".nomedia");
        try {
            OSourceConfig.getSavePathJava().mkdirs();
            if (!OSourceConfig.getSavePathJava().isDirectory() || file.exists()) {
                return;
            }
            AndroidUtilities.createEmptyFile(file);
            if (file.exists()) {
                return;
            }
            File file2 = new File(OSourceConfig.getSavePathJava(), "nomedia_tmp" + OSourceUtils.generateRandomString(3));
            AndroidUtilities.createEmptyFile(file2);
            if (!file2.exists() || file2.renameTo(file) || file2.delete()) {
                return;
            }
            file2.deleteOnExit();
        } catch (Throwable th) {
            OSourceLog.e(th);
        }
    }

    /** This build is a fork: AyuGram's own update channel must not be offered to it. */
    public static boolean isModified() {
        return true;
    }
}
