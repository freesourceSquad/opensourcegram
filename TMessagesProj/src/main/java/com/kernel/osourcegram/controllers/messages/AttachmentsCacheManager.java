package com.kernel.osourcegram.controllers.messages;

import android.text.TextUtils;
import com.kernel.osourcegram.OSourceConfig;
import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.OSourceInfra;
import com.kernel.osourcegram.database.OSourceData;
import com.kernel.osourcegram.database.other.CleanUpUnion;
import com.kernel.osourcegram.utils.OSourceLog;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.telegram.messenger.Utilities;

public abstract class AttachmentsCacheManager {
    private static final AtomicBoolean cleaningUp = new AtomicBoolean(false);

    private static long calculateCacheSizeLimit() {
        return (long) ((OSourceConfig.getSaveMediaMaxCacheSize() == OSourceConstants.MAX_CACHE_SIZE_300_MB ? 0.3d : OSourceConfig.getSaveMediaMaxCacheSize()) * 1.073741824E9d);
    }

    private static long calculateCurrentCacheSize() {
        return Utilities.getDirSize(OSourceConfig.getSavePathJava().getAbsolutePath(), 0, true);
    }

    public static void cleanUp() {
        List<CleanUpUnion> messagesForCleanUp;
        AtomicBoolean atomicBoolean = cleaningUp;
        if (atomicBoolean.compareAndSet(false, true)) {
            try {
                if (OSourceConfig.getSaveMediaMaxCacheSize() == Integer.MAX_VALUE) {
                    atomicBoolean.set(false);
                    return;
                }
                long jCalculateCurrentCacheSize = calculateCurrentCacheSize();
                long jCalculateCacheSizeLimit = calculateCacheSizeLimit();
                while (jCalculateCurrentCacheSize > jCalculateCacheSizeLimit && (messagesForCleanUp = OSourceData.getDeletedMessageDao().getMessagesForCleanUp()) != null && !messagesForCleanUp.isEmpty()) {
                    String canonicalPath = OSourceConfig.getSavePathJava().getCanonicalPath();
                    boolean z = false;
                    for (CleanUpUnion cleanUpUnion : messagesForCleanUp) {
                        if (!TextUtils.isEmpty(cleanUpUnion.mediaPath) && isFileWithinDirectory(new File(cleanUpUnion.mediaPath), canonicalPath)) {
                            long jDeleteAttachmentFile = deleteAttachmentFile(cleanUpUnion.mediaPath);
                            if (jDeleteAttachmentFile > 0) {
                                jCalculateCurrentCacheSize -= jDeleteAttachmentFile;
                                OSourceLog.d("Deleted attachment file: " + cleanUpUnion.mediaPath + ", size: " + jDeleteAttachmentFile + " as a part of cleanup.");
                                z = true;
                            }
                            if (jCalculateCurrentCacheSize <= jCalculateCacheSizeLimit) {
                                break;
                            }
                        }
                    }
                    if (!z) {
                        OSourceLog.d("Attachments cleanup: no more deletable attachment files found in database.");
                        break;
                    }
                }
                if (jCalculateCurrentCacheSize > jCalculateCacheSizeLimit) {
                    File savePathJava = OSourceConfig.getSavePathJava();
                    Iterator<File> itFindOldestFiles = findOldestFiles(savePathJava, savePathJava.getCanonicalPath());
                    while (itFindOldestFiles.hasNext() && jCalculateCurrentCacheSize > jCalculateCacheSizeLimit) {
                        File next = itFindOldestFiles.next();
                        long length = next.length();
                        if (next.delete()) {
                            jCalculateCurrentCacheSize -= length;
                            OSourceLog.d("Deleted dangling attachment file: " + next.getAbsolutePath() + ", size: " + length + " as a part of cleanup.");
                        }
                    }
                }
            } catch (Throwable th) {
                try {
                    OSourceLog.e("attachmentsCleanUp", th);
                } finally {
                    cleaningUp.set(false);
                }
            }
        }
    }

    public static void clearAll() {
        Utilities.clearDir(OSourceConfig.getSavePathJava().getAbsolutePath(), 0, (int) (System.currentTimeMillis() / 1000), true);
        OSourceInfra.initializeAttachmentsFolder();
        OSourceData.getDeletedMessageDao().clearAllMediaPaths();
        OSourceData.getEditedMessageDao().clearAllMediaPaths();
    }

    private static long deleteAttachmentFile(String str) {
        File file = new File(str);
        if (!file.exists()) {
            updateDatabaseAfterDeletion(str);
            return 0L;
        }
        long length = file.length();
        if (!file.delete()) {
            return 0L;
        }
        updateDatabaseAfterDeletion(str);
        return length;
    }

    public static void deleteUnreferencedMedia(String str) {
        if (TextUtils.isEmpty(str) || OSourceData.getDeletedMessageDao().hasMediaReference(str)) {
            return;
        }
        File file = new File(str);
        try {
            if (file.isFile() && isFileWithinDirectory(file, OSourceConfig.getSavePathJava().getCanonicalPath()) && !file.delete()) {
                file.deleteOnExit();
            }
        } catch (Exception e) {
            OSourceLog.e("deleteUnreferencedMedia", e);
        }
    }

    private static Iterator<File> findOldestFiles(File file, String str) {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null || fileArrListFiles.length == 0) {
            return Collections.emptyIterator();
        }
        ArrayList arrayList = new ArrayList();
        for (File file2 : fileArrListFiles) {
            if (file2.isFile() && !isSymlink(file2) && isFileWithinDirectory(file2, str)) {
                arrayList.add(file2);
            }
        }
        arrayList.sort(Comparator.comparingLong(java.io.File::lastModified));
        return arrayList.iterator();
    }

    private static boolean isFileWithinDirectory(File file, String str) {
        try {
            String canonicalPath = file.getCanonicalPath();
            StringBuilder sb = new StringBuilder();
            sb.append(str);
            sb.append(File.separator);
            return canonicalPath.startsWith(sb.toString()) || canonicalPath.equals(str);
        } catch (Exception unused) {
            return false;
        }
    }

    private static boolean isSymlink(File file) {
        try {
            return !file.getCanonicalPath().equals(file.getAbsolutePath());
        } catch (Exception unused) {
            return true;
        }
    }

    private static void updateDatabaseAfterDeletion(String str) {
        OSourceData.getDeletedMessageDao().deleteMediaByPath(str);
        OSourceData.getEditedMessageDao().deleteMediaByPath(str);
    }
}
