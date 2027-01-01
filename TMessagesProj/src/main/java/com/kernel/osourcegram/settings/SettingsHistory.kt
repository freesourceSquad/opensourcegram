/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.kernel.osourcegram.settings

import android.content.Context
import android.os.Looper
import android.os.SystemClock
import androidx.core.content.edit
import com.exteragram.messenger.config.PrefEnum
import com.exteragram.messenger.preferences.BasePreferencesActivity
import com.exteragram.messenger.preferences.utils.SettingsRegistry
import org.json.JSONArray
import org.json.JSONObject
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLog
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.UItem
import org.telegram.ui.LaunchActivity
import com.exteragram.messenger.config.BasePref as ExteraPref
import com.exteragram.messenger.config.allDelegates as exteraDelegates
import com.kernel.osourcegram.config.BasePref as OSourcePref
import com.kernel.osourcegram.config.PrefClassesKt as OSourcePrefs

/** What the user has changed in the settings of the client, newest first; kept on the device only. */
object SettingsHistory {

    data class Change(
        val time: Long,
        val osource: Boolean,
        val key: String,
        val old: String?,
        val new: String?,
        val oldLabel: String?,
        val newLabel: String?,
        val title: String,
        val screen: String,
        val screenClass: String,
        val itemId: Int,
    ) {
        val stableId: Int get() = 31 * (31 * time.hashCode() + key.hashCode()) + osource.hashCode()
    }

    private const val LIMIT = 100
    /** A slider writes its value all the way: it is one change. */
    private const val MERGE_TIME = 4000L
    private const val CLICK_TIME = 60_000L

    /** Written by the client itself, or not to be shown in a list. */
    private val skippedKeys = setOf("updateScheduleTimestamp", "sdkUpdateScheduleTimestamp", "editingIconPackId", "newFeaturesShowedAt", "doNotMarkAsNew")
    private val skippedWords = listOf("token", "secret", "password", "apikey", "weatheraddress", "weatherlocation", "timestamp")

    private val preferences by lazy { ApplicationLoader.applicationContext.getSharedPreferences("osourcehistory", Context.MODE_PRIVATE) }
    private var loaded: ArrayList<Change>? = null
    private var undoing = false

    private class Click(val screenClass: String, val itemId: Int, val title: String, val time: Long)

    private var click: Click? = null
    private var labels: Pair<String, String>? = null

    val changes: List<Change> get() = list()

    @JvmStatic
    fun onItemClicked(fragment: BasePreferencesActivity, item: UItem) {
        val title = item.text?.toString() ?: return
        click = Click(fragment.javaClass.name, item.id, title, SystemClock.elapsedRealtime())
    }

    /** The names of the options of a dialog, for the change its choice makes. */
    inline fun withLabels(old: CharSequence?, new: CharSequence?, change: () -> Unit) {
        setLabels(old, new)
        try {
            change()
        } finally {
            setLabels(null, null)
        }
    }

    @PublishedApi
    internal fun setLabels(old: CharSequence?, new: CharSequence?) {
        labels = if (old != null && new != null) old.toString() to new.toString() else null
    }

    @JvmStatic
    fun record(osource: Boolean, key: String, old: Any?, new: Any?) {
        // only the main thread and an open settings screen: the client's own writes are not the user's changes
        if (undoing || Looper.myLooper() != Looper.getMainLooper()) return
        val screen = LaunchActivity.getLastFragment() as? BasePreferencesActivity ?: return
        try {
            val lowerKey = key.lowercase()
            if (key in skippedKeys || skippedWords.any(lowerKey::contains)) return
            if (!isSupported(old) || !isSupported(new) || old == null && new == null) return
            add(screen, osource, key, encode(old), encode(new))
        } catch (e: Exception) {
            FileLog.e(e)
        }
    }

