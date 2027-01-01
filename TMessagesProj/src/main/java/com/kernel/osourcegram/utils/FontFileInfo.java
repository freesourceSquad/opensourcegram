package com.kernel.osourcegram.utils;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

/** What a font file says of itself: its weight, whether it is italic and whether its weight can be changed. */
public final class FontFileInfo {

    public final int weight;
    public final boolean italic;
    /** A variable font with the weight axis: one file has all the weights. */
    public final boolean variableWeight;

    private FontFileInfo(int weight, boolean italic, boolean variableWeight) {
        this.weight = weight;
        this.italic = italic;
        this.variableWeight = variableWeight;
    }

    private static final String[] WEIGHT_NAMES = {"ultralight", "extralight", "semibold", "demibold", "extrabold", "ultrabold", "thin", "light", "medium", "heavy", "black", "bold", "regular"};
    private static final int[] WEIGHTS = {200, 200, 600, 600, 800, 800, 100, 300, 500, 800, 900, 700, 400};

    /** Some fonts have a wrong weight inside, their names are right: "Text-SemiboldItalic" is 600. */
    public static int getWeight(String name, int fallback) {
        final String lower = name.toLowerCase(java.util.Locale.ROOT).replace(" ", "").replace("-", "").replace("_", "");
        for (int i = 0; i < WEIGHT_NAMES.length; i++) {
            if (lower.contains(WEIGHT_NAMES[i])) {
                return WEIGHTS[i];
            }
        }
        return fallback;
    }

    /** The cut for the big letters: its letters are too close to each other in a small text. */
    public static boolean isDisplay(String name) {
        return name.toLowerCase(java.util.Locale.ROOT).contains("display");
    }

    /** Throws when it isn't a single TrueType or OpenType font. */
    public static FontFileInfo read(File file) throws IOException {
        try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
            final int tag = in.readInt();
            if (tag != 0x00010000 && tag != 0x4F54544F /* OTTO */ && tag != 0x74727565 /* true */) {
                throw new IOException("not a font");
            }
            final int tables = in.readUnsignedShort();
            in.skipBytes(6);
            long os2 = -1, fvar = -1;
            boolean cmap = false;
            for (int i = 0; i < tables; i++) {
                final int name = in.readInt();
                in.readInt();
                final long offset = in.readInt() & 0xFFFFFFFFL;
                final long length = in.readInt() & 0xFFFFFFFFL;
                if (offset + length > in.length()) {
                    throw new IOException("cut font");
                }
                if (name == 0x4F532F32) { // OS/2
                    os2 = offset;
                } else if (name == 0x66766172) { // fvar
                    fvar = offset;
                } else if (name == 0x636D6170) { // cmap
                    cmap = true;
                }
            }
            if (os2 < 0 || !cmap) {
                throw new IOException("no needed tables");
            }
            in.seek(os2 + 4);
            final int weight = in.readUnsignedShort();
            in.seek(os2 + 62);
            final boolean italic = (in.readUnsignedShort() & 1) != 0;

            boolean variable = false;
            if (fvar >= 0) {
                in.seek(fvar + 4);
                final int axes = in.readUnsignedShort();
                in.readUnsignedShort();
                final int count = in.readUnsignedShort();
                final int size = in.readUnsignedShort();
                for (int i = 0; i < count && !variable; i++) {
                    in.seek(fvar + axes + (long) i * size);
                    variable = in.readInt() == 0x77676874; // wght
                }
            }
            return new FontFileInfo(weight, italic, variable);
        }
    }
}
