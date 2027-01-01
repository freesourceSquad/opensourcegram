package com.kernel.osourcegram.config;

import com.kernel.osourcegram.OSourceConfig;

import java.util.HashSet;
import java.util.Set;

public final class StringSetPref extends BasePref<Set<String>> {
    public StringSetPref(Set<String> defaultValue, String key) {
        super(defaultValue, key, Set.class);
    }

    @Override
    protected Set<String> fetch(String key, Set<String> defaultValue) {
        return new HashSet<>(OSourceConfig.getPreferences().getStringSet(key, defaultValue));
    }

    @Override
    protected void save(String key, Set<String> value) {
        OSourceConfig.getEditor().putStringSet(key, new HashSet<>(value)).apply();
    }
}
