package com.kernel.osourcegram.preferences.components;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.widget.FrameLayout;
import com.kernel.osourcegram.OSourceConstants;
import com.kernel.osourcegram.utils.OSourceMessageUtils;
import java.util.Objects;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLObject;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.UserCell;

public class PeerCell extends UserCell {
    private CharSequence subtext;
    private CharSequence text;

    public PeerCell(Context context) {
        super(context, 12, 0, false);
        this.disableFilter = true;
    }

    private void setBlockedPeer(CharSequence charSequence, CharSequence charSequence2) {
        setData("muted", charSequence, charSequence2, 0);
        Drawable drawableMutate = getContext().getResources().getDrawable(R.drawable.osource_eye_crossed).mutate();
        Theme.setDrawableColorByKey(drawableMutate, Theme.key_avatar_text);
        this.avatarDrawable.setCustomIcon(drawableMutate);
        this.avatarDrawable.setScaleSize(AndroidUtilities.dp(24.0f) / drawableMutate.getIntrinsicWidth());
        this.avatarImageView.setImage(null, "50_50", this.avatarDrawable);
        updateIconPeerTextLayout(charSequence2);
    }

    private void setIconPeer(String str, CharSequence charSequence, CharSequence charSequence2) {
        setData(str, charSequence, charSequence2, 0);
        if ("groups".equals(str)) {
            this.avatarDrawable.setColor(-18621, -618956);
        }
        this.avatarImageView.setImage(null, "50_50", this.avatarDrawable);
        updateIconPeerTextLayout(charSequence2);
    }

    private void updateIconPeerTextLayout(CharSequence charSequence) {
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.nameTextView.getLayoutParams();
        layoutParams.topMargin = AndroidUtilities.dp(TextUtils.isEmpty(charSequence) ? 16.0f : 7.0f);
        this.nameTextView.setLayoutParams(layoutParams);
        this.statusTextView.setText(charSequence);
    }

    @Override
    public void didReceivedNotification(int i, int i2, Object... objArr) {
        if (i != OSourceConstants.PEER_RESOLVED_NOTIFICATION) {
            super.didReceivedNotification(i, i2, objArr);
        } else {
            setPeer(this.dialogId, this.text, this.subtext);
            invalidate();
        }
    }

    public boolean equals(Object obj) {
        if (obj != null && getClass() == obj.getClass()) {
            PeerCell peerCell = (PeerCell) obj;
            if (Objects.equals(this.text, peerCell.text) && Objects.equals(this.subtext, peerCell.subtext)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return Objects.hash(this.text, this.subtext);
    }

    @Override
    public void onAttachedToWindow() {
        NotificationCenter.getGlobalInstance().addObserver(this, OSourceConstants.PEER_RESOLVED_NOTIFICATION);
        super.onAttachedToWindow();
    }

    @Override
    public void onDetachedFromWindow() {
        NotificationCenter.getGlobalInstance().removeObserver(this, OSourceConstants.PEER_RESOLVED_NOTIFICATION);
        super.onDetachedFromWindow();
    }

    public void setPeer(long j, CharSequence charSequence, CharSequence charSequence2) {
        this.dialogId = j;
        this.text = charSequence;
        this.subtext = charSequence2;
        this.avatarDrawable.setCustomIcon(null);
        this.avatarDrawable.setScaleSize(1.0f);
        if (j == Long.MIN_VALUE) {
            setIconPeer("groups", charSequence, charSequence2);
            return;
        }
        if (j == -9223372036854775807L) {
            setBlockedPeer(charSequence, charSequence2);
            return;
        }
        TLObject dialogInAnyWay = OSourceMessageUtils.getDialogInAnyWay(j, Integer.valueOf(UserConfig.selectedAccount));
        if (dialogInAnyWay == null) {
            return;
        }
        setData(dialogInAnyWay, charSequence, charSequence2, 0);
    }
}
