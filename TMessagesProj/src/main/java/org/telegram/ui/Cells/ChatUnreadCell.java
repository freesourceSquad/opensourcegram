/*
 * This is the source code of Telegram for Android v. 5.x.x.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 *
 * Copyright Nikolai Kudashov, 2013-2018.
 */

package org.telegram.ui.Cells;

import android.annotation.SuppressLint;

import org.telegram.messenger.FileLog;
import android.content.Context;
import android.text.Layout;
import android.view.Gravity;
import android.widget.FrameLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.SimpleTextView;

@SuppressLint("ViewConstructor")
public class ChatUnreadCell extends FrameLayout implements Theme.Colorable {

    private final SimpleTextView textView;
    private final Theme.ResourcesProvider resourcesProvider;

    public ChatUnreadCell(Context context, Theme.ResourcesProvider resourcesProvider) {
        super(context);
        this.resourcesProvider = resourcesProvider;

        textView = new SimpleTextView(context);
        textView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(50), getColor(Theme.key_chat_unreadMessagesStartBackground)));
        if (LocaleController.isRTL) textView.setAlignment(Layout.Alignment.ALIGN_OPPOSITE);
        textView.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(6), AndroidUtilities.dp(12), AndroidUtilities.dp(6));
        textView.setTextSize(14);
        textView.setGravity(Gravity.CENTER);
        textView.setTextColor(getColor(Theme.key_chat_unreadMessagesStartText));
        textView.setTypeface(AndroidUtilities.bold());
        if (strip) {
            textView.setTextSize(13);
            setWillNotDraw(false);
        }
        addView(textView, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER, 32, 0, 32, 0));
        if (Theme.isCompactMode(resourcesProvider)) {
            // compact mode: the accent colours, as in the official app
            textView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(50), getColor(Theme.key_featuredStickers_addButton)));
            textView.setTextColor(getColor(Theme.key_featuredStickers_buttonText));
        }
        if (strip) {
            stripPaint.setColor(getColor(Theme.isCompactMode(resourcesProvider) ? Theme.key_featuredStickers_addButton : Theme.key_chat_unreadMessagesStartBackground));
            textView.setBackground(null);
        }
    }

    // on iOS it is a strip from edge to edge
    private final boolean strip = com.kernel.osourcegram.glass.IosStyle.isEnabled();
    private final android.graphics.Paint stripPaint = new android.graphics.Paint();

    @Override
    protected void onDraw(android.graphics.Canvas canvas) {
        super.onDraw(canvas);
        if (strip) {
            final float cy = getHeight() / 2f, h = AndroidUtilities.dpf2(12.5f);
            canvas.drawRect(0, cy - h, getWidth(), cy + h, stripPaint);
        }
    }

    public void setText(String text) {
        textView.setText(text);
    }

    public SimpleTextView getTextView() {
        return textView;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(strip ? 41 : 46), MeasureSpec.EXACTLY));
    }

    private int getColor(int key) {
        Integer color = resourcesProvider != null ? resourcesProvider.getColor(key) : null;
        return color != null ? color : Theme.getColor(key);
    }

    private int themedBackgroundColor;

    @Override
    public void updateColors() {
        try {
            final int backgroundColor = getColor(Theme.key_chat_unreadMessagesStartBackground);
            if (backgroundColor != themedBackgroundColor) {
                themedBackgroundColor = backgroundColor;
                if (strip) {
                    stripPaint.setColor(backgroundColor);
                    invalidate();
                } else {
                    textView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(50), backgroundColor));
                }
            }
            textView.setTextColor(getColor(Theme.key_chat_unreadMessagesStartText));
        } catch (Exception e) {
            FileLog.e(e);
        }
    }
}
