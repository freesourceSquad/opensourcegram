package com.kernel.osourcegram.config;

import com.kernel.osourcegram.OSourceConfig;

public final class BooleanPref extends BasePref<Boolean> {
    public BooleanPref(Boolean defaultValue, String key) {
        super(defaultValue, key, Boolean.class);
    }

    @Override
    protected Boolean decode(String text) {
        return Boolean.valueOf(text);
    }

    @Override
    protected Boolean fetch(String key, Boolean defaultValue) {
        return OSourceConfig.getPreferences().getBoolean(key, defaultValue);
    }

    @Override
    protected void save(String key, Boolean value) {
        OSourceConfig.getEditor().putBoolean(key, value).apply();
    }
}
