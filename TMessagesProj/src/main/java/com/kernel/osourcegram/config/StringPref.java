package com.kernel.osourcegram.config;

import com.kernel.osourcegram.OSourceConfig;

public final class StringPref extends BasePref<String> {
    public StringPref(String defaultValue, String key) {
        super(defaultValue, key, String.class);
    }

    @Override
    protected String decode(String text) {
        return text;
    }

    @Override
    protected String fetch(String key, String defaultValue) {
        return OSourceConfig.getPreferences().getString(key, defaultValue);
    }

    @Override
    protected void save(String key, String value) {
        OSourceConfig.getEditor().putString(key, value).apply();
    }
}
