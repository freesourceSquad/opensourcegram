package com.kernel.osourcegram.glass;

import android.view.animation.Interpolator;

import org.telegram.ui.Components.CubicBezierInterpolator;

/** A damped spring as an interpolator: starts at once, passes the end a little and settles in it. */
public final class LiquidSpring implements Interpolator {

    /** Menus and dialogs: one soft overshoot of about 4%. */
    public static final LiquidSpring SOFT = new LiquidSpring(0.72f, 8.5f);
    /** Buttons let go: a livelier one, of about 12%. */
    public static final LiquidSpring BOUNCY = new LiquidSpring(0.56f, 11f);

    /** Sheets: comes up fast and slows down for long, without passing the end. */
    public static final LiquidSpring SHEET = new LiquidSpring(0.95f, 8.5f);

    /** What leaves the screen: the curve of the sheets of iOS. */
    public static final Interpolator DRAWER = new CubicBezierInterpolator(0.32f, 0.72f, 0f, 1f);

    private final float damping;
    private final float frequency;
    private final float dampedFrequency;
    private final float end;

    /**
     * @param damping   the damping ratio, below 1
     * @param frequency the natural frequency for the whole time of the animation, in radians
     */
    public LiquidSpring(float damping, float frequency) {
        this.damping = damping;
        this.frequency = frequency;
        this.dampedFrequency = frequency * (float) Math.sqrt(1f - damping * damping);
        this.end = value(1f);
    }

    private float value(float t) {
        final double decay = Math.exp(-damping * frequency * t);
        return (float) (1d - decay * (Math.cos(dampedFrequency * t) + damping * frequency / dampedFrequency * Math.sin(dampedFrequency * t)));
    }

    @Override
    public float getInterpolation(float t) {
        if (t <= 0f) return 0f;
        if (t >= 1f) return 1f;
        // the rest of the oscillation is spread over the time: the last frame has no jump
        return value(t) + (1f - end) * t;
    }
}
