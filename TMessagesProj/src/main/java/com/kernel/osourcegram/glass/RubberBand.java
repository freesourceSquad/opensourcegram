package com.kernel.osourcegram.glass;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.view.animation.AnimationUtils;

/** The end of a list as on iOS: the content follows the finger slower and slower, and a spring takes it back. */
public final class RubberBand {

    private static final float RESISTANCE = 0.55f;
    /** The natural frequency of the critically damped spring, in radians per second. */
    private static final float FREQUENCY = 13f;

    private static final int IDLE = 0, PULLED = 1, RELEASED = 2;

    private int state = IDLE;
    private float size = 1f;
    private float pulled; // by the finger
    private float offset; // of the content

    private long startTime;
    private float startOffset, startVelocity;

    public void setSize(float size) {
        this.size = Math.max(1f, size);
    }

    public boolean isFinished() {
        return state == IDLE;
    }

    public float getOffset() {
        return offset;
    }

    /** The offset as a part of the size. */
    public float getDistance() {
        return offset / size;
    }

    /** @param delta the way of the finger, a part of the size */
    public void pull(float delta) {
        if (state != PULLED) {
            update();
            // caught on its way back: goes on from where it is
            final float part = Math.min(offset / size, 0.95f);
            pulled = part / (1f - part) * size / RESISTANCE;
            state = PULLED;
        }
        pulled = Math.max(0f, pulled + delta * size);
        offset = (1f - 1f / (pulled * RESISTANCE / size + 1f)) * size;
    }

    /** @param velocity of a fling that has come to the end, in pixels per second; 0 when the finger lets go */
    public void release(float velocity) {
        if (velocity <= 0f && state != PULLED) {
            return;
        }
        update();
        startOffset = offset;
        // such a spring goes velocity / (e * frequency) away at most
        startVelocity = Math.min(Math.max(0f, velocity), dp(80) * (float) Math.E * FREQUENCY);
        startTime = AnimationUtils.currentAnimationTimeMillis();
        state = RELEASED;
    }

    public void finish() {
        state = IDLE;
        offset = 0f;
        pulled = 0f;
    }

    /** Moves the spring to the time of the frame. */
    public float update() {
        if (state == RELEASED) {
            final float t = Math.max(0, AnimationUtils.currentAnimationTimeMillis() - startTime) / 1000f;
            offset = (startOffset + (startVelocity + FREQUENCY * startOffset) * t) * (float) Math.exp(-FREQUENCY * t);
            if (t > 0.1f && offset < 0.5f || t > 2f) {
                finish();
            }
        }
        return offset;
    }
}
