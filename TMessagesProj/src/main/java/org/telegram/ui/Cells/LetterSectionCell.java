/*
 * This is the source code of Telegram for Android v. 5.x.x.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 *
 * Copyright Nikolai Kudashov, 2013-2018.
 */

package org.telegram.ui.Cells;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.LayoutHelper;

public class LetterSectionCell extends FrameLayout {

    private TextView textView;

    public LetterSectionCell(Context context) {
        super(context);
        setLayoutParams(new ViewGroup.LayoutParams(dp(12 + 64), dp(64)));

        textView = new TextView(getContext());
        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22);
        textView.setTypeface(AndroidUtilities.bold());
        ThemeBind.textColor(textView, Theme.key_windowBackgroundWhiteGrayText4);
        textView.setGravity(Gravity.CENTER);
        addView(textView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.FILL, 12, 0, 0, 0));
    }

    /** As the index of iOS: small letters at the right edge, the rows take all the width. */
    public void setIosIndex(int width) {
        setLayoutParams(new ViewGroup.LayoutParams(width, dp(50)));
        textView.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        textView.setPadding(0, 0, dp(14), 0);
        textView.setTypeface(AndroidUtilities.regular());
        setLetterTextSize(13);
    }

    public void setLetter(String letter) {
        textView.setText(letter.toUpperCase());
    }

    public void setLetterTextSize(float sizeDp) {
        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, sizeDp);
    }

    /** Appearance of the letter: it fades in, grows and slides from the left. */
    public void setLetterProgress(float progress) {
        textView.setAlpha(progress);
        final float scale = 0.6f + 0.4f * progress;
        textView.setScaleX(scale);
        textView.setScaleY(scale);
        textView.setTranslationX(-dp(10) * (1f - progress));
    }

    public void setCellHeight(int height) {
        setLayoutParams(new ViewGroup.LayoutParams(dp(54), height));
    }
}
