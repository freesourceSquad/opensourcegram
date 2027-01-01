/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.kernel.osourcegram.settings

import android.content.Context
import org.telegram.ui.SettingsActivity
import com.kernel.osourcegram.glass.IconMotion
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.PorterDuff
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.messenger.LocaleController
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.LayoutHelper
import org.telegram.ui.Components.RecyclerListView
import org.telegram.ui.Components.ScaleStateListAnimator
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import org.telegram.ui.Components.UniversalRecyclerView
import java.util.Date

/** A change of a setting: what it was and what it is, with the button that puts the old value back. */
class SettingsHistoryCell(context: Context, private val resourcesProvider: Theme.ResourcesProvider?) : FrameLayout(context), Theme.Colorable, IconMotion.Host {

    private val rtl = LocaleController.isRTL
    private val side = if (rtl) Gravity.RIGHT else Gravity.LEFT
    private val otherSide = if (rtl) Gravity.LEFT else Gravity.RIGHT

    private val iconBackground = SettingsActivity.SettingCell.Background()
    private val iconView = ImageView(context).apply {
        scaleType = ImageView.ScaleType.FIT_CENTER
        setPadding(dp(3f), dp(3f), dp(3f), dp(3f))
        background = iconBackground
    }
    private val titleView = line(16f)
    private val valueView = line(13f)
    private val undoView = ImageView(context).apply {
        scaleType = ImageView.ScaleType.CENTER
        setImageResource(R.drawable.photo_undo2)
        contentDescription = getString(R.string.Undo)
        ScaleStateListAnimator.apply(this)
    }
    private var needDivider = false

    init {
        addView(iconView, LayoutHelper.createFrame(28, 28f, side or Gravity.CENTER_VERTICAL, 18f, 0f, 18f, 0f))
        addView(titleView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT.toFloat(), side or Gravity.TOP, if (rtl) 60f else 64f, 10f, if (rtl) 64f else 60f, 0f))
        addView(valueView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT.toFloat(), side or Gravity.TOP, if (rtl) 60f else 64f, 33f, if (rtl) 64f else 60f, 0f))
        addView(undoView, LayoutHelper.createFrame(40, 40f, otherSide or Gravity.CENTER_VERTICAL, 10f, 0f, 10f, 0f))
        setWillNotDraw(false)
        updateColors()
    }

    private fun line(size: Float) = TextView(context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_DIP, size)
        typeface = AndroidUtilities.regular()
        gravity = side
        isSingleLine = true
        ellipsize = TextUtils.TruncateAt.END
    }

    override fun getMotionIcon(): View = iconView

    override fun setPressed(pressed: Boolean) {
        if (pressed != isPressed) IconMotion.press(iconView, pressed)
        super.setPressed(pressed)
    }

    override fun updateColors() {
        val accent = Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4, resourcesProvider)
        titleView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider))
        valueView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2, resourcesProvider))
        iconView.setColorFilter(if (Theme.isCurrentThemeMonet()) Theme.getColor(Theme.key_chats_actionIcon, resourcesProvider) else Color.WHITE, PorterDuff.Mode.SRC_IN)
        iconBackground.updateColors()
        iconBackground.setDrawBorder(Theme.isCurrentThemeDark())
        undoView.setColorFilter(accent, PorterDuff.Mode.SRC_IN)
        undoView.background = Theme.createSimpleSelectorCircleDrawable(dp(40f), Theme.multAlpha(accent, 0.10f), Theme.multAlpha(accent, 0.18f))
    }

    fun set(change: SettingsHistory.Change, icon: Int, divider: Boolean, onUndo: OnClickListener?) {
        val style = SettingsIcons.of(if (icon != 0) icon else R.drawable.msg_recent)
        iconView.setImageResource(style.icon)
        iconBackground.setColor(style.top, style.bottom)
        titleView.text = change.title
        val time = LocaleController.getInstance().formatterDay.format(Date(change.time))
        val old = SettingsHistory.getValueText(change, true)
        val new = SettingsHistory.getValueText(change, false)
        valueView.text = "$old → $new · $time"
        undoView.setOnClickListener(onUndo)
        needDivider = divider
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(
            MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(dp(64f) + if (needDivider) 1 else 0, MeasureSpec.EXACTLY)
        )
    }

    override fun onDraw(canvas: Canvas) {
        if (needDivider) {
            val y = (measuredHeight - 1).toFloat()
            canvas.drawLine(if (rtl) 0f else dp(62f).toFloat(), y, (measuredWidth - if (rtl) dp(62f) else 0).toFloat(), y, Theme.dividerPaint)
        }
    }

    class Factory : UItem.UItemFactory<SettingsHistoryCell>() {
        override fun createView(context: Context, listView: RecyclerListView, currentAccount: Int, classGuid: Int, resourcesProvider: Theme.ResourcesProvider?) =
            SettingsHistoryCell(context, resourcesProvider)

        override fun bindView(view: View, item: UItem, divider: Boolean, adapter: UniversalAdapter, listView: UniversalRecyclerView) {
            (view as SettingsHistoryCell).set(item.`object` as SettingsHistory.Change, item.iconResId, divider, item.clickCallback)
        }

        override fun equals(a: UItem, b: UItem) = a.id == b.id

        companion object {
            init {
                setup(Factory())
            }

            fun of(change: SettingsHistory.Change, icon: Int, onUndo: View.OnClickListener): UItem = UItem.ofFactory(Factory::class.java).apply {
                id = change.stableId
                text = change.title
                `object` = change
                iconResId = icon
                clickCallback = onUndo
            }
        }
    }
}
