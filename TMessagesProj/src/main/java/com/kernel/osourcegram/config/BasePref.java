package com.kernel.osourcegram.config;

import com.exteragram.messenger.backup.PreferencesUtils;
import com.kernel.osourcegram.settings.SettingsHistory;

import java.util.Objects;

/** A cached preference stored in the "osourceconfig" file; every instance is registered for backup. */
public abstract class BasePref<T> {
    private final String key;
    private final T defaultValue;
    private volatile T cache;

    protected BasePref(T defaultValue, String key, Class<?> backupClass) {
        this.defaultValue = defaultValue;
        this.key = key;
        PrefClassesKt.getRegisteredKeys().add(new PreferencesUtils.BackupItem(key, backupClass));
        PrefClassesKt.getAllDelegates().add(this);
    }

    protected abstract T fetch(String key, T defaultValue);

    protected abstract void save(String key, T value);

    public final String getKey() {
        return key;
    }

    public final T getValue() {
        T value = cache;
        if (value == null) {
            value = fetch(key, defaultValue);
            cache = value;
        }
        return value;
    }

    public final void setValue(T value) {
        if (Objects.equals(cache, value)) {
            return;
        }
        final T old = getValue();
        cache = value;
        save(key, value);
        if (!Objects.equals(old, value)) {
            SettingsHistory.record(true, key, old, value);
        }
    }

    /** Puts back a value of the history of changes; false when there is no such value. */
    public final boolean restore(String text) {
        T value;
        try {
            value = text == null ? defaultValue : decode(text);
        } catch (NumberFormatException e) {
            value = null;
        }
        if (value == null) {
            return false;
        }
        cache = value;
        save(key, value);
        return true;
    }

    /** From what the history of changes keeps; null when it can't be. */
    protected T decode(String text) {
        return null;
    }

    public final void invalidate() {
        cache = null;
    }
}
