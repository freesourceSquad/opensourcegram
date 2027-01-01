package com.kernel.osourcegram.controllers.messages;

import com.kernel.osourcegram.controllers.OSourceMessagesController;

public class MessageDeleteWrapper {
    private final OSourceMessagesController controller;
    private final DeletedMessageService deletedMessageService;
    private boolean deletedSmth = false;

    public MessageDeleteWrapper(OSourceMessagesController osourceMessagesController, DeletedMessageService deletedMessageService) {
        this.controller = osourceMessagesController;
        this.deletedMessageService = deletedMessageService;
    }
    public void onCommit0() {
        this.controller.getDeletedDialogServiceInternal().loadLastMessages();
    }

    public void commit() {
        if (this.deletedSmth) {
            this.controller.executeAsync(new Runnable() {
                @Override
                public final void run() {
                    MessageDeleteWrapper.this.onCommit0();
                }
            }, "loadLastMessages");
        }
    }

    public MessageDeleteWrapper deleteMessage(long j, int i) {
        this.deletedSmth = this.deletedMessageService.deleteMessage(j, i) | this.deletedSmth;
        return this;
    }
}
