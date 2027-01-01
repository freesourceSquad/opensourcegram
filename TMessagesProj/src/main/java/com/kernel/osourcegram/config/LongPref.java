package com.kernel.osourcegram.config;

import com.kernel.osourcegram.OSourceConfig;

public final class LongPref extends BasePref<Long> {
    public LongPref(Long defaultValue, String key) {
        super(defaultValue, key, Long.class);
    }

    @Override
    protected Long decode(String text) {
        return Long.valueOf(text);
    }

    @Override
    protected Long fetch(String key, Long defaultValue) {
        return OSourceConfig.getPreferences().getLong(key, defaultValue);
    }

    @Override
    protected void save(String key, Long value) {
        OSourceConfig.getEditor().putLong(key, value).apply();
    }
}
