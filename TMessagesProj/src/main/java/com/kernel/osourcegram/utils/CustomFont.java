package com.kernel.osourcegram.utils;

import android.content.ContentResolver;
import android.database.Cursor;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.provider.OpenableColumns;

import androidx.annotation.Nullable;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** The user's own font in place of Inter: the files are copied into the app and sorted by what they say of themselves. */
public final class CustomFont {

    private static final long MAX_FILE_SIZE = 40L * 1024 * 1024;
    private static final int REGULAR_WEIGHT = 400;
    private static final int MEDIUM_WEIGHT = 500;
    private static final int BOLD_WEIGHT = 600;

    private static final String REGULAR = "regular", MEDIUM = "medium", BOLD = "bold", ITALIC = "italic", BOLD_ITALIC = "bold_italic", TITLE = "title";
    private static final String VARIABLE_SUFFIX = ".var";
    private static final String NAME = "name";

    private CustomFont() {
    }

    private static File getDir() {
        return new File(ApplicationLoader.applicationContext.getFilesDir(), "custom_font");
    }

    /** The name to show, null without a font of the user. */
    @Nullable
    public static String getName() {
        final File file = new File(getDir(), NAME);
        if (!file.exists()) {
            return null;
        }
        try (InputStream in = new FileInputStream(file)) {
            final byte[] bytes = new byte[(int) Math.min(file.length(), 1024)];
            final int read = in.read(bytes);
            return read > 0 ? new String(bytes, 0, read, StandardCharsets.UTF_8) : null;
        } catch (IOException e) {
            FileLog.e(e);
            return null;
        }
    }

    public static void remove() {
        deleteDir(getDir());
    }

