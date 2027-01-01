package com.kernel.osourcegram.glass;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.dpf2;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;

import com.exteragram.messenger.ExteraConfig;
import com.exteragram.messenger.utils.chats.GlassMenuHelper;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBarPopupWindow;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.ChatScrimPopupContainerLayout;
import org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory;
import org.telegram.ui.Components.blur3.drawable.BlurredBackgroundDrawable;
import org.telegram.ui.Components.blur3.drawable.color.BlurredBackgroundProvider;
import org.telegram.ui.Components.blur3.drawable.color.BlurredBackgroundProviderBuilder;
import org.telegram.utils.glass.source.GlassSourceBitmap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The glass of the menus that don't have their own: a flat {@link IosStyle.Plate} under a popup is replaced with a blurred
 * picture of the screen, taken right before the popup is shown.
 */
public final class PopupGlass {

    private static final int DOWNSCALE = 15;

    /** The glass made here: a menu that is shown again gets a new one. */
    private static final Set<Drawable> made = Collections.newSetFromMap(new WeakHashMap<>());

    private PopupGlass() {
    }

    /** Before the popup is on the screen: otherwise it would be in its own glass. */
    public static void apply(@Nullable View content) {
        if (content == null || !LiquidGlass.isLensEnabled()
            || content instanceof ChatScrimPopupContainerLayout && !ExteraConfig.getGlassMessageMenu()) {
            return;
        }
        final ArrayList<View> plates = new ArrayList<>();
        findPlates(content, plates, 0);
        if (plates.isEmpty()) {
            return;
        }
        final GlassSourceBitmap source = capture();
        if (source == null) {
            return;
        }
        for (int i = 0; i < plates.size(); i++) {
            setGlass(plates.get(i), source);
        }
    }

    /** A glass for any other view that is over the screen for a short time; null when the glass is off. */
    @Nullable
    public static BlurredBackgroundDrawable create(View view, BlurredBackgroundProvider colors, float radius) {
        if (view == null || !LiquidGlass.isLensEnabled()) {
            return null;
        }
        final GlassSourceBitmap source = capture();
        return source == null ? null : create(view, source, colors).setRadius(radius);
    }

