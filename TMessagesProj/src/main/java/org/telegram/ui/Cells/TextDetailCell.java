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
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.exteragram.messenger.utils.system.VibratorUtils;
import com.kernel.osourcegram.glass.IosStyle;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Emoji;
import org.telegram.messenger.LocaleController;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.LinkSpanDrawable;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;
import org.telegram.ui.Components.spoilers.SpoilersTextView;

public class TextDetailCell extends FrameLayout implements Theme.Colorable {

    public final SpoilersTextView textView;
    public final LinkSpanDrawable.LinksTextView valueTextView;
    public final LinkSpanDrawable.LinksTextView rightValueTextView;
    private final TextView showMoreTextView = null;
    private final ImageView imageView;
    private boolean needDivider;
    private boolean contentDescriptionValueFirst;
    private boolean multiline;

    /** The row of the profile on iOS: the caption over the value, what is left ("also @...") under it. */
    private TextView captionView;
    private boolean accentValue;

    private Theme.ResourcesProvider resourcesProvider;

    public TextDetailCell(Context context) {
        this(context, null);
    }

    public TextDetailCell(Context context, Theme.ResourcesProvider resourcesProvider) {
        this(context, resourcesProvider, false, false);
    }

    public TextDetailCell(Context context, Theme.ResourcesProvider resourcesProvider, boolean textMultiline, boolean valueMultiline) {
        this(context, 23, resourcesProvider, textMultiline, valueMultiline);
    }

    public TextDetailCell(Context context, int horizPadding, Theme.ResourcesProvider resourcesProvider, boolean textMultiline, boolean valueMultiline) {
        super(context);
        this.resourcesProvider = resourcesProvider;
        this.multiline = textMultiline || valueMultiline;

        textView = new SpoilersTextView(context, resourcesProvider);
        textView.setOnLinkLongPressListener(span -> {
            if (span != null) {
                try {
                    performHapticFeedback(HapticFeedbackConstants.LONG_PRESS, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING);
                } catch (Exception ignore) {};
                span.onClick(textView);
            }
        });
        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        textView.setTypeface(AndroidUtilities.regular());
        textView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        if (textMultiline) {
            setMinimumHeight(dp(60));
        } else {
            textView.setLines(1);
            textView.setMaxLines(1);
            textView.setSingleLine(true);
        }
        textView.setEllipsize(TextUtils.TruncateAt.END);
        textView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        textView.setPadding(dp(6), dp(2), dp(6), dp(5));
        addView(textView, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT, horizPadding - 6, 8 - 2, horizPadding - 6, textMultiline ? 27 : 0));

