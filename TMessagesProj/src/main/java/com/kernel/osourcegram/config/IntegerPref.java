package com.kernel.osourcegram.config;

import com.kernel.osourcegram.OSourceConfig;

public final class IntegerPref extends BasePref<Integer> {
    public IntegerPref(Integer defaultValue, String key) {
        super(defaultValue, key, Integer.class);
    }

    @Override
    protected Integer decode(String text) {
        return Integer.valueOf(text);
    }

    @Override
    protected Integer fetch(String key, Integer defaultValue) {
        return OSourceConfig.getPreferences().getInt(key, defaultValue);
    }

    @Override
    protected void save(String key, Integer value) {
        OSourceConfig.getEditor().putInt(key, value).apply();
    }
}
