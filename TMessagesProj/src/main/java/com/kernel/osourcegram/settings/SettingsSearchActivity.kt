/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.kernel.osourcegram.settings

import android.content.Context
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.EditText
import com.exteragram.messenger.preferences.BasePreferencesActivity
import com.exteragram.messenger.preferences.utils.SettingsRegistry
import com.kernel.osourcegram.glass.LiquidGlass
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.ActionBarMenuItem
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Cells.SettingsSearchCell
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import org.telegram.ui.ProfileActivity.SearchAdapter
import java.util.ArrayList

/** The search over all the settings: of the client, of its base and of Telegram, with what was changed lately. */
class SettingsSearchActivity : BasePreferencesActivity() {

    private var search: SearchAdapter? = null
    private var searchItem: ActionBarMenuItem? = null
    private var query = ""
    private var opened = false
    private var ready = false

    override fun getTitle(): String = getString(R.string.SettingsSearchTitle)

    override fun createView(context: Context): View {
        search = SearchAdapter(this, context)
        val view = super.createView(context)
        searchItem = actionBar.createMenu().addItem(0, R.drawable.outline_header_search)
            .setIsSearchField(true)
            .setActionBarMenuItemSearchListener(object : ActionBarMenuItem.ActionBarMenuItemSearchListener() {
                override fun onSearchCollapse() = setQuery("")
                override fun onTextChanged(editText: EditText) = setQuery(editText.text.toString())
            })
        searchItem?.setSearchFieldHint(getString(R.string.SettingsSearchHint))
        searchItem?.setSearchPaddingStart(7)
        return view
    }

    override fun onTransitionAnimationEnd(isOpen: Boolean, backward: Boolean) {
        super.onTransitionAnimationEnd(isOpen, backward)
        if (isOpen && !backward && !opened) {
            opened = true
            actionBar.openSearchField(true)
            // builds every screen of the settings: after the animation, not during it
            AndroidUtilities.runOnUIThread({
                if (fragmentView == null) return@runOnUIThread
                search?.prepareExteraItems()
                ready = true
                iconEntrance?.play()
                listView.adapter?.update(true)
            }, 80)
        }
    }

    private fun setQuery(text: String) {
        if (query == text) return
        query = text
        if (fragmentView == null) return
        iconEntrance?.play()
        listView.adapter?.update(true)
        listView.scrollToPosition(0)
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        val matcher = SettingsMatcher(query)
        if (matcher.isEmpty) fillStart(items) else fillResults(items, matcher)
    }

    private fun fillStart(items: ArrayList<UItem>) {
        val changes = SettingsHistory.changes
        if (changes.isNotEmpty()) {
            items.add(UItem.asHeader(getString(R.string.SettingsHistoryRecent)))
            changes.take(SHOWN_CHANGES).forEach { items.add(changeItem(this, it, ::onUndone)) }
            items.add(UItem.asButton(BUTTON_ALL_CHANGES, R.drawable.msg_recent, getString(R.string.SettingsHistoryAll)).accent())
            items.add(UItem.asShadow(getString(R.string.SettingsHistoryInfo)))
        }
        val recent = search?.recentItems?.filterIsInstance<SearchAdapter.SearchResult>().orEmpty()
        if (recent.isNotEmpty()) {
            items.add(UItem.asHeader(getString(R.string.SettingsRecent)))
            recent.take(SHOWN_RECENT).forEach { items.add(SettingsSearchCell.Factory.of(it.searchTitle, it).setId(it.guid)) }
            items.add(UItem.asButton(BUTTON_CLEAR_RECENT, R.drawable.msg_clear, getString(R.string.ClearButton)))
            items.add(UItem.asShadow())
        }
        if (changes.isEmpty() && recent.isEmpty()) {
            items.add(UItem.asCenterShadow(getString(R.string.SettingsSearchEmpty)))
        }
    }

    private fun fillResults(items: ArrayList<UItem>, matcher: SettingsMatcher) {
        val found = search?.searchItems.orEmpty().mapNotNull { result ->
            if (result == null || result.guid == GUID_ADD_ACCOUNT || !SearchAdapter.isSearchResultAvailable(currentAccount, result.guid)) return@mapNotNull null
            matcher.match(result.searchTitle, result.path)?.let { result to it }
        }.sortedByDescending { it.second.score }.take(MAX_RESULTS)

        // the group with the best result goes first
        for ((group, results) in found.groupBy { it.first.group }) {
            items.add(UItem.asHeader(getString(when (group) {
                SearchAdapter.SearchResult.GROUP_OSOURCE -> R.string.OSourcePreferences
                SearchAdapter.SearchResult.GROUP_EXTERA -> R.string.Preferences
                else -> R.string.SettingsSearchTelegram
            })))
            for ((result, match) in results) {
                items.add(SettingsSearchCell.Factory.of(highlight(result.searchTitle, match.ranges), result).setId(result.guid))
            }
            items.add(UItem.asShadow())
        }
        if (found.isEmpty()) {
            items.add(UItem.asCenterShadow(getString(if (ready) R.string.SettingsNoResults else R.string.Loading)))
        }
    }

