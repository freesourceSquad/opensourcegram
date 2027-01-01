package com.kernel.osourcegram.glass;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.dpf2;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;

/** The sizes and the plates of the menus and the alerts of iOS. They follow the switch of the liquid glass. */
public final class IosStyle {

    private static final int MENU_RADIUS = 30;
    private static final int ALERT_RADIUS = 32;
    private static final int LEGACY_MENU_RADIUS = 12;
    private static final int LEGACY_ALERT_RADIUS = 20;

    /** Grows out of its source: about 1% past the end, so that the far edge stays in the window. */
    public static final LiquidSpring MENU_SPRING = new LiquidSpring(0.82f, 8.5f);
    public static final float MENU_START_SCALE = 0.2f;
    public static final int MENU_OPEN_DURATION = 460;
    public static final int MENU_CLOSE_DURATION = 240;

    private IosStyle() {
    }

    public static boolean isEnabled() {
        return LiquidGlass.isEnabled();
    }

    /** In dp. */
    /** The free place above the first row of a menu and below its last one, in dp. */
    public static final int MENU_ROWS_INSET = 10;
    /** The place of a separator between the rows, in dp. */
    public static final int MENU_SEPARATOR_HEIGHT = 20;
    /** A row with one line: 11dp, a line of 17dp text, 11dp. */
    public static final int MENU_ROW_HEIGHT = 42;
    /** The icon of a row begins here, its text 40dp further. */
    public static final int MENU_ICON_LEFT = 20, MENU_TEXT_LEFT = 60;

    public static int getMenuRadius() {
        return isEnabled() ? MENU_RADIUS : LEGACY_MENU_RADIUS;
    }

    /** In dp. */
    public static int getAlertRadius() {
        return isEnabled() ? ALERT_RADIUS : LEGACY_ALERT_RADIUS;
    }

    /** The plate of a menu without glass: white, to be coloured with a multiplying filter. */
    public static Drawable createMenuPlate(Context context) {
        return isEnabled() ? new Plate(getMenuRadius()) : ContextCompat.getDrawable(context, R.drawable.popup_fixed_alert4).mutate();
    }

    /** The caption of a row of the profile starts with a small letter there ("username"), an abbreviation stays ("ID"). */
    public static CharSequence caption(@Nullable CharSequence text) {
        if (!(text instanceof String) || text.length() < 2 || !Character.isUpperCase(text.charAt(0)) || Character.isUpperCase(text.charAt(1))) {
            return text;
        }
        return Character.toLowerCase(text.charAt(0)) + text.toString().substring(1);
    }

    public static int getSeparatorColor(@Nullable Theme.ResourcesProvider resourcesProvider) {
        return Theme.multAlpha(Theme.getColor(Theme.key_actionBarDefaultSubmenuItem, resourcesProvider), 0.14f);
    }

    /** The capsule of an alert's button: the main one is filled with its colour, the others are only tinted with it. */
    public static Drawable createAlertButton(int color, boolean main) {
        final int fill = main ? color : Theme.multAlpha(color, 0.12f);
        final int pressed = main ? Theme.multAlpha(getAlertButtonTextColor(color, true), 0.16f) : Theme.multAlpha(color, 0.14f);
        return Theme.createSimpleSelectorRoundRectDrawable(dp(24), fill, pressed);
    }

    public static int getAlertButtonTextColor(int color, boolean main) {
        if (!main) {
            return color;
        }
        return ColorUtils.calculateLuminance(ColorUtils.setAlphaComponent(color, 0xFF)) > 0.6 ? 0xFF000000 : 0xFFFFFFFF;
    }

    /** The cross in a thin circle that closes a panel. */
    public static final class CloseCircle extends Drawable {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        public CloseCircle() {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dpf2(1.33f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(0xFFFFFFFF);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            final float cx = getBounds().exactCenterX(), cy = getBounds().exactCenterY(), c = dpf2(3.5f);
            canvas.drawCircle(cx, cy, dpf2(9.33f), paint);
            canvas.drawLine(cx - c, cy - c, cx + c, cy + c, paint);
            canvas.drawLine(cx + c, cy - c, cx - c, cy + c, paint);
        }

        @Override
        public int getIntrinsicWidth() {
            return dp(22);
        }

        @Override
        public int getIntrinsicHeight() {
            return dp(22);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** A plate with a soft shadow in its 8dp of padding: in place of the nine-patches, their corners can't be changed. */
    public static final class Plate extends Drawable {

        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float radius;
        private final int padding = dp(8);
        private int color = 0xFFFFFFFF;

        public Plate(int radiusDp) {
            radius = dp(radiusDp);
            paint.setColor(0xFFFFFFFF);
            shadowPaint.setColor(0xFFFFFFFF);
            shadowPaint.setShadowLayer(dpf2(6f), 0, dpf2(1f), 0x30000000);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            final Rect b = getBounds();
            final float l = b.left + padding, t = b.top + padding, r = b.right - padding, bt = b.bottom - padding;
            if (r <= l || bt <= t) {
                return;
            }
            final float rad = Math.min(radius, Math.min(r - l, bt - t) / 2f);
            if (Build.VERSION.SDK_INT >= 28) {
                // a pixel smaller: its white doesn't show around the plate
                canvas.drawRoundRect(l + 1, t + 1, r - 1, bt - 1, rad, rad, shadowPaint);
            }
            canvas.drawRoundRect(l, t, r, bt, rad, rad, paint);
        }

        /** The color the plate is drawn with: its white under the color filter. */
        public int getColor() {
            if (color == 0) {
                final android.graphics.Bitmap pixel = android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888);
                final Paint white = new Paint();
                white.setColor(0xFFFFFFFF);
                white.setColorFilter(paint.getColorFilter());
                new Canvas(pixel).drawRect(0, 0, 1, 1, white);
                color = pixel.getPixel(0, 0);
                pixel.recycle();
            }
            return color;
        }

        @Override
        public boolean getPadding(@NonNull Rect out) {
            out.set(padding, padding, padding, padding);
            return true;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            shadowPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            color = 0;
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
