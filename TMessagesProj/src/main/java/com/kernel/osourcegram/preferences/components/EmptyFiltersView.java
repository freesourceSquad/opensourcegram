package com.kernel.osourcegram.preferences.components;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.LayoutHelper;

@SuppressLint({"ClickableViewAccessibility", "ViewConstructor"})
public final class EmptyFiltersView extends FrameLayout {
    public static boolean $r8$lambda$em3QRY6fULGIKwY3_dq0LaouuyE(View view, MotionEvent motionEvent) {
        return true;
    }

    public EmptyFiltersView(Context context, Theme.ResourcesProvider resourcesProvider) {
        super(context);
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        linearLayout.setPadding(AndroidUtilities.dp(20.0f), 0, AndroidUtilities.dp(20.0f), 0);
        BackupImageView backupImageView = new BackupImageView(context);
        MediaDataController.getInstance(UserConfig.selectedAccount).setPlaceholderImage(backupImageView, "AnimatedEmojies", "📂", "100_100");
        linearLayout.addView(backupImageView, LayoutHelper.createLinear(100, 100, 17, 0.0f, 0.0f, 0.0f, 20.0f));
        TextView textView = new TextView(context);
        textView.setTextSize(1, 14.0f);
        textView.setTextColor(Theme.getColor(Theme.key_emptyListPlaceholder, resourcesProvider));
        textView.setGravity(1);
        textView.setTypeface(AndroidUtilities.regular());
        textView.setText(LocaleController.getString(R.string.RegexFiltersListEmpty));
        linearLayout.addView(textView, LayoutHelper.createLinear(-2, -2, 17));
        addView(linearLayout, LayoutHelper.createFrame(-2, -2, 17));
        setOnTouchListener(new View.OnTouchListener() {
            @Override
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return EmptyFiltersView.$r8$lambda$em3QRY6fULGIKwY3_dq0LaouuyE(view, motionEvent);
            }
        });
    }

    @Override
    public boolean hasOverlappingRendering() {
        return false;
    }
}
