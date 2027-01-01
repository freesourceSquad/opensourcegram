package com.kernel.osourcegram.database.entities;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(indices = {
        @Index({"userId", "dialogId", "messageId", "mediaPath"}),
        @Index({"userId", "dialogId", "messageId", "entityCreateDate"})
})
public class EditedMessage extends OSourceMessageBase {
    @PrimaryKey(autoGenerate = true)
    public long fakeId;
}
