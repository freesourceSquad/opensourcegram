package com.kernel.osourcegram.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class SpyLastSeen {
    @PrimaryKey(autoGenerate = true)
    public long userId;
    public int lastSeenDate;
}