    private static void findPlates(View view, ArrayList<View> out, int depth) {
        final Drawable background = view.getBackground();
        final Drawable plate = view instanceof ActionBarPopupWindow.ActionBarPopupWindowLayout
            ? ((ActionBarPopupWindow.ActionBarPopupWindowLayout) view).getBackgroundDrawable() : background;
        if (plate instanceof IosStyle.Plate || plate != null && made.contains(plate)) {
            out.add(view);
            return;
        }
        if (depth < 5 && view instanceof ViewGroup && !(view instanceof ActionBarPopupWindow.ActionBarPopupWindowLayout && plate != null)) {
            final ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                findPlates(group.getChildAt(i), out, depth + 1);
            }
        }
    }

    private static void setGlass(View view, GlassSourceBitmap source) {
        if (view instanceof ActionBarPopupWindow.ActionBarPopupWindowLayout) {
            final ActionBarPopupWindow.ActionBarPopupWindowLayout layout = (ActionBarPopupWindow.ActionBarPopupWindowLayout) view;
            final Theme.ResourcesProvider resourcesProvider = layout.getResourcesProvider();
            int color = layout.getBackgroundColor();
            if (color == Color.WHITE && layout.getBackgroundDrawable() instanceof IosStyle.Plate) {
                color = ((IosStyle.Plate) layout.getBackgroundDrawable()).getColor();
            }
            layout.setBackgroundDrawable(createMenu(view, source, color));
            layout.setBackgroundColor(color);
            if (color == Theme.getColor(Theme.key_actionBarDefaultSubmenuBackground, resourcesProvider)) {
                GlassMenuHelper.applyToGaps(layout, GlassMenuHelper.separatorColor(true, resourcesProvider));
                if (layout.getSwipeBack() != null) {
                    layout.getSwipeBack().setForegroundDrawable(create(layout.getSwipeBack(), source, GlassMenuHelper.scrimMenuBackgroundFill(resourcesProvider)));
                }
            }
            return;
        }
        final Drawable background = view.getBackground();
        final int color = background instanceof IosStyle.Plate
            ? ((IosStyle.Plate) background).getColor() : Theme.getColor(Theme.key_actionBarDefaultSubmenuBackground);
        final int left = view.getPaddingLeft(), top = view.getPaddingTop(), right = view.getPaddingRight(), bottom = view.getPaddingBottom();
        view.setBackground(createMenu(view, source, color));
        view.setPadding(left, top, right, bottom);
    }

    private static Drawable createMenu(View view, GlassSourceBitmap source, int color) {
        final boolean dark = ColorUtils.calculateLuminance(ColorUtils.setAlphaComponent(color, 0xFF)) < 0.5;
        final int tint = Theme.multAlpha(color, dark ? 0.85f : 0.825f);
        final BlurredBackgroundDrawable glass = create(view, source, new BlurredBackgroundProviderBuilder(null)
            .setBackgroundColor((r, isDark) -> tint)
            .setStrokeColorTop(0, 0)
            .setStrokeColorBottom(0, 0)
            .setShadowColor(0x26000000, 0x26000000)
            .setShadowLayer(dpf2(4f), 0, 0)
            .build());
        glass.setPadding(dp(8)).setHasPadding(true).setRadius(dp(IosStyle.getMenuRadius()));
        made.add(glass);
        return glass;
    }

    private static BlurredBackgroundDrawable create(View view, GlassSourceBitmap source, BlurredBackgroundProvider colors) {
        final BlurredBackgroundDrawable glass = new BlurredBackgroundDrawableViewFactory(source).create(view, colors, true);
        new Position(view, glass);
        return glass;
    }

    @Nullable
    private static GlassSourceBitmap capture() {
        final GlassSourceBitmap[] result = new GlassSourceBitmap[1];
        try {
            AndroidUtilities.makeGlobalBlurBitmap(bitmap -> {
                if (bitmap == null || result[0] != null) {
                    return;
                }
                final boolean dark = Theme.isCurrentThemeDark();
                final ColorMatrix colors = new ColorMatrix();
                colors.setSaturation(dark ? 2f : 3f);
                if (!dark) {
                    AndroidUtilities.adjustBrightnessColorMatrix(colors, -0.07f);
                }
                final Bitmap menu = AndroidUtilities.applyColorMatrix(bitmap, colors);
                menu.setHasAlpha(false);
                bitmap.recycle();
                final Matrix matrix = new Matrix();
                matrix.setScale(DOWNSCALE, DOWNSCALE);
                final GlassSourceBitmap source = new GlassSourceBitmap();
                source.setBitmap(menu);
                source.setMatrix(matrix);
                result[0] = source;
            }, DOWNSCALE);
        } catch (Throwable e) {
            FileLog.e(e);
        }
        return result[0];
    }

    /** Keeps the glass over its place of the screen. The scale of an opening menu is left out: the glass grows with it. */
    private static final class Position implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {

        private final View view;
        private final BlurredBackgroundDrawable glass;
        private final int[] location = new int[2];
        private ViewTreeObserver observer;
        private float lastX = Float.NaN, lastY = Float.NaN;

        Position(View view, BlurredBackgroundDrawable glass) {
            this.view = view;
            this.glass = glass;
            final Object previous = view.getTag(R.id.popup_glass_position);
            if (previous instanceof Position) {
                ((Position) previous).onViewDetachedFromWindow(view);
            }
            view.setTag(R.id.popup_glass_position, this);
            view.addOnAttachStateChangeListener(this);
            if (view.isAttachedToWindow()) {
                onViewAttachedToWindow(view);
            }
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            observer = view.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            if (observer != null && observer.isAlive()) {
                observer.removeOnPreDrawListener(this);
            }
            view.getViewTreeObserver().removeOnPreDrawListener(this);
            observer = null;
            // a menu that is shown again has a new glass
            view.removeOnAttachStateChangeListener(this);
        }

        @Override
        public boolean onPreDraw() {
            float x = 0, y = 0;
            View child = view;
            while (child.getParent() instanceof View) {
                final View parent = (View) child.getParent();
                x += child.getX() - parent.getScrollX();
                y += child.getY() - parent.getScrollY();
                child = parent;
            }
            child.getLocationOnScreen(location);
            x += location[0];
            y += location[1];
            if (x != lastX || y != lastY) {
                glass.setSourceOffset(lastX = x, lastY = y);
                view.invalidate();
            }
            return true;
        }
    }
}
