package com.exteragram.messenger.utils.network;

import androidx.annotation.NonNull;

import java.util.concurrent.ConcurrentHashMap;

/**
 * The names plugins know requests and updates by: those the TL classes had before they were generated from the scheme,
 * e.g. TL_messages_sendMessage for TLMethod_messages_sendMessage and TL_updateNewMessage for
 * TLGen_Update_updateNewMessage.
 */
public final class TlNames {

    private static final ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();

    private TlNames() {
    }

    @NonNull
    public static String legacy(@NonNull Object object) {
        return legacy(object.getClass().getSimpleName());
    }

    /** Returns the name as it is when it is not one of a generated class. */
    @NonNull
    public static String legacy(@NonNull String name) {
        if (!name.startsWith("TLMethod_") && !name.startsWith("TLGen_Update")) {
            return name;
        }
        return cache.computeIfAbsent(name, TlNames::build);
    }

    private static String build(String name) {
        if (name.startsWith("TLGen_Update_")) {
            return "TL_" + name.substring("TLGen_Update_".length());
        }
        if (name.startsWith("TLGen_Updates_")) {
            return "TL_" + name.substring("TLGen_Updates_".length());
        }
        if (!name.startsWith("TLMethod_")) {
            return name;
        }
        String method = name.substring("TLMethod_".length());
        // these were nested in a class of their namespace and named without it
        for (String namespace : new String[]{"account_", "phone_", "wallet_", "bots_", "aicompose_"}) {
            if (method.startsWith(namespace)) {
                return method.substring(namespace.length());
            }
        }
        return "TL_" + method;
    }
}
