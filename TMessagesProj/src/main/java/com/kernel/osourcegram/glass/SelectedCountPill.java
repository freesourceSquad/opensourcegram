package com.kernel.osourcegram.glass;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.dpf2;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import androidx.annotation.NonNull;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.CubicBezierInterpolator;

/** The accent capsule with a check mark and the number of the selected media, next to the close button of the gallery. */
public final class SelectedCountPill extends View {

    private static final int HEIGHT = 46;

    private final Theme.ResourcesProvider resourcesProvider;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint checkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path check = new Path();
    private String text = "1";
    private boolean shown;

    public SelectedCountPill(@NonNull Context context, Theme.ResourcesProvider resourcesProvider) {
        super(context);
        this.resourcesProvider = resourcesProvider;
        textPaint.setTypeface(AndroidUtilities.bold());
        textPaint.setTextSize(dp(17));
        checkPaint.setStyle(Paint.Style.STROKE);
        checkPaint.setStrokeCap(Paint.Cap.ROUND);
        checkPaint.setStrokeJoin(Paint.Join.ROUND);
        checkPaint.setStrokeWidth(dpf2(2f));
        setVisibility(GONE);
    }

    /** 0 hides the capsule, it keeps its last number while it goes. */
    public void setCount(int count, boolean animated) {
        final boolean show = count > 0;
        if (show && !text.equals(String.valueOf(count))) {
            text = String.valueOf(count);
            setContentDescription(LocaleController.getString(R.string.AttachMediaPreviewButton) + ", " + text);
            requestLayout();
            invalidate();
        }
        if (show == shown) {
            return;
        }
        shown = show;
        animate().cancel();
        if (!animated) {
            setVisibility(show ? VISIBLE : GONE);
            setAlpha(1f);
            setScaleX(1f);
            setScaleY(1f);
            return;
        }
        if (show) {
            if (getVisibility() != VISIBLE) {
                setVisibility(VISIBLE);
                setAlpha(0f);
                setScaleX(0.5f);
                setScaleY(0.5f);
            }
            animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(CubicBezierInterpolator.EASE_OUT_QUINT).withEndAction(null).start();
        } else {
            animate().alpha(0f).scaleX(0.5f).scaleY(0.5f).setDuration(180).setInterpolator(CubicBezierInterpolator.EASE_OUT).withEndAction(() -> {
                if (!shown) {
                    setVisibility(GONE);
                }
            }).start();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension((int) Math.ceil(textPaint.measureText(text)) + dp(38), dp(HEIGHT));
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        final int color = Theme.getColor(Theme.key_chat_attachCheckBoxCheck, resourcesProvider);
        paint.setColor(Theme.getColor(Theme.key_chat_attachCheckBoxBackground, resourcesProvider));
        final float r = getHeight() / 2f;
        canvas.drawRoundRect(0, 0, getWidth(), getHeight(), r, r, paint);

        final float cx = dpf2(17.5f);
        check.rewind();
        check.moveTo(cx - dpf2(5f), r + dpf2(0.3f));
        check.lineTo(cx - dpf2(1.6f), r + dpf2(3.8f));
        check.lineTo(cx + dpf2(5f), r - dpf2(3.8f));
        checkPaint.setColor(color);
        canvas.drawPath(check, checkPaint);

        textPaint.setColor(color);
        canvas.drawText(text, dp(27), r - (textPaint.ascent() + textPaint.descent()) / 2f, textPaint);
    }
}
