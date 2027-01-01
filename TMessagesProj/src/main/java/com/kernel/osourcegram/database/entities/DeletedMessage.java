package com.kernel.osourcegram.database.entities;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(indices = {
        @Index({"userId", "dialogId", "topicId", "messageId"}),
        @Index({"userId", "dialogId", "topicId", "groupedId", "messageId"}),
        @Index({"userId", "dialogId", "messageId", "fakeId"}),
        @Index({"userId", "dialogId", "groupedId", "messageId"}),
        @Index({"userId", "dialogId", "date", "messageId"}),
        @Index({"userId", "dialogId", "topicId", "date", "messageId"})
})
public class DeletedMessage extends OSourceMessageBase {
    @PrimaryKey(autoGenerate = true)
    public long fakeId;
}
