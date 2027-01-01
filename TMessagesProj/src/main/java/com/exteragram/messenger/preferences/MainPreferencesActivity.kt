/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.preferences

import android.content.Context
import android.view.HapticFeedbackConstants
import android.view.View
import com.exteragram.messenger.plugins.PluginsController
import com.exteragram.messenger.plugins.ui.PluginsActivity
import com.exteragram.messenger.preferences.appearance.AppearancePreferencesActivity
import com.exteragram.messenger.preferences.chats.ChatsPreferencesActivity
import com.exteragram.messenger.preferences.components.CommunityCardCell
import com.exteragram.messenger.preferences.components.HeaderSettingsCell
import com.exteragram.messenger.useSystemIconShape
import com.exteragram.messenger.utils.addIf
import com.exteragram.messenger.utils.system.VibratorUtils
import com.kernel.osourcegram.OSourceConstants
import com.kernel.osourcegram.settings.SettingsSearchActivity
import org.telegram.tlgen.*
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.BuildVars
import org.telegram.messenger.LocaleController.formatPluralString
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.R
import org.telegram.messenger.browser.Browser
import org.telegram.tgnet.TLRPC
import org.telegram.ui.ActionBar.ActionBar
import org.telegram.ui.Components.ItemOptions
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import org.telegram.ui.LaunchActivity
import org.telegram.ui.community.CommunitySheet
import java.util.ArrayList

class MainPreferencesActivity : BasePreferencesActivity() {

    enum class PreferenceItem {
        HEADER_CELL,
        GENERAL_CATEGORY,
        APPEARANCE_CATEGORY,
        CHATS_CATEGORY,
        PLUGINS_CATEGORY,
        OTHER_CATEGORY,
        CHANNEL,
        RELEASES,
        FORUM,
        CROWDIN,
        COMMUNITY,
        SOURCE_CODE,
        BASED_ON;

        val id: Int = ordinal + 1
    }

    private lateinit var headerSettingsCell: HeaderSettingsCell

    override fun getTitle(): String = getString(R.string.Preferences)
    override fun needHideTitle(): Boolean = true

    override fun createView(context: Context): View {
        headerSettingsCell = HeaderSettingsCell(context)
        fragmentView = super.createView(context)
        actionBar.createMenu().addItem(MENU_SEARCH, R.drawable.outline_header_search).apply {
            contentDescription = getString(R.string.SettingsSearchTitle)
            setOnClickListener { presentFragment(SettingsSearchActivity()) }
        }
        if (parentLayout?.isRightLayout == true) actionBar.setBackButtonImage(R.drawable.ic_ab_close)
        return fragmentView
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asCustomShadow(headerSettingsCell, 198).setId(PreferenceItem.HEADER_CELL.id))

        items.add(UItem.asHeader(getString(R.string.Categories)))
        items.add(uCategory(PreferenceItem.GENERAL_CATEGORY, getString(R.string.General), R.drawable.msg_media, "general"))
        items.add(uCategory(PreferenceItem.APPEARANCE_CATEGORY, getString(R.string.Appearance), R.drawable.msg_theme, "appearance"))
        items.add(uCategory(PreferenceItem.CHATS_CATEGORY, getString(R.string.SearchAllChatsShort), R.drawable.msg_discussion, "chats"))
        items.addIf(PluginsController.isPluginEngineSupported(), uCategory(PreferenceItem.PLUGINS_CATEGORY, getString(R.string.Plugins), R.drawable.msg_plugins, "plugins"))
        items.add(uCategory(PreferenceItem.OTHER_CATEGORY, getString(R.string.LocalOther), R.drawable.msg_fave, "other"))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader(getString(R.string.Links)))
        items.add(uButton(PreferenceItem.CHANNEL, getString(R.string.OSourceChannel), R.drawable.msg_channel, "@" + OSourceConstants.CHANNEL_USERNAME, linkAlias = "channel"))
        items.add(uButton(PreferenceItem.RELEASES, getString(R.string.OSourceReleases), R.drawable.msg_download, "@" + OSourceConstants.RELEASES_USERNAME, prioritizeTitleOverValue = true, linkAlias = "releases"))
        items.add(uButton(PreferenceItem.SOURCE_CODE, getString(R.string.SourceCode), R.drawable.msg_link, "GitHub", showDivider = false, linkAlias = "sourceCode"))
        items.add(UItem.asShadow())

        // the notice of ADDITIONAL_TERMS.md, section 1: it stays in the place that shows the name and the version
        items.add(uButton(PreferenceItem.BASED_ON, getString(R.string.BasedOnNotice), R.drawable.msg_info, "GitHub", showDivider = false, linkAlias = "basedOn"))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > PreferenceItem.entries.size) return
        val clickedItem = PreferenceItem.entries[item.id - 1]
        when (clickedItem) {
            PreferenceItem.HEADER_CELL -> if (!BuildVars.PM_BUILD) (parentActivity as? LaunchActivity)?.checkAppUpdate(true)
            PreferenceItem.GENERAL_CATEGORY -> presentFragment(GeneralPreferencesActivity())
            PreferenceItem.APPEARANCE_CATEGORY -> presentFragment(AppearancePreferencesActivity())
            PreferenceItem.CHATS_CATEGORY -> presentFragment(ChatsPreferencesActivity())
            PreferenceItem.PLUGINS_CATEGORY -> presentFragment(PluginsActivity())
            PreferenceItem.OTHER_CATEGORY -> presentFragment(OtherPreferencesActivity())
            PreferenceItem.CHANNEL -> messagesController.openByUserName(OSourceConstants.CHANNEL_USERNAME, this, 1)
            PreferenceItem.RELEASES -> messagesController.openByUserName(OSourceConstants.RELEASES_USERNAME, this, 1)
            PreferenceItem.SOURCE_CODE -> Browser.openUrl(parentActivity, OSourceConstants.SOURCE_CODE_URL)
            PreferenceItem.BASED_ON -> Browser.openUrl(parentActivity, "https://github.com/exteraSquad/exteraGram")
            else -> {}
        }
    }

    override fun onLongClick(item: UItem, view: View, position: Int, x: Float, y: Float): Boolean {
        if (item.id <= 0 || item.id > PreferenceItem.entries.size) return false
        val clickedItem = PreferenceItem.entries[item.id - 1]
        if (clickedItem == PreferenceItem.HEADER_CELL) {
            useSystemIconShape = !useSystemIconShape
            view.performHapticFeedback(VibratorUtils.getType(HapticFeedbackConstants.KEYBOARD_TAP), HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
            view.invalidate()
            return true
        }
        return super.onLongClick(item, view, position, x, y)
    }

    override fun getListTopPadding(topInset: Int): Int =
        topInset + ActionBar.getCurrentActionBarHeight() - AndroidUtilities.dp(20f)

    private companion object {
        const val MENU_SEARCH = 1
    }
}
