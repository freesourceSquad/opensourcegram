package com.kernel.osourcegram.preferences.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.widget.FrameLayout;
import com.exteragram.messenger.ExteraConfig;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.SimpleTextView;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.LayoutHelper;

public class GhostModeAccountCell extends FrameLayout {
    private final AvatarDrawable avatarDrawable;
    private final BackupImageView imageView;
    private boolean selected;
    private final Paint selectedAvatarPaint;
    private final RectF selectedAvatarRect;
    private final SimpleTextView textView;

    public GhostModeAccountCell(Context context) {
        super(context);
        Paint paint = new Paint(1);
        this.selectedAvatarPaint = paint;
        this.selectedAvatarRect = new RectF();
        AvatarDrawable avatarDrawable = new AvatarDrawable();
        this.avatarDrawable = avatarDrawable;
        avatarDrawable.setTextSize(AndroidUtilities.dp(12.0f));
        BackupImageView backupImageView = new BackupImageView(context);
        this.imageView = backupImageView;
        backupImageView.setRoundRadius(ExteraConfig.getAvatarCorners(36.0f));
        boolean z = LocaleController.isRTL;
        addView(backupImageView, LayoutHelper.createFrame(36, 36.0f, (z ? 5 : 3) | 48, z ? 0.0f : 10.0f, 10.0f, z ? 10.0f : 0.0f, 0.0f));
        SimpleTextView simpleTextView = new SimpleTextView(context);
        this.textView = simpleTextView;
        simpleTextView.setTextSize(15);
        simpleTextView.setTypeface(AndroidUtilities.bold());
        simpleTextView.setEllipsizeByGradient(true);
        simpleTextView.setMaxLines(1);
        simpleTextView.setGravity((LocaleController.isRTL ? 5 : 3) | 16);
        simpleTextView.setTextColor(Theme.getColor(Theme.key_actionBarDefaultSubmenuItem));
        boolean z2 = LocaleController.isRTL;
        addView(simpleTextView, LayoutHelper.createFrame(-1, -1.0f, (z2 ? 5 : 3) | 48, z2 ? 8.0f : 61.0f, 0.0f, z2 ? 61.0f : 8.0f, 0.0f));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(AndroidUtilities.dp(1.67f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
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

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.textView.setTextColor(Theme.getColor(Theme.key_chats_menuItemText));
    }

    @Override
    public void onMeasure(int i, int i2) {
        super.onMeasure(View.MeasureSpec.makeMeasureSpec(View.MeasureSpec.getSize(i), TLObject.FLAG_30), View.MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(56.0f), TLObject.FLAG_30));
    }

    public void setAccount(int i) {
        TLGen_User currentUser = UserConfig.getInstance(i).getCurrentUser();
        if (currentUser == null) {
            return;
        }
        this.avatarDrawable.setInfo(i, currentUser);
        this.textView.setText(ContactsController.formatName(currentUser.first_name, currentUser.last_name));
        this.imageView.getImageReceiver().setCurrentAccount(i);
        this.imageView.setForUserOrChat(currentUser, this.avatarDrawable);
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
