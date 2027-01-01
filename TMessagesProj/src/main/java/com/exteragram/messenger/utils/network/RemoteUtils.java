/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.utils.network;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.exteragram.messenger.utils.AppUtils;

import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class RemoteUtils {

    public static final String REMOTE_CONFIG_TAG = "remote_config";
    public static final String TAG = "RemoteUtils";
    public static final String ROUND_VIDEO_RESOLUTION = "round_video_resolution",
            ROUND_VIDEO_BITRATE = "round_video_bitrate",
            ROUND_AUDIO_BITRATE = "round_audio_bitrate",
            USE_ADBLOCK = "use_adblock",
            LOCAL_PREMIUM_EMOJIS = "local_premium_emojis",
            DNS_URL = "dns_url",
            HIDE_ADS = "hide_ads",
            DONATES = "donates",
            DONATES_BANKS = "donates_banks",
            DONATES_AMOUNT_USD = "donates_amount_usd",
            DONATES_CUSTOM_BADGE_AMOUNT_USD = "donates_custom_badge_amount_usd",
            DONATES_TON_MARKUP_PERCENT = "donates_ton_markup_percent",
            TRUSTED_PLUGINS = "trusted_plugins",
            SEARCH_BOT = "search_bot",
            EXTERA_API_BOT = "extera_api_bot",
            SEPARATE_MUSIC_STYLES = "separate_music_styles",
            PREFERENCES_PREVIEW_STYLE = "preferences_preview_style",
            SUPPORTERS_CHANNEL_LINK = "supporters_channel_link";

    private static final String PREFS_NAME = "exteraremoteconfig";
    /**
     * The settings channel, the API and the bots of exteraGram are disconnected from this app.
     * Of the values that were received earlier only these stay, they switch parts of the client itself.
     */
    private static final Set<String> LOCAL_KEYS = Set.of(
            ROUND_VIDEO_RESOLUTION, ROUND_VIDEO_BITRATE, ROUND_AUDIO_BITRATE,
            USE_ADBLOCK, LOCAL_PREMIUM_EMOJIS, HIDE_ADS, SEPARATE_MUSIC_STYLES, PREFERENCES_PREVIEW_STYLE);
    public static SharedPreferences sharedPreferences;

    @Nullable
    private static SharedPreferences getPrefs() {
        if (sharedPreferences == null) {
            initCached();
        }
        return sharedPreferences;
    }

    public static void initCached() {
        if (sharedPreferences == null) {
            SharedPreferences prefs = ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = null;
            for (String key : prefs.getAll().keySet()) {
                if (!LOCAL_KEYS.contains(key)) {
                    if (editor == null) {
                        editor = prefs.edit();
                    }
                    editor.remove(key);
                }
            }
            if (editor != null) {
                editor.apply();
            }
            sharedPreferences = prefs;
        }
    }

    private static void deliverDisconnected(Utilities.Callback2<TLGen_messages_Messages, TLRPC.TL_error> callback) {
        TLRPC.TL_error error = new TLRPC.TL_error();
        error.code = 503;
        error.text = "EXTERA_DISCONNECTED";
        AndroidUtilities.runOnUIThread(() -> callback.run(null, error));
    }

    // Kept for plugins, which may call them.
    public static void getMessages(Utilities.Callback2<TLGen_messages_Messages, TLRPC.TL_error> callback) {
        deliverDisconnected(callback);
    }

    public static void searchMessages(String query, TLGen_MessagesFilter filter, Utilities.Callback2<TLGen_messages_Messages, TLRPC.TL_error> callback, int timeout) {
        deliverDisconnected(callback);
    }

    public static void searchMessages(String query, Utilities.Callback2<TLGen_messages_Messages, TLRPC.TL_error> callback, int timeout) {
        deliverDisconnected(callback);
    }

    public static void searchMessages(int limit, String query, TLGen_MessagesFilter filter, Utilities.Callback2<TLGen_messages_Messages, TLRPC.TL_error> callback, int timeout) {
        deliverDisconnected(callback);
    }

    public static void searchMessages(int account, int limit, String query, TLGen_MessagesFilter filter, Utilities.Callback2<TLGen_messages_Messages, TLRPC.TL_error> callback, int timeout) {
        deliverDisconnected(callback);
    }

    public static Integer getIntConfigValue(String key, int defaultValue) {
        try {
            SharedPreferences prefs = getPrefs();
            if (prefs == null) {
                return defaultValue;
            }
            Object value = prefs.getAll().get(key);
            if (value instanceof String) {
                return Integer.parseInt((String) value);
            } else if (value instanceof Long) {
                return ((Long) value).intValue();
            } else if (value instanceof Integer) {
                return (Integer) value;
            }
        } catch (Exception e) {
            AppUtils.log("Error getting int config value for key: " + key, e);
        }
        return defaultValue;
    }

    public static Long getLongConfigValue(String key, long defaultValue) {
        try {
            SharedPreferences prefs = getPrefs();
            if (prefs == null) {
                return defaultValue;
            }
            Object value = prefs.getAll().get(key);
            if (value instanceof String) {
                return Long.parseLong((String) value);
            } else if (value instanceof Long) {
                return (Long) value;
            }
        } catch (Exception e) {
            AppUtils.log("Error getting value for key: " + key, e);
        }
        return defaultValue;
    }

    public static Float getFloatConfigValue(String key, float defaultValue) {
        try {
            SharedPreferences prefs = getPrefs();
            if (prefs == null) {
                return defaultValue;
            }
            Object value = prefs.getAll().get(key);
            if (value instanceof String) {
                return Float.parseFloat((String) value);
            } else if (value instanceof Float) {
                return (Float) value;
            } else if (value instanceof Long) {
                return ((Long) value).floatValue();
            } else if (value instanceof Integer) {
                return ((Integer) value).floatValue();
            }
        } catch (Exception e) {
            AppUtils.log("Error getting value for key: " + key, e);
        }
        return defaultValue;
    }

    public static Boolean getBooleanConfigValue(String key, boolean defaultValue) {
        try {
            SharedPreferences prefs = getPrefs();
            if (prefs == null) {
                return defaultValue;
            }
            try {
                return prefs.getBoolean(key, defaultValue);
            } catch (ClassCastException e) {
                Object value = prefs.getAll().get(key);
                return value instanceof String ? Boolean.parseBoolean((String) value) : defaultValue;
            }
        } catch (Exception e) {
            AppUtils.log("Error getting value for key: " + key, e);
        }
        return defaultValue;
    }

    public static Set<String> getStringSetConfigValue(String key, Set<String> defaultValue) {
        try {
            SharedPreferences prefs = getPrefs();
            if (prefs == null) {
                return defaultValue;
            }
            Object value = prefs.getAll().get(key);
            if (value instanceof Set) {
                //noinspection unchecked
                return (Set<String>) value;
            } else if (value instanceof String) {
                String[] items = ((String) value).split(",\\s*");
                return new HashSet<>(Arrays.asList(items));
            }
        } catch (Exception e) {
            AppUtils.log("Error getting value for key: " + key, e);
        }
        return defaultValue;
    }

    public static ArrayList<String> getStringListConfigValue(String key, ArrayList<String> defaultValue) {
        String value = getStringConfigValue(key, null);
        if (value == null || value.length() < 2) {
            return defaultValue;
        }
        value = value.substring(1, value.length() - 1);
        return value.isEmpty() ? new ArrayList<>() : new ArrayList<>(java.util.Arrays.asList(value.split(",\\s*")));
    }

    public static String getStringConfigValue(String key, String defaultValue) {
        try {
            SharedPreferences prefs = getPrefs();
            if (prefs == null) {
                return defaultValue;
            }
            Object value = prefs.getAll().get(key);
            if (value != null) {
                return String.valueOf(value);
            }
        } catch (Exception e) {
            AppUtils.log("Error getting value for key: " + key, e);
        }
        return defaultValue;
    }
}