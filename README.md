<p align="center">
  <img src="TMessagesProj/src/main/res-appicons/mipmap-xxxhdpi/ic_launcher.webp" width="96" alt="OSourceGram">
</p>

<h1 align="center">OSourceGram</h1>

<p align="center">
  <a href="https://t.me/opensourcegram">Основной канал</a> ·
  <a href="https://t.me/OpenSourceGramReleases">Релизы</a>
</p>

Неофициальный клиент Telegram для Android с дизайном в стиле iOS.

## Что добавили мы

- **Liquid Glass** для панелей, меню и окон: преломляет и окрашивает то, что под ним. Можно выключить,
  оттенок стекла настраивается.
- **Интерфейс как на айфоне:** профиль, меню сообщений, окно вложений, переключатели и анимации.
- **Поиск по всем настройкам** и история изменений с возможностью вернуть, как было.
- **Темы:** новогодняя со снегом и встроенная Bloody.
- **Свой шрифт:** в стиле iOS или любой файл `.ttf`.
- **Своя иконка** приложения.

## На чём основан

OSourceGram основан на [exteraGram](https://github.com/exteraSquad/exteraGram) 13.2.2 и исходниках
[Telegram для Android](https://github.com/DrKLO/Telegram) 13.5.0. Функции AyuGram 13.1.1
(пакет `com.radolyn.ayugram`) восстановлены из его опубликованного APK. Всё, чего нет в списке выше, сделали
авторы этих проектов. OSourceGram с ними не связан и ими не одобрен.

## In English

An unofficial Telegram client for Android with an iOS look. Added by us: Liquid Glass, an iPhone-style profile,
message menu and attachment window, search over all settings with a change history, the New Year and Bloody
themes, custom fonts and our own icon. Everything else comes from exteraGram, AyuGram and Telegram for Android;
their authors are not affiliated with this project and do not endorse it.
[Main channel](https://t.me/opensourcegram) · [Releases](https://t.me/OpenSourceGramReleases)

## Editions

| Flavor | What is inside                                              | ABIs                                  |
|--------|-------------------------------------------------------------|---------------------------------------|
| `full` | Everything, including the Python runtime and plugins        | `armeabi-v7a`, `arm64-v8a`            |
| `lite` | The same client without Python, plugins and method hooking  | `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` |

The second flavor dimension picks the ABI: `armv7`, `arm64`, `x86`, `x64`, or `afat` for a universal
ARM build. `beta` is a universal ARM build with beta naming.

## Building

### Requirements

- Android Studio with support for Android Gradle Plugin 9.5, or just JDK 17 and the command line
- Android SDK 37 and NDK 29.0.14206865
- Python 3.11 for the `full` flavor, on `PATH` as `python3.11` or set as `python.build` in
  `local.properties`

### Steps

1. Clone the repository. The native libraries are part of it, there are no submodules to fetch:
   ```bash
   git clone --depth=1 https://github.com/freesourceSquad/opensourcegram.git
   ```
2. Create a file named `API_KEYS` in the repository root:
   ```
   APP_ID = 123456
   APP_HASH = "abcdef0123456789abcdef0123456789"
   MAPS_V2_API = your-google-maps-key

   SIGNING_KEY_PASSWORD = key-password
   SIGNING_KEY_ALIAS = key-alias
   SIGNING_KEY_STORE_PASSWORD = keystore-password
   ```
   Get your own `APP_ID` and `APP_HASH` at <https://core.telegram.org/api/obtaining_api_id> and a
   Maps key in the [Google Cloud console](https://console.cloud.google.com/google/maps-apis/credentials).
   Do not ship builds with someone else's keys.
3. [Generate a signing key](https://developer.android.com/studio/publish/app-signing#generate-key)
   and save the keystore as `TMessagesProj/config/exteraGram.jks`. Debug builds are signed with it
   too.
4. Build:
   ```bash
   ./gradlew :TMessagesProj:assembleFullArm64Debug
   ```
   The APK appears in `TMessagesProj/build/outputs/apk/`. Other variants follow the same pattern:
   `assembleLiteArm64Release`, `assembleFullAfatRelease`, `assembleFullBetaDebug`.

A `full` build compiles the plugins SDK from `plugins-pysdk/` and downloads a prebuilt plugin
analyzer from GitHub; the analyzer is cached in `Tools/temp` for offline builds.

## Translations

Telegram's own strings come from the
[official translations](https://translations.telegram.org/en/android/). Strings that exist only in
exteraGram are translated on [Crowdin](https://crowdin.com/project/exteralocales).

## Thanks

- [Telegram for Android](https://github.com/DrKLO/Telegram)
- [Catogram](https://github.com/Catogram/Catogram)
- [Nekogram](https://gitlab.com/Nekogram/Nekogram)
- [OwlGram](https://github.com/OwlGramDev/OwlGram)

## License

[GNU General Public License v3.0 or later](LICENSE), with [additional terms](ADDITIONAL_TERMS.md)
about attribution and the use of the exteraGram name and logo.