    private static void deleteDir(File dir) {
        final File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                file.delete();
            }
        }
        dir.delete();
    }

    private static final class Candidate {
        final File file;
        final String name;
        final FontFileInfo info;
        final int weight;
        final boolean display;

        Candidate(File file, String name, FontFileInfo info) {
            this.file = file;
            this.name = name;
            this.info = info;
            weight = FontFileInfo.getWeight(name, info.weight);
            display = FontFileInfo.isDisplay(name);
        }

        boolean isVariable() {
            return info.variableWeight && Build.VERSION.SDK_INT >= 26;
        }

        int distance(int weight) {
            return (isVariable() ? 0 : Math.abs(this.weight - weight)) + (display ? 1 : 0);
        }
    }

    /** Not on the main thread. False when there is no upright font among the files: then everything stays as it was. */
    public static boolean install(List<Uri> uris) {
        final File files = ApplicationLoader.applicationContext.getFilesDir();
        final File temp = new File(files, "custom_font_source"), ready = new File(files, "custom_font_new");
        deleteDir(temp);
        deleteDir(ready);
        try {
            if (!temp.mkdirs() || !ready.mkdirs()) {
                return false;
            }
            final ArrayList<Candidate> candidates = new ArrayList<>();
            for (int i = 0; i < uris.size(); i++) {
                try {
                    final File file = new File(temp, String.valueOf(i));
                    copy(uris.get(i), file);
                    candidates.add(new Candidate(file, queryName(uris.get(i)), FontFileInfo.read(file)));
                } catch (Exception e) {
                    FileLog.e(e); // the other files may be fonts
                }
            }
            final Candidate regular = pick(candidates, REGULAR_WEIGHT, false);
            if (regular == null) {
                return false;
            }
            save(regular, ready, REGULAR);
            save(pickMedium(candidates), ready, MEDIUM);
            save(pickTitle(candidates), ready, TITLE);
            save(pickBold(candidates, false), ready, BOLD);
            save(pick(candidates, REGULAR_WEIGHT, true), ready, ITALIC);
            save(pickBold(candidates, true), ready, BOLD_ITALIC);
            for (String style : new String[]{REGULAR, MEDIUM, BOLD, ITALIC, BOLD_ITALIC, TITLE}) {
                // the system has to be able to read them before they become the font of the app
                final Typeface typeface = load(ready, style);
                if (typeface == null && find(ready, style) != null) {
                    return false;
                }
                if (typeface != null) {
                    final Paint paint = new Paint();
                    paint.setTypeface(typeface);
                    if (paint.measureText("Hamburg") <= 0) {
                        return false;
                    }
                }
            }
            try (OutputStream out = new FileOutputStream(new File(ready, NAME))) {
                out.write(regular.name.getBytes(StandardCharsets.UTF_8));
            }
            remove();
            return ready.renameTo(getDir());
        } catch (Exception e) {
            FileLog.e(e);
            return false;
        } finally {
            deleteDir(temp);
            deleteDir(ready);
        }
    }

    @Nullable
    private static Candidate pick(List<Candidate> candidates, int weight, boolean italic) {
        Candidate best = null;
        for (Candidate candidate : candidates) {
            if (candidate.info.italic == italic && (best == null || candidate.distance(weight) < best.distance(weight))) {
                best = candidate;
            }
        }
        return best;
    }

    /** Null when there are only light ones: then the system makes the regular one bold. */
    @Nullable
    private static Candidate pickBold(List<Candidate> candidates, boolean italic) {
        final Candidate candidate = pick(candidates, BOLD_WEIGHT, italic);
        return candidate != null && (candidate.isVariable() || candidate.weight >= 500) ? candidate : null;
    }

    /** Null without one of its own: then the bold is in its place. */
    @Nullable
    private static Candidate pickMedium(List<Candidate> candidates) {
        final Candidate candidate = pick(candidates, MEDIUM_WEIGHT, false);
        return candidate != null && candidate.distance(MEDIUM_WEIGHT) <= 50 ? candidate : null;
    }

    /** Null without the cut for the big letters. */
    @Nullable
    private static Candidate pickTitle(List<Candidate> candidates) {
        final ArrayList<Candidate> display = new ArrayList<>();
        for (Candidate candidate : candidates) {
            if (candidate.display) {
                display.add(candidate);
            }
        }
        return pickMedium(display);
    }

    private static void save(@Nullable Candidate candidate, File dir, String style) throws IOException {
        if (candidate != null && !AndroidUtilities.copyFile(candidate.file, new File(dir, candidate.isVariable() ? style + VARIABLE_SUFFIX : style))) {
            throw new IOException("can't save " + style);
        }
    }

    private static void copy(Uri uri, File file) throws IOException {
        final ContentResolver resolver = ApplicationLoader.applicationContext.getContentResolver();
        try (InputStream in = resolver.openInputStream(uri); OutputStream out = new FileOutputStream(file)) {
            if (in == null) {
                throw new IOException("no stream");
            }
            final byte[] buffer = new byte[64 * 1024];
            long total = 0;
            int read;
            while ((read = in.read(buffer)) > 0) {
                total += read;
                if (total > MAX_FILE_SIZE) {
                    throw new IOException("too big");
                }
                out.write(buffer, 0, read);
            }
        }
    }

    private static String queryName(Uri uri) {
        String name = null;
        try (Cursor cursor = ApplicationLoader.applicationContext.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                name = cursor.getString(0);
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
        if (name == null || name.isEmpty()) {
            return "Font";
        }
        final int dot = name.lastIndexOf('.');
        name = dot > 0 ? name.substring(0, dot) : name;
        return name.length() > 40 ? name.substring(0, 40) : name;
    }

    @Nullable
    private static File find(File dir, String style) {
        final File file = new File(dir, style);
        if (file.exists()) {
            return file;
        }
        final File variable = new File(dir, style + VARIABLE_SUFFIX);
        return variable.exists() ? variable : null;
    }

    @Nullable
    private static Typeface load(File dir, String style) {
        final File file = find(dir, style);
        if (file == null) {
            return null;
        }
        if (Build.VERSION.SDK_INT < 26) {
            return Typeface.createFromFile(file);
        }
        final boolean medium = style.equals(MEDIUM) || style.equals(TITLE);
        final boolean bold = medium || style.startsWith(BOLD);
        final Typeface.Builder builder = new Typeface.Builder(file)
            .setWeight(bold ? 700 : 400)
            .setItalic(style.endsWith(ITALIC));
        if (file.getName().endsWith(VARIABLE_SUFFIX)) {
            builder.setFontVariationSettings("'wght' " + (medium ? MEDIUM_WEIGHT : bold ? BOLD_WEIGHT : REGULAR_WEIGHT));
        }
        return builder.build();
    }

    /** For the names and the titles that are lighter than bold. Null without a font of the user. */
    @Nullable
    public static Typeface getMediumTypeface() {
        final File dir = getDir();
        if (!dir.exists() || find(dir, REGULAR) == null) {
            return null;
        }
        final Typeface medium = load(dir, MEDIUM);
        return medium != null ? medium : getTypeface(true, false);
    }

    /** Of the big titles; null when there is nothing special for them. */
    @Nullable
    public static Typeface getTitleTypeface() {
        try {
            return load(getDir(), TITLE);
        } catch (Exception e) {
            FileLog.e(e);
            return null;
        }
    }

    /** Null without a font of the user. A style there is no file of is made by the system. */
    @Nullable
    public static Typeface getTypeface(boolean bold, boolean italic) {
        final File dir = getDir();
        if (!dir.exists()) {
            return null;
        }
        final Typeface regular = load(dir, REGULAR);
        if (regular == null) {
            return null;
        }
        if (!bold && !italic) {
            return regular;
        }
        final Typeface exact = load(dir, bold ? italic ? BOLD_ITALIC : BOLD : ITALIC);
        if (exact != null) {
            return exact;
        }
        if (bold && italic) {
            final Typeface boldOnly = load(dir, BOLD);
            if (boldOnly != null) {
                return Typeface.create(boldOnly, Typeface.BOLD_ITALIC);
            }
        }
        return Typeface.create(regular, bold ? italic ? Typeface.BOLD_ITALIC : Typeface.BOLD : Typeface.ITALIC);
    }
}