    private fun highlight(title: String, ranges: List<IntRange>): CharSequence {
        val color = getThemedColor(Theme.key_windowBackgroundWhiteBlueText4)
        return SpannableStringBuilder(title).apply {
            for (range in ranges) {
                if (range.last < length) setSpan(ForegroundColorSpan(color), range.first, range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (val data = item.`object`) {
            is SearchAdapter.SearchResult -> {
                AndroidUtilities.hideKeyboard(fragmentView)
                data.open(parentLayout)
                search?.addRecent(data)
            }
            is SettingsHistory.Change -> openChange(this, data)
            else -> when (item.id) {
                BUTTON_ALL_CHANGES -> presentFragment(SettingsHistoryActivity())
                BUTTON_CLEAR_RECENT -> {
                    search?.clearRecent()
                    listView.adapter?.update(true)
                }
            }
        }
    }

    private fun onUndone() {
        listView.adapter?.update(true)
    }

    override fun onLongClick(item: UItem, view: View, position: Int, x: Float, y: Float) = false

    companion object {
        private const val BUTTON_ALL_CHANGES = 1
        private const val BUTTON_CLEAR_RECENT = 2
        private const val SHOWN_CHANGES = 4
        private const val SHOWN_RECENT = 8
        private const val MAX_RESULTS = 60
        /** Works only with a free account slot, its own search checks that. */
        private const val GUID_ADD_ACCOUNT = 502

        internal fun changeItem(fragment: BasePreferencesActivity, change: SettingsHistory.Change, onUndone: () -> Unit): UItem =
            SettingsHistoryCell.Factory.of(change, SettingsRegistry.getInstance().getIcon(change.screenClass)) {
                if (SettingsHistory.undo(change)) {
                    LiquidGlass.onSettingsChanged()
                    fragment.parentLayout?.rebuildFragments(0)
                    BulletinFactory.of(fragment).createSimpleBulletin(
                        R.raw.done, LocaleController.formatString(R.string.SettingsHistoryUndone, change.title, SettingsHistory.getValueText(change, true))
                    ).show()
                    onUndone()
                } else {
                    SettingsRegistry.getInstance().onSettingNotFound(fragment)
                }
            }

        internal fun openChange(fragment: BasePreferencesActivity, change: SettingsHistory.Change) {
            AndroidUtilities.hideKeyboard(fragment.fragmentView)
            if (!SettingsRegistry.getInstance().openSetting(change.screenClass, change.itemId)) {
                SettingsRegistry.getInstance().onSettingNotFound(fragment)
            }
        }
    }
}

/** All the changes, by days. */
class SettingsHistoryActivity : BasePreferencesActivity() {

    override fun getTitle(): String = getString(R.string.SettingsHistory)

    override fun createView(context: Context): View {
        val view = super.createView(context)
        actionBar.createMenu().addItem(MENU_CLEAR, R.drawable.msg_delete).apply {
            contentDescription = getString(R.string.ClearHistory)
            setOnClickListener { confirmClear() }
        }
        return view
    }

    private fun confirmClear() {
        if (SettingsHistory.changes.isEmpty()) return
        val dialog = AlertDialog.Builder(context, resourceProvider)
            .setTitle(getString(R.string.SettingsHistory))
            .setMessage(getString(R.string.SettingsHistoryClearText))
            .setNegativeButton(getString(R.string.Cancel), null)
            .setPositiveButton(getString(R.string.ClearButton)) { _, _ ->
                SettingsHistory.clear()
                listView.adapter?.update(true)
            }
            .create()
        showDialog(dialog)
        dialog.redPositive()
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        val changes = SettingsHistory.changes
        if (changes.isEmpty()) {
            items.add(UItem.asCenterShadow(getString(R.string.SettingsHistoryEmpty)))
            return
        }
        for ((day, list) in changes.groupBy { LocaleController.formatDateChat(it.time / 1000) }) {
            items.add(UItem.asHeader(day))
            list.forEach { items.add(SettingsSearchActivity.changeItem(this, it) { listView.adapter?.update(true) }) }
            items.add(UItem.asShadow())
        }
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        (item.`object` as? SettingsHistory.Change)?.let { SettingsSearchActivity.openChange(this, it) }
    }

    override fun onLongClick(item: UItem, view: View, position: Int, x: Float, y: Float) = false

    private companion object {
        const val MENU_CLEAR = 1
    }
}
