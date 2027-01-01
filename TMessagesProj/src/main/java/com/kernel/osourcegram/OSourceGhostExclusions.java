package com.kernel.osourcegram;

import android.content.SharedPreferences;
import com.exteragram.messenger.backup.PreferencesUtils;
import com.kernel.osourcegram.utils.network.OSourceRequestUtils;
import org.telegram.tgnet.TLObject;

public abstract class OSourceGhostExclusions {
    private static final SharedPreferences.Editor ghostExclusionsEditor;
    private static final SharedPreferences ghostExclusionsPreferences;

    static {
        SharedPreferences preferences = PreferencesUtils.getPreferences("osourceghostexclusionsconfig");
        ghostExclusionsPreferences = preferences;
        ghostExclusionsEditor = preferences.edit();
    }

        public static final SharedPreferences.Editor getEditor() {
        return ghostExclusionsEditor;
    }

    public static final int getReadException(TLObject tLObject) {
        return getReadSettingsType(Long.valueOf(OSourceRequestUtils.getDialogIdFromReadReq(tLObject)));
    }

    public static final int getReadSettingsType(Long l) {
        return ghostExclusionsPreferences.getInt("read_" + l, 0);
    }

    public static final int getTypingException(TLObject tLObject) {
        return getTypingSettingsType(Long.valueOf(OSourceRequestUtils.getDialogIdFromTypingReq(tLObject)));
    }

    public static final int getTypingSettingsType(Long l) {
        return ghostExclusionsPreferences.getInt("typing_" + l, 0);
    }

    public static final void saveReadException(Long l, Integer num) {
        ghostExclusionsEditor.putInt("read_" + l, num != null ? num.intValue() : 0).apply();
    }

    public static final void saveTypingException(Long l, Integer num) {
        ghostExclusionsEditor.putInt("typing_" + l, num != null ? num.intValue() : 0).apply();
    }
}
