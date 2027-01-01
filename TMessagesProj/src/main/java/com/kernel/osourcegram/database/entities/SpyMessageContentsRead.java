package com.kernel.osourcegram.database.entities;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(indices = {
        @Index({"userId", "dialogId", "messageId"})
})
public class SpyMessageContentsRead {
    @PrimaryKey(autoGenerate = true)
    public long fakeId;
    public long userId;
    public long dialogId;
    public int messageId;
    public int entityCreateDate;
}