    private fun add(screen: BasePreferencesActivity, osource: Boolean, key: String, old: String?, new: String?) {
        if (old == new) return
        val now = System.currentTimeMillis()
        val list = list()
        val last = list.firstOrNull()
        val names = labels
        if (last != null && last.key == key && last.osource == osource && now - last.time in 0..MERGE_TIME) {
            list.removeAt(0)
            if (last.old != new) list.add(0, last.copy(time = now, new = new, newLabel = names?.second))
            save()
            return
        }
        val registry = SettingsRegistry.getInstance()
        val screenClass = screen.javaClass.name
        val named = registry.findByAlias(key)
        val clicked = click?.takeIf { it.screenClass == screenClass && SystemClock.elapsedRealtime() - it.time < CLICK_TIME }
        val change = when {
            named != null -> Change(now, osource, key, old, new, names?.first, names?.second, named.title, named.screen, named.screenClass, named.itemId)
            clicked != null -> Change(now, osource, key, old, new, names?.first, names?.second,
                registry.getTitle(screen.javaClass, clicked.itemId) ?: clicked.title, screen.getTitle(), screenClass, clicked.itemId)
            else -> Change(now, osource, key, old, new, names?.first, names?.second, screen.getTitle(), screen.getTitle(), screenClass, 0)
        }
        list.add(0, change)
        while (list.size > LIMIT) list.removeAt(list.size - 1)
        save()
    }

    /** Puts the old value back; false when the setting is not there any more. */
    fun undo(change: Change): Boolean {
        undoing = true
        try {
            val restored = if (change.osource) {
                OSourcePrefs.getAllDelegates().filterIsInstance<OSourcePref<*>>().firstOrNull { it.key == change.key }?.restore(change.old)
            } else {
                exteraDelegates.firstOrNull { it.key == change.key }?.restore(change.old)
            }
            if (restored != true) return false
        } catch (e: Exception) {
            FileLog.e(e)
            return false
        } finally {
            undoing = false
        }
        list().remove(change)
        save()
        return true
    }

    fun clear() {
        list().clear()
        save()
    }

    fun getValueText(change: Change, old: Boolean): String {
        (if (old) change.oldLabel else change.newLabel)?.let { return it }
        val value = if (old) change.old else change.new
        return when (value) {
            null, "" -> getString(R.string.SettingsHistoryDefault)
            "true" -> getString(R.string.NotificationsOn)
            "false" -> getString(R.string.NotificationsOff)
            else -> value.toFloatOrNull()?.takeIf { '.' in value }?.let { "%.2f".format(it) } ?: value.take(40)
        }
    }

    private fun isSupported(value: Any?) =
        value == null || value is Boolean || value is Int || value is Long || value is Float || value is Enum<*> || value is String && value.length <= 200

    private fun encode(value: Any?): String? = if (value is PrefEnum) value.prefId.toString() else value?.toString()

    private fun list(): ArrayList<Change> = loaded ?: load().also { loaded = it }

    private fun load(): ArrayList<Change> {
        val result = ArrayList<Change>()
        try {
            val array = JSONArray(preferences.getString("changes", null) ?: return result)
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                result.add(Change(
                    o.getLong("time"), o.getBoolean("osource"), o.getString("key"), o.text("old"), o.text("new"), o.text("oldLabel"), o.text("newLabel"),
                    o.getString("title"), o.getString("screen"), o.getString("class"), o.getInt("item")
                ))
            }
        } catch (e: Exception) {
            FileLog.e(e)
        }
        return result
    }

    private fun JSONObject.text(name: String): String? = if (has(name)) getString(name) else null

    private fun save() {
        val array = JSONArray()
        for (c in list()) {
            // a null value is just not put
            array.put(JSONObject().put("time", c.time).put("osource", c.osource).put("key", c.key).put("old", c.old).put("new", c.new)
                .put("oldLabel", c.oldLabel).put("newLabel", c.newLabel).put("title", c.title).put("screen", c.screen).put("class", c.screenClass).put("item", c.itemId))
        }
        preferences.edit { putString("changes", array.toString()) }
    }
}
