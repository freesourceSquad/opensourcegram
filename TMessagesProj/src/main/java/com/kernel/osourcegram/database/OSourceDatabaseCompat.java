package com.kernel.osourcegram.database;

import java.util.ArrayList;
import java.util.List;
import org.telegram.messenger.BuildVars;

public class OSourceDatabaseCompat {
    public static final int CURRENT_VERSION = 39;
    public static final Entry CURRENT = new Entry("12.10.6 - " + BuildVars.BUILD_VERSION_STRING, 39, "6257e9eadbe8b9a9c41888424126852b", true);
    public static final Entry V12_1 = new Entry("12.1.1 - 12.5.1", 35, "3902602c75eac45a92a76e4acaab4efd", false);
    public static final Entry V11_12 = new Entry("11.12.0 - 11.12.1", 34, "fe66ea1c540b31f7b50e2ef1d194a167", false);
    public static final Entry V11_5 = new Entry("11.5.3", 32, "1f8a22de132d8e4345683f7b9fdf4a39", false);

    public static class Entry {
        public final boolean current;
        public final int dbVersion;
        public final String identityHash;
        public final String label;

        public Entry(String str, int i, String str2, boolean z) {
            this.label = str;
            this.dbVersion = i;
            this.identityHash = str2;
            this.current = z;
        }
    }

    public static List<Entry> recentTargets() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(CURRENT);
        arrayList.add(V12_1);
        arrayList.add(V11_12);
        arrayList.add(V11_5);
        return arrayList;
    }
}
