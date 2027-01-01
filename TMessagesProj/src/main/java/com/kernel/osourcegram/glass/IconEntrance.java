/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.kernel.osourcegram.glass;

import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/** Lets the icons of a list spring up one by one when its content appears, but not when it is scrolled. */
public final class IconEntrance implements RecyclerView.OnChildAttachStateChangeListener {

    private static final long WINDOW = 300;

    private final RecyclerView list;
    private boolean pending;
    private long until;

    private IconEntrance(RecyclerView list) {
        this.list = list;
    }

    public static IconEntrance attach(RecyclerView list) {
        final IconEntrance entrance = new IconEntrance(list);
        list.addOnChildAttachStateChangeListener(entrance);
        return entrance;
    }

    /** The rows that come from now on, for a moment, are new. */
    public void play() {
        pending = true;
    }

    @Override
    public void onChildViewAttachedToWindow(@NonNull View view) {
        if (!(view instanceof IconMotion.Host host)) {
            return;
        }
        final boolean idle = list.getScrollState() == RecyclerView.SCROLL_STATE_IDLE;
        if (pending) {
            // counted from the first row: the layout may come late
            pending = false;
            until = idle ? SystemClock.uptimeMillis() + WINDOW : 0;
        }
        if (idle && SystemClock.uptimeMillis() < until) {
            IconMotion.appear(host.getMotionIcon(), list.indexOfChild(view));
        } else {
            IconMotion.reset(host.getMotionIcon());
        }
    }

    @Override
    public void onChildViewDetachedFromWindow(@NonNull View view) {
        if (view instanceof IconMotion.Host host) {
            IconMotion.reset(host.getMotionIcon());
        }
    }
}
