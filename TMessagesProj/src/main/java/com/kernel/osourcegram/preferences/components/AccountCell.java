package com.kernel.osourcegram.preferences.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.TextUtils;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import com.exteragram.messenger.ExteraConfig;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.tgnet.TLObject;
import org.telegram.ui.ActionBar.SimpleTextView;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.LayoutHelper;

public class AccountCell extends FrameLayout {
    private final AvatarDrawable avatarDrawable;
    private final BackupImageView imageView;
    private final TextView infoTextView;
    private boolean selected;
    private final Paint selectedAvatarPaint;
    private final RectF selectedAvatarRect;
    private final SimpleTextView textView;

    public AccountCell(Context context) {
        super(context);
        Paint paint = new Paint(1);
        this.selectedAvatarPaint = paint;
        this.selectedAvatarRect = new RectF();
        AvatarDrawable avatarDrawable = new AvatarDrawable();
        this.avatarDrawable = avatarDrawable;
        avatarDrawable.setAvatarType(6);
        avatarDrawable.setColor(-18621, -618956);
        BackupImageView backupImageView = new BackupImageView(context);
        this.imageView = backupImageView;
        backupImageView.setRoundRadius(ExteraConfig.getAvatarCorners(36.0f));
        backupImageView.setImageDrawable(avatarDrawable);
        addView(backupImageView, LayoutHelper.createFrame(36, 36.0f, 51, 10.0f, 10.0f, 0.0f, 0.0f));
        SimpleTextView simpleTextView = new SimpleTextView(context);
        this.textView = simpleTextView;
        simpleTextView.setTextSize(15);
        simpleTextView.setTypeface(AndroidUtilities.bold());
        simpleTextView.setEllipsizeByGradient(true);
        simpleTextView.setMaxLines(1);
        simpleTextView.setGravity(51);
        addView(simpleTextView, LayoutHelper.createFrame(-1, -1.0f, 51, 61.0f, 10.0f, 8.0f, 0.0f));
        simpleTextView.setTextColor(Theme.getColor(Theme.key_actionBarDefaultSubmenuItem));
        TextView textView = new TextView(context);
        this.infoTextView = textView;
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
        textView.setTextSize(1, 15.0f);
        textView.setLines(1);
        textView.setMaxLines(1);
        textView.setSingleLine(true);
        textView.setMaxWidth(AndroidUtilities.dp(320.0f));
        textView.setGravity(51);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        addView(textView, LayoutHelper.createFrame(-2, -2.0f, 51, 61.0f, 27.0f, 8.0f, 0.0f));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(AndroidUtilities.dp(1.67f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        textView.setText(LocaleController.getString(R.string.GhostModeGlobalSettingsDescription));
        simpleTextView.setText(LocaleController.getString(R.string.GhostModeGlobalSettings));
    }

    @Override
    public void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (this.selected) {
            this.selectedAvatarPaint.setColor(Theme.getColor(Theme.key_featuredStickers_addButton));
            float strokeWidth = this.selectedAvatarPaint.getStrokeWidth() / 2.0f;
            this.selectedAvatarRect.set(this.imageView.getLeft() + strokeWidth, this.imageView.getTop() + strokeWidth, this.imageView.getRight() - strokeWidth, this.imageView.getBottom() - strokeWidth);
            float avatarCorners = ExteraConfig.getAvatarCorners(36.0f);
            canvas.drawRoundRect(this.selectedAvatarRect, avatarCorners, avatarCorners, this.selectedAvatarPaint);
        }
    }

    public AvatarDrawable getAvatarDrawable() {
        return this.avatarDrawable;
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        TextView textView = this.infoTextView;
        if (textView == null) {
            this.textView.setTextColor(Theme.getColor(Theme.key_chats_menuItemText));
        } else {
            textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
        }
    }

    @Override
    public void onMeasure(int i, int i2) {
        if (this.infoTextView == null || getLayoutParams().width == -2) {
            super.onMeasure(View.MeasureSpec.makeMeasureSpec(View.MeasureSpec.getSize(i), Integer.MIN_VALUE), View.MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(56.0f), TLObject.FLAG_30));
        } else {
            super.onMeasure(View.MeasureSpec.makeMeasureSpec(View.MeasureSpec.getSize(i), TLObject.FLAG_30), View.MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(56.0f), TLObject.FLAG_30));
        }
    }

    @Override
    public void setSelected(boolean z) {
        this.selected = z;
        float f = z ? 0.785f : 1.0f;
        this.imageView.setScaleX(f);
        this.imageView.setScaleY(f);
        invalidate();
    }
}
