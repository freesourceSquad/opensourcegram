package com.kernel.osourcegram.glass;

import android.graphics.RectF;
import android.view.View;

import androidx.annotation.Nullable;

import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.MenuOverlayHost;
import org.telegram.ui.ActionBar.SimpleActionBarMenuOverlay;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.blur3.drawable.BlurredBackgroundDrawable;
import org.telegram.ui.Components.blur3.drawable.color.BlurredBackgroundColorProvider;

/** The menu of the profile that grows out of the "more" button in the row under the name. Its glass is the header's. */
public final class ProfileMoreMenuHost implements MenuOverlayHost {

    private final MenuOverlayHost header;
    private final View view;
    private final RectF button = new RectF();
    @Nullable
    private SimpleActionBarMenuOverlay overlay;

    /** @param view the view the button is drawn in */
    public ProfileMoreMenuHost(MenuOverlayHost header, View view) {
        this.header = header;
        this.view = view;
    }

    /** The button in its view. */
    public void setButton(RectF rect) {
        button.set(rect);
    }

    @Nullable
    @Override
    public BlurredBackgroundDrawable createMenuGlass(View owner) {
        return header.createMenuGlass(owner);
    }

    @Nullable
    @Override
    public BlurredBackgroundColorProvider getMenuGlassColorProvider() {
        return header.getMenuGlassColorProvider();
    }

    @Override
    public int getButtonsGlassBackgroundColor() {
        return header.getButtonsGlassBackgroundColor();
    }

    @Override
    public boolean hasMenuGlassStroke() {
        return header.hasMenuGlassStroke();
    }

    @Override
    public void setMenuGlassFrostedProgress(float progress) {
        header.setMenuGlassFrostedProgress(progress);
    }

    @Override
    public boolean getMenuItemGlassRect(ActionBarMenuItem item, RectF out) {
        out.set(button);
        return true;
    }

    /** The button stays in its place under the menu. */
    @Nullable
    @Override
    public View getMenuView() {
        return null;
    }

    @Override
    public boolean hasButtonGlass() {
        return false;
    }

    @Override
    public boolean hasGlassUnderMenu(@Nullable ActionBarMenuItem item) {
        return false;
    }

    @Override
    public void setMenuOverlay(@Nullable SimpleActionBarMenuOverlay overlay, @Nullable ActionBarMenuItem item) {
        this.overlay = overlay;
    }

    @Nullable
    @Override
    public SimpleActionBarMenuOverlay getOpenMenuOverlay() {
        return overlay;
    }

    @Nullable
    @Override
    public Theme.ResourcesProvider getMenuResourcesProvider() {
        return header.getMenuResourcesProvider();
    }

    @Override
    public View getMenuHostView() {
        return view;
    }
}
