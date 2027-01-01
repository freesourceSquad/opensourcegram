package com.kernel.osourcegram.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.UUID;

@Entity
public class RegexFilter {
    @NonNull
    @PrimaryKey
    public UUID id = UUID.randomUUID();
    public String text;
    public boolean enabled;
    @ColumnInfo(defaultValue = "false")
    public boolean reversed;
    public boolean caseInsensitive;
    public Long dialogId;
}
