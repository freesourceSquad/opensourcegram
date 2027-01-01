package com.kernel.osourcegram.database.entities;

public abstract class OSourceMessageBase {
    public long userId;
    public long dialogId;
    public long groupedId;
    public long peerId;
    public long fromId;
    public long topicId;
    public int messageId;
    public int date;
    public int flags;
    public int editDate;
    public int views;
    public int fwdFlags;
    public long fwdFromId;
    public String fwdName;
    public int fwdDate;
    public String fwdPostAuthor;
    public String postAuthor;
    public int replyFlags;
    public int replyMessageId;
    public long replyPeerId;
    public int replyTopId;
    public boolean replyForumTopic;
    public byte[] replySerialized;
    public byte[] replyMarkupSerialized;
    public int entityCreateDate;
    public String text;
    public byte[] textEntities;
    public String mediaPath;
    public String hqThumbPath;
    public int documentType;
    public byte[] documentSerialized;
    public byte[] thumbsSerialized;
    public byte[] documentAttributesSerialized;
    public String mimeType;
    public byte[] richMessageSerialized;
}
