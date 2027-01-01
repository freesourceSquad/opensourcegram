package com.kernel.osourcegram.preferences.components;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import com.exteragram.messenger.ExteraConfig;
import com.kernel.osourcegram.OSourceConfig;
import org.telegram.tlgen.*;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.INavigationLayout;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.ChatMessageCell;
import org.telegram.ui.Components.BackgroundGradientDrawable;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.utils.wallpaper.drawable.MotionBackgroundDrawable;

@SuppressLint({"ViewConstructor"})
public class DeletedMessagePreviewCell extends LinearLayout {
    private Drawable backgroundDrawable;
    private BackgroundGradientDrawable.Disposable backgroundGradientDisposable;
    private final Runnable cancelProgress;
    private final ChatMessageCell[] cells;
    private final MessageObject[] messageObjects;
    private final Drawable monetBackgroundDrawable;
    private Drawable oldBackgroundDrawable;
    private BackgroundGradientDrawable.Disposable oldBackgroundGradientDisposable;
    private final INavigationLayout parentLayout;
    private int progress;
    private final Drawable shadowDrawable;

    public DeletedMessagePreviewCell(Context context, INavigationLayout iNavigationLayout) {
        super(context);
        ChatMessageCell[] chatMessageCellArr;
        this.cells = new ChatMessageCell[1];
        MessageObject[] messageObjectArr = new MessageObject[1];
        this.messageObjects = messageObjectArr;
        this.progress = -1;
        this.cancelProgress = new Runnable() {
            @Override
            public final void run() {
                DeletedMessagePreviewCell.this.onNew0();
            }
        };
        this.parentLayout = iNavigationLayout;
        setWillNotDraw(false);
        setOrientation(1);
        setPadding(0, AndroidUtilities.dp(11.0f), 0, AndroidUtilities.dp(11.0f));
        this.shadowDrawable = Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow);
        this.monetBackgroundDrawable = new ColorDrawable(Theme.getColor(Theme.key_windowBackgroundGray));
        int iCurrentTimeMillis = (int) (System.currentTimeMillis() / 1000);
        TLRPC.TL_message tL_message = new TLRPC.TL_message();
        tL_message.message = "do they really have to keep changing the UI every update..?";
        tL_message.date = iCurrentTimeMillis - 3540;
        tL_message.dialog_id = 1L;
        tL_message.flags = 259;
        TLGen_Peer_peerUser tL_peerUser = new TLGen_Peer_peerUser();
        tL_message.from_id = tL_peerUser;
        tL_peerUser.user_id = UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId();
        tL_message.id = 1;
        tL_message.media = new TLRPC.TL_messageMediaEmpty();
        tL_message.out = false;
        TLGen_Peer_peerUser tL_peerUser2 = new TLGen_Peer_peerUser();
        tL_message.peer_id = tL_peerUser2;
        tL_peerUser2.user_id = 0L;
        tL_message.osourceDeleted = true;
        MessageObject messageObject = new MessageObject(UserConfig.selectedAccount, tL_message, true, false);
        messageObject.skipOSourceFiltering = true;
        messageObject.forceAvatar = true;
        messageObject.resetLayout();
        messageObjectArr[0] = messageObject;
        messageObject.eventId = 1L;
        int i = 0;
        while (true) {
            chatMessageCellArr = this.cells;
            if (i >= chatMessageCellArr.length) {
                break;
            }
            chatMessageCellArr[i] = new ChatMessageCell(context, UserConfig.selectedAccount) {
                @Override
                public void dispatchDraw(Canvas canvas) {
                    if (getAvatarImage() != null && getAvatarImage().getImageHeight() != 0.0f) {
                        getAvatarImage().setImageCoords(getAvatarImage().getImageX(), (getMeasuredHeight() - getAvatarImage().getImageHeight()) - AndroidUtilities.dp(4.0f), getAvatarImage().getImageWidth(), getAvatarImage().getImageHeight());
                        getAvatarImage().setRoundRadius(ExteraConfig.getAvatarCorners(getAvatarImage().getImageHeight(), true));
                        drawAvatarWithOnlineStatus(canvas, getAvatarImage());
                    }
                    super.dispatchDraw(canvas);
                }
            };
            this.cells[i].setDelegate(new ChatMessageCell.ChatMessageCellDelegate() {
                @Override
                public boolean canPerformActions() {
                    return true;
                }

                @Override
                public boolean isProgressLoading(ChatMessageCell chatMessageCell, int i2) {
                    return i2 == DeletedMessagePreviewCell.this.progress;
                }
            });
            ChatMessageCell chatMessageCell = this.cells[i];
            chatMessageCell.isChat = true;
            chatMessageCell.setFullyDraw(true);
            this.cells[i].setMessageObject(this.messageObjects[i], null, false, false, false);
            addView(this.cells[i], LayoutHelper.createLinear(-1, -2));
            i++;
        }
        chatMessageCellArr[0].setForceSemiTransparent(Integer.valueOf(OSourceConfig.getSemiTransparentDeletedMessages() ? 3 : 4));
    }
    public void onNew0() {
        this.progress = -1;
        for (ChatMessageCell chatMessageCell : this.cells) {
            if (chatMessageCell != null) {
                chatMessageCell.invalidate();
            }
        }
    }

    public void animateSemiTransparency(boolean z) {
        this.cells[0].setForceSemiTransparent(null);
        this.cells[0].setIgnoreDeletedAlpha(true);
        MessageObject messageObject = this.messageObjects[0];
        messageObject.messageOwner.osourceDeleted = false;
        this.cells[0].setMessageObject(messageObject, null, false, false, false);
        this.cells[0].setForceSemiTransparent(Integer.valueOf(z ? 1 : 2));
        this.cells[0].setIgnoreDeletedAlpha(false);
        MessageObject messageObject2 = this.messageObjects[0];
        messageObject2.messageOwner.osourceDeleted = true;
        this.cells[0].setMessageObject(messageObject2, null, false, false, false);
        this.cells[0].invalidate();
    }

    @Override
    public void dispatchSetPressed(boolean z) {
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        return super.dispatchTouchEvent(motionEvent);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        int i = 0;
        while (true) {
            ChatMessageCell[] chatMessageCellArr = this.cells;
            if (i >= chatMessageCellArr.length) {
                return;
            }
            chatMessageCellArr[i].setMessageObject(this.messageObjects[i], null, false, false, false);
            this.cells[i].invalidate();
            i++;
        }
    }

    public void invalidateTime() {
        MessageObject messageObject = this.messageObjects[0];
        messageObject.messageOwner.osourceDeleted = false;
        this.cells[0].setMessageObject(messageObject, null, false, false, false);
        MessageObject messageObject2 = this.messageObjects[0];
        messageObject2.messageOwner.osourceDeleted = true;
        this.cells[0].setMessageObject(messageObject2, null, false, false, false);
        this.cells[0].invalidate();
    }

    @Override
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        BackgroundGradientDrawable.Disposable disposable = this.backgroundGradientDisposable;
        if (disposable != null) {
            disposable.dispose();
            this.backgroundGradientDisposable = null;
        }
        BackgroundGradientDrawable.Disposable disposable2 = this.oldBackgroundGradientDisposable;
        if (disposable2 != null) {
            disposable2.dispose();
            this.oldBackgroundGradientDisposable = null;
        }
    }

    @Override
    public void onDraw(Canvas canvas) {
        Drawable cachedWallpaperNonBlocking = Theme.isCurrentThemeMonet() ? this.monetBackgroundDrawable : Theme.getCachedWallpaperNonBlocking();
        if (cachedWallpaperNonBlocking != this.backgroundDrawable && cachedWallpaperNonBlocking != null) {
            if (Theme.isAnimatingColor()) {
                this.oldBackgroundDrawable = this.backgroundDrawable;
                this.oldBackgroundGradientDisposable = this.backgroundGradientDisposable;
            } else {
                BackgroundGradientDrawable.Disposable disposable = this.backgroundGradientDisposable;
                if (disposable != null) {
                    disposable.dispose();
                    this.backgroundGradientDisposable = null;
                }
            }
            this.backgroundDrawable = cachedWallpaperNonBlocking;
        }
        float themeAnimationValue = this.parentLayout.getThemeAnimationValue();
        int i = 0;
        while (i < 2) {
            Drawable drawable = i == 0 ? this.oldBackgroundDrawable : this.backgroundDrawable;
            int i2 = drawable == this.monetBackgroundDrawable ? 150 : 255;
            if (drawable != null) {
                if (i != 1 || this.oldBackgroundDrawable == null) {
                    drawable.setAlpha(i2);
                } else {
                    drawable.setAlpha((int) (i2 * themeAnimationValue));
                }
                if ((drawable instanceof ColorDrawable) || (drawable instanceof GradientDrawable) || (drawable instanceof MotionBackgroundDrawable)) {
                    drawable.setBounds(0, 0, getMeasuredWidth(), getMeasuredHeight());
                    if (drawable instanceof BackgroundGradientDrawable) {
                        this.backgroundGradientDisposable = ((BackgroundGradientDrawable) drawable).drawExactBoundsSize(canvas, this);
                    } else {
                        drawable.draw(canvas);
                    }
                } else if (drawable instanceof BitmapDrawable) {
                    if (((BitmapDrawable) drawable).getTileModeX() == Shader.TileMode.REPEAT) {
                        canvas.save();
                        float f = 2.0f / AndroidUtilities.density;
                        canvas.scale(f, f);
                        drawable.setBounds(0, 0, (int) Math.ceil(getMeasuredWidth() / f), (int) Math.ceil(getMeasuredHeight() / f));
                    } else {
                        int measuredHeight = getMeasuredHeight();
                        float fMax = Math.max(getMeasuredWidth() / drawable.getIntrinsicWidth(), measuredHeight / drawable.getIntrinsicHeight());
                        int iCeil = (int) Math.ceil(drawable.getIntrinsicWidth() * fMax);
                        int iCeil2 = (int) Math.ceil(drawable.getIntrinsicHeight() * fMax);
                        int measuredWidth = (getMeasuredWidth() - iCeil) / 2;
                        int i3 = (measuredHeight - iCeil2) / 2;
                        canvas.save();
                        canvas.clipRect(0, 0, iCeil, getMeasuredHeight());
                        drawable.setBounds(measuredWidth, i3, iCeil + measuredWidth, iCeil2 + i3);
                    }
                    drawable.draw(canvas);
                    canvas.restore();
                }
                if (i == 0 && this.oldBackgroundDrawable != null && themeAnimationValue >= 1.0f) {
                    BackgroundGradientDrawable.Disposable disposable2 = this.oldBackgroundGradientDisposable;
                    if (disposable2 != null) {
                        disposable2.dispose();
                        this.oldBackgroundGradientDisposable = null;
                    }
                    this.oldBackgroundDrawable = null;
                    invalidate();
                }
            }
            i++;
        }
        this.shadowDrawable.setBounds(0, 0, getMeasuredWidth(), getMeasuredHeight());
        this.shadowDrawable.draw(canvas);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        return super.onInterceptTouchEvent(motionEvent);
    }

    @Override
    @SuppressLint({"ClickableViewAccessibility"})
    public boolean onTouchEvent(MotionEvent motionEvent) {
        return super.onTouchEvent(motionEvent);
    }
}
