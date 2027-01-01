package com.kernel.osourcegram.ui;

import org.telegram.ui.ActionBar.ActionBar;

public final class OSourceMessageHistory$$ExternalSyntheticLambda12 implements Runnable {
    public final ActionBar f$0;

    public OSourceMessageHistory$$ExternalSyntheticLambda12(ActionBar actionBar) {
        this.f$0 = actionBar;
    }

    @Override
    public final void run() {
        this.f$0.invalidate();
    }
}
