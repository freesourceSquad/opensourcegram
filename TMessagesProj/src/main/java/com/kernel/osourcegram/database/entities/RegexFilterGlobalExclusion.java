package com.kernel.osourcegram.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.UUID;

@Entity
public class RegexFilterGlobalExclusion {
    @PrimaryKey(autoGenerate = true)
    public long fakeId;
    public long dialogId;
    public UUID filterId;
}
