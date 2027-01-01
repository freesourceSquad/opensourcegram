package com.kernel.osourcegram.database.entities;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(indices = {
        @Index({"userId", "dialogId"})
})
public class DeletedDialog {
    @PrimaryKey(autoGenerate = true)
    public long fakeId;
    public long userId;
    public long dialogId;
    public long peerId;
    public Integer folderId;
    public int topMessage;
    public int lastMessageDate;
    public int flags;
    public int entityCreateDate;
}
