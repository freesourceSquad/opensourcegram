/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.kernel.osourcegram.settings

import android.net.Uri
import android.os.Build
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.MessagesController
import org.telegram.messenger.R
import org.telegram.messenger.UserConfig
import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.LaunchActivity
import org.telegram.ui.LinkManager
import org.telegram.ui.ProfileActivity.SearchAdapter
import org.telegram.ui.Wallet.WalletActivity

/**
 * The settings of Telegram its own search leaves out.
 * They are opened by their `tg://settings` links, which also scroll to the row.
 */
object TelegramSettings {

    @JvmStatic
    fun create(adapter: SearchAdapter, fragment: BaseFragment): Array<SearchAdapter.SearchResult> =
        Builder(adapter, fragment).apply { fill() }.results.toTypedArray()

    private class Builder(private val adapter: SearchAdapter, private val fragment: BaseFragment) {

        val results = ArrayList<SearchAdapter.SearchResult>()
        private val account = fragment.currentAccount

        private fun add(link: String, title: Int, icon: Int, vararg path: Int) = add(link, title, icon, path) {
            val activity = LaunchActivity.instance ?: return@add
            LinkManager(activity, account, null, false).handle(Uri.parse("tg://settings/$link"))
        }

        private fun add(link: String, title: Int, icon: Int, path: IntArray, open: () -> Unit) {
            // the link is a lasting name: the recent searches keep the guid
            results += adapter.SearchResult(
                "tg/$link".hashCode(), getString(title), null,
                path.getOrNull(0)?.let(::getString), path.getOrNull(1)?.let(::getString),
                icon, open
            ).withLink("tg://settings/$link")
        }

        fun fill() {
            val controller = MessagesController.getInstance(account)
            account()
            notifications()
            privacy()
            data()
            appearance()

            val devices = R.drawable.msg2_devices
            add("devices/auto-terminate", R.string.TerminateOldSessionHeader, devices, R.string.Devices)
            add("qr-code/scan", R.string.ScanQrCode, devices)
            add("folders/show-tags", R.string.FolderShowTags, R.drawable.msg2_folder, R.string.Filters)
            add("power-saving/particles", R.string.LiteOptionsParticles, R.drawable.msg2_battery, R.string.PowerUsage)

            val language = R.drawable.msg2_language
            add("language/show-button", R.string.ShowTranslateButton, language, R.string.Language)
            add("language/translate-chats", R.string.ShowTranslateChatButton, language, R.string.Language)
            add("language/do-not-translate", R.string.DoNotTranslate, language, R.string.Language)

            if (controller.starsPurchaseAvailable()) {
                add("stars", R.string.TelegramStars, R.drawable.settings_stars)
                add("stars/top-up", R.string.StarsBuy, R.drawable.settings_stars, R.string.TelegramStars)
            }
            if (controller.config.walletAvailable.get()) {
                add("wallet", R.string.WalletAttachMoney, R.drawable.settings_dollar_circle, intArrayOf()) { fragment.presentFragment(WalletActivity()) }
            }
            if (!controller.premiumFeaturesBlocked()) {
                add("business", R.string.TelegramBusiness, R.drawable.settings_dollar_circle)
            }
            if (!controller.premiumPurchaseBlocked()) {
                add("send-gift", R.string.SendAGift, R.drawable.settings_gift)
            }
            add("features", R.string.TelegramFeatures, R.drawable.msg2_help, R.string.SettingsHelp)
        }

        private fun account() {
            val icon = R.drawable.settings_account
            val account = R.string.SettingsAccount
            add("edit", account, icon)
            add("edit/first-name", R.string.EditProfileFirstName, icon, account)
            add("edit/last-name", R.string.EditProfileLastName, icon, account)
            add("edit/bio", R.string.UserBio, icon, account)
            add("edit/birthday", R.string.ContactBirthday, icon, account)
            add("edit/username", R.string.Username, icon, account)
            add("edit/channel", R.string.EditProfileChannelTitle, icon, account)
            add("edit/log-out", R.string.LogOut, icon, account)
            add("my-profile", R.string.MyProfile, icon)
            add("my-profile/gifts", R.string.ProfileGifts, icon, R.string.MyProfile)
            add("qr-code", R.string.QrCode, icon, R.string.MyProfile)
            add("saved-messages", R.string.SavedMessages, icon)
            add("calls", R.string.Calls, R.drawable.settings_calls)
        }

        private fun notifications() {
            val icon = R.drawable.msg_notifications
            val top = R.string.NotificationsAndSounds
            add("notifications/stories", R.string.NotificationStories, icon, top)
            add("notifications/reactions", R.string.NotificationReactions, icon, top)
            if (UserConfig.getActivatedAccountsCount() > 1) {
                add("notifications/accounts", R.string.AllAccounts, icon, top)
            }
            add("notifications/in-app-sounds", R.string.InAppSounds, icon, top, R.string.InAppNotifications)
            add("notifications/in-app-vibrate", R.string.InAppVibrate, icon, top, R.string.InAppNotifications)
            add("notifications/in-app-preview", R.string.InAppPreview, icon, top, R.string.InAppNotifications)
            add("notifications/in-app-popup", R.string.InAppPopup, icon, top, R.string.InAppNotifications)
            add("notifications/in-chat-sounds", R.string.InChatSound, icon, top, R.string.InAppNotifications)
            add("notifications/show-badge-icon", R.string.BadgeNumberShow, icon, top, R.string.BadgeNumber)
            add("notifications/include-muted-chats", R.string.BadgeNumberMutedChats, icon, top, R.string.BadgeNumber)
            add("notifications/count-unread-messages", R.string.BadgeNumberUnread, icon, top, R.string.BadgeNumber)
            for ((type, title) in arrayOf(
                "private-chats" to R.string.NotificationsPrivateChats,
                "groups" to R.string.NotificationsGroups,
                "channels" to R.string.NotificationsChannels,
            )) {
                add("notifications/$type/preview", R.string.MessagePreview, icon, top, title)
                add("notifications/$type/sound", R.string.Sound, icon, top, title)
                add("notifications/$type/vibrate", R.string.Vibrate, icon, top, title)
                add("notifications/$type/light-color", R.string.LedColor, icon, top, title)
                add("notifications/$type/popup", R.string.PopupNotification, icon, top, title)
                add("notifications/$type/priority", R.string.NotificationsImportance, icon, top, title)
                add("notifications/$type/add-exception", R.string.NotificationsAddAnException, icon, top, title)
            }
        }