        valueTextView = new LinkSpanDrawable.LinksTextView(context, resourcesProvider) {
            @Override
            protected int processColor(int color) {
                return TextDetailCell.this.processColor(color);
            }
            @Override
            public int overrideColor() {
                return processColor(super.overrideColor());
            }
        };
        valueTextView.setOnLinkLongPressListener(span -> {
            if (span != null) {
                try {
                    performHapticFeedback(VibratorUtils.getType(HapticFeedbackConstants.LONG_PRESS), HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING);
                } catch (Exception ignore) {};
                span.onClick(valueTextView);
            }
        });
        if (valueMultiline) {
            setMinimumHeight(dp(60));
        } else {
            valueTextView.setLines(1);
            valueTextView.setSingleLine(true);
        }
        valueTextView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        valueTextView.setTypeface(AndroidUtilities.regular());
        valueTextView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        valueTextView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        valueTextView.setEllipsize(TextUtils.TruncateAt.END);
        valueTextView.setPadding(0, dp(1), 0, dp(6));
        if (textMultiline) {
            addView(valueTextView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.BOTTOM | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT), horizPadding, 33 - 1, horizPadding, 10 - 6));
        } else {
            addView(valueTextView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT, horizPadding, 33 - 1, horizPadding, 10 - 6));
        }

        rightValueTextView = new LinkSpanDrawable.LinksTextView(context, resourcesProvider) {
            @Override
            protected int processColor(int color) {
                return TextDetailCell.this.processColor(color);
            }
            @Override
            public int overrideColor() {
                return processColor(super.overrideColor());
            }
        };
        rightValueTextView.setOnLinkLongPressListener(span -> {
            if (span != null) {
                try {
                    performHapticFeedback(HapticFeedbackConstants.LONG_PRESS, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING);
                } catch (Exception ignore) {};
                span.onClick(valueTextView);
            }
        });
        if (this.multiline = multiline) {
            setMinimumHeight(dp(60));
        } else {
            rightValueTextView.setLines(1);
            rightValueTextView.setSingleLine(true);
        }
        rightValueTextView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        rightValueTextView.setGravity(LocaleController.isRTL ? Gravity.LEFT : Gravity.RIGHT);
        rightValueTextView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        rightValueTextView.setEllipsize(TextUtils.TruncateAt.END);
        rightValueTextView.setPadding(0, dp(1), 0, dp(6));
        if (textMultiline) {
            addView(rightValueTextView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.BOTTOM | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT), horizPadding, 33 - 1, horizPadding, 10 - 6));
        } else {
            addView(rightValueTextView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT, horizPadding, 33 - 1, horizPadding, 10 - 6));
        }

        updateColors();

        imageView = new ImageView(context);
        imageView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        imageView.setScaleType(ImageView.ScaleType.CENTER);
        addView(imageView, LayoutHelper.createFrameRelatively(48, 48, Gravity.END | Gravity.CENTER_VERTICAL, 0, 0, 12, 0));
    }

    protected int processColor(int color) {
        return color;
    }

    public void setIosStyle() {
        if (captionView != null) {
            return;
        }
        captionView = new TextView(getContext());
        captionView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        captionView.setTypeface(AndroidUtilities.regular());
        captionView.setIncludeFontPadding(false);
        captionView.setSingleLine(true);
        captionView.setEllipsize(TextUtils.TruncateAt.END);
        captionView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        captionView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        addView(captionView, 0, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
        valueTextView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        valueTextView.setIncludeFontPadding(false);
        rightValueTextView.setIncludeFontPadding(false);
        rightValueTextView.setPadding(0, 0, 0, 0);
        setMinimumHeight(0);
        updateColors();
    }

    /** The row is one line, "id: 123"; {@code value} is what gets copied. */
    private boolean iosLine;

    public void setIosLine(CharSequence line, String value, boolean divider) {
        setTextAndValue(value, line, divider);
        iosLine = true;
        captionView.setText(line);
        textView.setVisibility(GONE);
        requestLayout();
    }

    /**
     * The caption of the row on iOS; the value's text goes under the value when it is something else.
     * @param accent the value is a link: a phone, a username
     */
    public void setIosCaption(CharSequence caption, boolean accent) {
        if (captionView == null) {
            return;
        }
        if (iosLine) {
            iosLine = false;
            textView.setVisibility(VISIBLE);
        }
        captionView.setText(IosStyle.caption(caption));
        valueTextView.setVisibility(TextUtils.equals(caption, valueTextView.getText()) ? GONE : VISIBLE);
        if (accentValue != accent) {
            accentValue = accent;
            updateColors();
        }
        requestLayout();
    }

    private static final int IOS_SIDE = 16, IOS_TOP = 14, IOS_BOTTOM = 14, IOS_LINE_HEIGHT = 48, IOS_GAP = 2, IOS_EXTRA_GAP = 1;

    private void measureIos(int widthMeasureSpec) {
        final int width = MeasureSpec.getSize(widthMeasureSpec);
        final int unspecified = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        final int room = Math.max(0, width - dp(IOS_SIDE) * 2 - (hasImage() ? dp(44) : 0));
        int captionRoom = room;
        if (rightValueTextView.getVisibility() == VISIBLE) {
            rightValueTextView.measure(MeasureSpec.makeMeasureSpec(room * 2 / 3, MeasureSpec.AT_MOST), unspecified);
            captionRoom = Math.max(0, room - rightValueTextView.getMeasuredWidth() - dp(8));
        }
        captionView.measure(MeasureSpec.makeMeasureSpec(captionRoom, MeasureSpec.AT_MOST), unspecified);
        if (iosLine) {
            final int image = MeasureSpec.makeMeasureSpec(dp(48), MeasureSpec.EXACTLY);
            imageView.measure(image, image);
            setMeasuredDimension(width, dp(IOS_LINE_HEIGHT) + (needDivider ? 1 : 0));
            return;
        }
        // its paddings are for the round corners of the pressed links
        textView.measure(MeasureSpec.makeMeasureSpec(room + textView.getPaddingLeft() + textView.getPaddingRight(), MeasureSpec.AT_MOST), unspecified);
        int height = dp(IOS_TOP) + captionView.getMeasuredHeight() + dp(IOS_GAP)
            + textView.getMeasuredHeight() - textView.getPaddingTop() - textView.getPaddingBottom() + dp(IOS_BOTTOM);
        if (valueTextView.getVisibility() == VISIBLE) {
            valueTextView.measure(MeasureSpec.makeMeasureSpec(room, MeasureSpec.AT_MOST), unspecified);
            height += dp(IOS_EXTRA_GAP) + valueTextView.getMeasuredHeight() - valueTextView.getPaddingTop() - valueTextView.getPaddingBottom();
        }
        final int image = MeasureSpec.makeMeasureSpec(dp(48), MeasureSpec.EXACTLY);
        imageView.measure(image, image);
        setMeasuredDimension(width, height + (needDivider ? 1 : 0));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        if (captionView == null) {
            super.onLayout(changed, left, top, right, bottom);
            return;
        }
        final int width = right - left, side = dp(IOS_SIDE);
        if (iosLine) {
            placeIos(captionView, side, (dp(IOS_LINE_HEIGHT) - captionView.getMeasuredHeight()) / 2, width, false);
            placeIos(imageView, dp(3), 0, width, true);
            return;
        }
        int y = dp(IOS_TOP);
        placeIos(captionView, side, y, width, false);
        if (rightValueTextView.getVisibility() == VISIBLE) {
            placeIos(rightValueTextView, side, y, width, true);
        }
        y += captionView.getMeasuredHeight() + dp(IOS_GAP);
        placeIos(textView, side - textView.getPaddingLeft(), y - textView.getPaddingTop(), width, false);
        if (valueTextView.getVisibility() == VISIBLE) {
            y += textView.getMeasuredHeight() - textView.getPaddingTop() - textView.getPaddingBottom() + dp(IOS_EXTRA_GAP);
            placeIos(valueTextView, side, y - valueTextView.getPaddingTop(), width, false);
        }
        // at the first lines of a tall row
        placeIos(imageView, dp(3), Math.min(dp(8), (bottom - top - imageView.getMeasuredHeight()) / 2), width, true);
    }

    private static void placeIos(View view, int side, int y, int width, boolean end) {
        final int x = end != LocaleController.isRTL ? width - side - view.getMeasuredWidth() : side;
        view.layout(x, y, x + view.getMeasuredWidth(), y + view.getMeasuredHeight());
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        boolean hit = valueTextView.getVisibility() == VISIBLE && valueTextView.hit((int) ev.getX() - valueTextView.getLeft(), (int) ev.getY() - valueTextView.getTop()) != null;
        if (!hit) {
            hit = textView.hit((int) ev.getX() - textView.getLeft(), (int) ev.getY() - textView.getTop()) != null;
        }
        if (hit) {
            return true;
        }
        return super.onTouchEvent(ev);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (captionView != null) {
            measureIos(widthMeasureSpec);
            return;
        }
        super.onMeasure(
            MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY),
            multiline ? heightMeasureSpec : MeasureSpec.makeMeasureSpec(dp(60) + (needDivider ? 1 : 0), MeasureSpec.EXACTLY)
        );
    }

    public void setTextAndValue(CharSequence text, CharSequence value, boolean divider) {
        textView.setText(text);
        valueTextView.setText(value);
        rightValueTextView.setVisibility(View.GONE);
        needDivider = divider;
        setWillNotDraw(!needDivider);
        setIosCaption(value, false);
    }

    public void setTextAndValue(CharSequence text, CharSequence value, CharSequence value2, boolean divider) {
        textView.setText(text);
        valueTextView.setText(value);
        rightValueTextView.setVisibility(View.VISIBLE);
        rightValueTextView.setText(value2);
        needDivider = divider;
        setWillNotDraw(!needDivider);
        setIosCaption(value, false);
    }

    public void setImage(Drawable drawable) {
        setImage(drawable, null);
    }

    public void setImage(Drawable drawable, CharSequence imageContentDescription) {
        ((MarginLayoutParams) valueTextView.getLayoutParams()).rightMargin = !LocaleController.isRTL && drawable != null ? dp(28 + 12 + 12 + 6) : dp(23);
        imageView.setImageDrawable(drawable);
        imageView.setFocusable(drawable != null);
        imageView.setContentDescription(imageContentDescription);
        if (drawable == null) {
            imageView.setBackground(null);
            imageView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        } else {
            ThemeBind.selectorBackground(imageView, Theme.createSimpleSelectorCircleDrawable(dp(48), Color.TRANSPARENT, Theme.getColor(Theme.key_listSelector, resourcesProvider)), null, ThemeBind.of(Theme.key_listSelector), resourcesProvider);
            imageView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        }
        int margin = dp(23) + (drawable == null ? 0 : dp(48));
        if (LocaleController.isRTL) {
            ((MarginLayoutParams) textView.getLayoutParams()).leftMargin = margin;
        } else {
            ((MarginLayoutParams) textView.getLayoutParams()).rightMargin = margin;
        }
        textView.requestLayout();
    }

    public boolean hasImage() {
        return imageView.getDrawable() != null;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public void setImageClickListener(View.OnClickListener clickListener) {
        imageView.setOnClickListener(clickListener);
        if (clickListener == null) {
            imageView.setClickable(false);
        }
    }

    public void setTextWithEmojiAndValue(CharSequence text, CharSequence value, boolean divider) {
        textView.setText(Emoji.replaceEmoji(text, textView.getPaint().getFontMetricsInt(), false));
        valueTextView.setText(value);
        needDivider = divider;
        setWillNotDraw(!divider);
        setIosCaption(value, false);
    }

    public void setContentDescriptionValueFirst(boolean contentDescriptionValueFirst) {
        this.contentDescriptionValueFirst = contentDescriptionValueFirst;
    }

    public TextView getTextView() {
        return textView;
    }

    public String getText() {
        return (String) textView.getText();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        textView.invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (needDivider) {
            Paint paint = resourcesProvider != null ? resourcesProvider.getPaint(Theme.key_paint_divider) : Theme.dividerPaint;
            if (paint == null) paint = Theme.dividerPaint;
            if (captionView != null) {
                canvas.drawLine(dp(IOS_SIDE), getMeasuredHeight() - 1, getMeasuredWidth() - dp(IOS_SIDE), getMeasuredHeight() - 1, paint);
                return;
            }
            canvas.drawLine(
                LocaleController.isRTL ? 0 : dp(20),
                getMeasuredHeight() - 1,
                getMeasuredWidth() - (LocaleController.isRTL ? dp(20) : 0),
                getMeasuredHeight() - 1,
                paint
            );
        }
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        final CharSequence text = textView.getText();
        final CharSequence valueText = captionView != null && valueTextView.getVisibility() == VISIBLE ? TextUtils.concat(captionView.getText(), ", ", valueTextView.getText()) : valueTextView.getText();
        if (!TextUtils.isEmpty(text) && !TextUtils.isEmpty(valueText)) {
            info.setText((contentDescriptionValueFirst ? valueText : text) + ": " + (contentDescriptionValueFirst ? text : valueText));
        }
    }

    @Override
    public void updateColors() {
        textView.setLinkTextColor(processColor(Theme.getColor(Theme.key_chat_messageLinkIn, resourcesProvider)));
        textView.setTextColor(accentValue ? processColor(Theme.getColor(Theme.key_chat_messageLinkIn, resourcesProvider)) : Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
        if (captionView != null) {
            captionView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
        }
        textView.invalidate();
        valueTextView.setLinkTextColor(processColor(Theme.getColor(Theme.key_chat_messageLinkIn, resourcesProvider)));
        valueTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2, resourcesProvider));
        rightValueTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2, resourcesProvider));
        valueTextView.invalidate();
    }

    public static final class Factory extends UItem.UItemFactory<TextDetailCell> {
        static { setup(new Factory()); }

        @Override
        public TextDetailCell createView(Context context, RecyclerListView listView, int currentAccount, int classGuid, Theme.ResourcesProvider resourcesProvider) {
            return new TextDetailCell(context, 18, resourcesProvider, false, false);
        }

        @Override
        public void bindView(View view, UItem item, boolean divider, UniversalAdapter adapter, UniversalRecyclerView listView) {
            view.setId(item.id);
            ((TextDetailCell) view).setTextAndValue(item.text, item.subtext, divider);
        }

        public static UItem of(int id, CharSequence title, CharSequence value) {
            final UItem item = UItem.ofFactory(Factory.class);
            item.id = id;
            item.text = title;
            item.subtext = value;
            return item;
        }
    }
}
