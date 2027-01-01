package com.kernel.osourcegram;

import android.content.SharedPreferences;
import android.util.Base64;
import com.exteragram.messenger.backup.PreferencesUtils;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.NativeByteBuffer;
import org.telegram.tgnet.TLRPC;

public abstract class OSourceLocalPremiumConfig {
    private static final SharedPreferences.Editor localPremiumEditor;
    private static final SharedPreferences localPremiumPreferences;

    public static void $r8$lambda$Lc6RwvkA72Gqz4cfqzfwHh2jrLQ() {
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.mainUserInfoChanged, new Object[0]);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.currentUserPremiumStatusChanged, new Object[0]);
    }

    static {
        SharedPreferences preferences = PreferencesUtils.getPreferences("localpremiumconfig");
        localPremiumPreferences = preferences;
        localPremiumEditor = preferences.edit();
    }

    public static final TLRPC.EmojiStatus getFakePremiumEmojiStatus(long j) {
        final String string = localPremiumPreferences.getString("fakePremium_" + j, null);
        if (string == null) {
            return null;
        }
        NativeByteBuffer buffer = null;
        try {
            final byte[] bytes = Base64.decode(string, 0);
            buffer = new NativeByteBuffer(bytes.length);
            buffer.writeBytes(bytes);
            buffer.position(0);
            return TLRPC.EmojiStatus.TLdeserialize(buffer, buffer.readInt32(false), false);
        } catch (Throwable ignore) {
            return null;
        } finally {
            if (buffer != null) {
                buffer.reuse();
            }
        }
    }

    public static final int getLocalFolderColor(long j, int i, int i2) {
        return localPremiumPreferences.getInt("localFolderColor_" + j + '_' + i, i2);
    }

    public static final boolean getLocalFolderTags(long j) {
        return localPremiumPreferences.getBoolean("localFolderTags_" + j, false);
    }

    public static final int getLocalProfileColor(long j) {
        return localPremiumPreferences.getInt("localProfileColor_" + j, -1);
    }

    public static final long getLocalProfileEmoji(long j) {
        return localPremiumPreferences.getLong("localProfileEmoji_" + j, -1L);
    }

    public static final int getLocalQuoteColor(long j) {
        return localPremiumPreferences.getInt("localQuoteColor_" + j, -1);
    }

    public static final long getLocalQuoteEmoji(long j) {
        return localPremiumPreferences.getLong("localQuoteEmoji_" + j, -1L);
    }

    private static final void notifyPremiumStatusChanged() {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public final void run() {
                OSourceLocalPremiumConfig.$r8$lambda$Lc6RwvkA72Gqz4cfqzfwHh2jrLQ();
            }
        });
    }

    public static final void setFakePremiumEmojiStatus(long j, TLRPC.EmojiStatus emojiStatus) {
        if (emojiStatus == null) {
            localPremiumEditor.remove("fakePremium_" + j).apply();
            notifyPremiumStatusChanged();
            return;
        }
        NativeByteBuffer nativeByteBuffer = null;
        try {
            NativeByteBuffer nativeByteBuffer2 = new NativeByteBuffer(emojiStatus.getObjectSize());
            try {
                emojiStatus.serializeToStream(nativeByteBuffer2);
                nativeByteBuffer2.rewind();
                byte[] bArr = new byte[nativeByteBuffer2.remaining()];
                nativeByteBuffer2.readBytes(bArr, false);
                String strEncodeToString = Base64.encodeToString(bArr, 0);
                localPremiumEditor.putString("fakePremium_" + j, strEncodeToString).apply();
                nativeByteBuffer2.reuse();
            } catch (Throwable unused) {
                nativeByteBuffer = nativeByteBuffer2;
                if (nativeByteBuffer != null) {
                    nativeByteBuffer.reuse();
                }
            }
        } catch (Throwable unused2) {
        }
        notifyPremiumStatusChanged();
    }

    public static final void setLocalColorData(int i, int i2, long j, int i3, long j2) {
        long clientUserId = UserConfig.getInstance(i).getClientUserId();
        localPremiumEditor.putInt("localQuoteColor_" + clientUserId, i2).putLong("localQuoteEmoji_" + clientUserId, j).putInt("localProfileColor_" + clientUserId, i3).putLong("localProfileEmoji_" + clientUserId, j2).apply();
    }

    public static final void setLocalFolderColor(long j, int i, int i2) {
        localPremiumEditor.putInt("localFolderColor_" + j + '_' + i, i2).apply();
    }

    public static final void setLocalFolderTags(long j, boolean z) {
        localPremiumEditor.putBoolean("localFolderTags_" + j, z).apply();
    }
}