        private fun privacy() {
            val icon = R.drawable.msg_secret
            val top = R.string.PrivacySettings
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                add("privacy/passkey", R.string.Passkey, icon, top)
            }
            add("privacy/bio", R.string.PrivacyBio, icon, top)
            add("privacy/birthday", R.string.PrivacyBirthday, icon, top)
            add("privacy/gifts", R.string.PrivacyGifts, icon, top)
            add("privacy/gifts/show-icon", R.string.PrivacyGiftsShowIcon, icon, top, R.string.PrivacyGifts)
            add("privacy/gifts/accepted-types", R.string.PrivacyGiftsTypeHeader, icon, top, R.string.PrivacyGifts)
            add("privacy/saved-music", R.string.PrivacyMusic, icon, top)
            add("privacy/messages", R.string.PrivacyMessages, icon, top)
            add("privacy/messages/set-price", R.string.PrivateMessagesChargePrice, icon, top, R.string.PrivacyMessages)
            add("privacy/last-seen/hide-read-time", R.string.HideReadTime, icon, top, R.string.PrivacyLastSeen)
            add("privacy/profile-photos/set-public", R.string.SetPhotoForRest, icon, top, R.string.PrivacyProfilePhoto)
            add("privacy/2sv/change", R.string.ChangePassword, icon, top, R.string.TwoStepVerification)
            add("privacy/2sv/change-email", R.string.ChangeRecoveryEmail, icon, top, R.string.TwoStepVerification)
            add("privacy/2sv/disable", R.string.TurnPasswordOff, icon, top, R.string.TwoStepVerification)
            add("privacy/passcode/auto-lock", R.string.AutoLock, icon, top, R.string.Passcode)
            add("privacy/passcode/fingerprint", R.string.UnlockFingerprint, icon, top, R.string.Passcode)
            add("privacy/passcode/change", R.string.ChangePasscode, icon, top, R.string.Passcode)
            add("privacy/passcode/disable", R.string.DisablePasscode, icon, top, R.string.Passcode)
        }

        private fun data() {
            val icon = R.drawable.msg2_data
            val top = R.string.DataSettings
            add("data/proxy/use-proxy", R.string.UseProxySettings, icon, top, R.string.ProxySettings)
            add("data/proxy/add-proxy", R.string.AddProxy, icon, top, R.string.ProxySettings)
            for ((type, title) in arrayOf(
                "mobile" to R.string.WhenUsingMobileData,
                "wifi" to R.string.WhenConnectedOnWiFi,
                "roaming" to R.string.WhenRoaming,
            )) {
                add("data/auto-download/$type/photos", R.string.AutoDownloadPhotos, icon, top, title)
                add("data/auto-download/$type/videos", R.string.AutoDownloadVideos, icon, top, title)
                add("data/auto-download/$type/files", R.string.AutoDownloadFiles, icon, top, title)
                add("data/auto-download/$type/stories", R.string.AutoDownloadStories, icon, top, title)
            }
        }

        private fun appearance() {
            val icon = R.drawable.msg2_discussion
            val top = R.string.ChatSettings
            add("appearance/your-color", R.string.ChangeUserNameColor, icon, top)
            add("appearance/animations", R.string.LiteMode, icon, top)
            add("data/pause-music-on-record", R.string.PauseMusicOnRecord, icon, top)
            add("data/show-18-contnet", R.string.ShowSensitiveContent, icon, top)

            val browser = R.string.InappBrowser
            val web = R.drawable.msg_language
            add("chat/browser", browser, web, top)
            add("chat/browser/enable-browser", R.string.BrowserSettingsEnable, web, top, browser)
            add("chat/browser/search", R.string.SearchEngine, web, top, browser)
            add("chat/browser/history", R.string.BrowserSettingsHistoryShow, web, top, browser)
            add("chat/browser/clear-history", R.string.BrowserSettingsHistoryClear, web, top, browser)
            add("chat/browser/clear-cookies", R.string.BrowserSettingsCookiesClear, web, top, browser)
            add("chat/browser/clear-cache", R.string.BrowserSettingsCacheClear, web, top, browser)

            val stickers = R.drawable.msg2_sticker
            add("appearance/stickers-and-emoji/trending", R.string.FeaturedStickers, stickers, R.string.StickersName)
            add("appearance/stickers-and-emoji/emoji/dynamic-order", R.string.DynamicPackOrder, stickers, R.string.StickersName)
            add("appearance/stickers-and-emoji/emoji/archived/all", R.string.ArchivedEmojiPacks, stickers, R.string.StickersName)
        }
    }
}
