package com.kernel.osourcegram;

import java.util.ArrayList;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;

public final class OSourceConstants {

    @JvmField
    public static final Set<String> ALLOWED_PASTE_SERVICES;

    @JvmField
    public static String APP_NAME;

    @JvmField
    public static String OSOURCE_DATABASE;

    @JvmField
    public static String BUILD_ORIGINAL_PACKAGE;

    @JvmField
    public static String BUILD_STORE_PACKAGE;

    @JvmField
    public static final ArrayList<String> DEFAULT_JUMPSCARES_KEYS;

    @JvmField
    public static final ArrayList<String> DEFAULT_JUMPSCARES_VALUES;

    @JvmField
    public static final int FILTERS_UPDATED;

    @JvmField
    public static final int FIX_FORWARD;

    @JvmField
    public static final int FIX_SCHEDULED_BAR;

    @JvmField
    public static final int FORCE_MESSAGES_UPDATE;

    @JvmField
    public static final int HISTORY_FLUSHED_NOTIFICATION;

    @JvmField
    public static final int LAST_SEEN_PILL_FETCH;

    @JvmField
    public static final int LAST_SEEN_PILL_UPDATE;

    @JvmField
    public static int MAX_CACHE_SIZE_300_MB;

    @JvmField
    public static final int MESSAGES_DELETED_NOTIFICATION;

    @JvmField
    public static final int OPTION_DEBUG_SEND_SCREENSHOT;

    @JvmField
    public static final int OPTION_DELETED_HISTORY;

    @JvmField
    public static final int OPTION_GHOST_READ_EXCLUSION;

    @JvmField
    public static final int OPTION_GHOST_TYPING_EXCLUSION;

    @JvmField
    public static final int OPTION_SAVING_EXCLUSION;

    @JvmField
    public static final int OPTION_SWITCH_FILTERING;

    @JvmField
    public static final int OPTION_VIEW_FILTERS;

    @JvmField
    public static final int PEEK_ONLINE_ITEM;

    @JvmField
    public static final int PEER_RESOLVED_NOTIFICATION;

    @JvmField
    public static final int SHADOW_BAN_ITEM;

    @JvmField
    public static final int UPDATE_CHAT_RESTRICTION;
    private static int notificationId;
    private static int optionId;
    /** The channels of the client. */
    public static final String CHANNEL_USERNAME = "opensourcegram";
    public static final String RELEASES_USERNAME = "OpenSourceGramReleases";
    public static final String SOURCE_CODE_URL = "https://github.com/freesourceSquad/opensourcegram";
    public static final String DEFAULT_JUMPSCARES_CHANNEL = "ayugram_easter";
    public static final String UPDATES_CHANNEL_USERNAME = "UFhsu4hOFEufes73fkEeuw";
    public static final OSourceConstants INSTANCE = new OSourceConstants();

    @JvmField
    public static final int OPTION_CLEAR_DELETED = 80;

    static {
        int i = 80 + 1;
        OPTION_VIEW_FILTERS = i;
        OPTION_SWITCH_FILTERING = i + 1;
        PEEK_ONLINE_ITEM = i + 2;
        SHADOW_BAN_ITEM = i + 3;
        OPTION_DELETED_HISTORY = i + 4;
        OPTION_SAVING_EXCLUSION = i + 5;
        OPTION_GHOST_READ_EXCLUSION = i + 6;
        OPTION_GHOST_TYPING_EXCLUSION = i + 7;
        optionId = i + 9;
        OPTION_DEBUG_SEND_SCREENSHOT = i + 8;
        String strD = "osource-data";
        OSOURCE_DATABASE = strD;
        String strD2 = "OSourceGram";
        APP_NAME = strD2;
        BUILD_STORE_PACKAGE = "";
        String strD3 = "org.telegram.messenger.web";
        BUILD_ORIGINAL_PACKAGE = strD3;
        MAX_CACHE_SIZE_300_MB = -10;
        DEFAULT_JUMPSCARES_KEYS = CollectionsKt.arrayListOf("/lobster", "/komaru", "/saul", "/pipe", "/augh", "/relax", "/xiaomi");
        DEFAULT_JUMPSCARES_VALUES = CollectionsKt.arrayListOf("5", "6", "7", "8", "9", "10", "11");
        ALLOWED_PASTE_SERVICES = SetsKt.setOf(new String[]{"dpaste.com", "gist.githubusercontent.com", "pastebin.com", "nekobin.com"});
        int i2 = 6969 + 1;
        FIX_SCHEDULED_BAR = 6969;
        FIX_FORWARD = i2;
        MESSAGES_DELETED_NOTIFICATION = i2 + 1;
        HISTORY_FLUSHED_NOTIFICATION = i2 + 2;
        PEER_RESOLVED_NOTIFICATION = i2 + 3;
        UPDATE_CHAT_RESTRICTION = i2 + 4;
        FORCE_MESSAGES_UPDATE = i2 + 5;
        LAST_SEEN_PILL_UPDATE = i2 + 6;
        LAST_SEEN_PILL_FETCH = i2 + 7;
        notificationId = i2 + 9;
        FILTERS_UPDATED = i2 + 8;
    }

    private OSourceConstants() {
    }
}
